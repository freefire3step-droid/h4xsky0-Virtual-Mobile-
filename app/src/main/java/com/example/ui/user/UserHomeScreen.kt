package com.example.ui.user

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.DiamondPackageEntity
import com.example.data.model.PaymentMethodEntity
import com.example.ui.components.AnnouncementMarquee
import com.example.ui.components.CopyableInfoCard
import com.example.ui.components.PaymentMethodBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BkashPinkLight
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurfaceCard
import com.example.ui.theme.DarkSurfaceCardElevated
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.GamingGreen
import com.example.ui.theme.GamingRed
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldYellow
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.RocketPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TopupViewModel
import com.example.ui.viewmodel.UserScreenTab
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserHomeScreen(
    viewModel: TopupViewModel,
    onNavigateToTracker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val packages by viewModel.activePackages.collectAsStateWithLifecycle()
    val paymentMethods by viewModel.activePaymentMethods.collectAsStateWithLifecycle()
    val checkoutState by viewModel.checkoutState.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val settings by viewModel.allSettings.collectAsStateWithLifecycle()

    val marqueeText = settings.find { it.key == "notice_marquee" }?.value
        ?: "⚡ Topup Hunt: Fast Free Fire Diamond Topup in 2-5 minutes via bKash, Nagad & Rocket! 24/7 Delivery Active!"
    val currentRate = (settings.find { it.key == "diamond_rate_per_100" }?.value?.toDoubleOrNull()) ?: 70.0

    val categories = listOf("All", "UID Topup", "Membership", "Special Pass", "Custom Pack")

    val filteredPackages = remember(packages, selectedCategory) {
        if (selectedCategory == "All") packages
        else packages.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // Hero Banner
            HeroStoreBanner()
        }

        item {
            // Live Marquee Ticker
            AnnouncementMarquee(text = marqueeText)
        }

        // --- STEP 1: PLAYER UID ---
        item {
            StepSectionHeader(
                stepNumber = "1",
                title = "Enter Free Fire Player UID",
                subtitle = "Make sure to enter the correct 8-10 digit Player ID"
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (checkoutState.playerUid.length >= 8) DiamondCyan.copy(alpha = 0.6f) else DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = checkoutState.playerUid,
                            onValueChange = { viewModel.updatePlayerUid(it) },
                            label = { Text("Player UID (e.g. 294819051)") },
                            placeholder = { Text("Enter 8-10 digit UID") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = DiamondCyan
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        clipboardManager.getText()?.text?.let { clipText ->
                                            viewModel.updatePlayerUid(clipText.trim())
                                            Toast.makeText(context, "Pasted from clipboard", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.testTag("paste_uid_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentPaste,
                                        contentDescription = "Paste",
                                        tint = TextSecondary
                                    )
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DiamondCyan,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedLabelColor = DiamondCyan,
                                unfocusedLabelColor = TextSecondary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("player_uid_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Quick demo buttons for testing
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Sample UIDs:",
                                fontSize = 11.sp,
                                color = TextMuted,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                            listOf("294819051", "583920194").forEach { sampleUid ->
                                Surface(
                                    color = DarkSurfaceCardElevated,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, DarkBorder),
                                    modifier = Modifier
                                        .clickable { viewModel.updatePlayerUid(sampleUid) }
                                        .testTag("sample_uid_$sampleUid")
                                ) {
                                    Text(
                                        text = sampleUid,
                                        color = DiamondCyan,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        // Server region badge
                        Surface(
                            color = GamingGreen.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, GamingGreen.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "🇧🇩 BD Server",
                                color = GamingGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- STEP 2: SELECT PACKAGE ---
        item {
            StepSectionHeader(
                stepNumber = "2",
                title = "Select Diamond / Pass Package",
                subtitle = "Choose standard topup, membership, or calculate custom diamonds"
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Category Chips
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setSelectedCategory(category) },
                        label = {
                            Text(
                                text = category,
                                fontSize = 12.sp,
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
                        modifier = Modifier.testTag("category_chip_${category.lowercase().replace(" ", "_")}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Custom diamond slider if selected
            if (selectedCategory == "Custom Pack") {
                CustomDiamondCalculatorCard(
                    currentRate = currentRate,
                    selectedCount = checkoutState.customDiamondCount,
                    onCountChanged = { viewModel.selectCustomDiamondAmount(it, currentRate) }
                )
            }
        }

        // Packages Grid
        if (selectedCategory != "Custom Pack") {
            items(filteredPackages) { pkg ->
                val isSelected = checkoutState.selectedPackage?.id == pkg.id && !checkoutState.isCustomAmount
                DiamondPackageCard(
                    pkg = pkg,
                    isSelected = isSelected,
                    onSelect = { viewModel.selectPackage(pkg) }
                )
            }
        }

        // --- STEP 3: SELECT PAYMENT METHOD ---
        item {
            StepSectionHeader(
                stepNumber = "3",
                title = "Select Payment Gateway",
                subtitle = "Instant automated verification with bKash, Nagad & Rocket"
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                paymentMethods.forEach { method ->
                    val isSelected = checkoutState.selectedPaymentMethod?.id == method.id
                    val brandColor = when (method.type.lowercase()) {
                        "bkash" -> BkashPink
                        "nagad" -> NagadOrange
                        "rocket" -> RocketPurple
                        else -> DiamondCyan
                    }

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) brandColor.copy(alpha = 0.15f) else DarkSurfaceCard
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) brandColor else DarkBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.selectPaymentMethod(method) }
                            .testTag("payment_method_${method.type.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(brandColor.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = method.type.take(1),
                                    color = brandColor,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = method.type,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) brandColor else TextPrimary
                            )

                            Text(
                                text = "Personal",
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            // Payment Instructions & Account Info Card
            checkoutState.selectedPaymentMethod?.let { selectedMethod ->
                Spacer(modifier = Modifier.height(12.dp))
                PaymentInstructionDetailCard(
                    method = selectedMethod,
                    amountToPay = checkoutState.selectedPackage?.priceBdt ?: 0.0
                )
            }
        }

        // --- STEP 4: TRANSACTION ID & SENDER PHONE ---
        item {
            StepSectionHeader(
                stepNumber = "4",
                title = "Payment Confirmation (TrxID)",
                subtitle = "Enter your sender mobile number and Transaction ID from SMS"
            )

            Spacer(modifier = Modifier.height(8.dp))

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
                    OutlinedTextField(
                        value = checkoutState.senderPhoneNumber,
                        onValueChange = { viewModel.updateSenderPhoneNumber(it) },
                        label = { Text("Sender Mobile Number (bKash/Nagad)") },
                        placeholder = { Text("e.g. 01711223344") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DiamondCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = DiamondCyan,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sender_phone_input")
                    )

                    OutlinedTextField(
                        value = checkoutState.transactionId,
                        onValueChange = { viewModel.updateTransactionId(it) },
                        label = { Text("Transaction ID (TrxID)") },
                        placeholder = { Text("e.g. BK8940182H") },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    clipboardManager.getText()?.text?.let { clip ->
                                        viewModel.updateTransactionId(clip.trim().uppercase())
                                        Toast.makeText(context, "TrxID Pasted", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.testTag("paste_trxid_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentPaste,
                                    contentDescription = "Paste",
                                    tint = TextSecondary
                                )
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DiamondCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = DiamondCyan,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trxid_input")
                    )

                    // Error Message display if any
                    checkoutState.errorMessage?.let { err ->
                        Surface(
                            color = GamingRed.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, GamingRed.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = GamingRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = err,
                                    color = GamingRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Final Submit Button
                    val selectedPkg = checkoutState.selectedPackage
                    val btnPriceText = if (selectedPkg != null) "৳${selectedPkg.priceBdt.roundToInt()}" else ""

                    Button(
                        onClick = { viewModel.openCheckoutConfirmation() },
                        enabled = !checkoutState.isSubmitting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DiamondCyan,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("order_submit_button")
                    ) {
                        if (checkoutState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.Black,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (btnPriceText.isNotEmpty()) "Order Topup Now ($btnPriceText)" else "Order Topup Now",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            // Safety & Guarantee Footer
            StoreTrustFooter()
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // --- DIALOGS ---
    if (checkoutState.showCheckoutConfirm) {
        CheckoutConfirmationDialog(
            state = checkoutState,
            onConfirm = { viewModel.submitOrder() },
            onDismiss = { viewModel.closeCheckoutConfirmation() }
        )
    }

    if (checkoutState.showSuccessDialog && checkoutState.lastPlacedOrder != null) {
        OrderSuccessDialog(
            order = checkoutState.lastPlacedOrder!!,
            onTrackOrder = {
                viewModel.dismissSuccessDialog()
                onNavigateToTracker()
            },
            onDismiss = { viewModel.dismissSuccessDialog() }
        )
    }
}

@Composable
fun HeroStoreBanner() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DiamondCyan.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0F2B48),
                            Color(0xFF0B172E),
                            Color(0xFF070B14)
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = BkashPink.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, BkashPink.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "⚡ INSTANT UID TOPUP BY BKASH",
                            color = BkashPinkLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Topup Hunt",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                        letterSpacing = 0.5.sp
                    )

                    Text(
                        text = "100% Ban-Safe • Fast Free Fire Diamonds",
                        fontSize = 12.sp,
                        color = DiamondCyan,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = GamingGreen.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "⏱️ 2-5 Mins Delivery",
                                fontSize = 10.sp,
                                color = GamingGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Surface(
                            color = GoldAmber.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "🛡️ Official Server",
                                fontSize = 10.sp,
                                color = GoldAmber,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Decorative Diamond Badge Logo
                Surface(
                    color = DiamondCyan.copy(alpha = 0.15f),
                    shape = CircleShape,
                    border = BorderStroke(2.dp, DiamondCyan),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Diamond,
                            contentDescription = "Diamond Logo",
                            tint = DiamondCyan,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepSectionHeader(
    stepNumber: String,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            color = DiamondCyan,
            shape = CircleShape,
            modifier = Modifier.size(26.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stepNumber,
                    color = Color.Black,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Column {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun DiamondPackageCard(
    pkg: DiamondPackageEntity,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF0E253F) else DarkSurfaceCard
        ),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) DiamondCyan else DarkBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .testTag("package_card_${pkg.id}")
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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = if (isSelected) DiamondCyan.copy(alpha = 0.2f) else DarkSurfaceCardElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isSelected) DiamondCyan else DarkBorder),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        val icon = when (pkg.iconType) {
                            "weekly", "monthly" -> Icons.Default.Star
                            "levelup" -> Icons.Default.EmojiEvents
                            else -> Icons.Default.Diamond
                        }
                        val tint = if (pkg.iconType == "weekly" || pkg.iconType == "monthly") GoldYellow else DiamondCyan
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = pkg.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        if (pkg.isPopular) {
                            Surface(
                                color = BkashPink.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "🔥 POPULAR",
                                    color = BkashPinkLight,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }

                    if (pkg.bonusDiamonds > 0) {
                        Text(
                            text = "+${pkg.bonusDiamonds} Free Bonus Diamonds",
                            fontSize = 11.sp,
                            color = GamingGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = pkg.category,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "৳${pkg.priceBdt.roundToInt()}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isSelected) DiamondCyan else TextPrimary
                )

                if (pkg.originalPriceBdt > pkg.priceBdt) {
                    Text(
                        text = "৳${pkg.originalPriceBdt.roundToInt()}",
                        fontSize = 11.sp,
                        color = TextMuted,
                        textDecoration = TextDecoration.LineThrough
                    )
                }
            }
        }
    }
}

@Composable
fun CustomDiamondCalculatorCard(
    currentRate: Double,
    selectedCount: Int,
    onCountChanged: (Int) -> Unit
) {
    var sliderValue by remember { mutableFloatStateOf(selectedCount.toFloat()) }
    val calculatedBdt = ((sliderValue / 100.0) * currentRate).roundToInt()

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DiamondCyan.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Custom Diamond Amount",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Rate: ৳${currentRate.roundToInt()} per 100 Diamonds",
                        fontSize = 11.sp,
                        color = DiamondCyan
                    )
                }

                Surface(
                    color = DiamondCyan.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, DiamondCyan)
                ) {
                    Text(
                        text = "${sliderValue.roundToInt()} 💎 = ৳$calculatedBdt",
                        color = DiamondCyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Slider(
                value = sliderValue,
                onValueChange = {
                    sliderValue = it
                    onCountChanged(it.roundToInt())
                },
                valueRange = 50f..5000f,
                steps = 98,
                colors = SliderDefaults.colors(
                    thumbColor = DiamondCyan,
                    activeTrackColor = DiamondCyan,
                    inactiveTrackColor = DarkBorder
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "50 💎", fontSize = 10.sp, color = TextMuted)
                Text(text = "2500 💎", fontSize = 10.sp, color = TextMuted)
                Text(text = "5000 💎", fontSize = 10.sp, color = TextMuted)
            }
        }
    }
}

@Composable
fun PaymentInstructionDetailCard(
    method: PaymentMethodEntity,
    amountToPay: Double
) {
    val brandColor = when (method.type.lowercase()) {
        "bkash" -> BkashPink
        "nagad" -> NagadOrange
        "rocket" -> RocketPurple
        else -> DiamondCyan
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurfaceCardElevated),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, brandColor.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = brandColor.copy(alpha = 0.2f),
                    shape = CircleShape,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = brandColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = "${method.type} Payment Details",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = brandColor
                )
            }

            // Copyable number
            CopyableInfoCard(
                title = "${method.type} ${method.accountType} Number",
                value = method.number,
                badgeText = "1-Tap Copy",
                subtitle = "Send Money of ৳${amountToPay.roundToInt()} to this number"
            )

            // Step-by-step instructions
            Surface(
                color = DarkBackground,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = method.instructionText,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
fun StoreTrustFooter() {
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = GamingGreen,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Topup Hunt 100% Trust & Guarantee",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Text(
                text = "• Official Garena Bangladesh partner API delivery\n• Never requires your game password (Only UID needed)\n• Instant verification via bKash & Nagad automated system\n• 24/7 Live WhatsApp customer assistance",
                fontSize = 11.sp,
                color = TextSecondary,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
fun CheckoutConfirmationDialog(
    state: com.example.ui.viewmodel.UserCheckoutState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val pkg = state.selectedPackage ?: return

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceCardElevated,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingBag,
                    contentDescription = null,
                    tint = DiamondCyan
                )
                Text(
                    text = "Confirm Topup Order",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Please verify your Free Fire details before proceeding with diamond delivery.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                HorizontalDivider(color = DarkBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Player UID:", fontSize = 12.sp, color = TextMuted)
                    Text(
                        text = state.playerUid,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = DiamondCyan
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Package:", fontSize = 12.sp, color = TextMuted)
                    Text(
                        text = "${pkg.title} (${pkg.diamondCount + pkg.bonusDiamonds} 💎)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Payment Gateway:", fontSize = 12.sp, color = TextMuted)
                    Text(
                        text = state.selectedPaymentMethod?.type ?: "bKash",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BkashPinkLight
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Sender Number:", fontSize = 12.sp, color = TextMuted)
                    Text(
                        text = state.senderPhoneNumber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "TrxID:", fontSize = 12.sp, color = TextMuted)
                    Text(
                        text = state.transactionId,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = GoldAmber
                    )
                }

                HorizontalDivider(color = DarkBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Total Payable BDT:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(
                        text = "৳${pkg.priceBdt.roundToInt()}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DiamondCyan
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DiamondCyan,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("confirm_order_dialog_button")
            ) {
                Text(text = "Confirm & Submit", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun OrderSuccessDialog(
    order: com.example.data.model.TopupOrderEntity,
    onTrackOrder: () -> Unit,
    onDismiss: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceCardElevated,
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = GamingGreen.copy(alpha = 0.2f),
                    shape = CircleShape,
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success",
                            tint = GamingGreen,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Order Received!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Your order has been submitted successfully to Topup Hunt servers. Diamonds will be injected into your Free Fire account in 2-5 minutes.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Surface(
                    color = DarkBackground,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Order ID:", fontSize = 11.sp, color = TextMuted)
                            Text(
                                text = order.id,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = DiamondCyan
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Player UID:", fontSize = 11.sp, color = TextMuted)
                            Text(
                                text = order.playerUid,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = TextPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Package:", fontSize = 11.sp, color = TextMuted)
                            Text(
                                text = "${order.packageName} (৳${order.totalBdt.roundToInt()})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Status:", fontSize = 11.sp, color = TextMuted)
                            StatusBadge(status = order.status)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onTrackOrder,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DiamondCyan,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("track_order_now_button")
            ) {
                Text(text = "Track Order Live", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Close", color = TextSecondary)
            }
        }
    )
}
