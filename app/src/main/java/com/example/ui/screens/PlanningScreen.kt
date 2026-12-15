package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import com.example.ui.components.HisoraIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BudgetKind
import com.example.data.model.ExpenseCategory
import com.example.data.model.IncomeSource
import com.example.data.model.PaymentMethod
import com.example.data.model.RecurrenceFrequency
import com.example.data.model.RecurringTransaction
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.domain.BudgetHealthStatus
import com.example.domain.BudgetProgressItem
import com.example.domain.daysInMonth
import com.example.domain.firstDayOfMonthOffset
import com.example.domain.formatCompactCurrency
import com.example.domain.formatCurrency
import com.example.domain.formatDateDisplay
import com.example.domain.formatDateKeyDisplay
import com.example.domain.millisFromDateKey
import com.example.domain.parseYearMonth
import com.example.ui.components.CurrencyAmountText
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonthYearSelectorBar
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalHisoraColors
import com.example.ui.viewmodel.HisoraAppData
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanningScreen(
    appData: HisoraAppData,
    selectedYearMonth: String,
    selectedDateKey: String,
    budgetProgress: List<BudgetProgressItem>,
    onStepMonth: (Int) -> Unit,
    onSelectYearMonth: (String) -> Unit,
    onSelectDateKey: (String) -> Unit,
    onAddTransactionForDate: (TransactionType, Long) -> Unit,
    onEditTransaction: (TransactionRecord) -> Unit,
    onSaveBudget: (String, BudgetKind, ExpenseCategory?, Double, Long) -> Unit,
    onDeleteBudget: (String) -> Unit,
    onSaveRecurring: (
        existingId: String?,
        type: TransactionType,
        amount: Double,
        description: String,
        paymentMethod: PaymentMethod,
        incomeSource: IncomeSource?,
        expenseCategory: ExpenseCategory?,
        frequency: RecurrenceFrequency,
        startDateMillis: Long,
        active: Boolean
    ) -> Unit,
    onToggleRecurringActive: (String, Boolean) -> Unit,
    onDeleteRecurring: (String) -> Unit,
    onProcessRecurringNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0=Calendar, 1=Budgets, 2=Recurring

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val tabs = listOf("Calendar", "Budgets", "Recurring")
            tabs.forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                    modifier = Modifier.testTag("plan_tab_${label.lowercase()}")
                ) {
                    Text(label)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (activeTab) {
            0 -> CalendarViewContent(
                appData = appData,
                selectedYearMonth = selectedYearMonth,
                selectedDateKey = selectedDateKey,
                onStepMonth = onStepMonth,
                onSelectYearMonth = onSelectYearMonth,
                onSelectDateKey = onSelectDateKey,
                onAddForDate = onAddTransactionForDate,
                onEditTransaction = onEditTransaction
            )
            1 -> BudgetsViewContent(
                appData = appData,
                selectedYearMonth = selectedYearMonth,
                budgetProgress = budgetProgress,
                onStepMonth = onStepMonth,
                onSelectYearMonth = onSelectYearMonth,
                onSaveBudget = onSaveBudget,
                onDeleteBudget = onDeleteBudget
            )
            else -> RecurringViewContent(
                appData = appData,
                onSaveRecurring = onSaveRecurring,
                onToggleActive = onToggleRecurringActive,
                onDeleteRecurring = onDeleteRecurring,
                onProcessDueNow = onProcessRecurringNow
            )
        }
    }
}

