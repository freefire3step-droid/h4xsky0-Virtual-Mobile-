package com.example.ui.admin

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.TopupOrderEntity
import com.example.ui.components.PaymentMethodBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BkashPink
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceCardElevated
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GamingGreen
import com.example.ui.theme.GamingRed
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TopupViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AdminOrdersScreen(
    viewModel: TopupViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val orders by viewModel.allOrders.collectAsStateWithLifecycle()
    val searchQuery by viewModel.adminOrderSearchQuery.collectAsStateWithLifecycle()
    val selectedStatusFilter by viewModel.adminOrderStatusFilter.collectAsStateWithLifecycle()

    var rejectOrderTarget by remember { mutableStateOf<TopupOrderEntity?>(null) }
    var rejectReasonInput by remember { mutableStateOf("Invalid TrxID or payment not received") }

    val filteredOrders = remember(orders, searchQuery, selectedStatusFilter) {
        orders.filter { order ->
            val matchesSearch = searchQuery.isBlank() ||
                    order.id.contains(searchQuery, ignoreCase = true) ||
                    order.playerUid.contains(searchQuery, ignoreCase = true) ||
                    order.transactionId.contains(searchQuery, ignoreCase = true) ||
                    order.senderNumber.contains(searchQuery, ignoreCase = true)

            val matchesStatus = selectedStatusFilter == "ALL" ||
                    order.status.equals(selectedStatusFilter, ignoreCase = true)

            matchesSearch && matchesStatus
        }
    }

    val statusOptions = listOf("ALL", "PENDING", "PROCESSING", "COMPLETED", "REJECTED")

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
                        text = "Orders & Dispatch Console",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(
                        text = "Verify TrxID & inject diamonds to Player UIDs",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                Surface(
                    color = GoldAmber.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, GoldAmber.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "${orders.count { it.status == "PENDING" }} Pending",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        item {
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setAdminOrderSearchQuery(it) },
                placeholder = { Text("Search by Order ID, FF UID, or TrxID...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = TextSecondary)
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DiamondCyan,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_order_search")
            )
        }

        item {
            // Filter chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                statusOptions.forEach { status ->
                    val isSelected = selectedStatusFilter == status
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setAdminOrderStatusFilter(status) },
                        label = {
                            Text(
                                text = status,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DiamondCyan.copy(alpha = 0.2f),
                            selectedLabelColor = DiamondCyan,
                            containerColor = DarkSurfaceCard,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) DiamondCyan else DarkBorder
                        ),
                        modifier = Modifier.testTag("admin_filter_$status")
                    )
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No orders found matching filter",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredOrders, key = { it.id }) { order ->
                AdminOrderActionCard(
                    order = order,
                    onApprove = {
                        viewModel.updateOrderStatus(order.id, "COMPLETED", "Diamonds delivered successfully via Garena UID API")
                    },
                    onMarkProcessing = {
                        viewModel.updateOrderStatus(order.id, "PROCESSING", "Payment TrxID is being verified")
                    },
                    onRejectClick = {
                        rejectOrderTarget = order
                    },
                    onDelete = {
                        viewModel.deleteOrder(order.id)
                    },
                    onCopyUid = {
                        clipboardManager.setText(AnnotatedString(order.playerUid))
                        Toast.makeText(context, "Copied Player UID: ${order.playerUid}", Toast.LENGTH_SHORT).show()
                    },
                    onCopyTrx = {
                        clipboardManager.setText(AnnotatedString(order.transactionId))
                        Toast.makeText(context, "Copied TrxID: ${order.transactionId}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Reject Dialog
    rejectOrderTarget?.let { targetOrder ->
        AlertDialog(
            onDismissRequest = { rejectOrderTarget = null },
            containerColor = DarkSurfaceCardElevated,
            title = {
                Text(
                    text = "Reject Order #${targetOrder.id}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GamingRed
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Specify why this order is rejected (e.g. TrxID invalid, wrong amount, fraud).",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    OutlinedTextField(
                        value = rejectReasonInput,
                        onValueChange = { rejectReasonInput = it },
                        label = { Text("Rejection Reason") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GamingRed,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateOrderStatus(targetOrder.id, "REJECTED", rejectReasonInput)
                        rejectOrderTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GamingRed,
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Confirm Reject", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectOrderTarget = null }) {
                    Text(text = "Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun AdminOrderActionCard(
    order: TopupOrderEntity,
    onApprove: () -> Unit,
    onMarkProcessing: () -> Unit,
    onRejectClick: () -> Unit,
    onDelete: () -> Unit,
    onCopyUid: () -> Unit,
    onCopyTrx: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (order.status == "PENDING") GoldAmber.copy(alpha = 0.5f) else DarkBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_order_${order.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "#${order.id}",
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        color = DiamondCyan
                    )
                    PaymentMethodBadge(methodName = order.paymentMethod)
                }

                StatusBadge(status = order.status)
            }

            // Package & Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.Diamond, contentDescription = null, tint = DiamondCyan, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${order.packageName} (${order.diamondAmount} 💎)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Text(
                    text = "৳${order.totalBdt.roundToInt()}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = GamingGreen
                )
            }

            // UID Box for Copying
            Surface(
                color = DarkBackground,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Player UID Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Player UID:", fontSize = 11.sp, color = TextMuted)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = order.playerUid,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = DiamondCyan
                            )
                            Surface(
                                color = DiamondCyan.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier
                                    .clickable { onCopyUid() }
                                    .testTag("admin_copy_uid_${order.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = DiamondCyan, modifier = Modifier.size(10.dp))
                                    Text(text = "Copy UID", fontSize = 10.sp, color = DiamondCyan, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // TrxID Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "TrxID:", fontSize = 11.sp, color = TextMuted)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = order.transactionId,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = GoldAmber
                            )
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy",
                                tint = GoldAmber,
                                modifier = Modifier
                                    .size(12.dp)
                                    .clickable { onCopyTrx() }
                            )
                        }
                    }

                    // Sender Phone
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Sender Mobile:", fontSize = 11.sp, color = TextMuted)
                        Text(
                            text = order.senderNumber,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextPrimary
                        )
                    }

                    // Time
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Order Placed:", fontSize = 11.sp, color = TextMuted)
                        Text(
                            text = dateFormat.format(Date(order.timestamp)),
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Note if any
            order.adminNote?.let { note ->
                Text(
                    text = "Note: $note",
                    fontSize = 10.sp,
                    color = GoldAmber
                )
            }

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // 1-Tap Approve & Complete
                Button(
                    onClick = onApprove,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GamingGreen,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(36.dp)
                        .testTag("admin_approve_${order.id}")
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Processing
                Button(
                    onClick = onMarkProcessing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DiamondCyan.copy(alpha = 0.2f),
                        contentColor = DiamondCyan
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, DiamondCyan.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("admin_process_${order.id}")
                ) {
                    Text(text = "Process", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Reject
                Button(
                    onClick = onRejectClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GamingRed.copy(alpha = 0.2f),
                        contentColor = GamingRed
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, GamingRed.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("admin_reject_${order.id}")
                ) {
                    Text(text = "Reject", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Delete
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("admin_delete_${order.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
