package org.fossify.messages.helpers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UnreadBadgeHelperTest {

    @Test
    fun readConversationWithZeroUnreadIsHidden() {
        assertEquals(0, UnreadBadgeHelper.displayCount(isRead = true, unreadCount = 0))
        assertNull(UnreadBadgeHelper.badgeText(isRead = true, unreadCount = 0))
    }

    @Test
    fun manuallyMarkedUnreadWithZeroRowsShowsOne() {
        assertEquals(1, UnreadBadgeHelper.displayCount(isRead = false, unreadCount = 0))
        assertEquals("1", UnreadBadgeHelper.badgeText(isRead = false, unreadCount = 0))
    }

    @Test
    fun exactCountsFromOneToNinetyNine() {
        for (count in 1..99) {
            assertEquals(count, UnreadBadgeHelper.displayCount(isRead = false, unreadCount = count))
            assertEquals(count.toString(), UnreadBadgeHelper.badgeText(isRead = true, unreadCount = count))
            assertEquals(count.toString(), UnreadBadgeHelper.badgeText(isRead = false, unreadCount = count))
        }
    }

    @Test
    fun countsOverNinetyNineShow99Plus() {
        assertEquals(100, UnreadBadgeHelper.displayCount(isRead = false, unreadCount = 100))
        assertEquals("99+", UnreadBadgeHelper.badgeText(isRead = false, unreadCount = 100))
        assertEquals("99+", UnreadBadgeHelper.badgeText(isRead = true, unreadCount = 250))
    }
}
