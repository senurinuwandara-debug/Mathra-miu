package com.mathra.keyboard

import android.text.InputType
import android.view.inputmethod.EditorInfo
import kotlin.math.roundToInt

enum class KeyboardLanguage(val shortLabel: String, val displayName: String, val subtitle: String) {
    ENGLISH("EN", "English", "QWERTY · Autocorrect"),
    SINHALA("සිං", "සිංහල", "Unicode · Pillam & Conjuncts"),
    SINHALA_PHONETIC("SI·P", "Singlish", "Phonetic → සිංහල Unicode")
}

enum class KeyboardHeightPreset(val displayName: String, val rowHeightDp: Int, val heightPercent: Int) {
    COMPACT("Compact", 44, 88),
    NORMAL("Standard", 50, 100),
    TALL("Comfort", 56, 114)
}

enum class KeyboardMode {
    ENGLISH,
    SINHALA,
    SINHALA_SHIFT,
    SINHALA_PHONETIC,
    SYMBOLS_1,
    SYMBOLS_2,
    EMOJI,
    STYLISH,
    GIF,
    STICKERS,
    VOICE,
    CLIPBOARD,
    NUMBER_PAD
}

enum class ShiftState {
    OFF,
    SHIFTED,
    CAPS_LOCK
}

enum class EnterAction(val label: String, val imeActionId: Int?) {
    NEWLINE("↵", null),
    DONE("Done", EditorInfo.IME_ACTION_DONE),
    SEARCH("Search", EditorInfo.IME_ACTION_SEARCH),
    SEND("Send", EditorInfo.IME_ACTION_SEND),
    GO("Go", EditorInfo.IME_ACTION_GO),
    NEXT("Next", EditorInfo.IME_ACTION_NEXT)
}

data class KeyboardSettings(
    val themeId: String = ThemeManager.THEME_TEDDY_CREAM,
    val hapticFeedbackEnabled: Boolean = true,
    val keyPreviewPopupEnabled: Boolean = true,
    val autoCapitalizeEnabled: Boolean = true,
    val suggestionsEnabled: Boolean = true,
    val autocorrectEnabled: Boolean = true,
    val spacebarSwipeLanguageEnabled: Boolean = true,
    val showNumberRow: Boolean = true,
    val heightPreset: KeyboardHeightPreset = KeyboardHeightPreset.NORMAL,
    val keyboardHeightPercent: Int = 100,
    val defaultLanguage: KeyboardLanguage = KeyboardLanguage.ENGLISH
) {
    val effectiveRowHeightDp: Int
        get() = (50f * (keyboardHeightPercent.coerceIn(85, 125) / 100f)).roundToInt()
}

data class EditorContextInfo(
    val isPasswordField: Boolean = false,
    val isPrivateField: Boolean = false,
    val isNumberField: Boolean = false,
    val isEmailField: Boolean = false,
    val isUriField: Boolean = false,
    val isMultiline: Boolean = false,
    val enterAction: EnterAction = EnterAction.NEWLINE,
    val imeOptions: Int = 0
) {
    val shouldDisableLearning: Boolean
        get() = isPasswordField || isPrivateField

    val shouldDisableSuggestions: Boolean
        get() = shouldDisableLearning || isEmailField || isUriField || isNumberField

    companion object {
        fun fromEditorInfo(editorInfo: EditorInfo?): EditorContextInfo {
            if (editorInfo == null) return EditorContextInfo()

            val inputType = editorInfo.inputType
            val inputClass = inputType and InputType.TYPE_MASK_CLASS
            val variation = inputType and InputType.TYPE_MASK_VARIATION
            val imeOptions = editorInfo.imeOptions

            val isTextPassword = inputClass == InputType.TYPE_CLASS_TEXT && (
                variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                )
            val isNumberPassword = inputClass == InputType.TYPE_CLASS_NUMBER &&
                variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            val isPasswordField = isTextPassword || isNumberPassword

            val noPersonalizedLearning =
                (imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0
            val isPrivateField = isPasswordField || noPersonalizedLearning

            val isNumberField = inputClass == InputType.TYPE_CLASS_NUMBER ||
                inputClass == InputType.TYPE_CLASS_PHONE ||
                inputClass == InputType.TYPE_CLASS_DATETIME

            val isEmailField = inputClass == InputType.TYPE_CLASS_TEXT && (
                variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS ||
                    variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
                )
            val isUriField = inputClass == InputType.TYPE_CLASS_TEXT &&
                variation == InputType.TYPE_TEXT_VARIATION_URI

            val isMultiline = (inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
            val noEnterAction = (imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
            val maskedAction = imeOptions and EditorInfo.IME_MASK_ACTION

            val enterAction = if (isMultiline && noEnterAction) {
                EnterAction.NEWLINE
            } else {
                when (maskedAction) {
                    EditorInfo.IME_ACTION_DONE -> EnterAction.DONE
                    EditorInfo.IME_ACTION_SEARCH -> EnterAction.SEARCH
                    EditorInfo.IME_ACTION_SEND -> EnterAction.SEND
                    EditorInfo.IME_ACTION_GO -> EnterAction.GO
                    EditorInfo.IME_ACTION_NEXT -> EnterAction.NEXT
                    else -> EnterAction.NEWLINE
                }
            }

            return EditorContextInfo(
                isPasswordField = isPasswordField,
                isPrivateField = isPrivateField,
                isNumberField = isNumberField,
                isEmailField = isEmailField,
                isUriField = isUriField,
                isMultiline = isMultiline,
                enterAction = enterAction,
                imeOptions = imeOptions
            )
        }
    }
}
