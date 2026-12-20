package com.mathra.keyboard

import android.os.Build
import android.view.KeyEvent
import android.view.inputmethod.InputConnection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class KeyboardUiState(
    val language: KeyboardLanguage = KeyboardLanguage.ENGLISH,
    val mode: KeyboardMode = KeyboardMode.ENGLISH,
    val shiftState: ShiftState = ShiftState.OFF,
    val editorContext: EditorContextInfo = EditorContextInfo(),
    val selectedEmojiCategoryIndex: Int = 0,
    val composingWord: String = "",
    val composingPreview: String = "",
    val suggestions: List<String> = emptyList(),
    val emojiSuggestions: List<String> = emptyList(),
    val shortcutExpansion: String? = null,
    val autoCorrectCandidate: String? = null,
    val isLanguageMenuVisible: Boolean = false,
    val activeStylishStyleId: String = StylishTextEngine.STYLE_PLAIN_ID
)

/**
 * Abstraction for text output so both real InputMethodService.currentInputConnection
 * and the in-app Preview Sandbox run the exact same smart typing & phonetic logic.
 */
interface KeyboardInputTarget {
    fun commitText(text: CharSequence)
    fun setComposingText(text: CharSequence)
    fun finishComposingText()
    fun deleteBackward()
    fun replaceLastCharacters(count: Int, replacement: CharSequence)
    fun performEnter(editorContext: EditorContextInfo)
    fun getTextBeforeCursor(maxChars: Int): CharSequence?
}

