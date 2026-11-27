package org.fossify.messages.helpers

import org.fossify.messages.extensions.isImageMimeType
import org.fossify.messages.extensions.isVideoMimeType
import org.fossify.messages.models.Message
import org.fossify.messages.models.ThreadMediaItem

object ThreadMediaHelper {
    fun collectImageAndVideo(messages: List<Message>): List<ThreadMediaItem> {
        return messages
            .flatMap { message ->
                message.attachment?.attachments.orEmpty().mapNotNull { attachment ->
                    val mime = attachment.mimetype
                    when {
                        mime.isVideoMimeType() -> ThreadMediaItem(message.date, attachment, isVideo = true)
                        mime.isImageMimeType() -> ThreadMediaItem(message.date, attachment, isVideo = false)
                        else -> null
                    }
                }
            }
            .sortedWith(compareByDescending<ThreadMediaItem> { it.date }.thenByDescending { it.attachment.id ?: 0L })
    }
}
