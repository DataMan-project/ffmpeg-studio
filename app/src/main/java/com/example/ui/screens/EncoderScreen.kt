package com.example.ui.screens

import com.example.ui.DonateButton
import com.example.ui.tr
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AudioChannels
import com.example.model.AudioCodec
import com.example.model.AudioSampleRate
import com.example.model.FrameRate
import com.example.model.OutputFormat
import com.example.model.PixelFormat
import com.example.model.ScaleMode
import com.example.model.VideoCodec
import com.example.model.VideoPreset
import com.example.model.VideoRateControl
import com.example.model.VideoResolution
import com.example.model.VideoRotation
import com.example.model.WatermarkFont
import com.example.model.WatermarkPosition
import com.example.service.FFmpegManager
import com.example.service.MediaUtils
import com.example.ui.components.MetricBadge
import com.example.ui.components.ParameterSlider
import com.example.ui.components.SectionCard
import com.example.ui.components.SettingSwitchRow
import com.example.ui.theme.CyanDark
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PurpleNeon
import com.example.ui.theme.TerminalBg
import com.example.ui.theme.TerminalText
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.FFmpegViewModel
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EncoderScreen(
    viewModel: FFmpegViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val currentMedia by viewModel.currentMedia.collectAsState()
    val settings by viewModel.encodeSettings.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val isEncoding by viewModel.isEncoding.collectAsState()

    // File picker launcher — Google-free: Android system DocumentsProvider (ACTION_OPEN_DOCUMENT),
    // NOT the Google Play Services Photo Picker (com.google.android.gms) used by ActivityResultContracts.GetContent()
    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { viewModel.selectMedia(it) }
    }

    // SAF folder picker (Android system documents UI, no Google framework)
    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        uri?.let { viewModel.setOutputFolder(it) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }

        // Visible support button: details come from donate.php
        item {
            DonateButton()
        }

        // Source Media Selector
        item {
            SourceMediaCard(
                media = currentMedia,
                isAnalyzing = isAnalyzing,
                onPickFile = { mediaPickerLauncher.launch(arrayOf("*/*")) },
                onGenerateTest = { viewModel.generateSampleMedia() },
                onInspect = {
                    currentMedia?.let {
                        Toast.makeText(context, "${tr("Формат:")} ${it.fileName}\n${tr("Разрешение")}: ${it.width}x${it.height}\n${tr("Длительность")}: ${MediaUtils.formatDuration(it.durationMs)}", Toast.LENGTH_LONG).show()
                    }
                }
            )
        }

        // Output folder selector — right under the source file row
        item {
            val outputFolderUri by viewModel.outputFolderUri.collectAsState()
            val folderName = outputFolderUri?.let { raw ->
                runCatching {
                    MediaUtils.getTreeFolderName(context, Uri.parse(raw))
                }.getOrNull()
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = tr("Папка для вывода"),
                            tint = CyanNeon,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("Папка для вывода"),
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = folderName ?: tr("Папка не выбрана"),
                                color = if (folderName == null) TextMuted else CyanNeon,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { folderPickerLauncher.launch(null) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanDark,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = tr(if (folderName == null) "Выбрать папку" else "Изменить папку"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (folderName != null) {
                            OutlinedButton(
                                onClick = { viewModel.clearOutputFolder() },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = tr("Сбросить папку"), fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Output Container & Format
        item {
            SectionCard(
                title = tr("Контейнер и формат"),
                subtitle = tr("Выберите целевой видео/аудио контейнер"),
                icon = Icons.Default.VideoFile
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutputFormat.values().forEach { fmt ->
                            val selected = settings.container == fmt
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.updateSettings { it.copy(container = fmt) } },
                                label = { Text(fmt.extension.uppercase(), fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanDark,
                                    selectedLabelColor = Color.White,
                                    containerColor = DarkSurfaceElevated,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                    if (settings.container == OutputFormat.MP4 || settings.container == OutputFormat.MOV) {
                        Spacer(modifier = Modifier.height(10.dp))
                        SettingSwitchRow(
                            title = tr("Web Streaming (+faststart)"),
                            description = tr("Помещает заголовок moov в начало файла для мгновенного онлайн-воспроизведения"),
                            checked = settings.fastStartWeb,
                            onCheckedChange = { chk -> viewModel.updateSettings { it.copy(fastStartWeb = chk) } }
                        )
                    }
                    if (settings.container == OutputFormat.GIF) {
                        Spacer(modifier = Modifier.height(10.dp))
                        SettingSwitchRow(
                            title = tr("Оптимизация палитры GIF"),
                            description = tr("palettegen + paletteuse — заметно лучше цвета, кодирование чуть дольше"),
                            checked = settings.optimizeGifPalette,
                            onCheckedChange = { chk -> viewModel.updateSettings { it.copy(optimizeGifPalette = chk) } }
                        )
                    }
                }
            }
        }

        // Video Settings (Only if not audio-only)
        if (!settings.container.isAudioOnly) {
            item {
                SectionCard(
                    title = tr("Видеокодек и сжатие"),
                    subtitle = tr("Настройка энкодера, разрешения, битрейта и CRF"),
                    icon = Icons.Default.Movie
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Video Codec Dropdown
                        var codecExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = codecExpanded,
                            onExpandedChange = { codecExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = tr(settings.videoCodec.displayName),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(tr("Видео кодек"), color = CyanGlow) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = codecExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyanNeon,
                                    unfocusedBorderColor = DarkSurfaceBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = codecExpanded,
                                onDismissRequest = { codecExpanded = false }
                            ) {
                                VideoCodec.values().forEach { vCodec ->
                                    DropdownMenuItem(
                                        text = { Text(tr(vCodec.displayName)) },
                                        onClick = {
                                            viewModel.updateSettings { it.copy(videoCodec = vCodec) }
                                            codecExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Hardware Acceleration Toggle
                        SettingSwitchRow(
                            title = tr("Аппаратное ускорение (MediaCodec)"),
                            description = tr("Использует чип GPU устройства (-hwaccel mediacodec)"),
                            checked = settings.hardwareAcceleration,
                            onCheckedChange = { hw -> viewModel.updateSettings { it.copy(hardwareAcceleration = hw) } }
                        )

                        // Rate Control: CRF vs Bitrate
                        if (settings.videoCodec != VideoCodec.COPY) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = settings.videoRateControl == VideoRateControl.CRF,
                                    onClick = { viewModel.updateSettings { it.copy(videoRateControl = VideoRateControl.CRF) } },
                                    label = { Text(tr("CRF (Постоянное качество)")) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyanDark,
                                        selectedLabelColor = Color.White
                                    )
                                )
                                FilterChip(
                                    selected = settings.videoRateControl == VideoRateControl.BITRATE,
                                    onClick = { viewModel.updateSettings { it.copy(videoRateControl = VideoRateControl.BITRATE) } },
                                    label = { Text(tr("Фиксированный битрейт")) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyanDark,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }

                            if (settings.videoRateControl == VideoRateControl.CRF) {
                                ParameterSlider(
                                    label = tr("Коэффициент сжатия CRF (0 - 51)"),
                                    value = settings.crfValue.toFloat(),
                                    valueRange = 0f..51f,
                                    displayValue = "${settings.crfValue} (${getCrfDescription(settings.crfValue)})",
                                    onValueChange = { viewModel.updateSettings { s -> s.copy(crfValue = it.toInt()) } },
                                    steps = 50
                                )
                            } else {
                                ParameterSlider(
                                    label = tr("Битрейт видео (kbps)"),
                                    value = settings.videoBitrateKbps.toFloat(),
                                    valueRange = 500f..25000f,
                                    displayValue = "${settings.videoBitrateKbps} kbps",
                                    onValueChange = { viewModel.updateSettings { s -> s.copy(videoBitrateKbps = it.toInt()) } },
                                    steps = 49
                                )
                            }

                            // Preset
                            var presetExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = presetExpanded,
                                onExpandedChange = { presetExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = tr(settings.videoPreset.displayName),
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(tr("Скорость кодирования (Preset)"), color = CyanGlow) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = presetExpanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyanNeon,
                                        unfocusedBorderColor = DarkSurfaceBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                ExposedDropdownMenu(
                                    expanded = presetExpanded,
                                    onDismissRequest = { presetExpanded = false }
                                ) {
                                    VideoPreset.values().forEach { vPreset ->
                                        DropdownMenuItem(
                                            text = { Text(tr(vPreset.displayName)) },
                                            onClick = {
                                                viewModel.updateSettings { it.copy(videoPreset = vPreset) }
                                                presetExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Resolution
                            var resExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = resExpanded,
                                onExpandedChange = { resExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = tr(settings.videoResolution.displayName),
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(tr("Разрешение (Scale)"), color = CyanGlow) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = resExpanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyanNeon,
                                        unfocusedBorderColor = DarkSurfaceBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                ExposedDropdownMenu(
                                    expanded = resExpanded,
                                    onDismissRequest = { resExpanded = false }
                                ) {
                                    VideoResolution.values().forEach { vRes ->
                                        DropdownMenuItem(
                                            text = { Text(tr(vRes.displayName)) },
                                            onClick = {
                                                viewModel.updateSettings { it.copy(videoResolution = vRes) }
                                                resExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            if (settings.videoResolution != VideoResolution.ORIGINAL) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ScaleMode.values().forEach { sm ->
                                        FilterChip(
                                            selected = settings.scaleMode == sm,
                                            onClick = { viewModel.updateSettings { it.copy(scaleMode = sm) } },
                                            label = { Text(tr(sm.displayName)) }
                                        )
                                    }
                                }
                            }

                            if (settings.videoResolution == VideoResolution.CUSTOM) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = settings.customWidth.toString(),
                                        onValueChange = { text ->
                                            text.toIntOrNull()?.let { w ->
                                                viewModel.updateSettings { it.copy(customWidth = w) }
                                            }
                                        },
                                        label = { Text(tr("Ширина"), color = CyanGlow) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CyanNeon,
                                            unfocusedBorderColor = DarkSurfaceBorder,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        )
                                    )
                                    OutlinedTextField(
                                        value = settings.customHeight.toString(),
                                        onValueChange = { text ->
                                            text.toIntOrNull()?.let { h ->
                                                viewModel.updateSettings { it.copy(customHeight = h) }
                                            }
                                        },
                                        label = { Text(tr("Высота"), color = CyanGlow) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CyanNeon,
                                            unfocusedBorderColor = DarkSurfaceBorder,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary
                                        )
                                    )
                                }
                            }

                            // Frame Rate
                            var fpsExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = fpsExpanded,
                                onExpandedChange = { fpsExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = tr(settings.frameRate.displayName),
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(tr("Частота кадров (FPS)"), color = CyanGlow) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fpsExpanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyanNeon,
                                        unfocusedBorderColor = DarkSurfaceBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                ExposedDropdownMenu(
                                    expanded = fpsExpanded,
                                    onDismissRequest = { fpsExpanded = false }
                                ) {
                                    FrameRate.values().forEach { fr ->
                                        DropdownMenuItem(
                                            text = { Text(tr(fr.displayName)) },
                                            onClick = {
                                                viewModel.updateSettings { it.copy(frameRate = fr) }
                                                fpsExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            if (settings.frameRate == FrameRate.CUSTOM) {
                                OutlinedTextField(
                                    value = settings.customFps.toString(),
                                    onValueChange = { text ->
                                        text.toFloatOrNull()?.let { fps ->
                                            viewModel.updateSettings { it.copy(customFps = fps) }
                                        }
                                    },
                                    label = { Text(tr("Свой FPS"), color = CyanGlow) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyanNeon,
                                        unfocusedBorderColor = DarkSurfaceBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                            }

                            // Pixel Format
                            var pixExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = pixExpanded,
                                onExpandedChange = { pixExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = tr(settings.pixelFormat.displayName),
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(tr("Цветовой формат (Pixel Format)"), color = CyanGlow) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pixExpanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyanNeon,
                                        unfocusedBorderColor = DarkSurfaceBorder,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                ExposedDropdownMenu(
                                    expanded = pixExpanded,
                                    onDismissRequest = { pixExpanded = false }
                                ) {
                                    PixelFormat.values().forEach { pf ->
                                        DropdownMenuItem(
                                            text = { Text(tr(pf.displayName)) },
                                            onClick = {
                                                viewModel.updateSettings { it.copy(pixelFormat = pf) }
                                                pixExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Audio Settings
        item {
            SectionCard(
                title = tr("Звуковая дорожка"),
                subtitle = tr("Кодек, битрейт, частота дискретизации и нормализация"),
                icon = Icons.Default.VolumeUp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    var audioCodecExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = audioCodecExpanded,
                        onExpandedChange = { audioCodecExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = tr(settings.audioCodec.displayName),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(tr("Аудио кодек"), color = CyanGlow) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = audioCodecExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanNeon,
                                unfocusedBorderColor = DarkSurfaceBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = audioCodecExpanded,
                            onDismissRequest = { audioCodecExpanded = false }
                        ) {
                            AudioCodec.values().forEach { aCodec ->
                                DropdownMenuItem(
                                    text = { Text(tr(aCodec.displayName)) },
                                    onClick = {
                                        viewModel.updateSettings { it.copy(audioCodec = aCodec) }
                                        audioCodecExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (settings.audioCodec != AudioCodec.NONE && settings.audioCodec != AudioCodec.COPY) {
                        ParameterSlider(
                            label = tr("Битрейт аудио"),
                            value = settings.audioBitrateKbps.toFloat(),
                            valueRange = 64f..320f,
                            displayValue = "${settings.audioBitrateKbps} kbps",
                            onValueChange = { viewModel.updateSettings { s -> s.copy(audioBitrateKbps = it.toInt()) } },
                            steps = 7
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AudioChannels.values().forEach { ac ->
                                FilterChip(
                                    selected = settings.audioChannels == ac,
                                    onClick = { viewModel.updateSettings { it.copy(audioChannels = ac) } },
                                    label = { Text(tr(ac.displayName)) }
                                )
                            }
                        }

                        var sampleRateExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = sampleRateExpanded,
                            onExpandedChange = { sampleRateExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = tr(settings.audioSampleRate.displayName),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(tr("Частота дискретизации"), color = CyanGlow) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sampleRateExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyanNeon,
                                    unfocusedBorderColor = DarkSurfaceBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = sampleRateExpanded,
                                onDismissRequest = { sampleRateExpanded = false }
                            ) {
                                AudioSampleRate.values().forEach { sr ->
                                    DropdownMenuItem(
                                        text = { Text(tr(sr.displayName)) },
                                        onClick = {
                                            viewModel.updateSettings { it.copy(audioSampleRate = sr) }
                                            sampleRateExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        ParameterSlider(
                            label = tr("Усиление громкости"),
                            value = settings.audioVolumePercent.toFloat(),
                            valueRange = 0f..200f,
                            displayValue = "${settings.audioVolumePercent}%",
                            onValueChange = { viewModel.updateSettings { s -> s.copy(audioVolumePercent = it.toInt()) } },
                            steps = 19
                        )

                        SettingSwitchRow(
                            title = tr("Нормализация EBU R128 (loudnorm)"),
                            description = tr("Интеллектуальное выравнивание пиков громкости без искажений"),
                            checked = settings.enableLoudnorm,
                            onCheckedChange = { ln -> viewModel.updateSettings { it.copy(enableLoudnorm = ln) } }
                        )
                    }
                }
            }
        }

        // Filters and Visual FX
        item {
            SectionCard(
                title = tr("Фильтры и эффекты"),
                subtitle = tr("Скорость, поворот, цветокоррекция, денойзер и водяной знак"),
                icon = Icons.Default.AutoAwesome
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Speed
                    ParameterSlider(
                        label = tr("Скорость воспроизведения"),
                        value = settings.speedMultiplier,
                        valueRange = 0.25f..4.0f,
                        displayValue = "${String.format(Locale.US, "%.2f", settings.speedMultiplier)}x",
                        onValueChange = { viewModel.updateSettings { s -> s.copy(speedMultiplier = it) } }
                    )

                    // Rotation
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VideoRotation.values().forEach { rot ->
                            FilterChip(
                                selected = settings.rotation == rot,
                                onClick = { viewModel.updateSettings { it.copy(rotation = rot) } },
                                label = { Text(tr(rot.displayName)) }
                            )
                        }
                    }

                    // Flips
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.flipHorizontal,
                            onClick = { viewModel.updateSettings { it.copy(flipHorizontal = !it.flipHorizontal) } },
                            label = { Text(tr("Отразить по горизонтали")) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = settings.flipVertical,
                            onClick = { viewModel.updateSettings { it.copy(flipVertical = !it.flipVertical) } },
                            label = { Text(tr("Отразить по вертикали")) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Color Grade
                    ParameterSlider(
                        label = tr("Контраст (eq contrast)"),
                        value = settings.contrast,
                        valueRange = 0.0f..2.0f,
                        displayValue = String.format(Locale.US, "%.2f", settings.contrast),
                        onValueChange = { viewModel.updateSettings { s -> s.copy(contrast = it) } }
                    )
                    ParameterSlider(
                        label = tr("Насыщенность (eq saturation)"),
                        value = settings.saturation,
                        valueRange = 0.0f..3.0f,
                        displayValue = String.format(Locale.US, "%.2f", settings.saturation),
                        onValueChange = { viewModel.updateSettings { s -> s.copy(saturation = it) } }
                    )
                    ParameterSlider(
                        label = tr("Яркость (eq brightness)"),
                        value = settings.brightness,
                        valueRange = -0.5f..0.5f,
                        displayValue = String.format(Locale.US, "%.2f", settings.brightness),
                        onValueChange = { viewModel.updateSettings { s -> s.copy(brightness = it) } }
                    )

                    // Switches
                    SettingSwitchRow(
                        title = tr("Шумоподавление (hqdn3d)"),
                        checked = settings.enableDenoise,
                        onCheckedChange = { chk -> viewModel.updateSettings { it.copy(enableDenoise = chk) } }
                    )
                    SettingSwitchRow(
                        title = tr("Увеличение резкости (unsharp)"),
                        checked = settings.enableSharpen,
                        onCheckedChange = { chk -> viewModel.updateSettings { it.copy(enableSharpen = chk) } }
                    )
                    SettingSwitchRow(
                        title = tr("Черно-белое видео (grayscale)"),
                        checked = settings.enableGrayscale,
                        onCheckedChange = { chk -> viewModel.updateSettings { it.copy(enableGrayscale = chk) } }
                    )
                    SettingSwitchRow(
                        title = tr("Виньетка (vignette)"),
                        checked = settings.enableVignette,
                        onCheckedChange = { chk -> viewModel.updateSettings { it.copy(enableVignette = chk) } }
                    )
                    SettingSwitchRow(
                        title = tr("Реверс видео и аудио (reverse)"),
                        checked = settings.enableReverse,
                        onCheckedChange = { chk -> viewModel.updateSettings { it.copy(enableReverse = chk) } }
                    )

                    // Watermark
                    OutlinedTextField(
                        value = settings.watermarkText,
                        onValueChange = { txt -> viewModel.updateSettings { it.copy(watermarkText = txt) } },
                        label = { Text(tr("Текстовый водяной знак (drawtext)"), color = CyanGlow) },
                        placeholder = { Text(tr("Например: Copyright © 2026")) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    // Watermark font selection
                    var fontExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = fontExpanded,
                        onExpandedChange = { fontExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = tr(settings.watermarkFont.displayName),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(tr("Шрифт водяного знака"), color = CyanGlow) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fontExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanNeon,
                                unfocusedBorderColor = DarkSurfaceBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = fontExpanded,
                            onDismissRequest = { fontExpanded = false }
                        ) {
                            WatermarkFont.values().forEach { font ->
                                DropdownMenuItem(
                                    text = { Text(tr(font.displayName)) },
                                    onClick = {
                                        viewModel.updateSettings { it.copy(watermarkFont = font) }
                                        fontExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WatermarkPosition.values().forEach { pos ->
                            FilterChip(
                                selected = settings.watermarkPosition == pos,
                                onClick = { viewModel.updateSettings { it.copy(watermarkPosition = pos) } },
                                label = { Text(tr(pos.displayName)) }
                            )
                        }
                    }
                }
            }
        }

        // Trimming Card
        item {
            SectionCard(
                title = tr("Обрезка по времени (Cut / Trim)"),
                subtitle = tr("Укажите начало и окончание отрезка"),
                icon = Icons.Default.Crop
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingSwitchRow(
                        title = tr("Включить обрезку видео"),
                        checked = settings.enableTrim,
                        onCheckedChange = { chk -> viewModel.updateSettings { it.copy(enableTrim = chk) } }
                    )

                    AnimatedVisibility(visible = settings.enableTrim) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val maxDuration = (currentMedia?.durationMs ?: 60000L) / 1000.0
                            ParameterSlider(
                                label = tr("Начало (-ss)"),
                                value = settings.trimStartSeconds.toFloat(),
                                valueRange = 0f..maxDuration.toFloat().coerceAtLeast(1f),
                                displayValue = MediaUtils.formatSecondsToTimestamp(settings.trimStartSeconds),
                                onValueChange = { sec -> viewModel.updateSettings { it.copy(trimStartSeconds = sec.toDouble()) } }
                            )

                            ParameterSlider(
                                label = tr("Окончание (-to)"),
                                value = settings.trimEndSeconds.toFloat().coerceAtLeast(settings.trimStartSeconds.toFloat()),
                                valueRange = 0f..maxDuration.toFloat().coerceAtLeast(1f),
                                displayValue = MediaUtils.formatSecondsToTimestamp(settings.trimEndSeconds),
                                onValueChange = { sec -> viewModel.updateSettings { it.copy(trimEndSeconds = sec.toDouble()) } }
                            )

                            SettingSwitchRow(
                                title = tr("Точная обрезка (-ss после -i)"),
                                description = tr("Медленнее, но обрезает кадры точно; выключение — быстрый seek до входа"),
                                checked = settings.accurateSeek,
                                onCheckedChange = { chk -> viewModel.updateSettings { it.copy(accurateSeek = chk) } }
                            )
                        }
                    }
                }
            }
        }

        // Metadata Card
        item {
            SectionCard(
                title = tr("Метаданные файла"),
                subtitle = tr("Теги ID3, название, автор и очистка"),
                icon = Icons.Default.Tag
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingSwitchRow(
                        title = tr("Очистить все метаданные (-map_metadata -1)"),
                        checked = settings.stripAllMetadata,
                        onCheckedChange = { chk -> viewModel.updateSettings { it.copy(stripAllMetadata = chk) } }
                    )

                    if (!settings.stripAllMetadata) {
                        OutlinedTextField(
                            value = settings.metaTitle,
                            onValueChange = { t -> viewModel.updateSettings { it.copy(metaTitle = t) } },
                            label = { Text(tr("Название (title)"), color = CyanGlow) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanNeon,
                                unfocusedBorderColor = DarkSurfaceBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                        OutlinedTextField(
                            value = settings.metaArtist,
                            onValueChange = { a -> viewModel.updateSettings { it.copy(metaArtist = a) } },
                            label = { Text(tr("Автор / Исполнитель (artist)"), color = CyanGlow) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanNeon,
                                unfocusedBorderColor = DarkSurfaceBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                        OutlinedTextField(
                            value = settings.metaYear,
                            onValueChange = { y -> viewModel.updateSettings { it.copy(metaYear = y) } },
                            label = { Text(tr("Год / Дата (date)"), color = CyanGlow) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanNeon,
                                unfocusedBorderColor = DarkSurfaceBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                    }
                }
            }
        }

        // Custom extra flags
        item {
            SectionCard(
                title = tr("Дополнительные флаги FFmpeg"),
                subtitle = tr("Произвольные аргументы командной строки"),
                icon = Icons.Default.Tune
            ) {
                OutlinedTextField(
                    value = settings.customExtraFlags,
                    onValueChange = { f -> viewModel.updateSettings { it.copy(customExtraFlags = f) } },
                    label = { Text(tr("Флаги FFmpeg"), color = CyanGlow) },
                    placeholder = { Text(tr("Например: -threads 4 -g 60 -bf 2")) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanNeon,
                        unfocusedBorderColor = DarkSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        }

        // Command analyzer — right after the FFmpeg flags block
        item {
            val analysis by viewModel.commandAnalysis.collectAsState()
            Button(
                onClick = {
                    viewModel.refreshAnalysis()
                    Toast.makeText(context, viewModel.commandAnalysis.value.message, Toast.LENGTH_LONG).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyanDark)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = tr("Анализировать команду"),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(tr("Анализ команды"), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = analysis.message,
                fontSize = 12.sp,
                color = if (analysis.hasProblem) AmberWarning else EmeraldSuccess
            )
        }

        // Live Command Preview Card
        item {
            val cmd = remember(currentMedia, settings) {
                FFmpegManager.buildFFmpegCommand(
                    inputPath = currentMedia?.filePath ?: "input.mp4",
                    outputPath = "output.${settings.container.extension}",
                    settings = settings
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CyanDark, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = TerminalBg)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr("КОМАНДА FFMPEG"),
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanNeon,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString("ffmpeg $cmd"))
                                Toast.makeText(context, tr("Команда скопирована в буфер"), Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = tr("Копировать"),
                                tint = CyanNeon,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ffmpeg $cmd",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = TerminalText,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Big Primary Action Button
        item {
            Button(
                onClick = { viewModel.startEncoding() },
                enabled = !isEncoding && currentMedia != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("start_encoding_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanNeon,
                    contentColor = Color(0xFF00363F),
                    disabledContainerColor = DarkSurfaceElevated,
                    disabledContentColor = TextMuted
                )
            ) {
                if (isEncoding) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = CyanNeon,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(tr("Кодирование..."), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr("ЗАПУСТИТЬ КОДИРОВАНИЕ"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun SourceMediaCard(
    media: com.example.model.MediaMetadata?,
    isAnalyzing: Boolean,
    onPickFile: () -> Unit,
    onGenerateTest: () -> Unit,
    onInspect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (media != null) CyanDark else DarkSurfaceBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (media == null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.VideoFile,
                        contentDescription = null,
                        tint = CyanNeon,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = tr("Выберите исходный файл"),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr("Любой видео или аудио файл для кодирования"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    if (isAnalyzing) {
                        CircularProgressIndicator(color = CyanNeon, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(tr("Обработка медиа..."), style = MaterialTheme.typography.bodyMedium, color = CyanGlow)
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onPickFile,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pick_file_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CyanDark)
                            ) {
                                Text(tr("Открыть файл"))
                            }
                            OutlinedButton(
                                onClick = onGenerateTest,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("generate_test_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanNeon)
                            ) {
                                Text(tr("Тест-видео"))
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (media.isAudioOnly) Icons.Default.GraphicEq else Icons.Default.Movie,
                            contentDescription = null,
                            tint = CyanNeon,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = media.fileName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${MediaUtils.formatDuration(media.durationMs)} • ${MediaUtils.formatFileSize(media.fileSizeBytes)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                    IconButton(onClick = onPickFile) {
                        Icon(
                            imageVector = Icons.Default.AddCircleOutline,
                            contentDescription = tr("Сменить"),
                            tint = CyanGlow
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (media.width > 0 && media.height > 0) {
                        MetricBadge(label = tr("Разрешение"), value = "${media.width}x${media.height}")
                    }
                    if (media.fps > 0) {
                        MetricBadge(label = tr("Кадров/сек"), value = "${media.fps.toInt()} fps")
                    }
                    if (media.bitrateKbps > 0) {
                        MetricBadge(label = tr("Битрейт"), value = "${media.bitrateKbps} kbps")
                    }
                    MetricBadge(label = tr("Длительность"), value = MediaUtils.formatDuration(media.durationMs))
                }
            }
        }
    }
}

fun getCrfDescription(crf: Int): String {
    return when {
        crf == 0 -> tr("Без потерь (Lossless)")
        crf in 1..17 -> tr("Студийное качество")
        crf in 18..23 -> tr("Стандартное качество")
        crf in 24..28 -> tr("Высокая компрессия")
        else -> tr("Максимальное сжатие")
    }
}
