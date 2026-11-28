package com.example.ui.screens

import com.example.ui.tr
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.JobItem
import com.example.model.JobStatus
import com.example.service.MediaUtils
import com.example.ui.components.JobStatusBadge
import com.example.ui.theme.CyanDark
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseError
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AppTab
import com.example.viewmodel.FFmpegViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QueueScreen(
    viewModel: FFmpegViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val history by viewModel.jobHistory.collectAsState()

    Box(modifier = modifier.fillMaxSize().background(DarkBg)) {
        if (history.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.VideoLibrary,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = tr("История кодирования пуста"),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = tr("Здесь появятся ваши готовые видео и аудио файлы после обработки"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { viewModel.selectTab(AppTab.ENCODER) },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanDark)
                ) {
                    Text(tr("Перейти к кодированию"))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(modifier = Modifier.height(4.dp)) }

                items(history, key = { it.id }) { job ->
                    JobHistoryCard(
                        job = job,
                        onShare = { MediaUtils.shareFile(context, job.outputPath) },
                        onExport = {
                            scope.launch {
                                val success = MediaUtils.exportToGallery(context, job.outputPath)
                                if (success) {
                                    Toast.makeText(context, tr("Файл успешно сохранен в Галерею!"), Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, tr("Ошибка экспорта"), Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onInspect = { viewModel.inspectJob(job) },
                        onDelete = { viewModel.deleteJob(job) }
                    )
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
fun JobHistoryCard(
    job: JobItem,
    onShare: () -> Unit,
    onExport: () -> Unit,
    onInspect: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(job.timestamp))
    val fileExists = File(job.outputPath).exists()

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkSurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Movie,
                            contentDescription = null,
                            tint = CyanNeon,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = job.outputName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "$dateStr • ${if (fileExists) MediaUtils.formatFileSize(job.outputSizeBytes) else tr("Удален")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
                JobStatusBadge(status = job.status)
            }

            // Size comparison savings badge
            if (job.status == JobStatus.COMPLETED && job.originalSizeBytes > 0 && job.outputSizeBytes > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                val ratio = (1.0 - (job.outputSizeBytes.toDouble() / job.originalSizeBytes.toDouble())) * 100.0
                val isSmaller = ratio > 0

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSurfaceElevated)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${MediaUtils.formatFileSize(job.originalSizeBytes)} ➔ ${MediaUtils.formatFileSize(job.outputSizeBytes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = if (isSmaller) "-${String.format(Locale.US, "%.1f", ratio)}% ${tr("сжатие")}" else "+${String.format(Locale.US, "%.1f", -ratio)}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSmaller) EmeraldSuccess else CyanNeon,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (job.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = job.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = RoseError
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (fileExists && job.status == JobStatus.COMPLETED) {
                    IconButton(onClick = onShare, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Share, contentDescription = tr("Поделиться"), tint = CyanNeon)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onExport, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Download, contentDescription = tr("В Галерею"), tint = CyanNeon)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                IconButton(onClick = onInspect, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Info, contentDescription = tr("Инфо"), tint = TextSecondary)
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = tr("Удалить"), tint = RoseError)
                }
            }
        }
    }
}
