package org.fossify.messages.models

data class ThreadMediaItem(
    val date: Int,
    val attachment: Attachment,
    val isVideo: Boolean
)
