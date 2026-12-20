package com.mathra.keyboard.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NotoSansSinhalaFontFamily
import com.mathra.keyboard.GifProviderClient
import com.mathra.keyboard.SmartFeaturesState
import com.mathra.keyboard.TextShortcut
import com.mathra.keyboard.ToolbarAction
import com.mathra.keyboard.VoiceLanguage

private enum class SmartHubTab(val label: String) {
    SHORTCUTS("Shortcuts"),
    DICTIONARY("Dictionary"),
    CLIPBOARD("Clipboard"),
    TOOLBAR("Toolbar"),
    PRIVACY("Voice & GIF")
}

@Composable
fun SmartHubScreen(
    smartState: SmartFeaturesState,
    hasMicPermission: Boolean,
    onRequestMicPermission: () -> Unit,
    onAddOrUpdateShortcut: (id: String?, trigger: String, expansion: String, isSinhala: Boolean) -> Unit,
    onDeleteShortcut: (String) -> Unit,
    onAddPersonalWord: (String) -> Unit,
    onRemovePersonalWord: (String) -> Unit,
    onClearLearnedWords: () -> Unit,
    onSaveClipboardText: (String) -> Unit,
    onTogglePinClipboard: (String) -> Unit,
    onToggleFavoriteClipboard: (String) -> Unit,
    onDeleteClipboard: (String) -> Unit,
    onClearClipboard: () -> Unit,
    onToggleClipboardHistory: (Boolean) -> Unit,
    onToggleToolbarAction: (ToolbarAction) -> Unit,
    onMoveToolbarAction: (ToolbarAction, moveEarlier: Boolean) -> Unit,
    onResetToolbar: () -> Unit,
    onSelectVoiceLanguage: (VoiceLanguage) -> Unit,
    onToggleOnlineGif: (Boolean) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    BackHandler { onBack() }
    var activeTab by remember { mutableStateOf(SmartHubTab.SHORTCUTS) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(top = 8.dp, bottom = contentPadding.calculateBottomPadding())
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("smart_hub_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Smart Features Hub", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Shortcuts, dictionary, clipboard, toolbar & privacy",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmartHubTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.testTag("smart_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            when (activeTab) {
                SmartHubTab.SHORTCUTS -> ShortcutsSection(
                    shortcuts = smartState.shortcuts,
                    onSave = onAddOrUpdateShortcut,
                    onDelete = onDeleteShortcut
                )
                SmartHubTab.DICTIONARY -> DictionarySection(
                    words = smartState.personalDictionary,
                    frequentCount = smartState.wordFrequency.size,
                    onAdd = onAddPersonalWord,
                    onRemove = onRemovePersonalWord,
                    onClearAll = onClearLearnedWords
                )
                SmartHubTab.CLIPBOARD -> ClipboardSection(
                    smartState = smartState,
                    onSave = onSaveClipboardText,
                    onTogglePin = onTogglePinClipboard,
                    onToggleFav = onToggleFavoriteClipboard,
                    onDelete = onDeleteClipboard,
                    onClear = onClearClipboard,
                    onToggleEnabled = onToggleClipboardHistory
                )
                SmartHubTab.TOOLBAR -> ToolbarSection(
                    smartState = smartState,
                    onToggle = onToggleToolbarAction,
                    onMove = onMoveToolbarAction,
                    onReset = onResetToolbar
                )
                SmartHubTab.PRIVACY -> VoiceAndGifPrivacySection(
                    smartState = smartState,
                    hasMicPermission = hasMicPermission,
                    onRequestMicPermission = onRequestMicPermission,
                    onSelectVoiceLanguage = onSelectVoiceLanguage,
                    onToggleOnlineGif = onToggleOnlineGif
                )
            }
        }
    }
}

