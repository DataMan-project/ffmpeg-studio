package com.example.ui

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanDark
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.FFmpegViewModel

/** Hamburger button pinned to the far right of the top bar, even while encoding. */
@Composable
fun AppMenuButton(viewModel: FFmpegViewModel, onDonateClick: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var showLanguages by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }

    val currentLanguage by viewModel.uiLanguage.collectAsState()
    val context = LocalContext.current

    Box {
        IconButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = if (expanded) Icons.Default.Close else Icons.Default.Menu,
                contentDescription = tr("Меню"),
                tint = TextPrimary,
                modifier = Modifier.size(24.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(text = tr("Поддержать проект")) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = CyanNeon,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = {
                    expanded = false
                    onDonateClick()
                }
            )
            DropdownMenuItem(
                text = { Text(text = tr("Языки")) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = CyanNeon,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = {
                    expanded = false
                    showLanguages = true
                }
            )
            DropdownMenuItem(
                text = { Text(text = tr("Справка")) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Help,
                        contentDescription = null,
                        tint = CyanNeon,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = {
                    expanded = false
                    showHelp = true
                }
            )
            DropdownMenuItem(
                text = { Text(text = tr("О приложении")) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = CyanNeon,
                        modifier = Modifier.size(18.dp)
                    )
                },
                onClick = {
                    expanded = false
                    showAbout = true
                }
            )
        }
    }

    if (showLanguages) {
        AlertDialog(
            onDismissRequest = { showLanguages = false },
            containerColor = DarkSurface,
            title = { Text(text = tr("Язык интерфейса"), color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = tr("Выберите язык интерфейса"), color = TextSecondary, fontSize = 13.sp)
                    Localization.languages.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { language ->
                                Button(
                                    onClick = { viewModel.setUiLanguage(language) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (language == currentLanguage) CyanNeon else CyanDark,
                                        contentColor = if (language == currentLanguage) Color(0xFF00363F) else Color.White
                                    ),
                                    modifier = Modifier.width(72.dp).height(40.dp)
                                ) {
                                    Text(text = language.uppercase(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguages = false }) {
                    Text(text = tr("Закрыть"), color = CyanNeon, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showHelp) {
        key(currentLanguage) {
            HelpDialog(onDismiss = { showHelp = false })
        }
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            containerColor = DarkSurface,
            title = {
                Column {
                    Text(text = "FFmpeg Studio v1.0", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text(text = tr("Автономный медиа-кодер"), color = CyanNeon, fontSize = 12.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr("Приложение работает полностью офлайн: без рекламы, отслеживания и Google-сервисов."),
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = tr("За один раз обрабатывается только один файл."),
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Text(
                        text = tr("Поддерживаются форматы: MP4, MKV, WebM, MOV, AVI, TS, GIF, MP3, WAV, FLAC, M4A"),
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = tr("Возможности: кодирование видео и аудио, пресеты, водяной знак, цветокоррекция, анализ команд и консоль FFmpeg."),
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = tr("Проект: Data Man"), color = TextMuted, fontSize = 12.sp)
                    Text(
                        text = "${tr("Сайт проекта")}: dataman-pjt.xo.je",
                        color = CyanNeon,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://dataman-pjt.xo.je"))
                            )
                        }
                    )
                    Text(
                        text = tr("Поддержка добровольная. Приложения остаются бесплатными, офлайн, без рекламы, отслеживания и Google."),
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                Row {
                    TextButton(onClick = { showAbout = false; onDonateClick() }) {
                        Text(text = tr("Поддержать проект"), color = CyanNeon, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { showAbout = false }) {
                        Text(text = tr("Закрыть"), color = CyanNeon)
                    }
                }
            }
        )
    }
}
