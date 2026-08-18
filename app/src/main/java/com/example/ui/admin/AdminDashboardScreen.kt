package com.example.ui.admin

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.KpiMetricCard
import com.example.ui.theme.BkashPink
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceCardElevated
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GamingGreen
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.RocketPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AdminScreenTab
import com.example.ui.viewmodel.TopupViewModel
import kotlin.math.roundToInt

@Composable
fun AdminDashboardScreen(
    viewModel: TopupViewModel,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.allOrders.collectAsStateWithLifecycle()
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val packages by viewModel.allPackages.collectAsStateWithLifecycle()
    val settings by viewModel.allSettings.collectAsStateWithLifecycle()

    val totalRevenue = orders.filter { it.status == "COMPLETED" }.sumOf { it.totalBdt }
    val pendingOrdersCount = orders.count { it.status == "PENDING" }
    val completedOrdersCount = orders.count { it.status == "COMPLETED" }
    val totalDiamondsDispatched = orders.filter { it.status == "COMPLETED" }.sumOf { it.diamondAmount }
    val currentRate = settings.find { it.key == "diamond_rate_per_100" }?.value ?: "70.0"

    val isStoreOpen = settings.find { it.key == "is_store_open" }?.value != "false"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // Admin Banner Header
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCardElevated),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, DiamondCyan.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = GamingGreen.copy(alpha = 0.2f),
                                shape = CircleShape,
                                modifier = Modifier.size(8.dp)
                            ) {}
                            Text(
                                text = "ADMIN CONTROL PANEL",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = DiamondCyan
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Topup Hunt Manager",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )

                        Text(
                            text = "Rate control, order approvals & user management",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }

                    Button(
                        onClick = { viewModel.lockAdmin() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2C384F),
                            contentColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("lock_admin_button")
                    ) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Lock", fontSize = 11.sp)
                    }
                }
            }
        }

        // KPI Metric Cards Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiMetricCard(
                    title = "Total Revenue",
                    value = "৳${totalRevenue.roundToInt()}",
                    subtitle = "From completed orders",
                    icon = Icons.Default.AttachMoney,
                    accentColor = GamingGreen,
                    modifier = Modifier.weight(1f)
                )

                KpiMetricCard(
                    title = "Pending Orders",
                    value = "$pendingOrdersCount",
                    subtitle = if (pendingOrdersCount > 0) "Needs immediate action" else "All orders clear",
                    icon = Icons.Default.HourglassEmpty,
                    accentColor = if (pendingOrdersCount > 0) GoldAmber else GamingGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiMetricCard(
                    title = "Diamonds Dispatched",
                    value = "$totalDiamondsDispatched 💎",
                    subtitle = "$completedOrdersCount successful topups",
                    icon = Icons.Default.Diamond,
                    accentColor = DiamondCyan,
                    modifier = Modifier.weight(1f)
                )

                KpiMetricCard(
                    title = "Active Rate",
                    value = "৳$currentRate",
                    subtitle = "per 100 Diamonds",
                    icon = Icons.Default.PriceChange,
                    accentColor = BkashPink,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Store Status Toggle
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = if (isStoreOpen) GamingGreen.copy(alpha = 0.2f) else GoldAmber.copy(alpha = 0.2f),
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Store,
                                    contentDescription = null,
                                    tint = if (isStoreOpen) GamingGreen else GoldAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = if (isStoreOpen) "Store is OPEN (Taking Orders)" else "Store is PAUSED (Maintenance)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = if (isStoreOpen) "24/7 automated delivery active" else "Users will see maintenance alert",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Switch(
                        checked = isStoreOpen,
                        onCheckedChange = { viewModel.updateSetting("is_store_open", it.toString()) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = GamingGreen,
                            checkedTrackColor = GamingGreen.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.testTag("store_open_switch")
                    )
                }
            }
        }

        // Quick Navigation Buttons
        item {
            Text(
                text = "Quick Management Tools",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AdminQuickNavTile(
                    title = "Pending & Live Orders",
                    subtitle = "$pendingOrdersCount pending verification",
                    badge = if (pendingOrdersCount > 0) "$pendingOrdersCount NEW" else null,
                    badgeColor = GoldAmber,
                    icon = Icons.Default.Receipt,
                    onClick = { viewModel.setAdminTab(AdminScreenTab.ORDERS) }
                )

                AdminQuickNavTile(
                    title = "Diamond Rate & Packages",
                    subtitle = "Current rate: ৳$currentRate/100💎 • ${packages.size} packages",
                    icon = Icons.Default.PriceChange,
                    onClick = { viewModel.setAdminTab(AdminScreenTab.RATES) }
                )

                AdminQuickNavTile(
                    title = "bKash & Nagad Gateways",
                    subtitle = "Configure merchant/personal numbers",
                    icon = Icons.Default.CreditCard,
                    onClick = { viewModel.setAdminTab(AdminScreenTab.GATEWAYS) }
                )

                AdminQuickNavTile(
                    title = "User & Player Management",
                    subtitle = "${users.size} registered Free Fire players",
                    icon = Icons.Default.People,
                    onClick = { viewModel.setAdminTab(AdminScreenTab.USERS) }
                )

                AdminQuickNavTile(
                    title = "Notice Board & Announcements",
                    subtitle = "Marquee ticker & flash offers",
                    icon = Icons.Default.Campaign,
                    onClick = { viewModel.setAdminTab(AdminScreenTab.NOTICES) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun AdminQuickNavTile(
    title: String,
    subtitle: String,
    badge: String? = null,
    badgeColor: Color = DiamondCyan,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, DarkBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("admin_nav_${title.lowercase().replace(" ", "_")}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = DiamondCyan.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = DiamondCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        badge?.let {
                            Surface(
                                color = badgeColor.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = it,
                                    color = badgeColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            Text(
                text = "Manage →",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DiamondCyan
            )
        }
    }
}
