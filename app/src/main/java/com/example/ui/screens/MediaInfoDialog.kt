package com.example.ui.screens

import com.example.ui.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.JobItem
import com.example.service.MediaUtils
import com.example.ui.theme.CyanDark
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.TerminalBg
import com.example.ui.theme.TerminalText
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File

@Composable
fun MediaInfoDialog(
    job: JobItem,
    onDismiss: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val outputFile = File(job.outputPath)
    val exists = outputFile.exists()
    val actualSize = if (exists) outputFile.length() else job.outputSizeBytes

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = tr("Сведения о файле и задаче"),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InfoRow(tr("Имя файла"), job.outputName)
                InfoRow(tr("Путь"), job.outputPath)
                InfoRow(tr("Размер"), MediaUtils.formatFileSize(actualSize))
                if (job.originalSizeBytes > 0) {
                    InfoRow(tr("Исходный размер"), MediaUtils.formatFileSize(job.originalSizeBytes))
                }
                if (job.totalDurationMs > 0) {
                    InfoRow(tr("Длительность"), MediaUtils.formatDuration(job.totalDurationMs))
                }
                InfoRow(tr("Статус"), tr(job.status.name))

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = tr("Использованная команда FFmpeg:"),
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanNeon
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(TerminalBg)
                        .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "ffmpeg ${job.command}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = TerminalText,
                        lineHeight = 15.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString("ffmpeg ${job.command}"))
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyanDark)
            ) {
                Text(tr("Скопировать команду"))
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceElevated)
            ) {
                Text(tr("Закрыть"), color = TextSecondary)
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
    }
}
