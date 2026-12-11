package org.fossify.messages.activities

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.Settings
import android.text.format.DateFormat
import android.view.View
import androidx.core.graphics.ColorUtils
import org.fossify.commons.dialogs.ConfirmationDialog
import org.fossify.commons.dialogs.RadioGroupDialog
import org.fossify.commons.extensions.addBlockedNumber
import org.fossify.commons.extensions.beGone
import org.fossify.commons.extensions.beVisible
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.deleteBlockedNumber
import org.fossify.commons.extensions.getBlockedNumbers
import org.fossify.commons.extensions.getProperBackgroundColor
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.commons.extensions.isNumberBlocked
import org.fossify.commons.extensions.launchActivityIntent
import org.fossify.commons.extensions.notificationManager
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.KEY_PHONE
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.commons.helpers.SimpleContactsHelper
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.commons.models.RadioItem
import org.fossify.commons.models.SimpleContact
import org.fossify.messages.R
import org.fossify.messages.adapters.ContactsAdapter
import org.fossify.messages.databinding.ActivityContactPageBinding
import org.fossify.messages.extensions.config
import org.fossify.messages.extensions.conversationsDB
import org.fossify.messages.extensions.dialNumber
import org.fossify.messages.extensions.getContactFromAddress
import org.fossify.messages.extensions.getThreadParticipants
import org.fossify.messages.extensions.messagesDB
import org.fossify.messages.extensions.startContactDetailsIntent
import org.fossify.messages.extensions.updateConversationArchivedStatus
import org.fossify.messages.helpers.THREAD_ID
import org.fossify.messages.helpers.THREAD_TITLE
import org.fossify.messages.helpers.refreshConversations
import org.fossify.messages.models.Conversation
import java.util.Date

/**
 * Contact page of a conversation, opened by tapping the name in the thread toolbar.
 * Modelled on the GrapheneOS Messaging contact page.
 */
class ContactPageActivity : SimpleActivity() {

    private val binding by viewBinding(ActivityContactPageBinding::inflate)

    private var threadId = 0L
    private var conversation: Conversation? = null
    private var participants: ArrayList<SimpleContact> = ArrayList()
    private var numbersBlocked = false

    private val isGroup get() = participants.size > 1
    private val numbers: List<String>
        get() = participants.mapNotNull { it.phoneNumbers.firstOrNull()?.normalizedNumber }
            .filter { it.isNotBlank() }
    private val displayNumber: String
        get() = participants.firstOrNull()?.phoneNumbers?.firstOrNull()?.value.orEmpty()
    private val title: String
        get() = conversation?.title?.takeIf { it.isNotBlank() }
            ?: participants.joinToString(", ") { it.name }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        setupEdgeToEdge(padBottomSystem = listOf(binding.contactPageScrollview))
        setupMaterialScrollListener(
            scrollingView = binding.contactPageScrollview,
            topAppBar = binding.contactPageAppbar
        )

        threadId = intent.getLongExtra(THREAD_ID, 0L)
        if (threadId == 0L) {
            finish()
            return
        }

