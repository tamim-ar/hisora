package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import com.example.ui.components.HisoraIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.domain.TransactionFilter
import com.example.domain.currentYear
import com.example.domain.currentYearMonth
import com.example.domain.dateKeyFromMillis
import com.example.domain.formatCurrency
import com.example.domain.formatYearMonthDisplay
import com.example.domain.millisFromDateKey
import com.example.ui.components.CurrencyAmountText
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.LocalHisoraColors
import com.example.ui.viewmodel.HisoraAppData

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionsScreen(
    appData: HisoraAppData,
    filteredTransactions: List<TransactionRecord>,
    filter: TransactionFilter,
    onUpdateFilter: ((TransactionFilter) -> TransactionFilter) -> Unit,
    onClearFilters: () -> Unit,
    onAddTransaction: (TransactionType) -> Unit,
    onEditTransaction: (TransactionRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val currencySymbol = appData.profile?.currencySymbol ?: "$"
    val semantic = LocalHisoraColors.current
    val sourceMap = remember(appData.incomeSources) { appData.incomeSources.associateBy { it.id } }
    val categoryMap = remember(appData.expenseCategories) { appData.expenseCategories.associateBy { it.id } }

    var showFilterModal by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val totalFilteredIncome = remember(filteredTransactions) {
        filteredTransactions.filter { it.parsedType == TransactionType.INCOME }.sumOf { it.amount }
    }
    val totalFilteredExpense = remember(filteredTransactions) {
        filteredTransactions.filter { it.parsedType == TransactionType.EXPENSE }.sumOf { it.amount }
    }

    val activeFilterCount = remember(filter) {
        listOfNotNull(
            filter.dateKey,
            filter.yearMonth,
            filter.year,
            filter.categoryId,
            filter.sourceId,
            filter.paymentMethodId
        ).size
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Separate Income / Expense / All Management Tabs
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val options = listOf<TransactionType?>(null, TransactionType.INCOME, TransactionType.EXPENSE)
            val labels = listOf("All", "Income", "Expenses")
            options.forEachIndexed { idx, typeOpt ->
                SegmentedButton(
                    selected = filter.type == typeOpt,
                    onClick = { onUpdateFilter { it.copy(type = typeOpt) } },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                    modifier = Modifier.testTag("ledger_tab_${labels[idx].lowercase()}")
                ) {
                    Text(labels[idx])
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search + Filter Action Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = filter.query,
                onValueChange = { q -> onUpdateFilter { it.copy(query = q) } },
                placeholder = { Text("Search description, source, category...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (filter.query.isNotEmpty()) {
                        IconButton(onClick = { onUpdateFilter { it.copy(query = "") } }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ledger_search_input")
            )
            OutlinedButton(
                onClick = { showFilterModal = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("ledger_filter_button")
            ) {
                Icon(HisoraIcons.FilterList, contentDescription = "Filters", modifier = Modifier.size(18.dp))
                if (activeFilterCount > 0) {
                    Text(" ($activeFilterCount)")
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Active Filter Chips Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AssistChip(
                onClick = { onAddTransaction(TransactionType.INCOME) },
                label = { Text("+ Income") },
                leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            AssistChip(
                onClick = { onAddTransaction(TransactionType.EXPENSE) },
                label = { Text("+ Expense") },
                leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            if (filter.yearMonth != null) {
                FilterChip(
                    selected = true,
                    onClick = { onUpdateFilter { it.copy(yearMonth = null) } },
                    label = { Text(formatYearMonthDisplay(filter.yearMonth)) },
                    trailingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
                )
            }
            if (filter.year != null) {
                FilterChip(
                    selected = true,
                    onClick = { onUpdateFilter { it.copy(year = null) } },
                    label = { Text("Year ${filter.year}") },
                    trailingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
                )
            }
            if (filter.dateKey != null) {
                FilterChip(
                    selected = true,
                    onClick = { onUpdateFilter { it.copy(dateKey = null) } },
                    label = { Text(filter.dateKey) },
                    trailingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
                )
            }
            if (filter.sourceId != null) {
                FilterChip(
                    selected = true,
                    onClick = { onUpdateFilter { it.copy(sourceId = null) } },
                    label = { Text(sourceMap[filter.sourceId]?.name ?: "Source") },
                    trailingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
                )
            }
            if (filter.categoryId != null) {
                FilterChip(
                    selected = true,
                    onClick = { onUpdateFilter { it.copy(categoryId = null) } },
                    label = { Text(categoryMap[filter.categoryId]?.name ?: "Category") },
                    trailingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
                )
            }
            if (filter.paymentMethodId != null) {
                val pmName = appData.paymentMethods.firstOrNull { it.id == filter.paymentMethodId }?.name ?: "Method"
                FilterChip(
                    selected = true,
                    onClick = { onUpdateFilter { it.copy(paymentMethodId = null) } },
                    label = { Text(pmName) },
                    trailingIcon = { Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp)) }
                )
            }
            if (activeFilterCount > 0 || filter.type != null || filter.query.isNotEmpty()) {
                TextButton(onClick = onClearFilters) {
                    Text("Reset")
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Filtered Totals Summary Bar
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Filtered (${filteredTransactions.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("In: ${formatCurrency(totalFilteredIncome, currencySymbol)}", style = MaterialTheme.typography.labelMedium, color = semantic.income)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Expenses", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Out: ${formatCurrency(totalFilteredExpense, currencySymbol)}", style = MaterialTheme.typography.labelMedium, color = semantic.expense)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Net", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    CurrencyAmountText(
                        amount = totalFilteredIncome - totalFilteredExpense,
                        currencySymbol = currencySymbol,
                        fontSize = 13.5.sp,
                        color = if (totalFilteredIncome - totalFilteredExpense >= 0) semantic.income else semantic.expense
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredTransactions.isEmpty()) {
            EmptyStateCard(
                title = "No matching transactions",
                subtitle = "Try clearing filters or record a new income or expense entry.",
                actionLabel = "Add ${filter.type?.label ?: "Transaction"}",
                onAction = { onAddTransaction(filter.type ?: TransactionType.EXPENSE) }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    count = filteredTransactions.size,
                    key = { idx -> filteredTransactions[idx].id }
                ) { idx ->
                    val tx = filteredTransactions[idx]
                    val isIncome = tx.parsedType == TransactionType.INCOME
                    TransactionRowCard(
                        transaction = tx,
                        currencySymbol = currencySymbol,
                        accentHex = if (isIncome) sourceMap[tx.sourceId]?.colorHex else categoryMap[tx.categoryId]?.colorHex,
                        iconKey = if (isIncome) sourceMap[tx.sourceId]?.iconKey else categoryMap[tx.categoryId]?.iconKey,
                        onClick = { onEditTransaction(tx) }
                    )
                }
            }
        }
    }

    if (showFilterModal) {
        val years = remember(appData.transactions) {
            (appData.transactions.map { it.year.toInt() } + currentYear()).distinct().sortedDescending()
        }
        val months = remember(appData.transactions) {
            (appData.transactions.map { it.yearMonth } + currentYearMonth()).distinct().sortedDescending()
        }

        AlertDialog(
            onDismissRequest = { showFilterModal = false },
            title = { Text("Filter Transactions") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(HisoraIcons.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(if (filter.dateKey != null) " Date: ${filter.dateKey}" else " Pick Exact Date")
                    }

                    Text("Month", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        months.take(6).forEach { ym ->
                            FilterChip(
                                selected = filter.yearMonth == ym,
                                onClick = {
                                    onUpdateFilter {
                                        it.copy(
                                            yearMonth = if (it.yearMonth == ym) null else ym,
                                            year = null
                                        )
                                    }
                                },
                                label = { Text(formatYearMonthDisplay(ym)) }
                            )
                        }
                    }

                    Text("Year", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        years.forEach { y ->
                            FilterChip(
                                selected = filter.year == y,
                                onClick = {
                                    onUpdateFilter {
                                        it.copy(
                                            year = if (it.year == y) null else y,
                                            yearMonth = null
                                        )
                                    }
                                },
                                label = { Text(y.toString()) }
                            )
                        }
                    }

                    if (filter.type != TransactionType.EXPENSE) {
                        Text("Income Source", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            appData.incomeSources.forEach { src ->
                                FilterChip(
                                    selected = filter.sourceId == src.id,
                                    onClick = {
                                        onUpdateFilter {
                                            it.copy(sourceId = if (it.sourceId == src.id) null else src.id)
                                        }
                                    },
                                    label = { Text(src.name) }
                                )
                            }
                        }
                    }

                    if (filter.type != TransactionType.INCOME) {
                        Text("Expense Category", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            appData.expenseCategories.forEach { cat ->
                                FilterChip(
                                    selected = filter.categoryId == cat.id,
                                    onClick = {
                                        onUpdateFilter {
                                            it.copy(categoryId = if (it.categoryId == cat.id) null else cat.id)
                                        }
                                    },
                                    label = { Text(cat.name) }
                                )
                            }
                        }
                    }

                    Text("Payment Method", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        appData.paymentMethods.forEach { method ->
                            FilterChip(
                                selected = filter.paymentMethodId == method.id,
                                onClick = {
                                    onUpdateFilter {
                                        it.copy(paymentMethodId = if (it.paymentMethodId == method.id) null else method.id)
                                    }
                                },
                                label = { Text(method.name) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showFilterModal = false }) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onClearFilters()
                    showFilterModal = false
                }) {
                    Text("Reset All")
                }
            }
        )
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = filter.dateKey?.let { millisFromDateKey(it) }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { picked ->
                        val dk = dateKeyFromMillis(picked + 12L * 60L * 60L * 1000L)
                        onUpdateFilter { it.copy(dateKey = dk, yearMonth = null, year = null) }
                    }
                    showDatePicker = false
                }) {
                    Text("Select")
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
}
