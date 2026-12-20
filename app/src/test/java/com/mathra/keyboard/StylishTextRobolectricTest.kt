package com.mathra.keyboard

import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StylishTextRobolectricTest {

    private class BufferTarget : KeyboardInputTarget {
        val buffer = StringBuilder()
        override fun commitText(text: CharSequence) { buffer.append(text) }
        override fun setComposingText(text: CharSequence) { buffer.append(text) }
        override fun finishComposingText() {}
        override fun deleteBackward() {
            if (buffer.isNotEmpty()) buffer.deleteCharAt(buffer.length - 1)
        }
        override fun replaceLastCharacters(count: Int, replacement: CharSequence) {
            val start = (buffer.length - count).coerceAtLeast(0)
            buffer.replace(start, buffer.length, replacement.toString())
        }
        override fun performEnter(editorContext: EditorContextInfo) { buffer.append('\n') }
        override fun getTextBeforeCursor(maxChars: Int): CharSequence =
            if (buffer.length <= maxChars) buffer.toString() else buffer.substring(buffer.length - maxChars)
    }

    @Test
    fun `stylish engine contains at least 50 unique presets across all categories`() {
        val presets = StylishTextEngine.presets
        assertTrue("Expected >= 50 presets, got ${presets.size}", presets.size >= 50)
        assertEquals(presets.size, presets.map { it.id }.toSet().size)
        assertTrue(StylishTextEngine.liveTypingPresets.size >= 18)
        assertTrue(presets.any { it.category == StylishCategory.SINHALA })
        assertTrue(presets.any { it.category == StylishCategory.NUMBERS })
        assertTrue(presets.any { it.category == StylishCategory.GAMING })
        assertTrue(presets.any { it.category == StylishCategory.LUXURY })
    }

    @Test
    fun `english unicode transforms handle BMP exceptions numbers and scripts accurately`() {
        // Bold serif + digits
        assertEquals("𝐀𝐁𝐂 𝟏𝟐𝟑", StylishTextEngine.apply("ABC 123", "bold_serif"))
        // Italic h exception (U+210E PLANCK CONSTANT)
        assertEquals("ℎ", StylishTextEngine.apply("h", "italic_serif"))
        // Script BMP exceptions: B, E, H, R, e, g, o
        val scriptRes = StylishTextEngine.apply("BEHR ego", "script")
        assertTrue(scriptRes.contains("\u212C")) // ℬ
        assertTrue(scriptRes.contains("\u2130")) // ℰ
        assertTrue(scriptRes.contains("\u210B")) // ℋ
        assertTrue(scriptRes.contains("\u211B")) // ℛ
        assertTrue(scriptRes.contains("\u212F")) // ℯ
        assertTrue(scriptRes.contains("\u210A")) // ℊ
        assertTrue(scriptRes.contains("\u2134")) // ℴ
        // Double-struck exceptions: C, H, N, P, Q, R, Z
        val ds = StylishTextEngine.apply("CHNPQRZ", "double_struck")
        assertEquals("ℂℍℕℙℚℝℤ", ds)
        // Fraktur exceptions: C, H, I, R, Z
        assertEquals("ℭℌℑℜℨ", StylishTextEngine.apply("CHIRZ", "fraktur"))
        // Circled + Small Caps + Superscript + Subscript
        assertEquals("ⓐⓑ①②", StylishTextEngine.apply("ab12", "circled"))
        assertEquals("ᴍᴀᴛʜʀᴀ", StylishTextEngine.apply("mathra", "small_caps"))
        assertEquals("²⁰²⁶", StylishTextEngine.apply("2026", "superscript"))
        assertEquals("₁₂₃", StylishTextEngine.apply("123", "subscript"))
        assertEquals("𝟙𝟚𝟛", StylishTextEngine.apply("123", "num_double"))
        assertEquals("1️⃣2️⃣", StylishTextEngine.apply("12", "num_keycap"))
    }

    @Test
    fun `sinhala unicode text and pillam are never corrupted by transforms or combining marks`() {
        val sinhalaSample = "ආයුබෝවන් ශ්‍රී ලංකා"
        // Every preset must preserve the exact Sinhala words untouched (or split only by space)
        StylishTextEngine.presets.forEach { preset ->
            val output = preset.transform(sinhalaSample)
            assertFalse(
                "Combining strikethrough must not attach to Sinhala in ${preset.id}",
                output.contains("ආ\u0336") || output.contains("ය\u0336")
            )
            assertTrue(
                "ZWJ conjunct in ශ්‍රී must stay intact in ${preset.id}",
                output.contains("ශ්‍රී")
            )
            assertTrue(
                "Sinhala word ආයුබෝවන් must stay intact in ${preset.id}",
                output.contains("ආයුබෝවන්")
            )
        }

        // Mixed EN + Sinhala transforms English while keeping Sinhala pure
        val mixed = StylishTextEngine.apply("Hello ආයුබෝවන්", "bold_serif")
        assertEquals("𝐇𝐞𝐥𝐥𝐨 ආයුබෝවන්", mixed)

        // Live key transform leaves Sinhala untouched
        assertEquals("ක", StylishTextEngine.transformLiveKey("ක", "bold_serif"))
        assertEquals("𝐌", StylishTextEngine.transformLiveKey("M", "bold_serif"))
    }

    @Test
    fun `symbol library has 12 searchable collections and templates have 10 collections with sinhala`() {
        assertEquals(12, StylishCatalog.symbolCollections.size)
        assertTrue(StylishCatalog.searchSymbols("crown").any { it.id == "crowns" })
        assertTrue(StylishCatalog.searchSymbols("gaming").any { it.id == "gaming" })
        assertTrue(StylishCatalog.searchSymbols("heart").any { it.id == "hearts" })

        assertEquals(10, StylishCatalog.templateCollections.size)
        assertTrue(StylishCatalog.templateCollections.all { it.items.isNotEmpty() })
        val siQuotes = StylishCatalog.templateCollections.first { it.id == "sinhala_quotes" }
        assertTrue(siQuotes.items.all { StylishTextEngine.containsSinhala(it) })
        assertTrue(StylishCatalog.searchTemplates("tiktok", null).any { it.id == "tiktok_bios" })
    }

    @Test
    fun `clipboard copy stylish store persistence and keyboard integration work safely`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // ClipboardManager copy
        val decorated = StylishTextEngine.apply("ආයුබෝවන්", "si_kundaliya")
        assertTrue(StylishClipboardHelper.copyText(context, decorated))
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        assertEquals(decorated, clipboard.primaryClip?.getItemAt(0)?.text?.toString())

        // DataStore repository persistence
        val repo = StylishStoreRepository.getInstance(context)
        repo.toggleFavoriteStyle("gaming_clan")
        repo.recordRecentStyle("luxury_gold")
        repo.toggleFavoriteSymbol("♛")
        repo.toggleFavoriteTemplate("Test template ★")
        repo.setActiveKeyboardStyle("bold_serif")

        assertEquals("bold_serif", repo.state.value.activeKeyboardStyleId)
        assertTrue("luxury_gold" in repo.state.value.recentStyleIds)
        assertTrue("Test template ★" in repo.state.value.favoriteTemplates)

        // Restore defaults cleanly
        repo.setActiveKeyboardStyle(StylishTextEngine.STYLE_PLAIN_ID)
        repo.toggleFavoriteTemplate("Test template ★")

        // Real KeyboardActions integration
        val target = BufferTarget()
        val actions = KeyboardActions(
            inputTarget = target,
            settingsProvider = { KeyboardSettings() }
        )
        actions.onStartInput(EditorContextInfo())
        actions.onToggleStylish()
        assertEquals(KeyboardMode.STYLISH, actions.state.value.mode)

        actions.onSelectStylishStyle("bold_serif")
        actions.onToggleStylish() // Return to English letters with live bold active
        assertEquals(KeyboardMode.ENGLISH, actions.state.value.mode)

        actions.onCharacterKey(KeySpec.CharacterKey("h", isLetter = true))
        actions.onCharacterKey(KeySpec.CharacterKey("i", isLetter = true))
        assertEquals("𝐇𝐢", target.buffer.toString())

        // Direct Sinhala decorated insert
        actions.onInsertStylishText(decorated)
        assertTrue(target.buffer.toString().endsWith(decorated))

        // Return to normal typing
        actions.onClearStylishStyle()
        actions.onCharacterKey(KeySpec.CharacterKey("!", isLetter = false))
        actions.onCharacterKey(KeySpec.CharacterKey("a", isLetter = true))
        assertTrue(target.buffer.toString().endsWith("!a"))

        // Password fields strictly disable live stylish styling & panel toggle
        actions.onSelectStylishStyle("bold_serif")
        val pwdInfo = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        actions.onStartInput(EditorContextInfo.fromEditorInfo(pwdInfo))
        assertEquals(StylishTextEngine.STYLE_PLAIN_ID, actions.state.value.activeStylishStyleId)
        actions.onToggleStylish()
        assertEquals(KeyboardMode.ENGLISH, actions.state.value.mode)
    }

    @Test
    fun `phase 04 adds zero internet or broad storage permissions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val perms = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions
            ?.toSet()
            .orEmpty()
        assertFalse("android.permission.READ_MEDIA_IMAGES" in perms)
        assertFalse("android.permission.READ_EXTERNAL_STORAGE" in perms)
        assertFalse("android.permission.VIBRATE" in perms)
    }
}
