package com.mathra.keyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import java.io.File
import java.io.FileOutputStream

data class StickerItem(
    val id: String,
    val packId: String,
    val label: String,
    val emojiArt: String,
    val bgTopHex: Long,
    val bgBottomHex: Long,
    val accentHex: Long,
    val textHex: Long = 0xFF2B2118
)

data class StickerPack(
    val id: String,
    val title: String,
    val icon: String,
    val stickers: List<StickerItem>
)

/**
 * Original programmatic Mathra Keyboard sticker packs (Cute, Teddy, Love, Cartoon, Sinhala, Gaming).
 * Renders crisp rounded PNG stickers on demand into cacheDir/stickers/ for Android commitContent
 * insertion or share fallback — zero network calls and zero extra APK bloat.
 */
object StickerCatalog {

    val packs: List<StickerPack> = listOf(
        StickerPack(
            id = "teddy",
            title = "Teddy",
            icon = "🧸",
            stickers = listOf(
                StickerItem("teddy_hi", "teddy", "Hi!", "🧸", 0xFFFFF3E0, 0xFFFFD8A8, 0xFFBF6D3A),
                StickerItem("teddy_hug", "teddy", "Big Hug", "🤗", 0xFFFFECE2, 0xFFFFC9B9, 0xFFE07A5F),
                StickerItem("teddy_sleep", "teddy", "Good Night", "😴", 0xFFE8EAF6, 0xFFC5CAE9, 0xFF5C6BC0, 0xFF283593),
                StickerItem("teddy_honey", "teddy", "Sweet!", "🍯", 0xFFFFF8E1, 0xFFFFE082, 0xFFF59E0B),
                StickerItem("teddy_coffee", "teddy", "Tea Time", "☕", 0xFFF3E5DC, 0xFFDCC0AE, 0xFF8D5524),
                StickerItem("teddy_yay", "teddy", "Yay!", "🎉", 0xFFFFF0F6, 0xFFFFC2DC, 0xFFEC4899)
            )
        ),
        StickerPack(
            id = "cute",
            title = "Cute",
            icon = "🌸",
            stickers = listOf(
                StickerItem("cute_blossom", "cute", "So Cute!", "🌸", 0xFFFFF0F5, 0xFFFFD1E3, 0xFFF06292),
                StickerItem("cute_sparkle", "cute", "Sparkle", "✨", 0xFFFFFDE7, 0xFFFFF1A8, 0xFFD97706),
                StickerItem("cute_cupcake", "cute", "Yummy", "🧁", 0xFFFCE4EC, 0xFFF8BBD0, 0xFFE91E63),
                StickerItem("cute_cloud", "cute", "Dreamy", "☁️", 0xFFE3F2FD, 0xFFBBDEFB, 0xFF42A5F5, 0xFF1565C0),
                StickerItem("cute_butterfly", "cute", "Pretty", "🦋", 0xFFEDE7F6, 0xFFD1C4E9, 0xFF7E57C2, 0xFF4527A0),
                StickerItem("cute_ribbon", "cute", "Gift 4 U", "🎀", 0xFFFFEBEE, 0xFFFFCDD2, 0xFFE53935)
            )
        ),
        StickerPack(
            id = "love",
            title = "Love",
            icon = "❤️",
            stickers = listOf(
                StickerItem("love_heart", "love", "Love You", "❤️", 0xFFFFEBEE, 0xFFFFB4C2, 0xFFE11D48),
                StickerItem("love_miss", "love", "Miss You", "🥺", 0xFFFFF0F6, 0xFFFFC2D4, 0xFFDB2777),
                StickerItem("love_kiss", "love", "Muah!", "😘", 0xFFFCE4EC, 0xFFF48FB1, 0xFFC2185B),
                StickerItem("love_hug", "love", "Always", "🫶", 0xFFFFF3E0, 0xFFFFCCBC, 0xFFEA580C),
                StickerItem("love_rose", "love", "For You", "🌹", 0xFFFFF1F2, 0xFFFECDD3, 0xFFBE123C),
                StickerItem("love_letter", "love", "Note!", "💌", 0xFFFAF5FF, 0xFFE9D5FF, 0xFF9333EA, 0xFF581C87)
            )
        ),
        StickerPack(
            id = "cartoon",
            title = "Cartoon",
            icon = "😂",
            stickers = listOf(
                StickerItem("cart_lol", "cartoon", "HAHA!", "😂", 0xFFFFF9C4, 0xFFFFF176, 0xFFF59E0B),
                StickerItem("cart_cool", "cartoon", "Cool!", "😎", 0xFFE0F7FA, 0xFF80DEEA, 0xFF00838F, 0xFF004D40),
                StickerItem("cart_wow", "cartoon", "WOW!", "🤩", 0xFFF3E5F5, 0xFFCE93D8, 0xFF8E24AA, 0xFF4A148C),
                StickerItem("cart_ok", "cartoon", "OKAY!", "👍", 0xFFE8F5E9, 0xFFA5D6A7, 0xFF2E7D32, 0xFF1B5E20),
                StickerItem("cart_party", "cartoon", "Let's Go", "🥳", 0xFFFFF3E0, 0xFFFFCC80, 0xFFEF6C00),
                StickerItem("cart_think", "cartoon", "Hmm...", "🤔", 0xFFECEFF1, 0xFFCFD8DC, 0xFF455A64)
            )
        ),
        StickerPack(
            id = "sinhala",
            title = "සිංහල",
            icon = "🇱🇰",
            stickers = listOf(
                StickerItem("si_ayubowan", "sinhala", "ආයුබෝවන්!", "🙏", 0xFFFFF8E1, 0xFFFFE082, 0xFFB45309),
                StickerItem("si_kohomada", "sinhala", "කොහොමද?", "😊", 0xFFE8F5E9, 0xFFA5D6A7, 0xFF2E7D32, 0xFF1B5E20),
                StickerItem("si_sthuthi", "sinhala", "ස්තූතියි!", "💛", 0xFFFFF3E0, 0xFFFFCC80, 0xFFD97706),
                StickerItem("si_adarei", "sinhala", "ආදරෙයි!", "💗", 0xFFFFEBEE, 0xFFF8BBD0, 0xFFD81B60),
                StickerItem("si_lassanai", "sinhala", "ලස්සනයි!", "🌸", 0xFFF3E5F5, 0xFFE1BEE7, 0xFF7B1FA2, 0xFF4A148C),
                StickerItem("si_suba", "sinhala", "සුභ දවසක්!", "☀️", 0xFFE3F2FD, 0xFF90CAF9, 0xFF1565C0, 0xFF0D47A1)
            )
        ),
        StickerPack(
            id = "gaming",
            title = "Gaming",
            icon = "🎮",
            stickers = listOf(
                StickerItem("game_gg", "gaming", "GG WP", "🎮", 0xFF1E1B4B, 0xFF312E81, 0xFF38BDF8, 0xFFF8FAFC),
                StickerItem("game_fire", "gaming", "CLUTCH!", "🔥", 0xFF2A0A0A, 0xFF7F1D1D, 0xFFFB923C, 0xFFFFF7ED),
                StickerItem("game_win", "gaming", "WINNER", "🏆", 0xFF1C1917, 0xFF44403C, 0xFFFACC15, 0xFFFEF08A),
                StickerItem("game_zap", "gaming", "FAST!", "⚡", 0xFF082F49, 0xFF0C4A6E, 0xFF22D3EE, 0xFFECFEFF),
                StickerItem("game_rocket", "gaming", "PUSH!", "🚀", 0xFF1A103D, 0xFF4C1D95, 0xFFA855F7, 0xFFFAF5FF),
                StickerItem("game_100", "gaming", "PRO 100", "💯", 0xFF064E3B, 0xFF065F46, 0xFF34D399, 0xFFECFDF5)
            )
        )
    )

