package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ExpenseCategory
import com.example.data.model.IncomeSource
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentMethodType
import com.example.data.model.TransactionRecord
import com.example.ui.components.CURATED_COLOR_HEXES
import com.example.ui.components.CURATED_ICON_KEYS
import com.example.ui.components.iconForKey
import com.example.ui.components.parseHexColor

enum class TaxonomyKind(val title: String) {
    INCOME_SOURCES("Income Sources"),
    EXPENSE_CATEGORIES("Expense Categories"),
    PAYMENT_METHODS("Payment Methods")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaxonomyManagerSheet(
    kind: TaxonomyKind,
    incomeSources: List<IncomeSource>,
    expenseCategories: List<ExpenseCategory>,
    paymentMethods: List<PaymentMethod>,
    transactions: List<TransactionRecord>,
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
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showEditDialog by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var editName by remember { mutableStateOf("") }
    var editIcon by remember { mutableStateOf("other") }
    var editColor by remember { mutableStateOf(CURATED_COLOR_HEXES.first()) }
    var editBaseEarnings by remember { mutableStateOf(false) }
    var editMethodType by remember { mutableStateOf(PaymentMethodType.OTHER) }
    var editActive by remember { mutableStateOf(true) }

    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    var pendingDeleteName by remember { mutableStateOf("") }
    var pendingDeleteTxCount by remember { mutableStateOf(0) }

    fun openCreate() {
        editingId = null
        editName = ""
        editIcon = when (kind) {
            TaxonomyKind.INCOME_SOURCES -> "salary"
            TaxonomyKind.EXPENSE_CATEGORIES -> "personal"
            TaxonomyKind.PAYMENT_METHODS -> "card"
        }
        editColor = CURATED_COLOR_HEXES.first()
        editBaseEarnings = false
        editMethodType = PaymentMethodType.OTHER
        editActive = true
        showEditDialog = true
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(kind.title, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Add, rename, toggle active, archive, or reassign",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = { openCreate() }, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (kind) {
                    TaxonomyKind.INCOME_SOURCES -> {
                        items(incomeSources.size, key = { incomeSources[it].id }) { idx ->
                            val src = incomeSources[idx]
                            val usedCount = transactions.count { it.sourceId == src.id }
                            TaxonomyItemRow(
                                name = src.name,
                                subtitle = buildString {
                                    if (src.baseEarnings) append("Base Earnings • ")
                                    append("$usedCount tx")
                                    if (src.archived) append(" • Archived")
                                },
                                iconKey = src.iconKey,
                                colorHex = src.colorHex,
                                active = src.active,
                                archived = src.archived,
                                onToggleActive = { onSetSourceStatus(src.id, !src.active, src.archived) },
                                onToggleArchive = {
                                    val nextArchived = !src.archived
                                    onSetSourceStatus(src.id, !nextArchived, nextArchived)
                                },
                                onEdit = {
                                    editingId = src.id
                                    editName = src.name
                                    editIcon = src.iconKey
                                    editColor = src.colorHex
                                    editBaseEarnings = src.baseEarnings
                                    editActive = src.active
                                    showEditDialog = true
                                },
                                onDelete = {
                                    pendingDeleteId = src.id
                                    pendingDeleteName = src.name
                                    pendingDeleteTxCount = usedCount
                                }
                            )
                        }
                    }

                    TaxonomyKind.EXPENSE_CATEGORIES -> {
                        items(expenseCategories.size, key = { expenseCategories[it].id }) { idx ->
                            val cat = expenseCategories[idx]
                            val usedCount = transactions.count { it.categoryId == cat.id }
                            TaxonomyItemRow(
                                name = cat.name,
                                subtitle = buildString {
                                    append("$usedCount tx")
                                    if (cat.archived) append(" • Archived")
                                },
                                iconKey = cat.iconKey,
                                colorHex = cat.colorHex,
                                active = cat.active,
                                archived = cat.archived,
                                onToggleActive = { onSetCategoryStatus(cat.id, !cat.active, cat.archived) },
                                onToggleArchive = {
                                    val nextArchived = !cat.archived
                                    onSetCategoryStatus(cat.id, !nextArchived, nextArchived)
                                },
                                onEdit = {
                                    editingId = cat.id
                                    editName = cat.name
                                    editIcon = cat.iconKey
                                    editColor = cat.colorHex
                                    editActive = cat.active
                                    showEditDialog = true
                                },
                                onDelete = {
                                    pendingDeleteId = cat.id
                                    pendingDeleteName = cat.name
                                    pendingDeleteTxCount = usedCount
                                }
                            )
                        }
                    }

                    TaxonomyKind.PAYMENT_METHODS -> {
                        items(paymentMethods.size, key = { paymentMethods[it].id }) { idx ->
                            val method = paymentMethods[idx]
                            val usedCount = transactions.count { it.paymentMethodId == method.id }
                            TaxonomyItemRow(
                                name = method.name,
                                subtitle = buildString {
                                    append("${method.parsedMethodType.label} • $usedCount tx")
                                    if (method.archived) append(" • Archived")
                                },
                                iconKey = method.iconKey,
                                colorHex = method.colorHex,
                                active = method.active,
                                archived = method.archived,
                                onToggleActive = { onSetMethodStatus(method.id, !method.active, method.archived) },
                                onToggleArchive = {
                                    val nextArchived = !method.archived
                                    onSetMethodStatus(method.id, !nextArchived, nextArchived)
                                },
                                onEdit = {
                                    editingId = method.id
                                    editName = method.name
                                    editIcon = method.iconKey
                                    editColor = method.colorHex
                                    editMethodType = method.parsedMethodType
                                    editActive = method.active
                                    showEditDialog = true
                                },
                                onDelete = {
                                    pendingDeleteId = method.id
                                    pendingDeleteName = method.name
                                    pendingDeleteTxCount = usedCount
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditTaxonomyItemDialog(
            kind = kind,
            isNew = editingId == null,
            name = editName,
            iconKey = editIcon,
            colorHex = editColor,
            baseEarnings = editBaseEarnings,
            methodType = editMethodType,
            active = editActive,
            onNameChange = { editName = it },
            onIconChange = { editIcon = it },
            onColorChange = { editColor = it },
            onBaseEarningsChange = { editBaseEarnings = it },
            onMethodTypeChange = { editMethodType = it },
            onActiveChange = { editActive = it },
            onSave = {
                when (kind) {
                    TaxonomyKind.INCOME_SOURCES -> onSaveSource(
                        editingId, editName, editIcon, editColor, editBaseEarnings, editActive,
                        incomeSources.size.toLong()
                    )
                    TaxonomyKind.EXPENSE_CATEGORIES -> onSaveCategory(
                        editingId, editName, editIcon, editColor, editActive,
                        expenseCategories.size.toLong()
                    )
                    TaxonomyKind.PAYMENT_METHODS -> onSaveMethod(
                        editingId, editName, editMethodType, editIcon, editColor, editActive,
                        paymentMethods.size.toLong()
                    )
                }
                showEditDialog = false
            },
            onDismiss = { showEditDialog = false }
        )
    }

    if (pendingDeleteId != null) {
        val targetId = pendingDeleteId!!
        val hasHistory = pendingDeleteTxCount > 0
        var selectedReplacementId by remember(targetId) {
            mutableStateOf(
                when (kind) {
                    TaxonomyKind.INCOME_SOURCES -> incomeSources.firstOrNull { it.id != targetId && !it.archived }?.id.orEmpty()
                    TaxonomyKind.EXPENSE_CATEGORIES -> expenseCategories.firstOrNull { it.id != targetId && !it.archived }?.id.orEmpty()
                    TaxonomyKind.PAYMENT_METHODS -> paymentMethods.firstOrNull { it.id != targetId && !it.archived }?.id.orEmpty()
                }
            )
        }

        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = {
                Text(if (hasHistory) "Preserve Historical Transactions" else "Delete \"$pendingDeleteName\"?")
            },
            text = {
                if (!hasHistory) {
                    Text("\"$pendingDeleteName\" has no recorded transactions and can be safely deleted.")
                } else {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "\"$pendingDeleteName\" is referenced by $pendingDeleteTxCount transaction(s). Archive it to hide it from new entries while preserving history, OR reassign all its records to another item before deleting.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text("Reassign records to:", style = MaterialTheme.typography.titleSmall)
                        when (kind) {
                            TaxonomyKind.INCOME_SOURCES -> {
                                incomeSources.filter { it.id != targetId && !it.archived }.forEach { opt ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedReplacementId = opt.id },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(selected = selectedReplacementId == opt.id, onClick = { selectedReplacementId = opt.id })
                                        Text(opt.name)
                                    }
                                }
                            }
                            TaxonomyKind.EXPENSE_CATEGORIES -> {
                                expenseCategories.filter { it.id != targetId && !it.archived }.forEach { opt ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedReplacementId = opt.id },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(selected = selectedReplacementId == opt.id, onClick = { selectedReplacementId = opt.id })
                                        Text(opt.name)
                                    }
                                }
                            }
                            TaxonomyKind.PAYMENT_METHODS -> {
                                paymentMethods.filter { it.id != targetId && !it.archived }.forEach { opt ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedReplacementId = opt.id },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(selected = selectedReplacementId == opt.id, onClick = { selectedReplacementId = opt.id })
                                        Text(opt.name)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (!hasHistory) {
                    Button(
                        onClick = {
                            when (kind) {
                                TaxonomyKind.INCOME_SOURCES -> onDeleteSource(targetId)
                                TaxonomyKind.EXPENSE_CATEGORIES -> onDeleteCategory(targetId)
                                TaxonomyKind.PAYMENT_METHODS -> onDeleteMethod(targetId)
                            }
                            pendingDeleteId = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) { Text("Delete") }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            when (kind) {
                                TaxonomyKind.INCOME_SOURCES -> onSetSourceStatus(targetId, false, true)
                                TaxonomyKind.EXPENSE_CATEGORIES -> onSetCategoryStatus(targetId, false, true)
                                TaxonomyKind.PAYMENT_METHODS -> onSetMethodStatus(targetId, false, true)
                            }
                            pendingDeleteId = null
                        }) {
                            Icon(Icons.Default.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Archive")
                        }
                        Button(
                            enabled = selectedReplacementId.isNotBlank(),
                            onClick = {
                                when (kind) {
                                    TaxonomyKind.INCOME_SOURCES -> {
                                        incomeSources.firstOrNull { it.id == selectedReplacementId }?.let {
                                            onReassignDeleteSource(targetId, it)
                                        }
                                    }
                                    TaxonomyKind.EXPENSE_CATEGORIES -> {
                                        expenseCategories.firstOrNull { it.id == selectedReplacementId }?.let {
                                            onReassignDeleteCategory(targetId, it)
                                        }
                                    }
                                    TaxonomyKind.PAYMENT_METHODS -> {
                                        paymentMethods.firstOrNull { it.id == selectedReplacementId }?.let {
                                            onReassignDeleteMethod(targetId, it)
                                        }
                                    }
                                }
                                pendingDeleteId = null
                            }
                        ) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reassign & Delete")
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TaxonomyItemRow(
    name: String,
    subtitle: String,
    iconKey: String,
    colorHex: String,
    active: Boolean,
    archived: Boolean,
    onToggleActive: () -> Unit,
    onToggleArchive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val badgeColor = parseHexColor(colorHex, MaterialTheme.colorScheme.primary)
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (archived) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(iconForKey(iconKey), contentDescription = name, tint = badgeColor, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!archived) {
                Switch(checked = active, onCheckedChange = { onToggleActive() })
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit $name", modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onToggleArchive) {
                Icon(
                    imageVector = if (archived) Icons.Default.Unarchive else Icons.Default.Archive,
                    contentDescription = if (archived) "Unarchive" else "Archive",
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete $name", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditTaxonomyItemDialog(
    kind: TaxonomyKind,
    isNew: Boolean,
    name: String,
    iconKey: String,
    colorHex: String,
    baseEarnings: Boolean,
    methodType: PaymentMethodType,
    active: Boolean,
    onNameChange: (String) -> Unit,
    onIconChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onBaseEarningsChange: (Boolean) -> Unit,
    onMethodTypeChange: (PaymentMethodType) -> Unit,
    onActiveChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${if (isNew) "New" else "Edit"} ${kind.title.dropLast(1)}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 50) onNameChange(it) },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (kind == TaxonomyKind.INCOME_SOURCES) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Count as Base Earnings", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Included in Salary / Base Earnings on Dashboard",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = baseEarnings, onCheckedChange = onBaseEarningsChange)
                    }
                }

                if (kind == TaxonomyKind.PAYMENT_METHODS) {
                    Text("Method Type", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PaymentMethodType.entries.forEach { pt ->
                            FilterChip(
                                selected = methodType == pt,
                                onClick = { onMethodTypeChange(pt) },
                                label = { Text(pt.label) }
                            )
                        }
                    }
                }

                Text("Color", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CURATED_COLOR_HEXES.forEach { hex ->
                        val c = parseHexColor(hex, Color.Gray)
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (colorHex == hex) 3.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = CircleShape
                                )
                                .clickable { onColorChange(hex) }
                        )
                    }
                }

                Text("Icon", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CURATED_ICON_KEYS.forEach { key ->
                        Surface(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onIconChange(key) },
                            color = if (iconKey == key) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(iconForKey(key), contentDescription = key, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Active", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = active, onCheckedChange = onActiveChange)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.trim().isNotEmpty(),
                onClick = onSave
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
