package org.fossify.messages.activities

import android.os.Bundle
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.messages.databinding.ActivityThreadMediaBinding
import org.fossify.messages.adapters.ThreadMediaAdapter
import org.fossify.messages.extensions.getMMS
import org.fossify.messages.extensions.launchViewIntent
import org.fossify.messages.helpers.THREAD_ID
import org.fossify.messages.helpers.THREAD_TITLE
import org.fossify.messages.helpers.ThreadMediaHelper

class ThreadMediaActivity : SimpleActivity() {

    private val binding by viewBinding(ActivityThreadMediaBinding::inflate)
    private var threadId = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        setupEdgeToEdge(padBottomSystem = listOf(binding.threadMediaHolder))
        setupMaterialScrollListener(
            scrollingView = binding.threadMediaList,
            topAppBar = binding.threadMediaAppbar
        )

        threadId = intent.getLongExtra(THREAD_ID, 0L)
        val title = intent.getStringExtra(THREAD_TITLE)
        if (!title.isNullOrBlank()) {
            binding.threadMediaToolbar.subtitle = title
        }

        loadMedia()
    }

    override fun onResume() {
        super.onResume()
        setupTopAppBar(binding.threadMediaAppbar, NavigationIcon.Arrow)
        binding.threadMediaPlaceholder.setTextColor(getProperTextColor())
    }

    private fun loadMedia() {
        ensureBackgroundThread {
            val items = ThreadMediaHelper.collectImageAndVideo(getMMS(threadId))
            runOnUiThread {
                binding.threadMediaPlaceholder.beVisibleIf(items.isEmpty())
                binding.threadMediaList.beVisibleIf(items.isNotEmpty())
                binding.threadMediaList.adapter = ThreadMediaAdapter(items) { item ->
                    launchViewIntent(
                        uri = item.attachment.getUri(),
                        mimetype = item.attachment.mimetype,
                        filename = item.attachment.filename
                    )
                }
            }
        }
    }
}