        loadData()
    }

    override fun onResume() {
        super.onResume()
        setupTopAppBar(binding.contactPageAppbar, NavigationIcon.Arrow)
        applyColors()
        if (participants.isNotEmpty()) {
            refreshDynamicRows()
        }
    }

    private fun loadData() {
        ensureBackgroundThread {
            val loadedConversation = conversationsDB.getConversationWithThreadId(threadId)
            val loadedParticipants = try {
                if (loadedConversation != null && loadedConversation.isScheduled) {
                    messagesDB.getThreadMessages(threadId).firstOrNull()?.participants
                        ?: arrayListOf()
                } else {
                    getThreadParticipants(threadId, null)
                }
            } catch (_: Exception) {
                ArrayList()
            }
            val blockedNumbers = getBlockedNumbers()
            val allBlocked = loadedParticipants.isNotEmpty() && loadedParticipants.all {
                val number = it.phoneNumbers.firstOrNull()?.normalizedNumber.orEmpty()
                number.isNotBlank() && isNumberBlocked(number, blockedNumbers)
            }

            runOnUiThread {
                if (isDestroyed || isFinishing) {
                    return@runOnUiThread
                }
                conversation = loadedConversation
                participants = loadedParticipants
                numbersBlocked = allBlocked
                if (participants.isEmpty()) {
                    finish()
                    return@runOnUiThread
                }
                setupHeader()
                setupPills()
                setupRows()
                setupMembers()
                applyColors()
                refreshDynamicRows()
            }
        }
    }

    // ---------- header ----------

    private fun setupHeader() {
        binding.contactPageName.text = title
        binding.contactPageNumber.text = if (isGroup) {
            getString(R.string.people_count, participants.size)
        } else {
            displayNumber.takeIf { it != title }.orEmpty()
        }
        binding.contactPageNumber.beVisibleIf(binding.contactPageNumber.text.isNotEmpty())

        val photoUri = if (isGroup) "" else {
            conversation?.photoUri?.takeIf { it.isNotEmpty() }
                ?: participants.firstOrNull()?.photoUri.orEmpty()
        }
        SimpleContactsHelper(this).loadContactImage(photoUri, binding.contactPageAvatar, title)
    }

    // ---------- pills ----------

    private fun setupPills() {
        binding.apply {
            // no call button for groups or for numbers that can not be dialled
            pillCallHolder.beVisibleIf(!isGroup && !isSpecialNumber())
            pillContactHolder.beVisibleIf(!isGroup && !isSpecialNumber())

            pillCallHolder.setOnClickListener {
                numbers.firstOrNull()?.let { dialNumber(it) }
            }
            pillContactHolder.setOnClickListener { openContactInfo() }
            pillMediaHolder.setOnClickListener {
                Intent(this@ContactPageActivity, ThreadMediaActivity::class.java).apply {
                    putExtra(THREAD_ID, threadId)
                    putExtra(THREAD_TITLE, title)
                    startActivity(this)
                }
            }
        }
    }

    private fun isSpecialNumber(): Boolean {
        val number = numbers.firstOrNull() ?: return true
        return number.any { it.isLetter() } || number.length < 3
    }

    private fun openContactInfo() {
        val contact = participants.firstOrNull() ?: return
        val number = contact.phoneNumbers.firstOrNull()?.normalizedNumber ?: return
        val isKnown = contact.name.isNotBlank() && contact.name != contact.phoneNumbers.first().value
        if (isKnown) {
            getContactFromAddress(number) { simpleContact ->
                if (simpleContact != null) {
                    startContactDetailsIntent(simpleContact)
                } else {
                    addNumberToContacts(number)
                }
            }
        } else {
            addNumberToContacts(number)
        }
    }

    private fun addNumberToContacts(number: String) {
        Intent().apply {
            action = Intent.ACTION_INSERT_OR_EDIT
            type = ContactsContract.Contacts.CONTENT_ITEM_TYPE
            putExtra(KEY_PHONE, number)
            launchActivityIntent(this)
        }
    }

    // ---------- rows ----------

    private fun setupRows() {
        binding.apply {
            rowSnoozeHolder.setOnClickListener { showSnoozeDialog() }
            rowNotificationsHolder.setOnClickListener { showNotificationsDialog() }
            rowArchiveHolder.setOnClickListener { toggleArchive() }
            rowBlockHolder.setOnClickListener { toggleBlock() }

            rowArchiveHolder.beVisibleIf(config.isArchiveAvailable)
            rowBlockHolder.beVisibleIf(numbers.isNotEmpty() && !isSpecialNumber())
            contactPageBlockCard.beVisibleIf(rowBlockHolder.visibility == View.VISIBLE)
        }
    }

    private fun refreshDynamicRows() {
        binding.apply {
            // snooze
            val until = config.getSnoozeUntil(threadId)
            if (until > System.currentTimeMillis()) {
                rowSnoozeValue.text = getString(R.string.snoozed_until, formatSnoozeTime(until))
                rowSnoozeValue.beVisible()
            } else {
                config.setSnoozeUntil(threadId, 0L)
                rowSnoozeValue.beGone()
            }

            // notifications
            val custom = config.customNotifications.contains(threadId.toString())
            rowNotificationsValue.text =
                getString(if (custom) R.string.notifications_custom else R.string.notifications_default)
            rowNotificationsValue.beVisible()

            // archive
            val archived = conversation?.isArchived == true
            rowArchiveTitle.text = getString(if (archived) R.string.unarchive else R.string.archive)
            rowArchiveIcon.setImageResource(
                if (archived) R.drawable.ic_unarchive_vector else R.drawable.ic_archive_vector
            )
            rowArchiveIcon.setColorFilter(getProperTextColor())

            // block
            val count = numbers.size
            rowBlockTitle.text = when {
                count > 1 && numbersBlocked -> getString(R.string.unblock_numbers_count, count)
                count > 1 -> getString(R.string.block_numbers_count, count)
                numbersBlocked -> getString(R.string.unblock_number_named, displayNumber)
                else -> getString(R.string.block_number_named, displayNumber)
            }
        }
    }

    private fun formatSnoozeTime(millis: Long): String {
        val date = Date(millis)
        val time = DateFormat.getTimeFormat(this).format(date)
        val sameDay = DateFormat.format("yyyyMMdd", date).toString() ==
            DateFormat.format("yyyyMMdd", Date()).toString()
        return if (sameDay) time else "${DateFormat.getMediumDateFormat(this).format(date)} $time"
    }

    // ---------- snooze ----------

    private fun showSnoozeDialog() {
        val items = arrayListOf(
            RadioItem(1, getString(R.string.snooze_1_hour)),
            RadioItem(8, getString(R.string.snooze_8_hours)),
            RadioItem(24, getString(R.string.snooze_1_day)),
        )
        val snoozed = config.getSnoozeUntil(threadId) > System.currentTimeMillis()
        if (snoozed) {
            items.add(RadioItem(0, getString(R.string.snooze_off)))
        }

        RadioGroupDialog(this, items, -1, titleId = R.string.snooze_chat) {
            val hours = it as Int
            val until = if (hours == 0) 0L else System.currentTimeMillis() + hours * 3_600_000L
            config.setSnoozeUntil(threadId, until)
            refreshDynamicRows()
        }
    }

    // ---------- notifications ----------

    private fun showNotificationsDialog() {
        val custom = config.customNotifications.contains(threadId.toString())
        val items = arrayListOf(
            RadioItem(0, getString(R.string.notifications_default)),
            RadioItem(1, getString(R.string.notifications_custom)),
        )
        RadioGroupDialog(this, items, if (custom) 1 else 0, titleId = R.string.notifications) {
            if (it as Int == 1) {
                if (!custom) {
                    config.addCustomNotificationsByThreadId(threadId)
                    createNotificationChannel()
                }
                openChannelSettings()
            } else if (custom) {
                config.removeCustomNotificationsByThreadId(threadId)
                notificationManager.deleteNotificationChannel(threadId.toString())
            }
            refreshDynamicRows()
        }
    }

    private fun openChannelSettings() {
        Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            putExtra(Settings.EXTRA_CHANNEL_ID, threadId.toString())
            startActivity(this)
        }
    }

    private fun createNotificationChannel() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setLegacyStreamType(AudioManager.STREAM_NOTIFICATION)
            .build()

        NotificationChannel(threadId.toString(), title, NotificationManager.IMPORTANCE_HIGH).apply {
            setBypassDnd(false)
            enableLights(true)
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                audioAttributes
            )
            enableVibration(true)
            notificationManager.createNotificationChannel(this)
        }
    }

    // ---------- archive ----------

    private fun toggleArchive() {
        val archive = conversation?.isArchived != true
        ensureBackgroundThread {
            updateConversationArchivedStatus(threadId, archive)
            runOnUiThread {
                refreshConversations()
                // close the thread as well, like the toolbar archive action does
                setResult(RESULT_FIRST_USER)
                finish()
            }
        }
    }

    // ---------- block ----------

    private fun toggleBlock() {
        val all = numbers
        if (all.isEmpty()) {
            return
        }

        if (numbersBlocked) {
            ensureBackgroundThread {
                all.forEach { deleteBlockedNumber(it) }
                refreshConversations()
                runOnUiThread {
                    numbersBlocked = false
                    refreshDynamicRows()
                }
            }
        } else {
            val question = String.format(
                resources.getString(org.fossify.commons.R.string.block_confirmation),
                all.joinToString(", ")
            )
            ConfirmationDialog(this, question) {
                ensureBackgroundThread {
                    all.forEach { addBlockedNumber(it) }
                    refreshConversations()
                    runOnUiThread {
                        setResult(RESULT_FIRST_USER)
                        finish()
                    }
                }
            }
        }
    }

    // ---------- members (group chats) ----------

    private fun setupMembers() {
        val show = isGroup
        binding.contactPageMembersHeading.beVisibleIf(show)
        binding.contactPageParticipants.beVisibleIf(show)
        if (!show) {
            return
        }

        binding.contactPageParticipants.adapter =
            ContactsAdapter(this, participants, binding.contactPageParticipants) {
                val contact = it as SimpleContact
                val address = contact.phoneNumbers.first().normalizedNumber
                getContactFromAddress(address) { simpleContact ->
                    if (simpleContact != null) {
                        startContactDetailsIntent(simpleContact)
                    } else {
                        addNumberToContacts(address)
                    }
                }
            }
    }

    // ---------- colours ----------

    private fun applyColors() {
        val text = getProperTextColor()
        val primary = getProperPrimaryColor()
        val background = getProperBackgroundColor()
        val surface = ColorUtils.setAlphaComponent(text, 24)
        val pillColor = ColorUtils.setAlphaComponent(primary, 56)
        val dangerColor = 0xFFFF5A5A.toInt()
        val dangerSurface = ColorUtils.setAlphaComponent(dangerColor, 36)

        binding.apply {
            root.setBackgroundColor(background)
            contactPageName.setTextColor(text)
            contactPageNumber.setTextColor(text)

            listOf(
                Triple(pillCallPill, pillCallIcon, pillCallLabel),
                Triple(pillContactPill, pillContactIcon, pillContactLabel),
                Triple(pillMediaPill, pillMediaIcon, pillMediaLabel),
            ).forEach { (pill, icon, label) ->
                pill.background = rounded(pillColor, 26f)
                icon.setColorFilter(primary)
                label.setTextColor(text)
            }

            // grouped card: rounded outer corners, thin gaps look like separate rows
            contactPageCard.background = rounded(surface, 20f)
            contactPageBlockCard.background = rounded(dangerSurface, 20f)
            listOf(
                rowSnoozeIcon, rowNotificationsIcon, rowArchiveIcon
            ).forEach { it.setColorFilter(text) }
            listOf(
                rowSnoozeTitle, rowSnoozeValue,
                rowNotificationsTitle, rowNotificationsValue,
                rowArchiveTitle
            ).forEach { it.setTextColor(text) }
            rowBlockIcon.setColorFilter(dangerColor)
            rowBlockTitle.setTextColor(dangerColor)

            contactPageMembersHeading.setTextColor(primary)
        }
    }

    private fun rounded(color: Int, radiusDp: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radiusDp * resources.displayMetrics.density
        }
    }

}