    val allStickers: List<StickerItem> = packs.flatMap { it.stickers }

    fun findById(id: String): StickerItem? = allStickers.firstOrNull { it.id == id }

    fun getOrRenderStickerFile(context: Context, sticker: StickerItem): File {
        val dir = File(context.cacheDir, "stickers").apply { mkdirs() }
        val file = File(dir, "${sticker.id}.png")
        if (file.exists() && file.length() > 100L) return file

        val sizePx = 512
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Outer soft rounded badge
        val rect = RectF(18f, 18f, sizePx - 18f, sizePx - 18f)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, sizePx.toFloat(), sizePx.toFloat(),
                sticker.bgTopHex.toInt(),
                sticker.bgBottomHex.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, 96f, 96f, bgPaint)

        // Subtle crisp border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 10f
            color = sticker.accentHex.toInt()
            alpha = 180
        }
        canvas.drawRoundRect(rect, 96f, 96f, borderPaint)

        // Emoji centerpiece
        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 200f
            textAlign = Paint.Align.CENTER
            color = Color.BLACK
        }
        canvas.drawText(sticker.emojiArt, sizePx / 2f, sizePx * 0.56f, emojiPaint)

        // Caption pill
        val pillRect = RectF(66f, sizePx * 0.68f, sizePx - 66f, sizePx * 0.87f)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = sticker.accentHex.toInt()
            alpha = 235
        }
        canvas.drawRoundRect(pillRect, 48f, 48f, pillPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = if (sticker.label.length > 8) 44f else 54f
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textY = pillRect.centerY() - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(sticker.label, sizePx / 2f, textY, textPaint)

        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 92, out)
        }
        bitmap.recycle()
        return file
    }
}
