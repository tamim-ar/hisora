package com.example.domain

import com.example.data.model.BudgetKind
import com.example.data.model.BudgetLimit
import com.example.data.model.ExpenseCategory
import com.example.data.model.IncomeSource
import com.example.data.model.RecurrenceFrequency
import com.example.data.model.ReportPeriod
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

fun currentYearMonth(): String = yearMonthFromMillis(System.currentTimeMillis())

fun currentDateKey(): String = dateKeyFromMillis(System.currentTimeMillis())

fun currentYear(): Int = yearFromMillis(System.currentTimeMillis()).toInt()

fun dateKeyFromMillis(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date(millis))
}

fun yearMonthFromMillis(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
    return sdf.format(Date(millis))
}

fun yearFromMillis(millis: Long): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    return cal.get(Calendar.YEAR).toLong()
}

fun endOfTodayMillis(): Long {
    val cal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }
    return cal.timeInMillis
}

fun startOfDayMillis(year: Int, monthZeroBased: Int, dayOfMonth: Int): Long {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthZeroBased)
        set(Calendar.DAY_OF_MONTH, dayOfMonth)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
}

fun millisFromDateKey(dateKey: String): Long {
    val parts = dateKey.split("-")
    if (parts.size != 3) return System.currentTimeMillis()
    val y = parts[0].toIntOrNull() ?: return System.currentTimeMillis()
    val m = (parts[1].toIntOrNull() ?: 1) - 1
    val d = parts[2].toIntOrNull() ?: 1
    return startOfDayMillis(y, m, d)
}

fun parseYearMonth(yearMonth: String): Pair<Int, Int> {
    val parts = yearMonth.split("-")
    val y = parts.getOrNull(0)?.toIntOrNull() ?: currentYear()
    val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12) ?: 1
    return y to m
}

fun shiftYearMonth(yearMonth: String, deltaMonths: Int): String {
    val (y, m) = parseYearMonth(yearMonth)
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, y)
        set(Calendar.MONTH, m - 1)
        set(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MONTH, deltaMonths)
    }
    return String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
}

fun formatYearMonthDisplay(yearMonth: String): String {
    val (y, m) = parseYearMonth(yearMonth)
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, y)
        set(Calendar.MONTH, m - 1)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
}

fun formatShortMonthName(monthOneBased: Int): String {
    val cal = Calendar.getInstance().apply {
        set(Calendar.MONTH, (monthOneBased - 1).coerceIn(0, 11))
        set(Calendar.DAY_OF_MONTH, 1)
    }
    return SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
}

fun formatDateDisplay(millis: Long): String {
    return SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(millis))
}

fun formatDateKeyDisplay(dateKey: String): String {
    return formatDateDisplay(millisFromDateKey(dateKey))
}

fun daysInMonth(year: Int, monthOneBased: Int): Int {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, (monthOneBased - 1).coerceIn(0, 11))
        set(Calendar.DAY_OF_MONTH, 1)
    }
    return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
}

fun firstDayOfMonthOffset(year: Int, monthOneBased: Int, weekStartDay: Int): Int {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, (monthOneBased - 1).coerceIn(0, 11))
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val dow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1, Mon=2..Sat=7
    return if (weekStartDay == 7) {
        // Sunday first: Sun->0, Mon->1..Sat->6
        dow - Calendar.SUNDAY
    } else {
        // Monday first: Mon->0..Sun->6
        (dow - Calendar.MONDAY + 7) % 7
    }
}

fun advanceRecurrenceMillis(currentMillis: Long, frequency: RecurrenceFrequency): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = currentMillis }
    when (frequency) {
        RecurrenceFrequency.DAILY -> cal.add(Calendar.DAY_OF_YEAR, 1)
        RecurrenceFrequency.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 1)
        RecurrenceFrequency.MONTHLY -> cal.add(Calendar.MONTH, 1)
        RecurrenceFrequency.YEARLY -> cal.add(Calendar.YEAR, 1)
    }
    return cal.timeInMillis
}

fun formatCurrency(amount: Double, symbol: String, showPlusSign: Boolean = false): String {
    val formatter = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))
    val formatted = formatter.format(abs(amount))
    val prefix = when {
        amount < 0 -> "-"
        showPlusSign && amount > 0 -> "+"
        else -> ""
    }
    return "$prefix$symbol$formatted"
}