@Composable
private fun ShortcutsSection(
    shortcuts: List<TextShortcut>,
    onSave: (id: String?, trigger: String, expansion: String, isSinhala: Boolean) -> Unit,
    onDelete: (String) -> Unit
) {
    var editingId by remember { mutableStateOf<String?>(null) }
    var triggerInput by remember { mutableStateOf("") }
    var expansionInput by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }

    val filtered = remember(shortcuts, search) {
        if (search.isBlank()) shortcuts
        else shortcuts.filter {
            it.trigger.contains(search, ignoreCase = true) ||
                it.expansion.contains(search, ignoreCase = true)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (editingId == null) "Add Text Shortcut (EN / සිංහල)" else "Edit Shortcut",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedTextField(
                        value = triggerInput,
                        onValueChange = { triggerInput = it },
                        label = { Text("Trigger (e.g. omw, ayb)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("shortcut_trigger_input")
                    )
                    OutlinedTextField(
                        value = expansionInput,
                        onValueChange = { expansionInput = it },
                        label = { Text("Expanded phrase") },
                        modifier = Modifier.fillMaxWidth().testTag("shortcut_expansion_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val hasSinhala = expansionInput.any { it.code in 0x0D80..0x0DFF }
                                onSave(editingId, triggerInput, expansionInput, hasSinhala)
                                editingId = null
                                triggerInput = ""
                                expansionInput = ""
                            },
                            enabled = triggerInput.isNotBlank() && expansionInput.isNotBlank() && !triggerInput.contains(' '),
                            modifier = Modifier.testTag("shortcut_save_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (editingId == null) "Save Shortcut" else "Update")
                        }
                        if (editingId != null) {
                            OutlinedButton(onClick = {
                                editingId = null
                                triggerInput = ""
                                expansionInput = ""
                            }) { Text("Cancel") }
                        }
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                label = { Text("Search shortcuts") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("shortcut_search_input")
            )
        }
        items(filtered, key = { it.id }) { sc ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sc.trigger, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text(
                            sc.expansion,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = if (sc.isSinhala) NotoSansSinhalaFontFamily else null
                        )
                    }
                    IconButton(onClick = {
                        editingId = sc.id
                        triggerInput = sc.trigger
                        expansionInput = sc.expansion
                    }) { Icon(Icons.Filled.Edit, contentDescription = "Edit shortcut") }
                    IconButton(onClick = { onDelete(sc.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete shortcut")
                    }
                }
            }
        }
    }
}

@Composable
private fun DictionarySection(
    words: List<String>,
    frequentCount: Int,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onClearAll: () -> Unit
) {
    var wordInput by remember { mutableStateOf("") }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Personal Dictionary (On-Device)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Add English or Sinhala words you type often. Disabled automatically in password & private fields. Tracking $frequentCount frequently used words locally.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = wordInput,
                            onValueChange = { wordInput = it },
                            label = { Text("Add word") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("dict_word_input")
                        )
                        Button(
                            onClick = {
                                onAdd(wordInput)
                                wordInput = ""
                            },
                            enabled = wordInput.trim().length >= 2 && !wordInput.trim().contains(' '),
                            modifier = Modifier.testTag("dict_add_button")
                        ) { Text("Add") }
                    }
                    if (words.isNotEmpty() || frequentCount > 0) {
                        OutlinedButton(onClick = onClearAll, modifier = Modifier.testTag("dict_clear_button")) {
                            Text("Clear Learned & Personal Words")
                        }
                    }
                }
            }
        }
        items(words, key = { it }) { word ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                ) {
                    Text(word, style = MaterialTheme.typography.bodyLarge, fontFamily = NotoSansSinhalaFontFamily)
                    IconButton(onClick = { onRemove(word) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Remove word")
                    }
                }
            }
        }
    }
}

