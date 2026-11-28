package com.example.ui.screens

import com.example.ui.tr
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Preset
import com.example.model.PresetCategory
import com.example.ui.theme.CyanDark
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.RoseError
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.FFmpegViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetsScreen(
    viewModel: FFmpegViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val presets by viewModel.presets.collectAsState()
    val selectedCategory by viewModel.selectedPresetCategory.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var newPresetName by remember { mutableStateOf("") }
    var newPresetDesc by remember { mutableStateOf("") }

    val filteredPresets = remember(presets, selectedCategory) {
        if (selectedCategory == null) presets else presets.filter { it.category == selectedCategory }
    }

    Box(modifier = modifier.fillMaxSize().background(DarkBg)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Category Chips Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { viewModel.selectPresetCategory(null) },
                        label = { Text(tr("Все пресеты")) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanDark,
                            selectedLabelColor = Color.White
                        )
                    )
                    PresetCategory.values().forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { viewModel.selectPresetCategory(cat) },
                            label = { Text(tr(cat.displayName)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanDark,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Presets List
            items(filteredPresets, key = { it.id }) { preset ->
                PresetCard(
                    preset = preset,
                    onApply = {
                        viewModel.applyPreset(preset)
                        Toast.makeText(context, "${tr("Применен пресет:")} ${preset.name}", Toast.LENGTH_SHORT).show()
                    },
                    onDelete = { viewModel.deleteCustomPreset(preset.id) }
                )
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        // Floating Action Button to save current settings as preset
        FloatingActionButton(
            onClick = { showCreateDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("create_preset_fab"),
            containerColor = CyanNeon,
            contentColor = Color(0xFF00363F)
        ) {
            Icon(Icons.Default.Add, contentDescription = tr("Сохранить пресет"))
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(tr("Сохранить настройки как пресет"), color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr("Текущие настройки кодера будут сохранены в 'Мои пресеты'."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = newPresetName,
                        onValueChange = { newPresetName = it },
                        label = { Text(tr("Название пресета")) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = newPresetDesc,
                        onValueChange = { newPresetDesc = it },
                        label = { Text(tr("Описание (необязательно)")) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPresetName.isNotBlank()) {
                            viewModel.saveCustomPreset(newPresetName, newPresetDesc)
                            newPresetName = ""
                            newPresetDesc = ""
                            showCreateDialog = false
                            Toast.makeText(context, tr("Пресет сохранен!"), Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanDark)
                ) {
                    Text(tr("Сохранить"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text(tr("Отмена"), color = TextSecondary)
                }
            },
            containerColor = DarkSurface
        )
    }
}

@Composable
fun PresetCard(
    preset: Preset,
    onApply: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getPresetIcon(preset.iconName),
                        contentDescription = null,
                        tint = CyanNeon,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(preset.name),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(preset.description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        maxLines = 2
                    )
                }
                if (preset.isCustom) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = tr("Удалить"), tint = RoseError)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tech specs badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ChipBadge(preset.settings.container.extension.uppercase(), CyanDark)
                if (!preset.settings.container.isAudioOnly) {
                    ChipBadge(preset.settings.videoCodec.name, PurpleNeon.copy(alpha = 0.2f))
                    if (preset.settings.videoResolution.width > 0) {
                        ChipBadge("${preset.settings.videoResolution.width}x${preset.settings.videoResolution.height}", DarkSurfaceElevated)
                    }
                    ChipBadge("CRF ${preset.settings.crfValue}", DarkSurfaceElevated)
                }
                ChipBadge(preset.settings.audioCodec.name, EmeraldSuccess.copy(alpha = 0.2f))
                if (preset.settings.enableLoudnorm) {
                    ChipBadge("EBU R128", DarkSurfaceElevated)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onApply,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkSurfaceElevated,
                    contentColor = CyanNeon
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(tr("Применить пресет"), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ChipBadge(text: String, bgColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

fun getPresetIcon(iconName: String): ImageVector {
    return when (iconName) {
        "Send" -> Icons.Default.Send
        "Chat" -> Icons.Default.Chat
        "Groups" -> Icons.Default.Groups
        "PlayCircle" -> Icons.Default.PlayCircle
        "Smartphone" -> Icons.Default.Smartphone
        "Bolt" -> Icons.Default.Bolt
        "Inventory2" -> Icons.Default.Inventory2
        "Compress" -> Icons.Default.Compress
        "HighQuality" -> Icons.Default.HighQuality
        "Animation" -> Icons.Default.Animation
        "MusicNote" -> Icons.Default.MusicNote
        "GraphicEq" -> Icons.Default.GraphicEq
        "Mic" -> Icons.Default.Mic
        "Gif" -> Icons.Default.Gif
        "SlowMotionVideo" -> Icons.Default.SlowMotionVideo
        "FastForward" -> Icons.Default.FastForward
        "VolumeUp" -> Icons.Default.VolumeUp
        else -> Icons.Default.Bookmark
    }
}