fun formatCompactCurrency(amount: Double, symbol: String): String {
    val absVal = abs(amount)
    val sign = if (amount < 0) "-" else ""
    return when {
        absVal >= 1_000_000 -> String.format(Locale.US, "%s%s%.1fM", sign, symbol, absVal / 1_000_000.0)
        absVal >= 1_000 -> String.format(Locale.US, "%s%s%.1fk", sign, symbol, absVal / 1_000.0)
        else -> String.format(Locale.US, "%s%s%.0f", sign, symbol, absVal)
    }
}

data class DistributionSlice(
    val id: String,
    val name: String,
    val colorHex: String,
    val amount: Double,
    val percentage: Double,
    val isBaseEarnings: Boolean = false
)

data class DailySummaryPoint(
    val dayOfMonth: Int,
    val dateKey: String,
    val expenseAmount: Double,
    val incomeAmount: Double
)

data class MonthlyComparisonPoint(
    val monthOneBased: Int,
    val yearMonth: String,
    val label: String,
    val income: Double,
    val expenses: Double,
    val netSavings: Double
)

data class SpreadsheetSummaryRow(
    val label: String,
    val kind: String,
    val actual: Double,
    val sharePercent: Double,
    val budget: Double? = null
)

data class MonthlyDashboardMetrics(
    val yearMonth: String,
    val salaryBaseEarnings: Double,
    val otherSourcesIncome: Double,
    val totalIncome: Double,
    val totalExpenses: Double,
    val netSavings: Double,
    val savingsRatePercent: Double,
    val expenseCategoryDistribution: List<DistributionSlice>,
    val incomeSourceDistribution: List<DistributionSlice>,
    val dailySummaries: List<DailySummaryPoint>,
    val yearlyMonthlyComparison: List<MonthlyComparisonPoint>,
    val spreadsheetRows: List<SpreadsheetSummaryRow>,
    val recentTransactions: List<TransactionRecord>
)

enum class BudgetHealthStatus {
    ON_TRACK,
    WARNING,
    EXCEEDED
}

data class BudgetProgressItem(
    val budget: BudgetLimit,
    val spent: Double,
    val remaining: Double,
    val progressRatio: Float,
    val status: BudgetHealthStatus
)

data class PeriodMetrics(
    val label: String,
    val totalIncome: Double,
    val totalExpenses: Double,
    val netSavings: Double,
    val transactionCount: Int,
    val expenseDistribution: List<DistributionSlice>,
    val incomeDistribution: List<DistributionSlice>,
    val transactions: List<TransactionRecord>
)

data class PeriodComparisonReport(
    val current: PeriodMetrics,
    val previous: PeriodMetrics,
    val incomeDelta: Double,
    val incomeDeltaPercent: Double?,
    val expenseDelta: Double,
    val expenseDeltaPercent: Double?,
    val savingsDelta: Double
)

data class TransactionFilter(
    val type: TransactionType? = null,
    val yearMonth: String? = null,
    val year: Int? = null,
    val dateKey: String? = null,
    val categoryId: String? = null,
    val sourceId: String? = null,
    val paymentMethodId: String? = null,
    val query: String = ""
)

object FinanceAnalytics {

    fun filterTransactions(
        transactions: List<TransactionRecord>,
        filter: TransactionFilter
    ): List<TransactionRecord> {
        val q = filter.query.trim().lowercase(Locale.getDefault())
        return transactions.filter { tx ->
            if (filter.type != null && tx.parsedType != filter.type) return@filter false
            if (!filter.dateKey.isNullOrBlank() && tx.dateKey != filter.dateKey) return@filter false
            if (!filter.yearMonth.isNullOrBlank() && tx.yearMonth != filter.yearMonth) return@filter false
            if (filter.year != null && tx.year.toInt() != filter.year) return@filter false
            if (!filter.categoryId.isNullOrBlank() && tx.categoryId != filter.categoryId) return@filter false
            if (!filter.sourceId.isNullOrBlank() && tx.sourceId != filter.sourceId) return@filter false
            if (!filter.paymentMethodId.isNullOrBlank() && tx.paymentMethodId != filter.paymentMethodId) return@filter false
            if (q.isNotEmpty()) {
                val haystack = listOfNotNull(
                    tx.description,
                    tx.sourceName,
                    tx.categoryName,
                    tx.paymentMethodName,
                    tx.dateKey
                ).joinToString(" ").lowercase(Locale.getDefault())
                if (!haystack.contains(q)) return@filter false
            }
            true
        }
    }