class InputConnectionTarget(
    private val inputConnectionProvider: () -> InputConnection?
) : KeyboardInputTarget {

    override fun commitText(text: CharSequence) {
        val ic = inputConnectionProvider() ?: return
        ic.commitText(text, 1)
    }

    override fun setComposingText(text: CharSequence) {
        val ic = inputConnectionProvider() ?: return
        ic.setComposingText(text, 1)
    }

    override fun finishComposingText() {
        val ic = inputConnectionProvider() ?: return
        ic.finishComposingText()
    }

    override fun deleteBackward() {
        val ic = inputConnectionProvider() ?: return
        val selectedText = ic.getSelectedText(0)
        if (!selectedText.isNullOrEmpty()) {
            ic.commitText("", 1)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            ic.deleteSurroundingTextInCodePoints(1, 0)
        } else {
            val before = ic.getTextBeforeCursor(2, 0)
            val deleteCount = if (before != null && before.length >= 2 &&
                Character.isSurrogatePair(before[before.length - 2], before[before.length - 1])
            ) {
                2
            } else {
                1
            }
            ic.deleteSurroundingText(deleteCount, 0)
        }
    }

    override fun replaceLastCharacters(count: Int, replacement: CharSequence) {
        val ic = inputConnectionProvider() ?: return
        ic.beginBatchEdit()
        if (count > 0) {
            ic.deleteSurroundingText(count, 0)
        }
        ic.commitText(replacement, 1)
        ic.endBatchEdit()
    }

    override fun performEnter(editorContext: EditorContextInfo) {
        val ic = inputConnectionProvider() ?: return
        val actionId = editorContext.enterAction.imeActionId
        if (actionId != null && !editorContext.isMultiline) {
            val handled = ic.performEditorAction(actionId)
            if (handled) return
        }
        if (editorContext.isMultiline || actionId == null) {
            ic.commitText("\n", 1)
        } else {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    override fun getTextBeforeCursor(maxChars: Int): CharSequence? {
        return inputConnectionProvider()?.getTextBeforeCursor(maxChars, 0)
    }
}

/**
 * Core stateful keyboard controller managing:
 * - English QWERTY, Sinhala Unicode, and Sinhala Phonetic (Singlish) live composing
 * - Shift & Caps Lock with smart auto-capitalization (disabled in private/password fields)
 * - Word suggestions & basic autocorrection with one-tap Backspace undo
 * - Spacebar swipe & long-press language picker
 * Zero text logging or persistence.
 */
class KeyboardActions(
    private val inputTarget: KeyboardInputTarget,
    private val settingsProvider: () -> KeyboardSettings,
    private val smartFeaturesProvider: () -> SmartFeaturesState = { SmartFeaturesState() },
    private val onWordCommitted: (String) -> Unit = {},
    private val timeProvider: () -> Long = { System.currentTimeMillis() },
    private val onHideKeyboard: () -> Unit = {}
) {
    private val _state = MutableStateFlow(
        KeyboardUiState(
            language = settingsProvider().defaultLanguage,
            mode = KeyboardLayout.modeForLanguage(settingsProvider().defaultLanguage)
        )
    )
    val state: StateFlow<KeyboardUiState> = _state.asStateFlow()

    private var lastShiftTapTimeMs: Long = 0L
    // In-memory single-word undo state for basic autocorrection (never saved or logged)
    private var lastAutoCorrectOriginal: String? = null
    private var lastAutoCorrectApplied: String? = null

    fun onStartInput(editorContext: EditorContextInfo) {
        val settings = settingsProvider()
        val language = settings.defaultLanguage
        val mode = if (editorContext.isNumberField) {
            KeyboardMode.NUMBER_PAD
        } else {
            KeyboardLayout.modeForLanguage(language)
        }
        val initialShift = if (
            (mode == KeyboardMode.ENGLISH) &&
            !editorContext.shouldDisableLearning &&
            !editorContext.isEmailField &&
            !editorContext.isUriField &&
            settings.autoCapitalizeEnabled &&
            isAtSentenceStart()
        ) {
            ShiftState.SHIFTED
        } else {
            ShiftState.OFF
        }
        lastShiftTapTimeMs = 0L
        clearAutoCorrectUndo()
        val preservedStyle = if (editorContext.shouldDisableLearning) {
            StylishTextEngine.STYLE_PLAIN_ID
        } else {
            _state.value.activeStylishStyleId
        }
        _state.value = KeyboardUiState(
            language = language,
            mode = mode,
            shiftState = initialShift,
            editorContext = editorContext,
            selectedEmojiCategoryIndex = 0,
            activeStylishStyleId = preservedStyle
        )
        refreshSuggestions()
    }

    fun onFinishInput() {
        flushComposingWord()
        clearAutoCorrectUndo()
        _state.value = _state.value.copy(
            composingWord = "",
            composingPreview = "",
            suggestions = emptyList(),
            emojiSuggestions = emptyList(),
            shortcutExpansion = null,
            autoCorrectCandidate = null,
            isLanguageMenuVisible = false
        )
    }

    fun onCharacterKey(key: KeySpec.CharacterKey) {
        clearAutoCorrectUndo()
        val current = _state.value

        // 1. Live Singlish -> Sinhala Unicode phonetic composing
        if (current.mode == KeyboardMode.SINHALA_PHONETIC && key.isLetter) {
            val rawChar = if (current.shiftState != ShiftState.OFF) {
                key.text.uppercase()
            } else {
                key.text.lowercase()
            }
            val nextRaw = current.composingWord + rawChar
            val transliterated = SinhalaPhoneticEngine.transliterate(nextRaw)
            inputTarget.setComposingText(transliterated)

            val nextShift = if (current.shiftState == ShiftState.SHIFTED) ShiftState.OFF else current.shiftState
            _state.value = current.copy(
                composingWord = nextRaw,
                composingPreview = transliterated,
                shiftState = nextShift
            )
            refreshSuggestions()
            return
        }

        // 2. If user taps punctuation/digits while Singlish composing is active, commit it first
        if (current.composingWord.isNotEmpty() && !key.isLetter && !key.isSinhala) {
            flushComposingWord()
        }

        // 3. Direct Sinhala Unicode combinations (yansaya / rakaransaya / duplicate pillam guard)
        if (key.isSinhala) {
            val before = inputTarget.getTextBeforeCursor(2)
            val combined = SinhalaPhoneticEngine.combineSequence(before, key.text)
            if (combined.isNotEmpty()) {
                inputTarget.commitText(combined)
                val nextComposing = _state.value.composingWord + combined
                _state.value = _state.value.copy(
                    composingWord = nextComposing,
                    composingPreview = ""
                )
            }
            refreshSuggestions()
            return
        }

        // 4. Standard English / digit / symbol commit (optional live Unicode stylish transform)
        val rawOutput = if (key.isLetter && current.mode == KeyboardMode.ENGLISH) {
            if (current.shiftState != ShiftState.OFF) key.text.uppercase() else key.text.lowercase()
        } else {
            key.text
        }
        val allowLiveStylish = current.activeStylishStyleId != StylishTextEngine.STYLE_PLAIN_ID &&
            !current.editorContext.shouldDisableLearning &&
            current.mode == KeyboardMode.ENGLISH &&
            (key.isLetter || key.text.all { it.isDigit() })
        val output = if (allowLiveStylish) {
            StylishTextEngine.transformLiveKey(rawOutput, current.activeStylishStyleId)
        } else {
            rawOutput
        }
        inputTarget.commitText(output)

        val nextComposing = if (
            !allowLiveStylish &&
            key.isLetter &&
            !current.editorContext.shouldDisableSuggestions
        ) {
            current.composingWord + output
        } else if (
            !allowLiveStylish &&
            output == "'" &&
            current.composingWord.isNotEmpty() &&
            !current.editorContext.shouldDisableSuggestions
        ) {
            current.composingWord + output
        } else {
            ""
        }

        _state.value = current.copy(
            shiftState = if (current.mode == KeyboardMode.ENGLISH && current.shiftState == ShiftState.SHIFTED) {
                ShiftState.OFF
            } else {
                current.shiftState
            },
            composingWord = nextComposing,
            composingPreview = ""
        )
        refreshSuggestions()
    }

    fun onSuggestionSelected(suggestion: String) {
        clearAutoCorrectUndo()
        val current = _state.value
        when {
            current.mode == KeyboardMode.SINHALA_PHONETIC && current.composingWord.isNotEmpty() -> {
                inputTarget.setComposingText(suggestion)
                inputTarget.finishComposingText()
                inputTarget.commitText(" ")
            }
            current.composingWord.isNotEmpty() -> {
                inputTarget.replaceLastCharacters(current.composingWord.length, "$suggestion ")
            }
            else -> {
                inputTarget.commitText("$suggestion ")
            }
        }
        if (!current.editorContext.shouldDisableLearning && suggestion.none { it == ' ' }) {
            onWordCommitted(suggestion)
        }
        _state.value = current.copy(
            composingWord = "",
            composingPreview = "",
            shortcutExpansion = null,
            autoCorrectCandidate = null
        )
        updateAutoCapitalizationIfAllowed()
        refreshSuggestions()
    }

    fun onEmojiSelected(emoji: String) {
        flushComposingWord()
        clearAutoCorrectUndo()
        inputTarget.commitText(emoji)
    }

    fun onShiftTap() {
        val current = _state.value
        if (current.mode == KeyboardMode.SINHALA) {
            _state.value = current.copy(mode = KeyboardMode.SINHALA_SHIFT)
            return
        }
        if (current.mode == KeyboardMode.SINHALA_SHIFT) {
            _state.value = current.copy(mode = KeyboardMode.SINHALA)
            return
        }
        if (current.mode != KeyboardMode.ENGLISH && current.mode != KeyboardMode.SINHALA_PHONETIC) return

        val now = timeProvider()
        val isDoubleTap = (now - lastShiftTapTimeMs) in 1..DOUBLE_TAP_CAPS_WINDOW_MS
        lastShiftTapTimeMs = now

        val nextShift = when (current.shiftState) {
            ShiftState.OFF -> ShiftState.SHIFTED
            ShiftState.SHIFTED -> if (isDoubleTap) ShiftState.CAPS_LOCK else ShiftState.OFF
            ShiftState.CAPS_LOCK -> ShiftState.OFF
        }
        _state.value = current.copy(shiftState = nextShift)
    }

    fun onBackspace() {
        val current = _state.value

        // One-tap undo for an immediately preceding basic autocorrection
        val applied = lastAutoCorrectApplied
        val original = lastAutoCorrectOriginal
        if (applied != null && original != null) {
            val expectedSuffix = "$applied "
            val before = inputTarget.getTextBeforeCursor(expectedSuffix.length)?.toString()
            if (before == expectedSuffix) {
                inputTarget.replaceLastCharacters(expectedSuffix.length, original)
                clearAutoCorrectUndo()
                _state.value = current.copy(composingWord = original, composingPreview = "")
                refreshSuggestions()
                return
            }
            clearAutoCorrectUndo()
        }

        // In Singlish phonetic mode, re-transliterate after trimming last Roman character
        if (current.mode == KeyboardMode.SINHALA_PHONETIC && current.composingWord.isNotEmpty()) {
            val trimmed = current.composingWord.dropLast(1)
            if (trimmed.isEmpty()) {
                inputTarget.setComposingText("")
                inputTarget.finishComposingText()
                _state.value = current.copy(composingWord = "", composingPreview = "")
            } else {
                val transliterated = SinhalaPhoneticEngine.transliterate(trimmed)
                inputTarget.setComposingText(transliterated)
                _state.value = current.copy(composingWord = trimmed, composingPreview = transliterated)
            }
            refreshSuggestions()
            return
        }

        inputTarget.deleteBackward()
        val updatedComposing = if (current.composingWord.isNotEmpty()) {
            val idx = current.composingWord.offsetByCodePoints(current.composingWord.length, -1)
            current.composingWord.substring(0, idx)
        } else {
            ""
        }
        _state.value = current.copy(composingWord = updatedComposing, composingPreview = "")
        updateAutoCapitalizationIfAllowed()
        refreshSuggestions()
    }

    fun onSpace() {
        val current = _state.value
        val settings = settingsProvider()

        if (current.mode == KeyboardMode.SINHALA_PHONETIC && current.composingWord.isNotEmpty()) {
            flushComposingWord()
            inputTarget.commitText(" ")
            clearAutoCorrectUndo()
            refreshSuggestions()
            return
        }

        val shortcut = current.shortcutExpansion
        if (
            shortcut != null &&
            current.composingWord.isNotEmpty() &&
            settings.suggestionsEnabled &&
            !current.editorContext.shouldDisableSuggestions
        ) {
            val original = current.composingWord
            inputTarget.replaceLastCharacters(original.length, "$shortcut ")
            lastAutoCorrectOriginal = original
            lastAutoCorrectApplied = shortcut
            _state.value = current.copy(
                composingWord = "",
                composingPreview = "",
                shortcutExpansion = null,
                autoCorrectCandidate = null
            )
            updateAutoCapitalizationIfAllowed()
            refreshSuggestions()
            return
        }

        val correction = current.autoCorrectCandidate
        if (
            correction != null &&
            current.mode == KeyboardMode.ENGLISH &&
            current.composingWord.isNotEmpty() &&
            settings.autocorrectEnabled &&
            !current.editorContext.shouldDisableSuggestions &&
            !correction.equals(current.composingWord, ignoreCase = false)
        ) {
            val original = current.composingWord
            inputTarget.replaceLastCharacters(original.length, "$correction ")
            lastAutoCorrectOriginal = original
            lastAutoCorrectApplied = correction
            if (!current.editorContext.shouldDisableLearning) {
                onWordCommitted(correction)
            }
            _state.value = current.copy(
                composingWord = "",
                composingPreview = "",
                shortcutExpansion = null,
                autoCorrectCandidate = null
            )
            updateAutoCapitalizationIfAllowed()
            refreshSuggestions()
            return
        }

        if (current.composingWord.isNotEmpty() && !current.editorContext.shouldDisableLearning) {
            onWordCommitted(current.composingWord)
        }
        clearAutoCorrectUndo()
        inputTarget.commitText(" ")
        _state.value = current.copy(
            composingWord = "",
            composingPreview = "",
            shortcutExpansion = null,
            autoCorrectCandidate = null
        )
        updateAutoCapitalizationIfAllowed()
        refreshSuggestions()
    }

    fun onEnter() {
        val current = _state.value
        flushComposingWord()
        clearAutoCorrectUndo()
        inputTarget.performEnter(current.editorContext)
        _state.value = current.copy(
            composingWord = "",
            composingPreview = "",
            autoCorrectCandidate = null
        )
        updateAutoCapitalizationIfAllowed()
        refreshSuggestions()
    }

    fun onLanguageSwitch() {
        val languages = KeyboardLanguage.entries
        val currentIdx = languages.indexOf(_state.value.language)
        val nextLanguage = languages[(currentIdx + 1) % languages.size]
        onSetLanguage(nextLanguage)
    }

    fun onSpacebarLanguageSwipe(swipeRight: Boolean) {
        if (!settingsProvider().spacebarSwipeLanguageEnabled) return
        val languages = KeyboardLanguage.entries
        val currentIdx = languages.indexOf(_state.value.language)
        val delta = if (swipeRight) 1 else -1
        val nextIdx = (currentIdx + delta + languages.size) % languages.size
        onSetLanguage(languages[nextIdx])
    }

    fun onSetLanguage(language: KeyboardLanguage) {
        flushComposingWord()
        clearAutoCorrectUndo()
        _state.value = _state.value.copy(
            language = language,
            mode = KeyboardLayout.modeForLanguage(language),
            shiftState = ShiftState.OFF,
            composingWord = "",
            composingPreview = "",
            autoCorrectCandidate = null,
            isLanguageMenuVisible = false
        )
        refreshSuggestions()
    }

    fun onShowLanguageMenu() {
        _state.value = _state.value.copy(isLanguageMenuVisible = true)
    }

    fun onDismissLanguageMenu() {
        _state.value = _state.value.copy(isLanguageMenuVisible = false)
    }

    fun onModeSwitch(targetMode: KeyboardMode) {
        flushComposingWord()
        clearAutoCorrectUndo()
        val current = _state.value
        val resolvedShift = if (targetMode == KeyboardMode.ENGLISH) {
            current.shiftState
        } else {
            ShiftState.OFF
        }
        _state.value = current.copy(
            mode = targetMode,
            shiftState = resolvedShift,
            composingWord = "",
            composingPreview = "",
            autoCorrectCandidate = null,
            isLanguageMenuVisible = false
        )
        refreshSuggestions()
    }

    fun onToggleEmoji() {
        flushComposingWord()
        clearAutoCorrectUndo()
        val current = _state.value
        if (current.mode == KeyboardMode.EMOJI) {
            _state.value = current.copy(mode = KeyboardLayout.modeForLanguage(current.language))
        } else {
            _state.value = current.copy(mode = KeyboardMode.EMOJI, isLanguageMenuVisible = false)
        }
    }

    fun onSelectEmojiCategory(index: Int) {
        if (index in KeyboardLayout.emojiCategories.indices) {
            _state.value = _state.value.copy(selectedEmojiCategoryIndex = index)
        }
    }

    fun onToggleStylish() {
        flushComposingWord()
        clearAutoCorrectUndo()
        val current = _state.value
        if (current.editorContext.shouldDisableLearning) return
        if (current.mode == KeyboardMode.STYLISH) {
            _state.value = current.copy(mode = KeyboardLayout.modeForLanguage(current.language))
        } else {
            _state.value = current.copy(mode = KeyboardMode.STYLISH, isLanguageMenuVisible = false)
        }
    }

    fun onSelectStylishStyle(styleId: String) {
        val current = _state.value
        if (current.editorContext.shouldDisableLearning) return
        val resolved = if (styleId == StylishTextEngine.STYLE_PLAIN_ID ||
            StylishTextEngine.presetById(styleId)?.supportsLiveTyping == true
        ) {
            styleId
        } else {
            StylishTextEngine.STYLE_PLAIN_ID
        }
        _state.value = current.copy(
            activeStylishStyleId = resolved,
            composingWord = "",
            composingPreview = ""
        )
    }

    fun onClearStylishStyle() {
        _state.value = _state.value.copy(activeStylishStyleId = StylishTextEngine.STYLE_PLAIN_ID)
    }

    fun onInsertStylishText(text: String) {
        if (text.isEmpty()) return
        flushComposingWord()
        clearAutoCorrectUndo()
        inputTarget.commitText(text)
    }

    fun onToggleGif() = toggleSmartPanel(KeyboardMode.GIF)

    fun onToggleStickers() = toggleSmartPanel(KeyboardMode.STICKERS)

    fun onToggleVoice() = toggleSmartPanel(KeyboardMode.VOICE)

    fun onToggleClipboard() = toggleSmartPanel(KeyboardMode.CLIPBOARD)

    private fun toggleSmartPanel(panel: KeyboardMode) {
        flushComposingWord()
        clearAutoCorrectUndo()
        val current = _state.value
        if (current.editorContext.shouldDisableLearning) return
        val nextMode = if (current.mode == panel) {
            KeyboardLayout.modeForLanguage(current.language)
        } else {
            panel
        }
        _state.value = current.copy(mode = nextMode, isLanguageMenuVisible = false)
        refreshSuggestions()
    }

    fun onInsertTextBlock(text: String) {
        if (text.isEmpty()) return
        flushComposingWord()
        clearAutoCorrectUndo()
        inputTarget.commitText(text)
    }

    fun onHideRequested() {
        onHideKeyboard()
    }

    private fun flushComposingWord() {
        val current = _state.value
        if (current.mode == KeyboardMode.SINHALA_PHONETIC && current.composingWord.isNotEmpty()) {
            inputTarget.finishComposingText()
        }
    }

    private fun clearAutoCorrectUndo() {
        lastAutoCorrectOriginal = null
        lastAutoCorrectApplied = null
    }

    private fun refreshSuggestions() {
        val current = _state.value
        val settings = settingsProvider()
        val smart = smartFeaturesProvider()
        if (current.editorContext.shouldDisableSuggestions ||
            current.mode == KeyboardMode.SYMBOLS_1 ||
            current.mode == KeyboardMode.SYMBOLS_2 ||
            current.mode == KeyboardMode.EMOJI ||
            current.mode == KeyboardMode.STYLISH ||
            current.mode == KeyboardMode.GIF ||
            current.mode == KeyboardMode.STICKERS ||
            current.mode == KeyboardMode.VOICE ||
            current.mode == KeyboardMode.CLIPBOARD ||
            current.mode == KeyboardMode.NUMBER_PAD
        ) {
            _state.value = current.copy(
                suggestions = emptyList(),
                emojiSuggestions = emptyList(),
                shortcutExpansion = null,
                autoCorrectCandidate = null
            )
            return
        }

        val prevWord = extractPreviousWord(current.composingWord)
        val result = SmartSuggestionEngine.suggest(
            language = current.language,
            composingWord = current.composingWord,
            previousWord = prevWord,
            suggestionsEnabled = settings.suggestionsEnabled,
            autocorrectEnabled = settings.autocorrectEnabled,
            personalDictionary = smart.personalDictionary,
            wordFrequency = smart.wordFrequency,
            shortcuts = smart.shortcuts
        )
        _state.value = current.copy(
            suggestions = result.suggestions,
            emojiSuggestions = result.emojiSuggestions,
            shortcutExpansion = result.shortcutExpansion,
            autoCorrectCandidate = result.autoCorrectWord
        )
    }

    private fun extractPreviousWord(composingWord: String): String {
        val rawBefore = inputTarget.getTextBeforeCursor(40)?.toString().orEmpty()
        val withoutCurrent = if (composingWord.isNotEmpty() && rawBefore.endsWith(composingWord)) {
            rawBefore.dropLast(composingWord.length)
        } else {
            rawBefore
        }
        return withoutCurrent.trimEnd()
            .takeLastWhile { !it.isWhitespace() && it != '.' && it != ',' && it != '!' && it != '?' }
    }

    private fun updateAutoCapitalizationIfAllowed() {
        val current = _state.value
        val settings = settingsProvider()
        if (current.mode != KeyboardMode.ENGLISH) return
        if (current.shiftState == ShiftState.CAPS_LOCK) return
        if (current.editorContext.shouldDisableLearning ||
            current.editorContext.isEmailField ||
            current.editorContext.isUriField ||
            !settings.autoCapitalizeEnabled
        ) {
            if (current.shiftState == ShiftState.SHIFTED) {
                _state.value = current.copy(shiftState = ShiftState.OFF)
            }
            return
        }
        val shouldCap = isAtSentenceStart()
        if (shouldCap && current.shiftState == ShiftState.OFF) {
            _state.value = current.copy(shiftState = ShiftState.SHIFTED)
        }
    }

    private fun isAtSentenceStart(): Boolean {
        val before = inputTarget.getTextBeforeCursor(8)?.toString() ?: return false
        if (before.isEmpty()) return true
        val trimmedEnd = before.trimEnd(' ', '\t')
        if (trimmedEnd.isEmpty()) return true
        val last = trimmedEnd.last()
        return last == '\n' || ((last == '.' || last == '!' || last == '?') && before.last().isWhitespace())
    }

    companion object {
        const val DOUBLE_TAP_CAPS_WINDOW_MS = 400L
    }
}