@Composable
private fun ClipboardSection(
    smartState: SmartFeaturesState,
    onSave: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onToggleFav: (String) -> Unit,
    onDelete: (String) -> Unit,
    onClear: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit
) {
    var manualInput by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    val filtered = remember(smartState.clipboardItems, search) {
        val sorted = smartState.sortedClipboardItems
        if (search.isBlank()) sorted
        else sorted.filter { it.text.contains(search, ignoreCase = true) }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Manual Clipboard History", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Never monitors in background. Save snippets only when you tap Save.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = smartState.clipboardHistoryEnabled, onCheckedChange = onToggleEnabled)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = manualInput,
                            onValueChange = { manualInput = it },
                            label = { Text("Save a snippet manually") },
                            modifier = Modifier.weight(1f).testTag("clip_manual_input")
                        )
                        Button(
                            onClick = {
                                onSave(manualInput)
                                manualInput = ""
                            },
                            enabled = manualInput.isNotBlank() && smartState.clipboardHistoryEnabled,
                            modifier = Modifier.testTag("clip_manual_save_button")
                        ) { Text("Save") }
                    }
                    if (smartState.clipboardItems.isNotEmpty()) {
                        OutlinedButton(onClick = onClear) { Text("Clear Unpinned Clips") }
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                label = { Text("Search saved clips") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        items(filtered, key = { it.id }) { clip ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = if (clip.isPinned) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
                ) {
                    Text(
                        clip.text,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = NotoSansSinhalaFontFamily,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onTogglePin(clip.id) }) {
                        Icon(if (clip.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin, contentDescription = "Pin")
                    }
                    IconButton(onClick = { onToggleFav(clip.id) }) {
                        Icon(if (clip.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = "Favorite")
                    }
                    IconButton(onClick = { onDelete(clip.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete")
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolbarSection(
    smartState: SmartFeaturesState,
    onToggle: (ToolbarAction) -> Unit,
    onMove: (ToolbarAction, moveEarlier: Boolean) -> Unit,
    onReset: () -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Customize Keyboard Toolbar", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Show, hide, or reorder buttons. Private fields automatically hide smart tools.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(onClick = onReset, modifier = Modifier.testTag("toolbar_reset_button")) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset")
                }
            }
        }
        items(smartState.toolbarOrder, key = { it.id }) { action ->
            val enabled = action.id in smartState.enabledToolbarIds
            val idx = smartState.toolbarOrder.indexOf(action)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Switch(
                        checked = enabled,
                        onCheckedChange = { onToggle(action) },
                        modifier = Modifier.testTag("toolbar_toggle_${action.id}")
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(action.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                        if (action.hideInPrivateField) {
                            Text(
                                "Auto-hidden in passwords",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = { onMove(action, true) }, enabled = idx > 0) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = "Move up")
                    }
                    IconButton(onClick = { onMove(action, false) }, enabled = idx < smartState.toolbarOrder.lastIndex) {
                        Icon(Icons.Filled.ArrowDownward, contentDescription = "Move down")
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceAndGifPrivacySection(
    smartState: SmartFeaturesState,
    hasMicPermission: Boolean,
    onRequestMicPermission: () -> Unit,
    onSelectVoiceLanguage: (VoiceLanguage) -> Unit,
    onToggleOnlineGif: (Boolean) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Mic, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Voice Typing (Optional)", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "Only runs when you tap the microphone inside the keyboard. Depending on your device, speech recognition may transmit audio to your selected recognition provider.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        VoiceLanguage.entries.forEachIndexed { idx, lang ->
                            SegmentedButton(
                                selected = smartState.voiceLanguage == lang,
                                onClick = { onSelectVoiceLanguage(lang) },
                                shape = SegmentedButtonDefaults.itemShape(idx, VoiceLanguage.entries.size)
                            ) {
                                Text(
                                    lang.label,
                                    fontFamily = if (lang == VoiceLanguage.SINHALA) NotoSansSinhalaFontFamily else null,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Button(
                        onClick = onRequestMicPermission,
                        enabled = !hasMicPermission,
                        modifier = Modifier.testTag("smart_hub_mic_permission_button")
                    ) {
                        Text(if (hasMicPermission) "Microphone Permission Granted ✓" else "Allow Microphone Permission")
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Online GIF Search (Tenor API v2)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (GifProviderClient.isApiKeyConfigured()) {
                                    "API key configured. Search queries are only sent when you open GIF search."
                                } else {
                                    "TENOR_API_KEY is not configured yet in AI Studio Secrets. Live search stays honestly offline until configured."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = smartState.onlineGifEnabled,
                            onCheckedChange = onToggleOnlineGif,
                            modifier = Modifier.testTag("switch_online_gif")
                        )
                    }
                    HorizontalDivider()
                    Text(
                        "Typed text and passwords are NEVER uploaded. Online features are strictly opt-in.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