    fun computeMonthlyDashboard(
        yearMonth: String,
        transactions: List<TransactionRecord>,
        incomeSources: List<IncomeSource>,
        expenseCategories: List<ExpenseCategory>,
        budgets: List<BudgetLimit>
    ): MonthlyDashboardMetrics {
        val sourceById = incomeSources.associateBy { it.id }
        val categoryById = expenseCategories.associateBy { it.id }
        val monthTxs = transactions.filter { it.yearMonth == yearMonth }

        val incomeTxs = monthTxs.filter { it.parsedType == TransactionType.INCOME }
        val expenseTxs = monthTxs.filter { it.parsedType == TransactionType.EXPENSE }

        var salaryBaseEarnings = 0.0
        var otherSourcesIncome = 0.0
        incomeTxs.forEach { tx ->
            val src = tx.sourceId?.let { sourceById[it] }
            val isBase = src?.baseEarnings ?: (tx.sourceName?.equals("Salary", ignoreCase = true) == true)
            if (isBase) {
                salaryBaseEarnings += tx.amount
            } else {
                otherSourcesIncome += tx.amount
            }
        }

        val totalIncome = incomeTxs.sumOf { it.amount }
        val totalExpenses = expenseTxs.sumOf { it.amount }
        val netSavings = totalIncome - totalExpenses
        val savingsRatePercent = if (totalIncome > 0.0) (netSavings / totalIncome) * 100.0 else 0.0

        val expenseDistribution = expenseTxs
            .groupBy { it.categoryId ?: (it.categoryName ?: "Uncategorized") }
            .map { (catKey, list) ->
                val sample = list.first()
                val cat = sample.categoryId?.let { categoryById[it] }
                val amount = list.sumOf { it.amount }
                DistributionSlice(
                    id = catKey,
                    name = cat?.name ?: sample.categoryName ?: "Uncategorized",
                    colorHex = cat?.colorHex ?: "#D1434F",
                    amount = amount,
                    percentage = if (totalExpenses > 0.0) (amount / totalExpenses) * 100.0 else 0.0
                )
            }
            .sortedByDescending { it.amount }

        val incomeDistribution = incomeTxs
            .groupBy { it.sourceId ?: (it.sourceName ?: "Other Income") }
            .map { (srcKey, list) ->
                val sample = list.first()
                val src = sample.sourceId?.let { sourceById[it] }
                val amount = list.sumOf { it.amount }
                DistributionSlice(
                    id = srcKey,
                    name = src?.name ?: sample.sourceName ?: "Other Income",
                    colorHex = src?.colorHex ?: "#0D9468",
                    amount = amount,
                    percentage = if (totalIncome > 0.0) (amount / totalIncome) * 100.0 else 0.0,
                    isBaseEarnings = src?.baseEarnings ?: false
                )
            }
            .sortedByDescending { it.amount }

        val (year, month) = parseYearMonth(yearMonth)
        val totalDays = daysInMonth(year, month)
        val dailyByDate = monthTxs.groupBy { it.dateKey }
        val dailySummaries = (1..totalDays).map { day ->
            val dk = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
            val dayTxs = dailyByDate[dk].orEmpty()
            DailySummaryPoint(
                dayOfMonth = day,
                dateKey = dk,
                expenseAmount = dayTxs.filter { it.parsedType == TransactionType.EXPENSE }.sumOf { it.amount },
                incomeAmount = dayTxs.filter { it.parsedType == TransactionType.INCOME }.sumOf { it.amount }
            )
        }

        val yearTxs = transactions.filter { it.year.toInt() == year }.groupBy { it.yearMonth }
        val yearlyComparison = (1..12).map { m ->
            val ym = String.format(Locale.US, "%04d-%02d", year, m)
            val list = yearTxs[ym].orEmpty()
            val inc = list.filter { it.parsedType == TransactionType.INCOME }.sumOf { it.amount }
            val exp = list.filter { it.parsedType == TransactionType.EXPENSE }.sumOf { it.amount }
            MonthlyComparisonPoint(
                monthOneBased = m,
                yearMonth = ym,
                label = formatShortMonthName(m),
                income = inc,
                expenses = exp,
                netSavings = inc - exp
            )
        }

        val monthBudgetsByCat = budgets
            .filter { it.yearMonth == yearMonth && it.parsedKind == BudgetKind.CATEGORY && !it.categoryId.isNullOrBlank() }
            .associateBy { it.categoryId!! }

        val spreadsheetRows = buildList {
            incomeDistribution.forEach { slice ->
                add(
                    SpreadsheetSummaryRow(
                        label = slice.name,
                        kind = if (slice.isBaseEarnings) "Base Income" else "Income",
                        actual = slice.amount,
                        sharePercent = slice.percentage,
                        budget = null
                    )
                )
            }
            expenseDistribution.forEach { slice ->
                add(
                    SpreadsheetSummaryRow(
                        label = slice.name,
                        kind = "Expense",
                        actual = slice.amount,
                        sharePercent = slice.percentage,
                        budget = monthBudgetsByCat[slice.id]?.limitAmount
                    )
                )
            }
        }

        return MonthlyDashboardMetrics(
            yearMonth = yearMonth,
            salaryBaseEarnings = salaryBaseEarnings,
            otherSourcesIncome = otherSourcesIncome,
            totalIncome = totalIncome,
            totalExpenses = totalExpenses,
            netSavings = netSavings,
            savingsRatePercent = savingsRatePercent,
            expenseCategoryDistribution = expenseDistribution,
            incomeSourceDistribution = incomeDistribution,
            dailySummaries = dailySummaries,
            yearlyMonthlyComparison = yearlyComparison,
            spreadsheetRows = spreadsheetRows,
            recentTransactions = monthTxs.take(10)
        )
    }

