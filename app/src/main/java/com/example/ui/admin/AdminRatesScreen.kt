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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DiamondPackageEntity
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
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun AdminRatesScreen(
    viewModel: TopupViewModel,
    modifier: Modifier = Modifier
) {
    val packages by viewModel.allPackages.collectAsStateWithLifecycle()
    val newRateInput by viewModel.newRateInput.collectAsStateWithLifecycle()

    var editingPackage by remember { mutableStateOf<DiamondPackageEntity?>(null) }
    var isAddingNewPackage by remember { mutableStateOf(false) }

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
                        text = "Diamond Rates & Packages",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(
                        text = "Change BDT prices and create new topup tiers",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                Button(
                    onClick = { isAddingNewPackage = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DiamondCyan,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("add_package_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Add Pack", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Global Diamond Multiplier Card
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = DiamondCyan.copy(alpha = 0.2f),
                            shape = CircleShape,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.PriceChange,
                                    contentDescription = null,
                                    tint = DiamondCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "Global Diamond Rate Multiplier",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Auto-recalculate prices for all standard UID topups",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newRateInput,
                            onValueChange = { viewModel.setNewRateInput(it) },
                            label = { Text("Rate (BDT per 100 Diamonds)") },
                            placeholder = { Text("e.g. 70.0") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DiamondCyan,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("diamond_rate_input")
                        )

                        Button(
                            onClick = { viewModel.applyDiamondRate() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DiamondCyan,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("apply_rate_button")
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Apply", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Quick rate presets
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Presets:", fontSize = 11.sp, color = TextMuted)
                        listOf("68.0", "70.0", "75.0", "80.0").forEach { preset ->
                            Surface(
                                color = DarkSurfaceCard,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, DarkBorder),
                                modifier = Modifier
                                    .clickable { viewModel.setNewRateInput(preset) }
                                    .testTag("rate_preset_$preset")
                            ) {
                                Text(
                                    text = "৳$preset",
                                    color = DiamondCyan,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Packages List
        item {
            Text(
                text = "Store Packages (${packages.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        items(packages, key = { it.id }) { pkg ->
            AdminPackageItemCard(
                pkg = pkg,
                onEdit = { editingPackage = pkg },
                onToggleAvailable = { isAvail ->
                    viewModel.updatePackage(pkg.copy(isAvailable = isAvail))
                },
                onDelete = {
                    viewModel.deletePackage(pkg.id)
                }
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Edit / Add Package Dialog
    if (editingPackage != null || isAddingNewPackage) {
        val targetPkg = editingPackage ?: DiamondPackageEntity(
            id = "pkg_" + Random.nextInt(1000, 9999),
            title = "New Diamond Pack",
            category = "UID Topup",
            diamondCount = 500,
            bonusDiamonds = 0,
            originalPriceBdt = 400.0,
            priceBdt = 350.0,
            isPopular = false,
            isAvailable = true,
            iconType = "diamonds",
            sortOrder = packages.size + 1
        )

        PackageEditorDialog(
            initialPackage = targetPkg,
            isNew = isAddingNewPackage,
            onSave = { updatedPkg ->
                if (isAddingNewPackage) {
                    viewModel.savePackage(updatedPkg)
                } else {
                    viewModel.updatePackage(updatedPkg)
                }
                editingPackage = null
                isAddingNewPackage = false
            },
            onDismiss = {
                editingPackage = null
                isAddingNewPackage = false
            }
        )
    }
}

@Composable
fun AdminPackageItemCard(
    pkg: DiamondPackageEntity,
    onEdit: () -> Unit,
    onToggleAvailable: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (pkg.isAvailable) DarkSurfaceCard else Color(0xFF151922)
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, DarkBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_pkg_${pkg.id}")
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
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = DiamondCyan.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Diamond,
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
                            text = pkg.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (pkg.isAvailable) TextPrimary else TextMuted
                        )
                        if (pkg.isPopular) {
                            Surface(
                                color = BkashPink.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "POPULAR",
                                    color = BkashPink,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "${pkg.diamondCount} 💎 (+${pkg.bonusDiamonds} Bonus) • ${pkg.category}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )

                    Text(
                        text = "Price: ৳${pkg.priceBdt.roundToInt()} (Old: ৳${pkg.originalPriceBdt.roundToInt()})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DiamondCyan
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Switch(
                    checked = pkg.isAvailable,
                    onCheckedChange = { onToggleAvailable(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = GamingGreen,
                        checkedTrackColor = GamingGreen.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.testTag("switch_pkg_avail_${pkg.id}")
                )

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("edit_pkg_${pkg.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = DiamondCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("delete_pkg_${pkg.id}")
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

@Composable
fun PackageEditorDialog(
    initialPackage: DiamondPackageEntity,
    isNew: Boolean,
    onSave: (DiamondPackageEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(initialPackage.title) }
    var category by remember { mutableStateOf(initialPackage.category) }
    var diamondCountStr by remember { mutableStateOf(initialPackage.diamondCount.toString()) }
    var bonusStr by remember { mutableStateOf(initialPackage.bonusDiamonds.toString()) }
    var priceStr by remember { mutableStateOf(initialPackage.priceBdt.roundToInt().toString()) }
    var isPopular by remember { mutableStateOf(initialPackage.isPopular) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceCardElevated,
        title = {
            Text(
                text = if (isNew) "Add New Package" else "Edit Package",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Package Name") },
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
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (UID Topup, Membership, Special Pass)") },
                    singleLine = true,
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = diamondCountStr,
                        onValueChange = { diamondCountStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Diamonds") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DiamondCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = bonusStr,
                        onValueChange = { bonusStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Bonus 💎") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DiamondCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it.filter { c -> c.isDigit() } },
                    label = { Text("Price in BDT (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                    Text(text = "Mark as Popular Badge", fontSize = 13.sp, color = TextPrimary)
                    Switch(
                        checked = isPopular,
                        onCheckedChange = { isPopular = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = BkashPink)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceStr.toDoubleOrNull() ?: initialPackage.priceBdt
                    val diamonds = diamondCountStr.toIntOrNull() ?: initialPackage.diamondCount
                    val bonus = bonusStr.toIntOrNull() ?: initialPackage.bonusDiamonds
                    val updated = initialPackage.copy(
                        title = title.ifBlank { "${diamonds} Diamonds" },
                        category = category.ifBlank { "UID Topup" },
                        diamondCount = diamonds,
                        bonusDiamonds = bonus,
                        priceBdt = price,
                        originalPriceBdt = (price * 1.18).roundToInt().toDouble(),
                        isPopular = isPopular
                    )
                    onSave(updated)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DiamondCyan,
                    contentColor = Color.Black
                )
            ) {
                Text(text = "Save Package", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = TextSecondary)
            }
        }
    )
}
