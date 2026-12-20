package com.mathra.keyboard

import android.content.Context
import android.content.pm.PackageManager
import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SmartFeaturesRobolectricTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    private class MemoryTarget : KeyboardInputTarget {
        var text: String = ""
        private var composingLen = 0
        override fun commitText(text: CharSequence) {
            val base = if (composingLen > 0 && this.text.length >= composingLen) this.text.dropLast(composingLen) else this.text
            composingLen = 0
            this.text = base + text.toString()
        }
        override fun setComposingText(text: CharSequence) {
            val base = if (composingLen > 0 && this.text.length >= composingLen) this.text.dropLast(composingLen) else this.text
            this.text = base + text.toString()
            composingLen = text.length
        }
        override fun finishComposingText() { composingLen = 0 }
        override fun deleteBackward() {
            composingLen = 0
            if (text.isNotEmpty()) {
                text = text.substring(0, text.offsetByCodePoints(text.length, -1))
            }
        }
        override fun replaceLastCharacters(count: Int, replacement: CharSequence) {
            composingLen = 0
            val keep = (text.length - count).coerceAtLeast(0)
            text = text.substring(0, keep) + replacement.toString()
        }
        override fun performEnter(editorContext: EditorContextInfo) { commitText("\n") }
        override fun getTextBeforeCursor(maxChars: Int): CharSequence = text.takeLast(maxChars)
    }

    @Test
    fun emojiCatalog_searchSkinTonesCombosAndSuggestions() {
        val loveResults = EmojiCatalog.search("love")
        assertTrue(loveResults.contains("❤️"))
        val tonedWave = EmojiCatalog.applySkinTone("👋", EmojiSkinTone.MEDIUM)
        assertTrue(tonedWave.contains(EmojiSkinTone.MEDIUM.modifier))
        // Non-skin-tone emoji must remain unchanged
        assertEquals("🧸", EmojiCatalog.applySkinTone("🧸", EmojiSkinTone.DARK))
        assertTrue(EmojiCatalog.combinations.isNotEmpty())
        assertTrue(EmojiCatalog.suggestForWord("ආයුබෝවන්").contains("🙏"))
        assertTrue(EmojiCatalog.suggestForWord("teddy").contains("🧸"))
    }

    @Test
    fun stickerCatalog_hasSixPacksAndRendersCachedPng() {
        assertEquals(6, StickerCatalog.packs.size)
        val packIds = StickerCatalog.packs.map { it.id }.toSet()
        assertTrue(packIds.containsAll(setOf("teddy", "cute", "love", "cartoon", "sinhala", "gaming")))
        val siSticker = StickerCatalog.findById("si_ayubowan")
        assertNotNull(siSticker)
        val file = StickerCatalog.getOrRenderStickerFile(context, siSticker!!)
        assertTrue(file.exists() && file.length() > 100L)
    }

    @Test
    fun gifProvider_isHonestWhenDisabledOrApiKeyMissing() = runBlocking {
        val disabled = GifProviderClient.fetchGifs("teddy", "Trending", onlineEnabled = false)
        assertTrue(disabled is GifFetchResult.Disabled)

        if (!GifProviderClient.isApiKeyConfigured()) {
            val missing = GifProviderClient.fetchGifs("teddy", "Trending", onlineEnabled = true)
            assertTrue(missing is GifFetchResult.ApiKeyMissing)
        }
    }

    @Test
    fun repository_clipboardShortcutsDictionaryAndToolbar() = runBlocking {
        val repo = SmartFeaturesRepository.getInstance(context)

        // Manual clipboard CRUD
        repo.setClipboardHistoryEnabled(true)
        assertTrue(repo.saveClipboardEntry("Mathra clipboard test"))
        val clip = repo.state.value.clipboardItems.first { it.text == "Mathra clipboard test" }
        repo.togglePinClipboard(clip.id)
        repo.toggleFavoriteClipboard(clip.id)
        val updated = repo.state.value.clipboardItems.first { it.id == clip.id }
        assertTrue(updated.isPinned && updated.isFavorite)
        repo.clearClipboardHistory(keepPinned = true)
        assertTrue(repo.state.value.clipboardItems.any { it.id == clip.id })
        repo.deleteClipboardEntry(clip.id)
        assertFalse(repo.state.value.clipboardItems.any { it.id == clip.id })

        // EN + SI custom shortcuts
        assertTrue(repo.addOrUpdateShortcut(null, "brb", "Be right back!", false))
        assertTrue(repo.addOrUpdateShortcut(null, "sdv", "සුභ දවසක්!", true))
        assertTrue(repo.state.value.shortcuts.any { it.trigger == "brb" && it.expansion == "Be right back!" })
        assertTrue(repo.state.value.shortcuts.any { it.trigger == "sdv" && it.isSinhala })

        // Personal dictionary & emoji recents
        assertTrue(repo.addPersonalWord("Kelaniya"))
        repo.recordEmojiUsed("🧸")
        repo.recordEmojiUsed("🧸")
        assertEquals("🧸", repo.state.value.recentEmojis.first())
        assertTrue((repo.state.value.frequentEmojiCounts["🧸"] ?: 0) >= 2)

        // Toolbar customization & privacy filtering
        repo.resetToolbar()
        val normalActions = repo.state.value.visibleToolbarActions(isPrivateField = false)
        val privateActions = repo.state.value.visibleToolbarActions(isPrivateField = true)
        assertTrue(ToolbarAction.VOICE in normalActions)
        assertFalse(ToolbarAction.VOICE in privateActions)
        assertFalse(ToolbarAction.CLIPBOARD in privateActions)
        assertFalse(ToolbarAction.GIF in privateActions)
    }

    @Test
    fun keyboardActions_expandsShortcutAndProtectsPasswordFields() {
        val target = MemoryTarget()
        val committedWords = mutableListOf<String>()
        val smart = SmartFeaturesState(
            shortcuts = listOf(TextShortcut("1", "omw", "On my way!", false)),
            personalDictionary = listOf("MathraX")
        )
        val actions = KeyboardActions(
            inputTarget = target,
            settingsProvider = {
                KeyboardSettings(
                    suggestionsEnabled = true,
                    autocorrectEnabled = true,
                    autoCapitalizeEnabled = false
                )
            },
            smartFeaturesProvider = { smart },
            onWordCommitted = { committedWords.add(it) }
        )

        // Normal field expands shortcut on space & tracks frequency
        actions.onStartInput(EditorContextInfo())
        "omw".forEach { actions.onCharacterKey(KeySpec.CharacterKey(it.toString(), isLetter = true)) }
        assertEquals("On my way!", actions.state.value.shortcutExpansion)
        actions.onSpace()
        assertEquals("On my way! ", target.text)
        // One-tap backspace undo restores trigger
        actions.onBackspace()
        assertEquals("omw", target.text)

        // Password field disables suggestions, shortcuts, learning & smart panels
        val pwInfo = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        actions.onStartInput(EditorContextInfo.fromEditorInfo(pwInfo))
        target.text = ""
        committedWords.clear()
        "omw".forEach { actions.onCharacterKey(KeySpec.CharacterKey(it.toString(), isLetter = true)) }
        assertNull(actions.state.value.shortcutExpansion)
        assertTrue(actions.state.value.suggestions.isEmpty())
        actions.onSpace()
        assertEquals("omw ", target.text)
        assertTrue(committedWords.isEmpty())

        actions.onToggleVoice()
        assertEquals(KeyboardMode.ENGLISH, actions.state.value.mode)
        actions.onToggleClipboard()
        assertEquals(KeyboardMode.ENGLISH, actions.state.value.mode)
        actions.onToggleGif()
        assertEquals(KeyboardMode.ENGLISH, actions.state.value.mode)
    }

    @Test
    fun manifest_declaresOnlyLeastPrivilegePhase6PermissionsAndFileProvider() {
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS or PackageManager.GET_PROVIDERS
        )
        val perms = pkgInfo.requestedPermissions?.toSet().orEmpty()
        assertTrue("RECORD_AUDIO needed for optional voice typing", "android.permission.RECORD_AUDIO" in perms)
        assertTrue("INTERNET needed for optional GIF search", "android.permission.INTERNET" in perms)
        assertFalse("android.permission.VIBRATE" in perms)
        assertFalse("android.permission.READ_MEDIA_IMAGES" in perms)
        assertFalse("android.permission.READ_EXTERNAL_STORAGE" in perms)
        assertFalse("android.permission.ACCESS_FINE_LOCATION" in perms)

        val provider = pkgInfo.providers?.firstOrNull {
            it.authority == "${context.packageName}.fileprovider"
        }
        assertNotNull("FileProvider must be registered for rich content stickers", provider)
        assertFalse("FileProvider must not be exported", provider!!.exported)
    }
}
