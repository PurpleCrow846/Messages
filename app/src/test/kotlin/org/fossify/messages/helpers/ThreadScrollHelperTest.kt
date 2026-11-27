package org.fossify.messages.helpers

import org.fossify.messages.helpers.ThreadScrollHelper.ScrollMessage
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreadScrollHelperTest {

    private fun sms(id: Long, date: Int, incoming: Boolean, scheduled: Boolean = false) =
        ScrollMessage(
            id = id,
            isMms = false,
            date = date,
            isIncoming = incoming,
            isScheduled = scheduled
        )

    private fun mms(id: Long, date: Int, incoming: Boolean) =
        ScrollMessage(id = id, isMms = true, date = date, isIncoming = incoming)

    @Test
    fun firstLoadDoesNotForceScroll() {
        val current = ThreadScrollHelper.snapshotOf(
            listOf(sms(1, 100, true), sms(2, 200, false))
        )
        assertFalse(ThreadScrollHelper.shouldScrollToBottomForNewIncoming(null, current))
        assertFalse(
            ThreadScrollHelper.shouldScrollToBottomForNewIncoming(
                ThreadScrollHelper.snapshotOf(emptyList()),
                current
            )
        )
    }

    @Test
    fun newIncomingMessageTriggersScroll() {
        val previous = ThreadScrollHelper.snapshotOf(
            listOf(sms(1, 100, true), sms(2, 200, false))
        )
        val current = ThreadScrollHelper.snapshotOf(
            listOf(sms(1, 100, true), sms(2, 200, false), sms(3, 300, true))
        )
        assertTrue(ThreadScrollHelper.shouldScrollToBottomForNewIncoming(previous, current))
    }

    @Test
    fun newIncomingMmsTriggersScroll() {
        val previous = ThreadScrollHelper.snapshotOf(listOf(sms(10, 100, true)))
        val current = ThreadScrollHelper.snapshotOf(
            listOf(sms(10, 100, true), mms(1, 150, true))
        )
        assertTrue(ThreadScrollHelper.shouldScrollToBottomForNewIncoming(previous, current))
    }

    @Test
    fun unchangedListDoesNotTriggerScroll() {
        val messages = listOf(sms(1, 100, true), sms(2, 200, true))
        val previous = ThreadScrollHelper.snapshotOf(messages)
        val current = ThreadScrollHelper.snapshotOf(messages)
        assertFalse(ThreadScrollHelper.shouldScrollToBottomForNewIncoming(previous, current))
    }

    @Test
    fun olderPaginationDoesNotTriggerScroll() {
        val previous = ThreadScrollHelper.snapshotOf(
            listOf(sms(4, 400, true), sms(5, 500, true), sms(6, 600, false))
        )
        val current = ThreadScrollHelper.snapshotOf(
            listOf(
                sms(1, 100, true),
                sms(2, 200, true),
                sms(3, 300, true),
                sms(4, 400, true),
                sms(5, 500, true),
                sms(6, 600, false)
            )
        )
        assertFalse(ThreadScrollHelper.shouldScrollToBottomForNewIncoming(previous, current))
    }

    @Test
    fun newOutgoingMessageDoesNotTriggerIncomingScroll() {
        val previous = ThreadScrollHelper.snapshotOf(listOf(sms(1, 100, true)))
        val current = ThreadScrollHelper.snapshotOf(
            listOf(sms(1, 100, true), sms(2, 200, incoming = false))
        )
        assertFalse(ThreadScrollHelper.shouldScrollToBottomForNewIncoming(previous, current))
    }

    @Test
    fun scheduledMessageDoesNotCountAsIncomingArrival() {
        val previous = ThreadScrollHelper.snapshotOf(listOf(sms(1, 100, true)))
        val current = ThreadScrollHelper.snapshotOf(
            listOf(sms(1, 100, true), sms(99, 999, incoming = true, scheduled = true))
        )
        assertFalse(ThreadScrollHelper.shouldScrollToBottomForNewIncoming(previous, current))
    }
}
