package com.mathra.keyboard

import android.content.Context
import android.content.pm.PackageManager
import android.text.InputType
import android.view.KeyEvent
import android.view.inputmethod.CompletionInfo
import android.view.inputmethod.CorrectionInfo
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedText
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputContentInfo
import androidx.test.core.app.ApplicationProvider
import com.example.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Recording InputConnection that accurately simulates composing text, deletion,
 * batch replacement, and editor actions for Robolectric tests.
 */
private class FakeInputConnection : InputConnection {
    val buffer = StringBuilder()
    var composingLength = 0
    var lastEditorAction: Int? = null
    val sentKeyEvents = mutableListOf<KeyEvent>()
    var selectedText: String? = null

    override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean {
        if (selectedText != null) {
            selectedText = null
        } else if (composingLength > 0 && buffer.length >= composingLength) {
            buffer.delete(buffer.length - composingLength, buffer.length)
        }
        composingLength = 0
        buffer.append(text ?: "")
        return true
    }

    override fun setComposingText(text: CharSequence?, newCursorPosition: Int): Boolean {
        if (composingLength > 0 && buffer.length >= composingLength) {
            buffer.delete(buffer.length - composingLength, buffer.length)
        }
        val str = text?.toString().orEmpty()
        buffer.append(str)
        composingLength = str.length
        return true
    }

    override fun finishComposingText(): Boolean {
        composingLength = 0
        return true
    }

    override fun getTextBeforeCursor(n: Int, flags: Int): CharSequence {
        return if (buffer.length <= n) buffer.toString() else buffer.substring(buffer.length - n)
    }

    override fun getSelectedText(flags: Int): CharSequence? = selectedText

    override fun deleteSurroundingTextInCodePoints(beforeLength: Int, afterLength: Int): Boolean {
        composingLength = 0
        repeat(beforeLength) {
            if (buffer.isEmpty()) return true
            val str = buffer.toString()
            val index = str.offsetByCodePoints(str.length, -1)
            buffer.delete(index, buffer.length)
        }
        return true
    }

    override fun deleteSurroundingText(beforeLength: Int, afterLength: Int): Boolean {
        composingLength = 0
        val start = (buffer.length - beforeLength).coerceAtLeast(0)
        buffer.delete(start, buffer.length)
        return true
    }

    override fun performEditorAction(editorAction: Int): Boolean {
        lastEditorAction = editorAction
        return true
    }

    override fun sendKeyEvent(event: KeyEvent?): Boolean {
        if (event != null) sentKeyEvents.add(event)
        return true
    }

