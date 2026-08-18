package com.example

import android.app.Application
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.admin.AdminDashboardScreen
import com.example.ui.admin.AdminGatewaysScreen
import com.example.ui.admin.AdminNoticeScreen
import com.example.ui.admin.AdminOrdersScreen
import com.example.ui.admin.AdminRatesScreen
import com.example.ui.admin.AdminUsersScreen
import com.example.ui.theme.BkashPink
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceCardElevated
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GamingGreen
import com.example.ui.theme.GamingRed
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.user.NoticeBoardScreen
import com.example.ui.user.OrderTrackerScreen
import com.example.ui.user.UserHomeScreen
import com.example.ui.viewmodel.AdminScreenTab
import com.example.ui.viewmodel.AppViewMode
import com.example.ui.viewmodel.TopupViewModel
import com.example.ui.viewmodel.UserScreenTab
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val viewModel: TopupViewModel = viewModel()
                TopupHuntApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopupHuntApp(viewModel: TopupViewModel) {
    val context = LocalContext.current
    val currentMode by viewModel.currentMode.collectAsStateWithLifecycle()
    val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsStateWithLifecycle()
    val userTab by viewModel.userTab.collectAsStateWithLifecycle()
    val adminTab by viewModel.adminTab.collectAsStateWithLifecycle()
    val orders by viewModel.allOrders.collectAsStateWithLifecycle()

    val showAdminPinDialog by viewModel.showAdminPinDialog.collectAsStateWithLifecycle()
    val adminPinInput by viewModel.adminPinInput.collectAsStateWithLifecycle()
    val adminPinError by viewModel.adminPinError.collectAsStateWithLifecycle()

    val pendingOrdersCount = orders.count { it.status == "PENDING" }

    // Toast listener
    LaunchedEffect(Unit) {
        viewModel.toastEvent.collectLatest { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkBackground,
        topBar = {
            TopupHuntTopAppBar(
                currentMode = currentMode,
                isAdminUnlocked = isAdminUnlocked,
                pendingOrdersCount = pendingOrdersCount,
                onSwitchMode = { targetMode ->
                    viewModel.switchMode(targetMode)
                }
            )
        },
        bottomBar = {
            if (currentMode == AppViewMode.USER) {
                UserBottomNavBar(
                    currentTab = userTab,
                    onTabSelected = { viewModel.setUserTab(it) }
                )
            } else {
                AdminBottomNavBar(
                    currentTab = adminTab,
                    pendingCount = pendingOrdersCount,
                    onTabSelected = { viewModel.setAdminTab(it) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBackground)
        ) {
            val screenKey = if (currentMode == AppViewMode.USER) "USER_${userTab.name}" else "ADMIN_${adminTab.name}"
            AnimatedContent(
                targetState = screenKey,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ScreenTransition"
            ) { target ->
                when {
                    target.startsWith("USER_") -> {
                        when (userTab) {
                            UserScreenTab.STORE -> UserHomeScreen(
                                viewModel = viewModel,
                                onNavigateToTracker = { viewModel.setUserTab(UserScreenTab.ORDERS) }
                            )
                            UserScreenTab.ORDERS -> OrderTrackerScreen(viewModel = viewModel)
                            UserScreenTab.NOTICES -> NoticeBoardScreen(viewModel = viewModel)
                        }
                    }
                    target.startsWith("ADMIN_") -> {
                        when (adminTab) {
                            AdminScreenTab.DASHBOARD -> AdminDashboardScreen(viewModel = viewModel)
                            AdminScreenTab.ORDERS -> AdminOrdersScreen(viewModel = viewModel)
                            AdminScreenTab.RATES -> AdminRatesScreen(viewModel = viewModel)
                            AdminScreenTab.GATEWAYS -> AdminGatewaysScreen(viewModel = viewModel)
                            AdminScreenTab.USERS -> AdminUsersScreen(viewModel = viewModel)
                            AdminScreenTab.NOTICES -> AdminNoticeScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }

    // Admin PIN Security Dialog
    if (showAdminPinDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.closeAdminPinDialog() },
            containerColor = DarkSurfaceCardElevated,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = DiamondCyan
                    )
                    Text(
                        text = "Admin Panel Authentication",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter Master PIN to access Topup Hunt admin dashboard, rates & order controls (Default PIN: 1234).",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    OutlinedTextField(
                        value = adminPinInput,
                        onValueChange = { viewModel.setAdminPinInput(it.filter { c -> c.isDigit() }) },
                        label = { Text("Enter 4-digit PIN") },
                        placeholder = { Text("1234") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DiamondCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pin_input")
                    )

                    adminPinError?.let { err ->
                        Text(
                            text = err,
                            color = GamingRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.verifyAdminPin() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DiamondCyan,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("submit_pin_button")
                ) {
                    Text(text = "Unlock Admin", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.closeAdminPinDialog() }) {
                    Text(text = "Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopupHuntTopAppBar(
    currentMode: AppViewMode,
    isAdminUnlocked: Boolean,
    pendingOrdersCount: Int,
    onSwitchMode: (AppViewMode) -> Unit
) {
    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = DarkSurfaceCardElevated
        ),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = DiamondCyan.copy(alpha = 0.2f),
                    shape = CircleShape,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Diamond,
                            contentDescription = null,
                            tint = DiamondCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = if (currentMode == AppViewMode.USER) "Topup Hunt • FF Diamonds" else "Topup Hunt • Admin Console",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
            }
        },
        actions = {
            // Mode Switch Button (User.html <-> Admin.html concept)
            Surface(
                color = if (currentMode == AppViewMode.ADMIN) DiamondCyan.copy(alpha = 0.2f) else DarkSurfaceCard,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    1.dp,
                    if (currentMode == AppViewMode.ADMIN) DiamondCyan else DarkBorder
                ),
                modifier = Modifier
                    .padding(end = 12.dp)
                    .clickable {
                        if (currentMode == AppViewMode.USER) {
                            onSwitchMode(AppViewMode.ADMIN)
                        } else {
                            onSwitchMode(AppViewMode.USER)
                        }
                    }
                    .testTag("mode_switch_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (currentMode == AppViewMode.ADMIN) Icons.Default.Storefront else Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = if (currentMode == AppViewMode.ADMIN) DiamondCyan else BkashPink,
                        modifier = Modifier.size(16.dp)
                    )

                    Text(
                        text = if (currentMode == AppViewMode.ADMIN) "User Store" else "Admin Panel",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (currentMode == AppViewMode.ADMIN) DiamondCyan else TextPrimary
                    )

                    if (currentMode == AppViewMode.USER && pendingOrdersCount > 0) {
                        Surface(
                            color = GoldAmber,
                            shape = CircleShape,
                            modifier = Modifier.size(8.dp)
                        ) {}
                    }
                }
            }
        }
    )
}

@Composable
fun UserBottomNavBar(
    currentTab: UserScreenTab,
    onTabSelected: (UserScreenTab) -> Unit
) {
    NavigationBar(
        containerColor = DarkSurfaceCardElevated,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = currentTab == UserScreenTab.STORE,
            onClick = { onTabSelected(UserScreenTab.STORE) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Diamond,
                    contentDescription = "Store",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = { Text(text = "Topup Store", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DiamondCyan,
                selectedTextColor = DiamondCyan,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = DiamondCyan.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_user_store")
        )

        NavigationBarItem(
            selected = currentTab == UserScreenTab.ORDERS,
            onClick = { onTabSelected(UserScreenTab.ORDERS) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Receipt,
                    contentDescription = "Track Orders",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = { Text(text = "Track Orders", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DiamondCyan,
                selectedTextColor = DiamondCyan,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = DiamondCyan.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_user_orders")
        )

        NavigationBarItem(
            selected = currentTab == UserScreenTab.NOTICES,
            onClick = { onTabSelected(UserScreenTab.NOTICES) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Notices & Help",
                    modifier = Modifier.size(22.dp)
                )
            },
            label = { Text(text = "Notices & FAQ", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DiamondCyan,
                selectedTextColor = DiamondCyan,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = DiamondCyan.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_user_notices")
        )
    }
}

@Composable
fun AdminBottomNavBar(
    currentTab: AdminScreenTab,
    pendingCount: Int,
    onTabSelected: (AdminScreenTab) -> Unit
) {
    NavigationBar(
        containerColor = DarkSurfaceCardElevated,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = currentTab == AdminScreenTab.DASHBOARD,
            onClick = { onTabSelected(AdminScreenTab.DASHBOARD) },
            icon = {
                Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Dashboard", modifier = Modifier.size(20.dp))
            },
            label = { Text(text = "Dashboard", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DiamondCyan,
                selectedTextColor = DiamondCyan,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = DiamondCyan.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_admin_dashboard")
        )

        NavigationBarItem(
            selected = currentTab == AdminScreenTab.ORDERS,
            onClick = { onTabSelected(AdminScreenTab.ORDERS) },
            icon = {
                if (pendingCount > 0) {
                    BadgedBox(badge = {
                        Badge(containerColor = GoldAmber) {
                            Text(text = "$pendingCount", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }) {
                        Icon(imageVector = Icons.Default.Receipt, contentDescription = "Orders", modifier = Modifier.size(20.dp))
                    }
                } else {
                    Icon(imageVector = Icons.Default.Receipt, contentDescription = "Orders", modifier = Modifier.size(20.dp))
                }
            },
            label = { Text(text = "Orders", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DiamondCyan,
                selectedTextColor = DiamondCyan,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = DiamondCyan.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_admin_orders")
        )

        NavigationBarItem(
            selected = currentTab == AdminScreenTab.RATES,
            onClick = { onTabSelected(AdminScreenTab.RATES) },
            icon = {
                Icon(imageVector = Icons.Default.PriceChange, contentDescription = "Rates", modifier = Modifier.size(20.dp))
            },
            label = { Text(text = "Rates", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DiamondCyan,
                selectedTextColor = DiamondCyan,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = DiamondCyan.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_admin_rates")
        )

        NavigationBarItem(
            selected = currentTab == AdminScreenTab.GATEWAYS,
            onClick = { onTabSelected(AdminScreenTab.GATEWAYS) },
            icon = {
                Icon(imageVector = Icons.Default.CreditCard, contentDescription = "Gateways", modifier = Modifier.size(20.dp))
            },
            label = { Text(text = "bKash/Nagad", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DiamondCyan,
                selectedTextColor = DiamondCyan,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = DiamondCyan.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_admin_gateways")
        )

        NavigationBarItem(
            selected = currentTab == AdminScreenTab.USERS,
            onClick = { onTabSelected(AdminScreenTab.USERS) },
            icon = {
                Icon(imageVector = Icons.Default.People, contentDescription = "Users", modifier = Modifier.size(20.dp))
            },
            label = { Text(text = "Users", fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = DiamondCyan,
                selectedTextColor = DiamondCyan,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
                indicatorColor = DiamondCyan.copy(alpha = 0.15f)
            ),
            modifier = Modifier.testTag("tab_admin_users")
        )
    }
}
