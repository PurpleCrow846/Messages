package org.fossify.messages.helpers

object AutoDownloadPolicy {
    /**
     * A per-thread override wins when it is set; otherwise the global default is used.
     */
    fun isEnabled(globalEnabled: Boolean, threadOverride: Boolean?): Boolean {
        return threadOverride ?: globalEnabled
    }
}