    override fun getTextAfterCursor(n: Int, flags: Int): CharSequence = ""
    override fun setComposingRegion(start: Int, end: Int): Boolean = true
    override fun setSelection(start: Int, end: Int): Boolean = true
    override fun performContextMenuAction(id: Int): Boolean = false
    override fun beginBatchEdit(): Boolean = true
    override fun endBatchEdit(): Boolean = true
    override fun clearMetaKeyStates(states: Int): Boolean = false
    override fun reportFullscreenMode(enabled: Boolean): Boolean = false
    override fun performPrivateCommand(action: String?, data: android.os.Bundle?): Boolean = false
    override fun requestCursorUpdates(cursorUpdateMode: Int): Boolean = false
    override fun getHandler(): android.os.Handler? = null
    override fun closeConnection() {}
    override fun commitCompletion(text: CompletionInfo?): Boolean = false
    override fun commitCorrection(correctionInfo: CorrectionInfo?): Boolean = false
    override fun getExtractedText(request: ExtractedTextRequest?, flags: Int): ExtractedText? = null
    override fun getCursorCapsMode(reqModes: Int): Int = 0
    override fun commitContent(
        inputContentInfo: InputContentInfo,
        flags: Int,
        opts: android.os.Bundle?
    ): Boolean = false
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KeyboardEngineRobolectricTest {

    private fun createEngine(
        ic: FakeInputConnection,
        settings: KeyboardSettings = KeyboardSettings(autoCapitalizeEnabled = false),
        clock: () -> Long = { 1000L }
    ): KeyboardActions {
        return KeyboardActions(
            inputTarget = InputConnectionTarget { ic },
            settingsProvider = { settings },
            timeProvider = clock
        )
    }

    private fun key(ch: String) =
        KeySpec.CharacterKey(text = ch, isLetter = ch.length == 1 && ch[0].isLetter())

    @Test
    fun `typing letters space backspace and enter commits through InputConnection`() {
        val ic = FakeInputConnection()
        val engine = createEngine(ic)
        engine.onStartInput(EditorContextInfo(isMultiline = true))

        listOf("h", "i").forEach { engine.onCharacterKey(key(it)) }
        engine.onSpace()
        listOf("t", "e", "d", "d", "y").forEach { engine.onCharacterKey(key(it)) }
        assertEquals("hi teddy", ic.buffer.toString())

        engine.onBackspace()
        assertEquals("hi tedd", ic.buffer.toString())

        engine.onEnter()
        assertEquals("hi tedd\n", ic.buffer.toString())
    }

    @Test
    fun `shift capitalizes one letter then resets and double tap locks caps`() {
        var now = 1000L
        val ic = FakeInputConnection()
        val engine = createEngine(ic, clock = { now })
        engine.onStartInput(EditorContextInfo())

        engine.onShiftTap()
        assertEquals(ShiftState.SHIFTED, engine.state.value.shiftState)
        engine.onCharacterKey(key("a"))
        engine.onCharacterKey(key("b"))
        assertEquals("Ab", ic.buffer.toString())
        assertEquals(ShiftState.OFF, engine.state.value.shiftState)

        now = 2000L
        engine.onShiftTap()
        now = 2200L
        engine.onShiftTap()
        assertEquals(ShiftState.CAPS_LOCK, engine.state.value.shiftState)
        engine.onCharacterKey(key("c"))
        engine.onCharacterKey(key("d"))
        assertEquals("AbCD", ic.buffer.toString())

        engine.onShiftTap()
        assertEquals(ShiftState.OFF, engine.state.value.shiftState)
    }

    @Test
    fun `password field disables learning suggestions autocorrect and auto capitalization`() {
        val ic = FakeInputConnection()
        val engine = createEngine(
            ic,
            settings = KeyboardSettings(
                autoCapitalizeEnabled = true,
                suggestionsEnabled = true,
                autocorrectEnabled = true
            )
        )
        val passwordInfo = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val contextInfo = EditorContextInfo.fromEditorInfo(passwordInfo)
        assertTrue(contextInfo.isPasswordField)
        assertTrue(contextInfo.shouldDisableLearning)
        assertTrue(contextInfo.shouldDisableSuggestions)

        engine.onStartInput(contextInfo)
        assertEquals(ShiftState.OFF, engine.state.value.shiftState)
        listOf("t", "e", "h").forEach { engine.onCharacterKey(key(it)) }
        assertTrue(engine.state.value.suggestions.isEmpty())
        assertNull(engine.state.value.autoCorrectCandidate)
        engine.onSpace()
        assertEquals("teh ", ic.buffer.toString())
    }

    @Test
    fun `sinhala phonetic transliteration converts common words and conjuncts`() {
        assertEquals("කොහොමද", SinhalaPhoneticEngine.transliterate("kohomada"))
        assertEquals("ආයුබෝවන්", SinhalaPhoneticEngine.transliterate("ayubowan"))
        assertEquals("සිංහල", SinhalaPhoneticEngine.transliterate("sinhala"))
        assertEquals("ශ්‍රී", SinhalaPhoneticEngine.transliterate("sri"))
        assertEquals("ලංකා", SinhalaPhoneticEngine.transliterate("lanka"))
        assertEquals("කාම", SinhalaPhoneticEngine.transliterate("kaama"))
        assertEquals("ක්‍ර", SinhalaPhoneticEngine.transliterate("kra"))
        assertEquals("ක්‍ය", SinhalaPhoneticEngine.transliterate("kya"))
    }

    @Test
    fun `live singlish typing composes sinhala unicode and shows sinhala suggestions`() {
        val ic = FakeInputConnection()
        val engine = createEngine(ic)
        engine.onStartInput(EditorContextInfo(isMultiline = true))
        engine.onSetLanguage(KeyboardLanguage.SINHALA_PHONETIC)

        "koho".forEach { engine.onCharacterKey(key(it.toString())) }
        assertTrue(engine.state.value.suggestions.contains("කොහොමද"))

        engine.onSuggestionSelected("කොහොමද")
        assertEquals("කොහොමද ", ic.buffer.toString())
        assertEquals(0, ic.composingLength)

        "ayubowan".forEach { engine.onCharacterKey(key(it.toString())) }
        assertEquals("කොහොමද ආයුබෝවන්", ic.buffer.toString())
        engine.onSpace()
        assertEquals("කොහොමද ආයුබෝවන් ", ic.buffer.toString())
        assertEquals(0, ic.composingLength)
    }

    @Test
    fun `sinhala unicode combinations handle yansaya rakaransaya and duplicate pillam guard`() {
        val ic = FakeInputConnection()
        val engine = createEngine(ic)
        engine.onStartInput(EditorContextInfo())
        engine.onSetLanguage(KeyboardLanguage.SINHALA)

        engine.onCharacterKey(KeySpec.CharacterKey(text = "ක", isSinhala = true))
        engine.onCharacterKey(KeySpec.CharacterKey(text = "ා", isSinhala = true))
        engine.onCharacterKey(KeySpec.CharacterKey(text = "ා", isSinhala = true)) // duplicate ignored
        assertEquals("කා", ic.buffer.toString())

        engine.onSpace()
        engine.onCharacterKey(KeySpec.CharacterKey(text = "ක", isSinhala = true))
        engine.onCharacterKey(KeySpec.CharacterKey(text = SinhalaPhoneticEngine.RAKARANSAYA_TOKEN, isSinhala = true))
        assertEquals("කා ක්‍ර", ic.buffer.toString())

        engine.onSpace()
        engine.onCharacterKey(KeySpec.CharacterKey(text = "ව", isSinhala = true))
        engine.onCharacterKey(KeySpec.CharacterKey(text = SinhalaPhoneticEngine.YANSAYA_TOKEN, isSinhala = true))
        assertEquals("කා ක්‍ර ව්‍ය", ic.buffer.toString())
    }

    @Test
    fun `english suggestions and basic autocorrection with backspace undo`() {
        val ic = FakeInputConnection()
        val engine = createEngine(
            ic,
            settings = KeyboardSettings(
                autoCapitalizeEnabled = false,
                suggestionsEnabled = true,
                autocorrectEnabled = true
            )
        )
        engine.onStartInput(EditorContextInfo())

        listOf("t", "e", "h").forEach { engine.onCharacterKey(key(it)) }
        assertEquals("the", engine.state.value.autoCorrectCandidate)
        assertTrue(engine.state.value.suggestions.contains("the"))

        engine.onSpace()
        assertEquals("the ", ic.buffer.toString())

        // Immediate backspace undoes the autocorrection back to the original typed word
        engine.onBackspace()
        assertEquals("teh", ic.buffer.toString())
    }

    @Test
    fun `spacebar swipe and long press language picker switch across all three modes`() {
        val ic = FakeInputConnection()
        val engine = createEngine(
            ic,
            settings = KeyboardSettings(spacebarSwipeLanguageEnabled = true)
        )
        engine.onStartInput(EditorContextInfo())
        assertEquals(KeyboardLanguage.ENGLISH, engine.state.value.language)

        engine.onSpacebarLanguageSwipe(swipeRight = true)
        assertEquals(KeyboardLanguage.SINHALA, engine.state.value.language)

        engine.onSpacebarLanguageSwipe(swipeRight = true)
        assertEquals(KeyboardLanguage.SINHALA_PHONETIC, engine.state.value.language)

        engine.onSpacebarLanguageSwipe(swipeRight = false)
        assertEquals(KeyboardLanguage.SINHALA, engine.state.value.language)

        engine.onShowLanguageMenu()
        assertTrue(engine.state.value.isLanguageMenuVisible)
        engine.onSetLanguage(KeyboardLanguage.ENGLISH)
        assertFalse(engine.state.value.isLanguageMenuVisible)
        assertEquals(KeyboardLanguage.ENGLISH, engine.state.value.language)
    }

    @Test
    fun `search editor action triggers performEditorAction and number editor uses number pad`() {
        val ic = FakeInputConnection()
        val engine = createEngine(ic)
        val searchInfo = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT
            imeOptions = EditorInfo.IME_ACTION_SEARCH
        }
        engine.onStartInput(EditorContextInfo.fromEditorInfo(searchInfo))
        engine.onEnter()
        assertEquals(EditorInfo.IME_ACTION_SEARCH, ic.lastEditorAction)

        val numInfo = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        engine.onStartInput(EditorContextInfo.fromEditorInfo(numInfo))
        assertEquals(KeyboardMode.NUMBER_PAD, engine.state.value.mode)
    }

