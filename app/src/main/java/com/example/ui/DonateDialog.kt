package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanDark
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private const val DONATE_IBAN = "UA193052990000026208644070365"
private const val DONATE_EMAIL = "dataman.pjt@atomicmail.io"
private const val DONATE_SUBJECT = "DataMan donate"

/** Small heart button for the top bar, or a full-width card button on the start screen. */
@Composable
fun DonateButton(compact: Boolean = false) {
    var showDialog by remember { mutableStateOf(false) }

    Button(
        onClick = { showDialog = true },
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = if (compact) 8.dp else 14.dp,
            vertical = 4.dp
        ),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CyanDark,
            contentColor = Color.White
        ),
        modifier = if (compact) Modifier.height(32.dp) else Modifier.fillMaxWidth().height(44.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = tr("Поддержать проект"),
            tint = Color.White,
            modifier = Modifier.size(if (compact) 16.dp else 18.dp)
        )
        if (!compact) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = tr("Поддержать проект"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }

    if (showDialog) {
        DonateDialog(onDismiss = { showDialog = false })
    }
}

@Composable
fun DonateDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = CyanNeon,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr("Поддержать проект"),
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
                Text(
                    text = tr("Поддержка добровольная. Приложения остаются бесплатными, офлайн, без рекламы, отслеживания и Google."),
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Text(text = tr("IBAN (Украина)"), color = TextMuted, fontSize = 12.sp)
                Text(
                    text = DONATE_IBAN,
                    color = CyanNeon,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                OutlinedButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(DONATE_IBAN))
                        Toast.makeText(context, tr("IBAN скопирован"), Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = tr("Копировать IBAN"),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = tr("Копировать IBAN"), fontSize = 12.sp)
                }
                Text(text = tr("Email"), color = TextMuted, fontSize = 12.sp)
                Text(text = DONATE_EMAIL, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(text = tr("Тема: DataMan donate"), color = TextSecondary, fontSize = 12.sp)
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:$DONATE_EMAIL?subject=DataMan%20donate")
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(
                                context,
                                tr("Не удалось открыть почтовое приложение"),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanDark,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = tr("Написать на email"),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = tr("Написать на email"), fontSize = 12.sp)
                }
                Text(
                    text = tr("Реквизиты карты только по личной почте, если нужно — на сайте не публикуются."),
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = tr("Закрыть"), color = CyanNeon, fontWeight = FontWeight.Bold)
            }
        }
    )
}