@Composable
private fun CalendarViewContent(
    appData: HisoraAppData,
    selectedYearMonth: String,
    selectedDateKey: String,
    onStepMonth: (Int) -> Unit,
    onSelectYearMonth: (String) -> Unit,
    onSelectDateKey: (String) -> Unit,
    onAddForDate: (TransactionType, Long) -> Unit,
    onEditTransaction: (TransactionRecord) -> Unit
) {
    val currencySymbol = appData.profile?.currencySymbol ?: "$"
    val weekStartDay = (appData.profile?.weekStartDay ?: 1L).toInt()
    val semantic = LocalHisoraColors.current
    val (year, month) = parseYearMonth(selectedYearMonth)
    val totalDays = daysInMonth(year, month)
    val offset = firstDayOfMonthOffset(year, month, weekStartDay)

    val dayTransactionsMap = remember(appData.transactions, selectedYearMonth) {
        appData.transactions.filter { it.yearMonth == selectedYearMonth }.groupBy { it.dateKey }
    }
    val selectedDayList = dayTransactionsMap[selectedDateKey].orEmpty()
    val sourceMap = remember(appData.incomeSources) { appData.incomeSources.associateBy { it.id } }
    val categoryMap = remember(appData.expenseCategories) { appData.expenseCategories.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MonthYearSelectorBar(
                yearMonth = selectedYearMonth,
                onStepMonth = onStepMonth,
                onSelectYearMonth = onSelectYearMonth
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val headers = if (weekStartDay == 7) {
                        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                    } else {
                        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        headers.forEach { dayName ->
                            Text(
                                text = dayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    val totalCells = offset + totalDays
                    val rows = (totalCells + 6) / 7
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - offset + 1
                                if (dayNum in 1..totalDays) {
                                    val dk = String.format(Locale.US, "%04d-%02d-%02d", year, month, dayNum)
                                    val dayTxs = dayTransactionsMap[dk].orEmpty()
                                    val hasInc = dayTxs.any { it.parsedType == TransactionType.INCOME }
                                    val hasExp = dayTxs.any { it.parsedType == TransactionType.EXPENSE }
                                    val isSelected = dk == selectedDateKey
                                    val dayExpenseSum = dayTxs.filter { it.parsedType == TransactionType.EXPENSE }.sumOf { it.amount }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                            )
                                            .border(
                                                width = if (isSelected) 1.5.dp else 0.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable { onSelectDateKey(dk) }
                                            .padding(vertical = 4.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (dayExpenseSum > 0.0) {
                                            Text(
                                                text = formatCompactCurrency(dayExpenseSum, currencySymbol),
                                                fontSize = 8.5.sp,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                color = semantic.expense,
                                                maxLines = 1
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            if (hasInc) Box(Modifier.size(5.dp).clip(CircleShape).background(semantic.income))
                                            if (hasExp) Box(Modifier.size(5.dp).clip(CircleShape).background(semantic.expense))
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).height(54.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatDateKeyDisplay(selectedDateKey),
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onAddForDate(TransactionType.INCOME, millisFromDateKey(selectedDateKey)) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("+ Income", fontSize = 12.sp)
                    }
                    Button(
                        onClick = { onAddForDate(TransactionType.EXPENSE, millisFromDateKey(selectedDateKey)) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("+ Expense", fontSize = 12.sp)
                    }
                }
            }
        }

        if (selectedDayList.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No transactions on this date",
                    subtitle = "Tap + Income or + Expense above to record an entry for ${formatDateKeyDisplay(selectedDateKey)}.",
                    icon = HisoraIcons.CalendarMonthFilled
                )
            }
        } else {
            items(selectedDayList.size, key = { selectedDayList[it].id }) { idx ->
                val tx = selectedDayList[idx]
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BudgetsViewContent(
    appData: HisoraAppData,
    selectedYearMonth: String,
    budgetProgress: List<BudgetProgressItem>,
    onStepMonth: (Int) -> Unit,
    onSelectYearMonth: (String) -> Unit,
    onSaveBudget: (String, BudgetKind, ExpenseCategory?, Double, Long) -> Unit,
    onDeleteBudget: (String) -> Unit
) {
    val currencySymbol = appData.profile?.currencySymbol ?: "$"
    val semantic = LocalHisoraColors.current
    var showBudgetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MonthYearSelectorBar(
                yearMonth = selectedYearMonth,
                onStepMonth = onStepMonth,
                onSelectYearMonth = onSelectYearMonth
            )
        }

        item {
            Button(
                onClick = { showBudgetDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_budget_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Set Monthly or Category Spending Limit")
            }
        }

        if (budgetProgress.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No budgets set for this month",
                    subtitle = "Create an overall monthly cap or per-category spending limits to monitor your budget health.",
                    icon = HisoraIcons.Savings
                )
            }
        } else {
            items(budgetProgress.size, key = { budgetProgress[it].budget.id }) { idx ->
                val item = budgetProgress[idx]
                val barColor = when (item.status) {
                    BudgetHealthStatus.ON_TRACK -> semantic.income
                    BudgetHealthStatus.WARNING -> semantic.warning
                    BudgetHealthStatus.EXCEEDED -> semantic.expense
                }
                val title = if (item.budget.parsedKind == BudgetKind.OVERALL) {
                    "Overall Monthly Budget"
                } else {
                    item.budget.categoryName ?: "Category Budget"
                }
                val statusText = when (item.status) {
                    BudgetHealthStatus.ON_TRACK -> "On Track"
                    BudgetHealthStatus.WARNING -> "Near Limit (${item.budget.alertThresholdPercent}%+)"
                    BudgetHealthStatus.EXCEEDED -> "Over Budget"
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = barColor
                                )
                            }
                            IconButton(onClick = { onDeleteBudget(item.budget.id) }) {
                                Icon(
                                    HisoraIcons.DeleteOutline,
                                    contentDescription = "Delete budget",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { item.progressRatio.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = barColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Spent: ${formatCurrency(item.spent, currencySymbol)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                            Text(
                                text = "Limit: ${formatCurrency(item.budget.limitAmount, currencySymbol)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = if (item.remaining >= 0) {
                                "Remaining: ${formatCurrency(item.remaining, currencySymbol)}"
                            } else {
                                "Exceeded by ${formatCurrency(-item.remaining, currencySymbol)}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = barColor
                        )
                    }
                }
            }
        }
    }

    if (showBudgetDialog) {
        val activeCats = remember(appData.expenseCategories) {
            appData.expenseCategories.filter { !it.archived && it.active }
        }
        var kind by remember { mutableStateOf(if (activeCats.isEmpty()) BudgetKind.OVERALL else BudgetKind.CATEGORY) }
        var selectedCatId by remember { mutableStateOf(activeCats.firstOrNull()?.id.orEmpty()) }
        var limitText by remember { mutableStateOf("") }
        var alertText by remember {
            mutableStateOf((appData.profile?.budgetAlertPercent ?: 80L).toString())
        }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = { Text("Set Budget Limit") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = kind == BudgetKind.CATEGORY,
                            onClick = { kind = BudgetKind.CATEGORY },
                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                        ) { Text("Category") }
                        SegmentedButton(
                            selected = kind == BudgetKind.OVERALL,
                            onClick = { kind = BudgetKind.OVERALL },
                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                        ) { Text("Overall") }
                    }

                    if (kind == BudgetKind.CATEGORY) {
                        Text("Select Expense Category", style = MaterialTheme.typography.labelMedium)
                        if (activeCats.isEmpty()) {
                            Text(
                                "No active expense categories available. Enable or create one in Settings, or set an Overall budget.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                activeCats.forEach { cat ->
                                    FilterChip(
                                        selected = selectedCatId == cat.id,
                                        onClick = { selectedCatId = cat.id },
                                        label = { Text(cat.name) }
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = limitText,
                        onValueChange = { s ->
                            val clean = s.filter { it.isDigit() || it == '.' }
                            if (clean.count { it == '.' } <= 1) {
                                limitText = clean
                                err = null
                            }
                        },
                        label = { Text("Monthly Limit ($currencySymbol)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = alertText,
                        onValueChange = { s -> alertText = s.filter { it.isDigit() }.take(3) },
                        label = { Text("Warning Threshold (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = limitText.toDoubleOrNull()
                    val threshold = (alertText.toLongOrNull() ?: 80L).coerceIn(10L, 100L)
                    val cat = activeCats.firstOrNull { it.id == selectedCatId }
                    when {
                        amt == null || amt <= 0.0 -> err = "Enter a valid limit greater than 0."
                        kind == BudgetKind.CATEGORY && cat == null -> err = "Select a category."
                        else -> {
                            onSaveBudget(selectedYearMonth, kind, if (kind == BudgetKind.CATEGORY) cat else null, amt, threshold)
                            showBudgetDialog = false
                        }
                    }
                }) {
                    Text("Save Limit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RecurringViewContent(
    appData: HisoraAppData,
    onSaveRecurring: (
        existingId: String?,
        type: TransactionType,
        amount: Double,
        description: String,
        paymentMethod: PaymentMethod,
        incomeSource: IncomeSource?,
        expenseCategory: ExpenseCategory?,
        frequency: RecurrenceFrequency,
        startDateMillis: Long,
        active: Boolean
    ) -> Unit,
    onToggleActive: (String, Boolean) -> Unit,
    onDeleteRecurring: (String) -> Unit,
    onProcessDueNow: () -> Unit
) {
    val currencySymbol = appData.profile?.currencySymbol ?: "$"
    val semantic = LocalHisoraColors.current
    var editingRule by remember { mutableStateOf<RecurringTransaction?>(null) }
    var showRuleDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 84.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        editingRule = null
                        showRuleDialog = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("add_recurring_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("New Recurring")
                }
                OutlinedButton(
                    onClick = onProcessDueNow,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Post Due")
                }
            }
        }

        if (appData.recurringRules.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No recurring schedules",
                    subtitle = "Automate monthly salary, rent, subscriptions, or loan payments on a daily, weekly, monthly, or yearly cycle.",
                    icon = HisoraIcons.Autorenew
                )
            }
        } else {
            items(appData.recurringRules.size, key = { appData.recurringRules[it].id }) { idx ->
                val rule = appData.recurringRules[idx]
                val isIncome = rule.parsedType == TransactionType.INCOME
                val bucket = if (isIncome) rule.sourceName ?: "Income" else rule.categoryName ?: "Expense"

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            editingRule = rule
                            showRuleDialog = true
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(bucket, style = MaterialTheme.typography.titleMedium)
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = rule.parsedFrequency.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (rule.description.isNotBlank()) {
                                    Text(
                                        text = rule.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            CurrencyAmountText(
                                amount = if (isIncome) rule.amount else -rule.amount,
                                currencySymbol = currencySymbol,
                                color = if (isIncome) semantic.income else semantic.expense,
                                showPlusSign = isIncome
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Next due: ${formatDateDisplay(rule.nextDueDateMillis)} • ${rule.paymentMethodName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = rule.active,
                                    onCheckedChange = { onToggleActive(rule.id, it) }
                                )
                                IconButton(onClick = { onDeleteRecurring(rule.id) }) {
                                    Icon(
                                        HisoraIcons.DeleteOutline,
                                        contentDescription = "Delete recurring rule",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRuleDialog) {
        val activeSources = remember(appData.incomeSources, editingRule) {
            appData.incomeSources.filter { (!it.archived && it.active) || it.id == editingRule?.sourceId }
        }
        val activeCategories = remember(appData.expenseCategories, editingRule) {
            appData.expenseCategories.filter { (!it.archived && it.active) || it.id == editingRule?.categoryId }
        }
        val activeMethods = remember(appData.paymentMethods, editingRule) {
            appData.paymentMethods.filter { (!it.archived && it.active) || it.id == editingRule?.paymentMethodId }
        }

        var type by remember { mutableStateOf(editingRule?.parsedType ?: TransactionType.EXPENSE) }
        var amountText by remember {
            mutableStateOf(
                editingRule?.amount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: ""
            )
        }
        var description by remember { mutableStateOf(editingRule?.description ?: "") }
        var frequency by remember { mutableStateOf(editingRule?.parsedFrequency ?: RecurrenceFrequency.MONTHLY) }
        var sourceId by remember { mutableStateOf(editingRule?.sourceId ?: activeSources.firstOrNull()?.id.orEmpty()) }
        var categoryId by remember { mutableStateOf(editingRule?.categoryId ?: activeCategories.firstOrNull()?.id.orEmpty()) }
        var methodId by remember { mutableStateOf(editingRule?.paymentMethodId ?: activeMethods.firstOrNull()?.id.orEmpty()) }
        var startMillis by remember { mutableLongStateOf(editingRule?.startDateMillis ?: System.currentTimeMillis()) }
        var showStartPicker by remember { mutableStateOf(false) }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showRuleDialog = false },
            title = { Text(if (editingRule == null) "New Recurring Schedule" else "Edit Recurring Schedule") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        TransactionType.entries.forEachIndexed { idx, t ->
                            SegmentedButton(
                                selected = type == t,
                                onClick = { type = t },
                                shape = SegmentedButtonDefaults.itemShape(idx, 2)
                            ) { Text(t.label) }
                        }
                    }

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { s ->
                            val clean = s.filter { it.isDigit() || it == '.' }
                            if (clean.count { it == '.' } <= 1) {
                                amountText = clean
                                err = null
                            }
                        },
                        label = { Text("Amount ($currencySymbol)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Frequency", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RecurrenceFrequency.entries.forEach { freq ->
                            FilterChip(
                                selected = frequency == freq,
                                onClick = { frequency = freq },
                                label = { Text(freq.label) }
                            )
                        }
                    }

                    OutlinedButton(onClick = { showStartPicker = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Start / Next Due: ${formatDateDisplay(startMillis)}")
                    }

                    if (type == TransactionType.INCOME) {
                        Text("Income Source", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            activeSources.forEach { src ->
                                FilterChip(
                                    selected = sourceId == src.id,
                                    onClick = { sourceId = src.id },
                                    label = { Text(src.name) }
                                )
                            }
                        }
                    } else {
                        Text("Expense Category", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            activeCategories.forEach { cat ->
                                FilterChip(
                                    selected = categoryId == cat.id,
                                    onClick = { categoryId = cat.id },
                                    label = { Text(cat.name) }
                                )
                            }
                        }
                    }

                    Text("Payment Method", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        activeMethods.forEach { pm ->
                            FilterChip(
                                selected = methodId == pm.id,
                                onClick = { methodId = pm.id },
                                label = { Text(pm.name) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { if (it.length <= 200) description = it },
                        label = { Text("Description") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = amountText.toDoubleOrNull()
                    val pm = activeMethods.firstOrNull { it.id == methodId }
                    val src = activeSources.firstOrNull { it.id == sourceId }
                    val cat = activeCategories.firstOrNull { it.id == categoryId }
                    when {
                        amt == null || amt <= 0.0 -> err = "Enter a valid amount."
                        pm == null -> err = "Select a payment method."
                        type == TransactionType.INCOME && src == null -> err = "Select an income source."
                        type == TransactionType.EXPENSE && cat == null -> err = "Select an expense category."
                        else -> {
                            onSaveRecurring(
                                editingRule?.id,
                                type,
                                amt,
                                description,
                                pm,
                                if (type == TransactionType.INCOME) src else null,
                                if (type == TransactionType.EXPENSE) cat else null,
                                frequency,
                                startMillis,
                                editingRule?.active ?: true
                            )
                            showRuleDialog = false
                        }
                    }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRuleDialog = false }) { Text("Cancel") }
            }
        )

        if (showStartPicker) {
            val pickerState = rememberDatePickerState(initialSelectedDateMillis = startMillis)
            DatePickerDialog(
                onDismissRequest = { showStartPicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        pickerState.selectedDateMillis?.let { picked ->
                            startMillis = picked + 12L * 60L * 60L * 1000L
                        }
                        showStartPicker = false
                    }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showStartPicker = false }) { Text("Cancel") }
                }
            ) {
                DatePicker(state = pickerState)
            }
        }
    }
}
