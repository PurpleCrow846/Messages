package org.fossify.messages.helpers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoDownloadPolicyTest {

    @Test
    fun usesGlobalWhenThreadOverrideIsUnset() {
        assertFalse(AutoDownloadPolicy.isEnabled(globalEnabled = false, threadOverride = null))
        assertTrue(AutoDownloadPolicy.isEnabled(globalEnabled = true, threadOverride = null))
    }

    @Test
    fun threadOnOverridesGlobalOff() {
        assertTrue(AutoDownloadPolicy.isEnabled(globalEnabled = false, threadOverride = true))
    }

    @Test
    fun threadOffOverridesGlobalOn() {
        assertFalse(AutoDownloadPolicy.isEnabled(globalEnabled = true, threadOverride = false))
    }

    @Test
    fun threadOnWithGlobalOnStaysOn() {
        assertTrue(AutoDownloadPolicy.isEnabled(globalEnabled = true, threadOverride = true))
    }

    @Test
    fun threadOffWithGlobalOffStaysOff() {
        assertFalse(AutoDownloadPolicy.isEnabled(globalEnabled = false, threadOverride = false))
    }

    @Test
    fun trackerNeverSavesTheSameKeyTwice() {
        val tracker = SavedAttachmentTracker()
        val key = SavedAttachmentTracker.keyFor(42L, "content://mms/part/7")

        assertFalse(tracker.wasSaved(key))
        assertTrue(tracker.tryMark(key))
        assertTrue(tracker.wasSaved(key))
        assertFalse(tracker.tryMark(key))
        assertEquals(setOf(key), tracker.snapshot())
    }

    @Test
    fun trackerTreatsDifferentPartsIndependently() {
        val tracker = SavedAttachmentTracker(setOf("10:content://mms/part/1"))
        val other = SavedAttachmentTracker.keyFor(10L, "content://mms/part/2")

        assertTrue(tracker.wasSaved("10:content://mms/part/1"))
        assertFalse(tracker.wasSaved(other))
        tracker.markSaved(other)
        assertTrue(tracker.wasSaved(other))
        assertEquals(2, tracker.snapshot().size)
    }

    @Test
    fun unmarkAllowsRetryAfterFailedSave() {
        val tracker = SavedAttachmentTracker()
        val key = SavedAttachmentTracker.keyFor(1L, "content://mms/part/1")
        assertTrue(tracker.tryMark(key))
        tracker.unmark(key)
        assertFalse(tracker.wasSaved(key))
        assertTrue(tracker.tryMark(key))
    }
}
