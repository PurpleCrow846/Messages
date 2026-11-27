package org.fossify.messages.helpers

/**
 * Decides when an open thread should jump to the bottom because a new incoming
 * message arrived, without yanking the user back on unrelated refreshes or
 * older-message pagination.
 */
object ThreadScrollHelper {

    data class ScrollMessage(
        val id: Long,
        val isMms: Boolean,
        val date: Int,
        val isIncoming: Boolean,
        val isScheduled: Boolean = false
    )

    data class Snapshot(
        val incomingDates: Map<String, Int>,
        val maxDate: Int,
        val count: Int
    ) {
        val isEmpty: Boolean get() = count == 0
    }

    fun keyOf(id: Long, isMms: Boolean): String = "${if (isMms) "mms" else "sms"}:$id"

    fun snapshotOf(messages: List<ScrollMessage>): Snapshot {
        val live = messages.filterNot { it.isScheduled }
        val incomingDates = live
            .filter { it.isIncoming }
            .associate { keyOf(it.id, it.isMms) to it.date }
        return Snapshot(
            incomingDates = incomingDates,
            maxDate = live.maxOfOrNull { it.date } ?: 0,
            count = live.size
        )
    }

    /**
     * @return true only when at least one newly received (incoming) message appears
     * and is at least as recent as the previous latest message.
     */
    fun shouldScrollToBottomForNewIncoming(
        previous: Snapshot?,
        current: Snapshot
    ): Boolean {
        if (previous == null || previous.isEmpty) {
            return false
        }

        val newIncomingDates = current.incomingDates
            .filterKeys { it !in previous.incomingDates }
            .values
        if (newIncomingDates.isEmpty()) {
            return false
        }

        // Pagination prepends older messages whose dates are below the previous latest.
        return newIncomingDates.any { it >= previous.maxDate }
    }
}