    fun computeBudgetProgress(
        yearMonth: String,
        budgets: List<BudgetLimit>,
        transactions: List<TransactionRecord>
    ): List<BudgetProgressItem> {
        val monthExpenses = transactions.filter {
            it.yearMonth == yearMonth && it.parsedType == TransactionType.EXPENSE
        }
        val totalMonthExpenses = monthExpenses.sumOf { it.amount }
        val expensesByCat = monthExpenses.groupBy { it.categoryId.orEmpty() }
            .mapValues { (_, list) -> list.sumOf { it.amount } }

        return budgets
            .filter { it.yearMonth == yearMonth }
            .map { budget ->
                val spent = if (budget.parsedKind == BudgetKind.OVERALL) {
                    totalMonthExpenses
                } else {
                    expensesByCat[budget.categoryId.orEmpty()] ?: 0.0
                }
                val limit = budget.limitAmount.coerceAtLeast(0.01)
                val ratio = (spent / limit).toFloat()
                val threshold = budget.alertThresholdPercent.toFloat() / 100f
                val status = when {
                    ratio >= 1.0f -> BudgetHealthStatus.EXCEEDED
                    ratio >= threshold -> BudgetHealthStatus.WARNING
                    else -> BudgetHealthStatus.ON_TRACK
                }
                BudgetProgressItem(
                    budget = budget,
                    spent = spent,
                    remaining = budget.limitAmount - spent,
                    progressRatio = ratio,
                    status = status
                )
            }
            .sortedBy { it.budget.parsedKind }
    }

    fun computePeriodComparison(
        period: ReportPeriod,
        anchorMillis: Long,
        comparisonOffset: Int, // typically -1 for previous period, -2, etc.
        transactions: List<TransactionRecord>,
        incomeSources: List<IncomeSource>,
        expenseCategories: List<ExpenseCategory>
    ): PeriodComparisonReport {
        val (curStart, curEnd, curLabel) = periodWindow(period, anchorMillis, 0)
        val (prevStart, prevEnd, prevLabel) = periodWindow(period, anchorMillis, comparisonOffset)

        val currentMetrics = buildPeriodMetrics(
            label = curLabel,
            txs = transactions.filter { it.dateMillis in curStart..curEnd },
            incomeSources = incomeSources,
            expenseCategories = expenseCategories
        )
        val prevMetrics = buildPeriodMetrics(
            label = prevLabel,
            txs = transactions.filter { it.dateMillis in prevStart..prevEnd },
            incomeSources = incomeSources,
            expenseCategories = expenseCategories
        )

        val incDelta = currentMetrics.totalIncome - prevMetrics.totalIncome
        val incDeltaPct = if (prevMetrics.totalIncome > 0.0) (incDelta / prevMetrics.totalIncome) * 100.0 else null
        val expDelta = currentMetrics.totalExpenses - prevMetrics.totalExpenses
        val expDeltaPct = if (prevMetrics.totalExpenses > 0.0) (expDelta / prevMetrics.totalExpenses) * 100.0 else null

        return PeriodComparisonReport(
            current = currentMetrics,
            previous = prevMetrics,
            incomeDelta = incDelta,
            incomeDeltaPercent = incDeltaPct,
            expenseDelta = expDelta,
            expenseDeltaPercent = expDeltaPct,
            savingsDelta = currentMetrics.netSavings - prevMetrics.netSavings
        )
    }

