package com.example.ui.screens

import com.example.ui.tr
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.example.model.JobStatus
import com.example.model.LogLevel
import com.example.service.MediaUtils
import com.example.ui.components.JobStatusBadge
import com.example.ui.components.MetricBadge
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CyanDark
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseError
import com.example.ui.theme.TerminalBg
import com.example.ui.theme.TerminalHeader
import com.example.ui.theme.TerminalText
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.FFmpegViewModel
import java.util.Locale

@Composable
fun TerminalScreen(
    viewModel: FFmpegViewModel,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.terminalLogs.collectAsState()
    val isEncoding by viewModel.isEncoding.collectAsState()
    val currentJob by viewModel.currentJob.collectAsState()
    val terminalInput by viewModel.terminalInput.collectAsState()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val listState = rememberLazyListState()

    val quickFlags = listOf(
        "-c:v libx264",
        "-crf 23",
        "-preset slow",
        "-c:a aac",
        "-b:a 192k",
        "-vf scale=1280:720",
        "-c copy",
        "-ss 00:00:05",
        "-t 10",
        "-hwaccel mediacodec",
        "-y",
        "-vn",
        "-an"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(DarkBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Encoding Telemetry HUD
        AnimatedVisibility(visible = currentJob != null) {
            currentJob?.let { job ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (isEncoding) CyanNeon else DarkSurfaceBorder, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = job.outputName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (isEncoding) tr("Выполняется кодирование...") else tr("Завершено"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            }
                            JobStatusBadge(status = job.status)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Progress Bar
                        LinearProgressIndicator(
                            progress = { if (isEncoding && job.progressPercent > 0f) job.progressPercent else if (job.status == JobStatus.COMPLETED) 1f else 0f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = CyanNeon,
                            trackColor = DarkSurfaceElevated
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Metrics Grid
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricBadge(
                                label = tr("Прогресс"),
                                value = "${(job.progressPercent * 100).toInt()}%"
                            )
                            if (job.currentFps > 0) {
                                MetricBadge(
                                    label = tr("Скорость FPS"),
                                    value = "${job.currentFps.toInt()} fps"
                                )
                            }
                            if (job.speed > 0) {
                                MetricBadge(
                                    label = tr("Скорость"),
                                    value = "${String.format(Locale.US, "%.2f", job.speed)}x"
                                )
                            }
                            if (job.currentTimeMs > 0) {
                                MetricBadge(
                                    label = tr("Время"),
                                    value = "${MediaUtils.formatDuration(job.currentTimeMs)} / ${MediaUtils.formatDuration(job.totalDurationMs)}"
                                )
                            }
                        }

                        if (isEncoding) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { viewModel.cancelActiveJob() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cancel_job_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoseError)
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("Остановить кодирование"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Direct Command Prompt
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = null,
                        tint = CyanNeon,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tr("Командная строка FFmpeg"),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = terminalInput,
                        onValueChange = { viewModel.setTerminalInput(it) },
                        placeholder = { Text("-i input.mp4 -c:v libx264 out.mp4", color = TextMuted) },
                        prefix = { Text("ffmpeg ", color = CyanNeon, fontWeight = FontWeight.Bold) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("terminal_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            viewModel.executeRawTerminalCommand(terminalInput)
                        },
                        enabled = !isEncoding && terminalInput.isNotBlank(),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!isEncoding && terminalInput.isNotBlank()) CyanDark else DarkSurfaceElevated)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = tr("Выполнить"),
                            tint = if (!isEncoding && terminalInput.isNotBlank()) Color.White else TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Flags Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickFlags.forEach { flag ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                val current = terminalInput
                                val updated = if (current.isBlank()) flag else "$current $flag"
                                viewModel.setTerminalInput(updated)
                            },
                            label = { Text(flag, fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
                            colors = FilterChipDefaults.filterChipColors(containerColor = DarkSurfaceElevated)
                        )
                    }
                }
            }
        }

        // Command Analyzer — permanent status panel, always visible
        val analysis by viewModel.commandAnalysis.collectAsState()
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (analysis.hasProblem) AmberWarning else CyanDark.copy(alpha = 0.5f),
                    RoundedCornerShape(14.dp)
                ),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = tr("АНАЛИЗ КОМАНДЫ"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TerminalHeader,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = analysis.message,
                    fontSize = 12.sp,
                    color = if (analysis.hasProblem) AmberWarning else EmeraldSuccess
                )
            }
        }

        Button(
            onClick = {
                viewModel.refreshAnalysis()
                val current = viewModel.commandAnalysis.value
                Toast.makeText(context, current.message, Toast.LENGTH_LONG).show()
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

        // Live Log Output Console
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .border(1.dp, CyanDark.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = TerminalBg)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${tr("ТЕРМИНАЛЬНЫЙ ЖУРНАЛ")} (${logs.size})",
                        style = MaterialTheme.typography.labelSmall,
                        color = TerminalHeader,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { viewModel.clearLogs() },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = tr("Очистить"),
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(logs, key = { it.id }) { log ->
                        val color = when (log.level) {
                            LogLevel.ERROR -> RoseError
                            LogLevel.WARNING -> AmberWarning
                            LogLevel.DEBUG -> CyanGlow
                            LogLevel.INFO -> TerminalText
                        }
                        Text(
                            text = log.text,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = color,
                            lineHeight = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val logText = logs.joinToString("\n") { it.text }
                        clipboardManager.setText(AnnotatedString(logText))
                        Toast.makeText(context, tr("Лог скопирован в буфер"), Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanDark)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = tr("Копировать лог"),
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("Скопировать лог"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
