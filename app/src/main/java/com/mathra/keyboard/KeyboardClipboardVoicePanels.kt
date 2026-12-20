package com.mathra.keyboard

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NotoSansSinhalaFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily

/**
 * Privacy-first in-keyboard Clipboard Manager.
 * NEVER monitors the clipboard silently in the background. Users explicitly tap
 * "Paste & Save" to capture the current clip or insert saved items.
 */
@Composable
fun KeyboardClipboardPanel(
    uiState: KeyboardUiState,
    smartState: SmartFeaturesState,
    rowHeight: Dp,
    theme: KeyboardThemePalette,
    onInsertClip: (String) -> Unit,
    onSaveFromSystemClipboard: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteClip: (String) -> Unit,
    onClearAll: () -> Unit,
    onReturnToLetters: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var pasteNotice by remember { mutableStateOf<String?>(null) }
    val listHeight = (rowHeight * 2.95f).coerceAtLeast(140.dp)

    val filteredItems = remember(smartState.clipboardItems, searchQuery) {
        val sorted = smartState.sortedClipboardItems
        if (searchQuery.isBlank()) sorted
        else sorted.filter { it.text.contains(searchQuery.trim(), ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = theme.keyBackground.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, theme.keyShadow.copy(alpha = 0.45f)),
                modifier = Modifier.weight(1f).height(36.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = theme.keySubText, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text("Search saved clips…", fontSize = 11.sp, color = theme.keySubText)
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = theme.keyText, fontSize = 12.sp),
                            cursorBrush = SolidColor(theme.toolbarAccent),
                            modifier = Modifier.fillMaxWidth().testTag("clipboard_search_input")
                        )
                    }
                }
            }

            Surface(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    val clipText = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.trim()
                    if (!clipText.isNullOrEmpty()) {
                        if (smartState.clipboardHistoryEnabled) {
                            onSaveFromSystemClipboard(clipText)
                            pasteNotice = "Saved current clip"
                        } else {
                            onInsertClip(clipText)
                            pasteNotice = "Inserted (history paused)"
                        }
                    } else {
                        pasteNotice = "Clipboard is empty"
                    }
                },
                shape = RoundedCornerShape(12.dp),
                color = theme.toolbarAccent,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(36.dp)
                    .testTag("clipboard_save_current_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 9.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Save Clip", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(listHeight)
                .clip(RoundedCornerShape(14.dp))
                .background(theme.keyBackground.copy(alpha = 0.56f))
                .padding(6.dp)
        ) {
            if (filteredItems.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth().height(listHeight).padding(horizontal = 12.dp)
                ) {
                    Icon(Icons.Filled.ContentPaste, contentDescription = null, tint = theme.keySubText, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = pasteNotice ?: "Tap “Save Clip” when you want to keep copied text. Mathra never reads your clipboard in the background.",
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = theme.keySubText,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    items(filteredItems, key = { it.id }) { entry ->
                        Surface(
                            shape = RoundedCornerShape(11.dp),
                            color = theme.keyBackground.copy(alpha = 0.92f),
                            border = if (entry.isPinned) BorderStroke(1.dp, theme.toolbarAccent) else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable { onInsertClip(entry.text) }
                                    .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp)
                            ) {
                                Text(
                                    text = entry.text,
                                    color = theme.keyText,
                                    fontSize = 12.sp,
                                    fontFamily = NotoSansSinhalaFontFamily,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onTogglePin(entry.id) }) {
                                    Icon(
                                        imageVector = if (entry.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = "Pin clip",
                                        tint = if (entry.isPinned) theme.toolbarAccent else theme.keySubText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(onClick = { onToggleFavorite(entry.id) }) {
                                    Icon(
                                        imageVector = if (entry.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Favorite clip",
                                        tint = if (entry.isFavorite) theme.toolbarAccent else theme.keySubText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteClip(entry.id) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Delete clip",
                                        tint = theme.keySubText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = onReturnToLetters,
                shape = RoundedCornerShape(11.dp),
                color = theme.specialKeyBackground,
                modifier = Modifier.height(38.dp).width(74.dp).testTag("clipboard_back_to_abc")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (uiState.language == KeyboardLanguage.SINHALA) "සිං" else "ABC",
                        color = theme.specialKeyText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Text(
                text = pasteNotice ?: "Manual save only · No passwords stored",
                fontSize = 10.sp,
                color = theme.keySubText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (smartState.clipboardItems.isNotEmpty()) {
                Surface(
                    onClick = onClearAll,
                    shape = RoundedCornerShape(10.dp),
                    color = theme.specialKeyBackground.copy(alpha = 0.8f),
                    modifier = Modifier.height(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text("Clear", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = theme.specialKeyText)
                    }
                }
            }
        }
    }
}

/**
 * Explicit user-triggered Voice Typing panel (English en-US & Sinhala si-LK).
 * Clear disclosure about online speech recognition & zero hidden background listening.
 */
@Composable
fun KeyboardVoicePanel(
    voiceState: VoiceTypingState,
    selectedLanguage: VoiceLanguage,
    rowHeight: Dp,
    theme: KeyboardThemePalette,
    onSelectLanguage: (VoiceLanguage) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onInsertRecognized: (String) -> Unit,
    onClearPreview: () -> Unit,
    onReturnToLetters: () -> Unit
) {
    val panelHeight = (rowHeight * 3.1f).coerceAtLeast(150.dp)
    val isListening = voiceState.status == VoiceTypingStatus.LISTENING
    val preview = voiceState.partialText.ifBlank { voiceState.recognizedText }

    val pulseScale = if (isListening) {
        val transition = rememberInfiniteTransition(label = "mic_pulse")
        transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.14f,
            animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
            label = "mic_scale"
        ).value
    } else {
        1f
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Language toggle + disclosure
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                VoiceLanguage.entries.forEach { lang ->
                    val active = lang == selectedLanguage
                    Surface(
                        onClick = { onSelectLanguage(lang) },
                        shape = RoundedCornerShape(50),
                        color = if (active) theme.shiftActiveBackground else theme.keyBackground.copy(alpha = 0.72f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(34.dp)
                            .testTag("voice_lang_${lang.tag}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(
                                text = lang.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) theme.shiftActiveContent else theme.keyText,
                                fontFamily = if (lang == VoiceLanguage.SINHALA) NotoSansSinhalaFontFamily else PlusJakartaSansFontFamily
                            )
                        }
                    }
                }
            }
            Text(
                text = when (voiceState.status) {
                    VoiceTypingStatus.LISTENING -> "Listening…"
                    VoiceTypingStatus.PROCESSING -> "Processing…"
                    VoiceTypingStatus.PERMISSION_REQUIRED -> "Permission needed"
                    VoiceTypingStatus.UNAVAILABLE -> "Unavailable"
                    VoiceTypingStatus.ERROR -> "Stopped"
                    VoiceTypingStatus.IDLE -> "Ready"
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isListening) theme.toolbarAccent else theme.keySubText
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(panelHeight)
                .clip(RoundedCornerShape(16.dp))
                .background(theme.keyBackground.copy(alpha = 0.6f))
                .padding(12.dp)
        ) {
            if (voiceState.status == VoiceTypingStatus.PERMISSION_REQUIRED) {
                Text(
                    text = "Allow microphone access to use optional voice typing.",
                    fontSize = 12.sp,
                    color = theme.keyText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onRequestMicPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = theme.toolbarAccent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("voice_grant_permission_button")
                ) {
                    Text("Grant Microphone Permission", fontSize = 12.sp)
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(
                            if (isListening) theme.toolbarAccent
                            else theme.shiftActiveBackground
                        )
                        .clickable {
                            if (isListening) onStopListening() else onStartListening()
                        }
                        .testTag("voice_mic_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = if (isListening) "Stop listening" else "Start voice typing",
                        tint = if (isListening) Color.White else theme.shiftActiveContent,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when {
                        preview.isNotBlank() -> preview
                        !voiceState.errorMessage.isNullOrBlank() -> voiceState.errorMessage
                        isListening -> "Speak now in ${selectedLanguage.label}…"
                        else -> "Tap mic to start. Audio may be sent to your device’s speech provider."
                    },
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = if (preview.isNotBlank()) theme.keyText else theme.keySubText,
                    fontFamily = if (selectedLanguage == VoiceLanguage.SINHALA) NotoSansSinhalaFontFamily else PlusJakartaSansFontFamily,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (voiceState.recognizedText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = onClearPreview,
                            shape = RoundedCornerShape(10.dp),
                            color = theme.specialKeyBackground,
                            modifier = Modifier.height(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text("Clear", fontSize = 11.sp, color = theme.specialKeyText)
                            }
                        }
                        Surface(
                            onClick = {
                                onInsertRecognized(voiceState.recognizedText)
                                onClearPreview()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = theme.toolbarAccent,
                            modifier = Modifier.height(34.dp).testTag("voice_insert_button")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text("Insert", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = onReturnToLetters,
                shape = RoundedCornerShape(11.dp),
                color = theme.specialKeyBackground,
                modifier = Modifier.height(38.dp).width(74.dp).testTag("voice_back_to_abc")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("ABC", color = theme.specialKeyText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Text(
                text = "Never listens in background",
                fontSize = 10.sp,
                color = theme.keySubText
            )
        }
    }
}
