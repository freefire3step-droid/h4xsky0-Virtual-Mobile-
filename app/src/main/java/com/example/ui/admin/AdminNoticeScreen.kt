package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.NoticeEntity
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceCardElevated
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GamingGreen
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TopupViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

@Composable
fun AdminNoticeScreen(
    viewModel: TopupViewModel,
    modifier: Modifier = Modifier
) {
    val notices by viewModel.allNotices.collectAsStateWithLifecycle()
    val settings by viewModel.allSettings.collectAsStateWithLifecycle()

    val currentMarquee = settings.find { it.key == "notice_marquee" }?.value ?: ""
    val currentWhatsapp = settings.find { it.key == "whatsapp_support" }?.value ?: "+8801789456123"

    var marqueeInput by remember(currentMarquee) { mutableStateOf(currentMarquee) }
    var whatsappInput by remember(currentWhatsapp) { mutableStateOf(currentWhatsapp) }
    var showAddNoticeDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Notice & Broadcaster",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(
                        text = "Live ticker, customer support number & notices",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                Button(
                    onClick = { showAddNoticeDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DiamondCyan,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("add_notice_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Post Notice", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Marquee Editor
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCardElevated),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DiamondCyan.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "⚡ Live App Marquee Ticker",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DiamondCyan
                    )

                    OutlinedTextField(
                        value = marqueeInput,
                        onValueChange = { marqueeInput = it },
                        label = { Text("Marquee Message (shown on User Home Screen)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DiamondCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { viewModel.updateSetting("notice_marquee", marqueeInput) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DiamondCyan,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Update Marquee", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // WhatsApp Helpdesk Support Number
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "📱 WhatsApp Customer Support Number",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GamingGreen
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = whatsappInput,
                            onValueChange = { whatsappInput = it },
                            label = { Text("WhatsApp Phone (e.g. +8801789456123)") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GamingGreen,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        Button(
                            onClick = { viewModel.updateSetting("whatsapp_support", whatsappInput) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GamingGreen,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Text(text = "Save", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Notices List
        item {
            Text(
                text = "Posted Notices (${notices.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        items(notices, key = { it.id }) { notice ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (notice.isActive) DarkSurfaceCard else Color(0xFF151922)
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (notice.isImportant) GoldAmber.copy(alpha = 0.5f) else DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = if (notice.isImportant) GoldAmber.copy(alpha = 0.2f) else DiamondCyan.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = notice.tag,
                                    color = if (notice.isImportant) GoldAmber else DiamondCyan,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }

                            Text(
                                text = notice.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (notice.isActive) TextPrimary else TextMuted
                            )
                        }

                        Text(
                            text = notice.message,
                            fontSize = 11.sp,
                            color = TextSecondary,
                            maxLines = 2
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Switch(
                            checked = notice.isActive,
                            onCheckedChange = { isAct ->
                                viewModel.updateNotice(notice.copy(isActive = isAct))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = GamingGreen,
                                checkedTrackColor = GamingGreen.copy(alpha = 0.3f)
                            )
                        )

                        IconButton(
                            onClick = { viewModel.deleteNotice(notice.id) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Add Notice Dialog
    if (showAddNoticeDialog) {
        var titleInput by remember { mutableStateOf("") }
        var tagInput by remember { mutableStateOf("FLASH OFFER") }
        var messageInput by remember { mutableStateOf("") }
        var isImportantInput by remember { mutableStateOf(false) }

        val todayDate = remember {
            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        }

        AlertDialog(
            onDismissRequest = { showAddNoticeDialog = false },
            containerColor = DarkSurfaceCardElevated,
            title = {
                Text(
                    text = "Post New Announcement",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Title") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DiamondCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = tagInput,
                        onValueChange = { tagInput = it },
                        label = { Text("Tag (e.g. FLASH OFFER, SYSTEM UPDATE, EVENT)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DiamondCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        label = { Text("Message Body") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DiamondCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Highlight as Urgent / Important", fontSize = 12.sp, color = TextPrimary)
                        Switch(
                            checked = isImportantInput,
                            onCheckedChange = { isImportantInput = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = GoldAmber)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (titleInput.isNotBlank() && messageInput.isNotBlank()) {
                            val newNotice = NoticeEntity(
                                id = "notice_" + Random.nextInt(1000, 9999),
                                title = titleInput,
                                message = messageInput,
                                date = todayDate,
                                tag = tagInput.ifBlank { "ANNOUNCEMENT" },
                                isImportant = isImportantInput,
                                isActive = true
                            )
                            viewModel.saveNotice(newNotice)
                            showAddNoticeDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DiamondCyan,
                        contentColor = Color.Black
                    )
                ) {
                    Text(text = "Publish", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddNoticeDialog = false }) {
                    Text(text = "Cancel", color = TextSecondary)
                }
            }
        )
    }
}
