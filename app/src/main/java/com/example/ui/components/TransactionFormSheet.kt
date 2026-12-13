package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ExpenseCategory
import com.example.data.model.IncomeSource
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.domain.formatDateDisplay
import com.example.ui.theme.LocalHisoraColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionFormSheet(
    initialTransaction: TransactionRecord?,
    initialType: TransactionType,
    initialDateMillis: Long,
    currencySymbol: String,
    incomeSources: List<IncomeSource>,
    expenseCategories: List<ExpenseCategory>,
    paymentMethods: List<PaymentMethod>,
    onSave: (
        existingId: String?,
        type: TransactionType,
        amount: Double,
        dateMillis: Long,
        description: String,
        paymentMethod: PaymentMethod,
        incomeSource: IncomeSource?,
        expenseCategory: ExpenseCategory?
    ) -> Unit,
    onDelete: ((String) -> Unit)?,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = LocalHisoraColors.current

    val activeSources = remember(incomeSources, initialTransaction) {
        incomeSources.filter { (!it.archived && it.active) || it.id == initialTransaction?.sourceId }
    }
    val activeCategories = remember(expenseCategories, initialTransaction) {
        expenseCategories.filter { (!it.archived && it.active) || it.id == initialTransaction?.categoryId }
    }
    val activeMethods = remember(paymentMethods, initialTransaction) {
        paymentMethods.filter { (!it.archived && it.active) || it.id == initialTransaction?.paymentMethodId }
    }

    var selectedType by remember {
        mutableStateOf(initialTransaction?.parsedType ?: initialType)
    }
    var amountText by remember {
        mutableStateOf(initialTransaction?.amount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "")
    }
    var dateMillis by remember {
        mutableLongStateOf(initialTransaction?.dateMillis ?: initialDateMillis)
    }
    var description by remember {
        mutableStateOf(initialTransaction?.description ?: "")
    }
    var selectedSourceId by remember {
        mutableStateOf(initialTransaction?.sourceId ?: activeSources.firstOrNull()?.id.orEmpty())
    }
    var selectedCategoryId by remember {
        mutableStateOf(initialTransaction?.categoryId ?: activeCategories.firstOrNull()?.id.orEmpty())
    }
    var selectedMethodId by remember {
        mutableStateOf(initialTransaction?.paymentMethodId ?: activeMethods.firstOrNull()?.id.orEmpty())
    }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initialTransaction == null) "New Transaction" else "Edit Transaction",
                    style = MaterialTheme.typography.headlineSmall
                )
                if (initialTransaction != null && onDelete != null) {
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("delete_transaction_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete transaction",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                TransactionType.entries.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = selectedType == type,
                        onClick = {
                            selectedType = type
                            errorText = null
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = 2),
                        modifier = Modifier.testTag("type_segment_${type.name}")
                    ) {
                        Text(type.label)
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() || it == '.' }
                    if (filtered.count { it == '.' } <= 1) {
                        amountText = filtered
                        errorText = null
                    }
                },
                label = { Text("Amount ($currencySymbol)") },
                prefix = { Text("$currencySymbol ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_amount_input")
            )

            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("transaction_date_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text("Date: ${formatDateDisplay(dateMillis)}")
            }

            if (selectedType == TransactionType.INCOME) {
                Text("Income Source", style = MaterialTheme.typography.titleSmall)
                if (activeSources.isEmpty()) {
                    Text(
                        "No active income sources. Enable or create one in Settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeSources.forEach { src ->
                            FilterChip(
                                selected = selectedSourceId == src.id,
                                onClick = {
                                    selectedSourceId = src.id
                                    errorText = null
                                },
                                label = { Text(src.name) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = iconForKey(src.iconKey),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            } else {
                Text("Expense Category", style = MaterialTheme.typography.titleSmall)
                if (activeCategories.isEmpty()) {
                    Text(
                        "No active expense categories. Enable or create one in Settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeCategories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategoryId == cat.id,
                                onClick = {
                                    selectedCategoryId = cat.id
                                    errorText = null
                                },
                                label = { Text(cat.name) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = iconForKey(cat.iconKey),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }

            Text("Payment Method", style = MaterialTheme.typography.titleSmall)
            if (activeMethods.isEmpty()) {
                Text(
                    "No active payment methods. Enable or create one in Settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    activeMethods.forEach { method ->
                        FilterChip(
                            selected = selectedMethodId == method.id,
                            onClick = {
                                selectedMethodId = method.id
                                errorText = null
                            },
                            label = { Text(method.name) },
                            leadingIcon = {
                                Icon(
                                    imageVector = iconForKey(method.iconKey),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 200) description = it },
                label = { Text("Description / Notes") },
                placeholder = { Text("Optional memo (e.g., Monthly rent, Client invoice)") },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_description_input")
            )

            errorText?.let { err ->
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val parsedAmt = amountText.toDoubleOrNull()
                        val method = activeMethods.firstOrNull { it.id == selectedMethodId }
                        val source = activeSources.firstOrNull { it.id == selectedSourceId }
                        val category = activeCategories.firstOrNull { it.id == selectedCategoryId }
                        when {
                            parsedAmt == null || parsedAmt <= 0.0 -> {
                                errorText = "Enter a valid amount greater than 0."
                            }
                            method == null -> {
                                errorText = "Select a payment method."
                            }
                            selectedType == TransactionType.INCOME && source == null -> {
                                errorText = "Select an income source."
                            }
                            selectedType == TransactionType.EXPENSE && category == null -> {
                                errorText = "Select an expense category."
                            }
                            else -> {
                                onSave(
                                    initialTransaction?.id,
                                    selectedType,
                                    parsedAmt,
                                    dateMillis,
                                    description,
                                    method,
                                    if (selectedType == TransactionType.INCOME) source else null,
                                    if (selectedType == TransactionType.EXPENSE) category else null
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedType == TransactionType.INCOME) semantic.income else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("save_transaction_button")
                ) {
                    Text(if (initialTransaction == null) "Save ${selectedType.label}" else "Update")
                }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { picked ->
                        // DatePicker returns UTC midnight; shift +12h so local dateKey matches picked calendar day across timezones
                        dateMillis = picked + 12L * 60L * 60L * 1000L
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showDeleteConfirm && initialTransaction != null && onDelete != null) {
        ConfirmDeleteDialog(
            title = "Delete Transaction",
            message = "Remove this ${initialTransaction.parsedType.label.lowercase()} entry from your ledger? This updates all dashboard totals immediately.",
            onConfirm = {
                showDeleteConfirm = false
                onDelete(initialTransaction.id)
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}