    @Test
    fun `customizable height percent scales row height cleanly`() {
        val compact = KeyboardSettings(keyboardHeightPercent = 85)
        val normal = KeyboardSettings(keyboardHeightPercent = 100)
        val tall = KeyboardSettings(keyboardHeightPercent = 125)
        assertTrue(compact.effectiveRowHeightDp < normal.effectiveRowHeightDp)
        assertTrue(tall.effectiveRowHeightDp > normal.effectiveRowHeightDp)
    }

    @Test
    fun `keyboard service is registered with BIND_INPUT_METHOD and zero internet permission`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Mathra Keyboard", context.getString(R.string.app_name))

        val pm = context.packageManager
        val serviceComponent = android.content.ComponentName(context, KeyboardService::class.java)
        val serviceInfo = pm.getServiceInfo(serviceComponent, PackageManager.GET_META_DATA)
        assertEquals("android.permission.BIND_INPUT_METHOD", serviceInfo.permission)
        assertNotNull(serviceInfo.metaData)
        assertTrue(serviceInfo.exported)
        val perms = pm.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions?.toSet().orEmpty()
        assertFalse("android.permission.READ_MEDIA_IMAGES" in perms)
        assertFalse("android.permission.READ_EXTERNAL_STORAGE" in perms)
        assertFalse("android.permission.VIBRATE" in perms)

        val controller = Robolectric.buildService(KeyboardService::class.java).create()
        assertNotNull(controller.get())
        controller.destroy()
    }
}
