package org.fossify.messages.helpers

/**
 * Resolves and formats the WhatsApp-style unread count shown on a conversation row.
 *
 * A conversation marked unread with no unread message rows still shows "1"
 * so an unread thread never appears with an empty / missing badge.
 */
object UnreadBadgeHelper {
    const val MAX_DISPLAY_COUNT = 99

    /**
     * @return the numeric count to show, or 0 when the badge should be hidden.
     */
    fun displayCount(isRead: Boolean, unreadCount: Int): Int {
        return when {
            unreadCount > 0 -> unreadCount
            !isRead -> 1
            else -> 0
        }
    }

    /**
     * @return the badge label, or null when the badge should be hidden.
     */
    fun badgeText(isRead: Boolean, unreadCount: Int): String? {
        val count = displayCount(isRead, unreadCount)
        if (count <= 0) {
            return null
        }
        return if (count > MAX_DISPLAY_COUNT) {
            "$MAX_DISPLAY_COUNT+"
        } else {
            count.toString()
        }
    }
}
