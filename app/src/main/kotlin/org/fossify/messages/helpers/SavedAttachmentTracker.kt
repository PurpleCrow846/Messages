package org.fossify.messages.helpers

/**
 * Remembers MMS attachments that have already been copied to public storage
 * so the same part is never saved twice.
 */
class SavedAttachmentTracker(initialKeys: Set<String> = emptySet()) {
    private val savedKeys = initialKeys.toMutableSet()

    @Synchronized
    fun wasSaved(key: String): Boolean = savedKeys.contains(key)

    @Synchronized
    fun markSaved(key: String) {
        savedKeys.add(key)
    }

    @Synchronized
    fun unmark(key: String) {
        savedKeys.remove(key)
    }

    /** Returns true if [key] was newly recorded and should be saved now. */
    @Synchronized
    fun tryMark(key: String): Boolean = savedKeys.add(key)

    @Synchronized
    fun snapshot(): Set<String> = savedKeys.toSet()

    companion object {
        fun keyFor(messageId: Long, uriString: String): String = "$messageId:$uriString"
    }
}