    private fun buildPeriodMetrics(
        label: String,
        txs: List<TransactionRecord>,
        incomeSources: List<IncomeSource>,
        expenseCategories: List<ExpenseCategory>
    ): PeriodMetrics {
        val sourceById = incomeSources.associateBy { it.id }
        val categoryById = expenseCategories.associateBy { it.id }
        val incomeTxs = txs.filter { it.parsedType == TransactionType.INCOME }
        val expenseTxs = txs.filter { it.parsedType == TransactionType.EXPENSE }
        val totalInc = incomeTxs.sumOf { it.amount }
        val totalExp = expenseTxs.sumOf { it.amount }

        val expDist = expenseTxs.groupBy { it.categoryId ?: (it.categoryName ?: "Other") }
            .map { (key, list) ->
                val sample = list.first()
                val cat = sample.categoryId?.let { categoryById[it] }
                val amt = list.sumOf { it.amount }
                DistributionSlice(
                    id = key,
                    name = cat?.name ?: sample.categoryName ?: "Other",
                    colorHex = cat?.colorHex ?: "#D1434F",
                    amount = amt,
                    percentage = if (totalExp > 0.0) (amt / totalExp) * 100.0 else 0.0
                )
            }
            .sortedByDescending { it.amount }

        val incDist = incomeTxs.groupBy { it.sourceId ?: (it.sourceName ?: "Other") }
            .map { (key, list) ->
                val sample = list.first()
                val src = sample.sourceId?.let { sourceById[it] }
                val amt = list.sumOf { it.amount }
                DistributionSlice(
                    id = key,
                    name = src?.name ?: sample.sourceName ?: "Other",
                    colorHex = src?.colorHex ?: "#0D9468",
                    amount = amt,
                    percentage = if (totalInc > 0.0) (amt / totalInc) * 100.0 else 0.0,
                    isBaseEarnings = src?.baseEarnings ?: false
                )
            }
            .sortedByDescending { it.amount }

        return PeriodMetrics(
            label = label,
            totalIncome = totalInc,
            totalExpenses = totalExp,
            netSavings = totalInc - totalExp,
            transactionCount = txs.size,
            expenseDistribution = expDist,
            incomeDistribution = incDist,
            transactions = txs
        )
    }

    private fun periodWindow(period: ReportPeriod, anchorMillis: Long, offset: Int): Triple<Long, Long, String> {
        val cal = Calendar.getInstance().apply { timeInMillis = anchorMillis }
        return when (period) {
            ReportPeriod.DAILY -> {
                cal.add(Calendar.DAY_OF_YEAR, offset)
                setStartOfDay(cal)
                val start = cal.timeInMillis
                setEndOfDay(cal)
                val end = cal.timeInMillis
                val label = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(start))
                Triple(start, end, label)
            }
            ReportPeriod.WEEKLY -> {
                cal.firstDayOfWeek = Calendar.MONDAY
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                cal.add(Calendar.WEEK_OF_YEAR, offset)
                setStartOfDay(cal)
                val start = cal.timeInMillis
                cal.add(Calendar.DAY_OF_YEAR, 6)
                setEndOfDay(cal)
                val end = cal.timeInMillis
                val fmt = SimpleDateFormat("MMM d", Locale.getDefault())
                val label = "${fmt.format(Date(start))} – ${fmt.format(Date(end))}"
                Triple(start, end, label)
            }
            ReportPeriod.MONTHLY -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.add(Calendar.MONTH, offset)
                setStartOfDay(cal)
                val start = cal.timeInMillis
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
                setEndOfDay(cal)
                val end = cal.timeInMillis
                val label = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(start))
                Triple(start, end, label)
            }
            ReportPeriod.YEARLY -> {
                cal.set(Calendar.MONTH, Calendar.JANUARY)
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.add(Calendar.YEAR, offset)
                setStartOfDay(cal)
                val start = cal.timeInMillis
                cal.set(Calendar.MONTH, Calendar.DECEMBER)
                cal.set(Calendar.DAY_OF_MONTH, 31)
                setEndOfDay(cal)
                val end = cal.timeInMillis
                val label = cal.get(Calendar.YEAR).toString()
                Triple(start, end, label)
            }
        }
    }

    private fun setStartOfDay(cal: Calendar) {
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
    }

    private fun setEndOfDay(cal: Calendar) {
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
    }
}
