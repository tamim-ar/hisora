package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardOptions
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import com.example.ui.components.HisoraIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import com.example.data.model.ExpenseCategory
import com.example.data.model.IncomeSource
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentMethodType
import com.example.data.model.SUPPORTED_CURRENCIES
import com.example.data.model.ThemePreference
import com.example.ui.viewmodel.HisoraAppData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    appData: HisoraAppData,
    onSaveProfilePreferences: (
        displayName: String,
        currencyCode: String,
        currencySymbol: String,
        themePreference: ThemePreference,
        budgetAlertPercent: Long,
        autoProcessRecurring: Boolean,
        weekStartDay: Long
    ) -> Unit,
    onSaveSource: (String?, String, String, String, Boolean, Boolean, Long) -> Unit,
    onSetSourceStatus: (String, Boolean, Boolean) -> Unit,
    onDeleteSource: (String) -> Unit,
    onReassignDeleteSource: (String, IncomeSource) -> Unit,
    onSaveCategory: (String?, String, String, String, Boolean, Long) -> Unit,
    onSetCategoryStatus: (String, Boolean, Boolean) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onReassignDeleteCategory: (String, ExpenseCategory) -> Unit,
    onSaveMethod: (String?, String, PaymentMethodType, String, String, Boolean, Long) -> Unit,
    onSetMethodStatus: (String, Boolean, Boolean) -> Unit,
    onDeleteMethod: (String) -> Unit,
    onReassignDeleteMethod: (String, PaymentMethod) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = appData.profile
    val displayName = profile?.displayName ?: "Hisora User"
    val email = profile?.email ?: ""
    val currencyCode = profile?.currencyCode ?: "USD"
    val currencySymbol = profile?.currencySymbol ?: "$"
    val themePref = profile?.parsedTheme ?: ThemePreference.SYSTEM
    val alertPercent = profile?.budgetAlertPercent ?: 80L
    val autoProcess = profile?.autoProcessRecurring ?: true
    val weekStartDay = profile?.weekStartDay ?: 1L

    var activeTaxonomy by remember { mutableStateOf<TaxonomyKind?>(null) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showProfileEditDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val photoUrl = profile?.photoUrl
                    var avatarBitmap by remember(photoUrl) { mutableStateOf<ImageBitmap?>(null) }
                    LaunchedEffect(photoUrl) {
                        avatarBitmap = if (!photoUrl.isNullOrBlank()) {
                            withContext(Dispatchers.IO) {
                                runCatching {
                                    val conn = (URL(photoUrl).openConnection() as HttpURLConnection).apply {
                                        connectTimeout = 5000
                                        readTimeout = 5000
                                        instanceFollowRedirects = true
                                    }
                                    try {
                                        conn.inputStream.use { stream ->
                                            BitmapFactory.decodeStream(stream)?.asImageBitmap()
                                        }
                                    } finally {
                                        conn.disconnect()
                                    }
                                }.getOrNull()
                            }
                        } else {
                            null
                        }
                    }

                    if (avatarBitmap != null) {
                        Image(
                            bitmap = avatarBitmap!!,
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayName.firstOrNull()?.uppercase() ?: "H",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (email.isNotBlank()) {
                            Text(email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    IconButton(onClick = { showProfileEditDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit profile")
                    }
                }
            }
        }

        item {
            Text("Financial Structure", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    SettingsNavRow(
                        icon = HisoraIcons.AccountBalance,
                        title = "Income Sources",
                        subtitle = "${appData.incomeSources.count { it.active && !it.archived }} active • ${appData.incomeSources.size} total",
                        onClick = { activeTaxonomy = TaxonomyKind.INCOME_SOURCES },
                        testTag = "manage_income_sources_row"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsNavRow(
                        icon = HisoraIcons.Category,
                        title = "Expense Categories",
                        subtitle = "${appData.expenseCategories.count { it.active && !it.archived }} active • ${appData.expenseCategories.size} total",
                        onClick = { activeTaxonomy = TaxonomyKind.EXPENSE_CATEGORIES },
                        testTag = "manage_expense_categories_row"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsNavRow(
                        icon = HisoraIcons.CreditCard,
                        title = "Payment Methods",
                        subtitle = "${appData.paymentMethods.count { it.active && !it.archived }} active • ${appData.paymentMethods.size} total",
                        onClick = { activeTaxonomy = TaxonomyKind.PAYMENT_METHODS },
                        testTag = "manage_payment_methods_row"
                    )
                }
            }
        }

        item {
            Text("Preferences", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SettingsNavRow(
                        icon = HisoraIcons.CurrencyExchange,
                        title = "Currency",
                        subtitle = "$currencyCode ($currencySymbol)",
                        onClick = { showCurrencyDialog = true },
                        testTag = "currency_selector_row",
                        compactPadding = true
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(HisoraIcons.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Text("Appearance", style = MaterialTheme.typography.titleSmall)
                        }
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ThemePreference.entries.forEachIndexed { idx, pref ->
                                SegmentedButton(
                                    selected = themePref == pref,
                                    onClick = {
                                        onSaveProfilePreferences(
                                            displayName, currencyCode, currencySymbol, pref,
                                            alertPercent, autoProcess, weekStartDay
                                        )
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(idx, ThemePreference.entries.size)
                                ) {
                                    Text(pref.label)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(HisoraIcons.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Text("Calendar Week Start", style = MaterialTheme.typography.titleSmall)
                        }
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = weekStartDay == 1L,
                                onClick = {
                                    onSaveProfilePreferences(
                                        displayName, currencyCode, currencySymbol, themePref,
                                        alertPercent, autoProcess, 1L
                                    )
                                },
                                shape = SegmentedButtonDefaults.itemShape(0, 2)
                            ) { Text("Monday") }
                            SegmentedButton(
                                selected = weekStartDay == 7L,
                                onClick = {
                                    onSaveProfilePreferences(
                                        displayName, currencyCode, currencySymbol, themePref,
                                        alertPercent, autoProcess, 7L
                                    )
                                },
                                shape = SegmentedButtonDefaults.itemShape(1, 2)
                            ) { Text("Sunday") }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-post Recurring Items", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Automatically record due recurring schedules on launch",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = autoProcess,
                            onCheckedChange = { checked ->
                                onSaveProfilePreferences(
                                    displayName, currencyCode, currencySymbol, themePref,
                                    alertPercent, checked, weekStartDay
                                )
                            }
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(HisoraIcons.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Sign Out")
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (activeTaxonomy != null) {
        TaxonomyManagerSheet(
            kind = activeTaxonomy!!,
            incomeSources = appData.incomeSources,
            expenseCategories = appData.expenseCategories,
            paymentMethods = appData.paymentMethods,
            transactions = appData.transactions,
            onSaveSource = onSaveSource,
            onSetSourceStatus = onSetSourceStatus,
            onDeleteSource = onDeleteSource,
            onReassignDeleteSource = onReassignDeleteSource,
            onSaveCategory = onSaveCategory,
            onSetCategoryStatus = onSetCategoryStatus,
            onDeleteCategory = onDeleteCategory,
            onReassignDeleteCategory = onReassignDeleteCategory,
            onSaveMethod = onSaveMethod,
            onSetMethodStatus = onSetMethodStatus,
            onDeleteMethod = onDeleteMethod,
            onReassignDeleteMethod = onReassignDeleteMethod,
            onDismiss = { activeTaxonomy = null }
        )
    }

    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text("Select Currency") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(SUPPORTED_CURRENCIES.size) { idx ->
                        val opt = SUPPORTED_CURRENCIES[idx]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSaveProfilePreferences(
                                        displayName, opt.code, opt.symbol, themePref,
                                        alertPercent, autoProcess, weekStartDay
                                    )
                                    showCurrencyDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = currencyCode == opt.code,
                                onClick = {
                                    onSaveProfilePreferences(
                                        displayName, opt.code, opt.symbol, themePref,
                                        alertPercent, autoProcess, weekStartDay
                                    )
                                    showCurrencyDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(opt.label, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyDialog = false }) { Text("Close") }
            }
        )
    }

    if (showProfileEditDialog) {
        var nameInput by remember { mutableStateOf(displayName) }
        var alertInput by remember { mutableStateOf(alertPercent.toString()) }
        AlertDialog(
            onDismissRequest = { showProfileEditDialog = false },
            title = { Text("Edit Profile & Alert Threshold") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 80) nameInput = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = alertInput,
                        onValueChange = { alertInput = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Default Budget Alert (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = nameInput.trim().isNotEmpty(),
                    onClick = {
                        val threshold = (alertInput.toLongOrNull() ?: 80L).coerceIn(10L, 100L)
                        onSaveProfilePreferences(
                            nameInput, currencyCode, currencySymbol, themePref,
                            threshold, autoProcess, weekStartDay
                        )
                        showProfileEditDialog = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showProfileEditDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    compactPadding: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = if (compactPadding) 0.dp else 16.dp, vertical = if (compactPadding) 4.dp else 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
