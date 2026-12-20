package com.mathra.keyboard

import android.content.ClipDescription
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.core.content.FileProvider
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat

enum class RichInsertResult {
    COMMITTED_DIRECTLY,
    SHARED_VIA_INTENT,
    FAILED
}

/**
 * Inserts rendered stickers/images via Android's standard InputConnectionCompat.commitContent
 * when the target app declares image/png support, and transparently falls back to a share
 * intent when the target editor does not accept rich content.
 */
object RichContentHelper {

    fun authority(context: Context): String = "${context.packageName}.fileprovider"

    fun supportsMimeType(editorInfo: EditorInfo?, mimeType: String = "image/png"): Boolean {
        if (editorInfo == null) return false
        val supported = EditorInfoCompat.getContentMimeTypes(editorInfo)
        return supported.any { pattern ->
            pattern.equals(mimeType, ignoreCase = true) ||
                pattern.equals("image/*", ignoreCase = true) ||
                pattern.equals("*/*", ignoreCase = true)
        }
    }

    fun insertSticker(
        context: Context,
        sticker: StickerItem,
        inputConnection: InputConnection?,
        editorInfo: EditorInfo?
    ): RichInsertResult {
        return runCatching {
            val file = StickerCatalog.getOrRenderStickerFile(context, sticker)
            val uri: Uri = FileProvider.getUriForFile(context, authority(context), file)

            if (inputConnection != null && editorInfo != null && supportsMimeType(editorInfo, "image/png")) {
                val description = ClipDescription(sticker.label, arrayOf("image/png"))
                val info = InputContentInfoCompat(uri, description, null)
                val flags = InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION
                val committed = InputConnectionCompat.commitContent(
                    inputConnection,
                    editorInfo,
                    info,
                    flags,
                    null
                )
                if (committed) return RichInsertResult.COMMITTED_DIRECTLY
            }

            shareImageUri(context, uri, sticker.label)
            RichInsertResult.SHARED_VIA_INTENT
        }.getOrDefault(RichInsertResult.FAILED)
    }

    fun shareImageUri(context: Context, uri: Uri, title: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(shareIntent, "Share sticker").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun shareGifUrl(context: Context, gif: GifItem): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, gif.title)
                putExtra(Intent.EXTRA_TEXT, "${gif.title}\n${gif.url}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "Share GIF").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}
