package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.domain.MonthlyDashboardMetrics
import com.example.domain.SpreadsheetSummaryRow
import com.example.domain.formatCurrency
import com.example.domain.parseYearMonth
import com.example.ui.components.CurrencyAmountText
import com.example.ui.components.DailyExpenseSummaryChartCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExpenseDistributionDonutCard
import com.example.ui.components.IncomeSourceDistributionCard
import com.example.ui.components.MonthYearSelectorBar
import com.example.ui.components.MonthlyIncomeVsExpenseChartCard
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalHisoraColors
import com.example.ui.viewmodel.HisoraAppData
import java.util.Locale

@Composable
fun DashboardScreen(
    appData: HisoraAppData,
    metrics: MonthlyDashboardMetrics,
    selectedYearMonth: String,
    onStepMonth: (Int) -> Unit,
    onSelectYearMonth: (String) -> Unit,
    onQuickAddTransaction: (TransactionType) -> Unit,
    onEditTransaction: (TransactionRecord) -> Unit,
    onNavigateToLedger: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currencySymbol = appData.profile?.currencySymbol ?: "$"
    val (selectedYear, _) = parseYearMonth(selectedYearMonth)
    val sourceMap = appData.incomeSources.associateBy { it.id }
    val categoryMap = appData.expenseCategories.associateBy { it.id }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                MonthYearSelectorBar(
                    yearMonth = selectedYearMonth,
                    onStepMonth = onStepMonth,
                    onSelectYearMonth = onSelectYearMonth
                )
            }

            item {
                NetSavingsHeroCard(
                    metrics = metrics,
                    currencySymbol = currencySymbol,
                    onQuickAdd = onQuickAddTransaction
                )
            }

            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        KpiMetricCard(
                            title = "Salary / Base Earnings",
                            subtitle = "Primary recurring base sources",
                            amount = metrics.salaryBaseEarnings,
                            currencySymbol = currencySymbol,
                            accentColor = LocalHisoraColors.current.income,
                            icon = Icons.Default.ArrowDownward,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            title = "Other Income Sources",
                            subtitle = "Business, freelance, rental & more",
                            amount = metrics.otherSourcesIncome,
                            currencySymbol = currencySymbol,
                            accentColor = MaterialTheme.colorScheme.secondary,
                            icon = Icons.Default.ArrowDownward,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            title = "Total Income",
                            subtitle = "Sum of all income entries",
                            amount = metrics.totalIncome,
                            currencySymbol = currencySymbol,
                            accentColor = LocalHisoraColors.current.income,
                            icon = Icons.Default.Savings,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            title = "Total Expenses",
                            subtitle = "Sum of all expense entries",
                            amount = metrics.totalExpenses,
                            currencySymbol = currencySymbol,
                            accentColor = LocalHisoraColors.current.expense,
                            icon = Icons.Default.ArrowUpward,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KpiMetricCard(
                                title = "Salary / Base",
                                subtitle = "Base earnings",
                                amount = metrics.salaryBaseEarnings,
                                currencySymbol = currencySymbol,
                                accentColor = LocalHisoraColors.current.income,
                                icon = Icons.Default.ArrowDownward,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMetricCard(
                                title = "Other Income",
                                subtitle = "Non-base sources",
                                amount = metrics.otherSourcesIncome,
                                currencySymbol = currencySymbol,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                icon = Icons.Default.ArrowDownward,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KpiMetricCard(
                                title = "Total Income",
                                subtitle = "All income",
                                amount = metrics.totalIncome,
                                currencySymbol = currencySymbol,
                                accentColor = LocalHisoraColors.current.income,
                                icon = Icons.Default.Savings,
                                modifier = Modifier.weight(1f)
                            )
                            KpiMetricCard(
                                title = "Total Expenses",
                                subtitle = "All expenses",
                                amount = metrics.totalExpenses,
                                currencySymbol = currencySymbol,
                                accentColor = LocalHisoraColors.current.expense,
                                icon = Icons.Default.ArrowUpward,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                SpreadsheetFormulaCard(
                    metrics = metrics,
                    currencySymbol = currencySymbol
                )
            }

            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ExpenseDistributionDonutCard(
                            slices = metrics.expenseCategoryDistribution,
                            totalExpenses = metrics.totalExpenses,
                            currencySymbol = currencySymbol,
                            modifier = Modifier.weight(1f)
                        )
                        IncomeSourceDistributionCard(
                            slices = metrics.incomeSourceDistribution,
                            totalIncome = metrics.totalIncome,
                            currencySymbol = currencySymbol,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        ExpenseDistributionDonutCard(
                            slices = metrics.expenseCategoryDistribution,
                            totalExpenses = metrics.totalExpenses,
                            currencySymbol = currencySymbol
                        )
                        IncomeSourceDistributionCard(
                            slices = metrics.incomeSourceDistribution,
                            totalIncome = metrics.totalIncome,
                            currencySymbol = currencySymbol
                        )
                    }
                }
            }

            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        DailyExpenseSummaryChartCard(
                            dailySummaries = metrics.dailySummaries,
                            currencySymbol = currencySymbol,
                            modifier = Modifier.weight(1f)
                        )
                        MonthlyIncomeVsExpenseChartCard(
                            year = selectedYear,
                            monthlyPoints = metrics.yearlyMonthlyComparison,
                            currencySymbol = currencySymbol,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        DailyExpenseSummaryChartCard(
                            dailySummaries = metrics.dailySummaries,
                            currencySymbol = currencySymbol
                        )
                        MonthlyIncomeVsExpenseChartCard(
                            year = selectedYear,
                            monthlyPoints = metrics.yearlyMonthlyComparison,
                            currencySymbol = currencySymbol
                        )
                    }
                }
            }

            item {
                SpreadsheetSummaryTableCard(
                    rows = metrics.spreadsheetRows,
                    totalIncome = metrics.totalIncome,
                    totalExpenses = metrics.totalExpenses,
                    netSavings = metrics.netSavings,
                    currencySymbol = currencySymbol
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Transactions",
                        style = MaterialTheme.typography.titleLarge
                    )
                    TextButton(onClick = onNavigateToLedger) {
                        Text("See Full Ledger")
                    }
                }
            }

            if (metrics.recentTransactions.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No entries for this month",
                        subtitle = "Log your first income or expense transaction to see live spreadsheet totals and charts.",
                        actionLabel = "Add Expense",
                        onAction = { onQuickAddTransaction(TransactionType.EXPENSE) }
                    )
                }
            } else {
                items(
                    count = metrics.recentTransactions.size,
                    key = { idx -> metrics.recentTransactions[idx].id }
                ) { idx ->
                    val tx = metrics.recentTransactions[idx]
                    val isIncome = tx.parsedType == TransactionType.INCOME
                    val accentHex = if (isIncome) {
                        sourceMap[tx.sourceId]?.colorHex
                    } else {
                        categoryMap[tx.categoryId]?.colorHex
                    }
                    val iconKey = if (isIncome) {
                        sourceMap[tx.sourceId]?.iconKey ?: "salary"
                    } else {
                        categoryMap[tx.categoryId]?.iconKey ?: "personal"
                    }
                    TransactionRowCard(
                        transaction = tx,
                        currencySymbol = currencySymbol,
                        accentHex = accentHex,
                        iconKey = iconKey,
                        onClick = { onEditTransaction(tx) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun NetSavingsHeroCard(
    metrics: MonthlyDashboardMetrics,
    currencySymbol: String,
    onQuickAdd: (TransactionType) -> Unit
) {
    val semantic = LocalHisoraColors.current
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF0C3D2F),
            Color(0xFF155D47),
            Color(0xFF0E4738)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(gradient)
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Net Savings",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFBBEAD6)
                    )
                    Text(
                        text = formatCurrency(metrics.netSavings, currencySymbol, showPlusSign = metrics.netSavings > 0),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = if (metrics.netSavings >= 0) Color.White else Color(0xFFFFB4AB),
                        modifier = Modifier.testTag("dashboard_net_savings")
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Savings Rate",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD6F5E7)
                        )
                        Text(
                            text = "${String.format(Locale.US, "%.1f", metrics.savingsRatePercent)}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFFFDE6B8)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onQuickAdd(TransactionType.INCOME) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.income,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_income_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Income")
                }
                Button(
                    onClick = { onQuickAdd(TransactionType.EXPENSE) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.18f),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_expense_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Expense")
                }
            }
        }
    }
}

