package org.fossify.messages.helpers

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import org.fossify.messages.extensions.config
import org.fossify.messages.extensions.isAudioMimeType
import org.fossify.messages.extensions.isImageMimeType
import org.fossify.messages.extensions.isVideoMimeType
import org.fossify.messages.models.Attachment
import org.fossify.messages.models.Message
import java.io.File

/**
 * Copies incoming MMS image, video, and audio attachments into public MediaStore
 * folders when auto-download is enabled for the thread.
 */
object MediaAutoDownloader {
    private const val TAG = "MediaAutoDownloader"
    const val ALBUM_NAME = "Fossify Messages"

    fun maybeSaveIncomingMms(context: Context, message: Message) {
        try {
            if (!message.isReceivedMessage()) {
                return
            }
            if (!context.config.isAutoDownloadMediaEnabledForThread(message.threadId)) {
                return
            }

            val attachments = message.attachment?.attachments.orEmpty()
            if (attachments.isEmpty()) {
                return
            }

            val tracker = SavedAttachmentTracker(context.config.savedAutoDownloadAttachmentKeys)
            var changed = false
            attachments.forEach { attachment ->
                if (!isDownloadableMedia(attachment.mimetype)) {
                    return@forEach
                }
                val key = SavedAttachmentTracker.keyFor(message.id, attachment.uriString)
                if (tracker.wasSaved(key)) {
                    return@forEach
                }
                val saved = saveToPublicStorage(context, attachment)
                if (saved) {
                    tracker.markSaved(key)
                    changed = true
                }
            }
            if (changed) {
                context.config.savedAutoDownloadAttachmentKeys = tracker.snapshot()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to auto-download MMS attachments", e)
        }
    }

    fun isDownloadableMedia(mimeType: String): Boolean {
        return mimeType.isImageMimeType() || mimeType.isVideoMimeType() || mimeType.isAudioMimeType()
    }

    fun extensionForMime(mimeType: String): String {
        return when (mimeType.lowercase()) {
            "image/png" -> ".png"
            "image/apng" -> ".apng"
            "image/webp" -> ".webp"
            "image/gif" -> ".gif"
            "image/jpeg", "image/jpg" -> ".jpg"
            "video/mp4" -> ".mp4"
            "video/3gpp" -> ".3gp"
            "video/webm" -> ".webm"
            "audio/mpeg" -> ".mp3"
            "audio/mp4" -> ".m4a"
            "audio/amr" -> ".amr"
            "audio/ogg" -> ".ogg"
            else -> when {
                mimeType.isImageMimeType() -> ".jpg"
                mimeType.isVideoMimeType() -> ".mp4"
                mimeType.isAudioMimeType() -> ".mp3"
                else -> ""
            }
        }
    }

    private fun saveToPublicStorage(context: Context, attachment: Attachment): Boolean {
        return try {
            val mimeType = attachment.mimetype
            val collectionAndPath = collectionForMime(mimeType) ?: return false
            val displayName = attachment.filename.ifBlank {
                "mms_${attachment.messageId}_${attachment.id ?: 0}${extensionForMime(mimeType)}"
            }

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, collectionAndPath.relativePath)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                } else {
                    val dir = File(
                        Environment.getExternalStoragePublicDirectory(collectionAndPath.legacyDir),
                        ALBUM_NAME
                    )
                    if (!dir.exists()) {
                        dir.mkdirs()
                    }
                    put(MediaStore.MediaColumns.DATA, File(dir, displayName).absolutePath)
                }
            }

            val resolver = context.contentResolver
            val outUri = resolver.insert(collectionAndPath.collection, values) ?: return false
            try {
                resolver.openOutputStream(outUri)?.use { output ->
                    resolver.openInputStream(attachment.getUri())?.use { input ->
                        input.copyTo(output)
                    } ?: run {
                        resolver.delete(outUri, null, null)
                        return false
                    }
                } ?: run {
                    resolver.delete(outUri, null, null)
                    return false
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    resolver.update(outUri, values, null, null)
                }
                true
            } catch (e: Exception) {
                try {
                    resolver.delete(outUri, null, null)
                } catch (_: Exception) {
                }
                Log.e(TAG, "Failed saving attachment $outUri", e)
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed inserting attachment into MediaStore", e)
            false
        }
    }

    private data class CollectionTarget(
        val collection: Uri,
        val relativePath: String,
        val legacyDir: String
    )

    private fun collectionForMime(mimeType: String): CollectionTarget? {
        return when {
            mimeType.isImageMimeType() -> CollectionTarget(
                collection = mediaCollection(
                    qUri = {
                        MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    },
                    legacyUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                ),
                relativePath = "${Environment.DIRECTORY_PICTURES}/$ALBUM_NAME",
                legacyDir = Environment.DIRECTORY_PICTURES
            )
            mimeType.isVideoMimeType() -> CollectionTarget(
                collection = mediaCollection(
                    qUri = {
                        MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    },
                    legacyUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                ),
                relativePath = "${Environment.DIRECTORY_MOVIES}/$ALBUM_NAME",
                legacyDir = Environment.DIRECTORY_MOVIES
            )
            mimeType.isAudioMimeType() -> CollectionTarget(
                collection = mediaCollection(
                    qUri = {
                        MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    },
                    legacyUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                ),
                relativePath = "${Environment.DIRECTORY_MUSIC}/$ALBUM_NAME",
                legacyDir = Environment.DIRECTORY_MUSIC
            )
            else -> null
        }
    }

    private fun mediaCollection(qUri: () -> Uri, legacyUri: Uri): Uri {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            qUri()
        } else {
            legacyUri
        }
    }
}