@Composable
private fun KpiMetricCard(
    title: String,
    subtitle: String,
    amount: Double,
    currencySymbol: String,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            CurrencyAmountText(
                amount = amount,
                currencySymbol = currencySymbol,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SpreadsheetFormulaCard(
    metrics: MonthlyDashboardMetrics,
    currencySymbol: String
) {
    val semantic = LocalHisoraColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Calculate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Monthly Formula Summary",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            FormulaRow(
                formula = "Total Income = Sum of All Income Transactions",
                value = formatCurrency(metrics.totalIncome, currencySymbol),
                valueColor = semantic.income
            )
            FormulaRow(
                formula = "Total Expenses = Sum of All Expense Transactions",
                value = formatCurrency(metrics.totalExpenses, currencySymbol),
                valueColor = semantic.expense
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FormulaRow(
                formula = "Net Savings = Total Income − Total Expenses",
                value = formatCurrency(metrics.netSavings, currencySymbol),
                valueColor = if (metrics.netSavings >= 0) semantic.income else semantic.expense,
                isBold = true
            )
        }
    }
}

@Composable
private fun FormulaRow(
    formula: String,
    value: String,
    valueColor: Color,
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formula,
            style = if (isBold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            color = if (isBold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = if (isBold) 15.sp else 13.5.sp,
            color = valueColor
        )
    }
}

@Composable
private fun SpreadsheetSummaryTableCard(
    rows: List<SpreadsheetSummaryRow>,
    totalIncome: Double,
    totalExpenses: Double,
    netSavings: Double,
    currencySymbol: String
) {
    val semantic = LocalHisoraColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TableChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text("Spreadsheet Ledger Breakdown", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Source & category totals with share and budget comparison",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Table Header
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Item", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1.3f))
                    Text("Type", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(0.9f))
                    Text("Share", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(0.6f))
                    Text("Actual", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                }
            }

            if (rows.isEmpty()) {
                Text(
                    text = "Add income or expense entries to populate the monthly sheet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                rows.forEach { row ->
                    val isIncomeRow = row.kind.contains("Income")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.3f)) {
                            Text(
                                text = row.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (row.budget != null) {
                                Text(
                                    text = "Limit ${formatCurrency(row.budget, currencySymbol)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (row.actual > row.budget) semantic.expense else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = row.kind,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isIncomeRow) semantic.income else semantic.expense,
                            modifier = Modifier.weight(0.9f)
                        )
                        Text(
                            text = "${String.format(Locale.US, "%.1f", row.sharePercent)}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(0.6f)
                        )
                        Text(
                            text = formatCurrency(row.actual, currencySymbol),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Net = ${formatCurrency(totalIncome, currencySymbol)} − ${formatCurrency(totalExpenses, currencySymbol)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatCurrency(netSavings, currencySymbol),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = if (netSavings >= 0) semantic.income else semantic.expense
                    )
                }
            }
        }
    }
}
