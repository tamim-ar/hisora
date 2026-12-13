package com.example

import com.example.data.model.BudgetKind
import com.example.data.model.BudgetLimit
import com.example.data.model.ExpenseCategory
import com.example.data.model.IncomeSource
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.domain.BudgetHealthStatus
import com.example.domain.FinanceAnalytics
import com.example.domain.TransactionFilter
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {

    private val salarySource = IncomeSource(id = "src_salary", name = "Salary", baseEarnings = true)
    private val freelanceSource = IncomeSource(id = "src_freelance", name = "Freelancing", baseEarnings = false)
    private val livingCategory = ExpenseCategory(id = "cat_living", name = "Living")
    private val workCategory = ExpenseCategory(id = "cat_work", name = "Work")

    private val sampleTransactions = listOf(
        TransactionRecord(
            id = "tx1",
            type = TransactionType.INCOME.name,
            amount = 5000.0,
            dateMillis = 1765000000000L,
            dateKey = "2026-12-01",
            yearMonth = "2026-12",
            year = 2026L,
            description = "Monthly Salary",
            paymentMethodId = "pm_bank",
            paymentMethodName = "Bank Transfer",
            sourceId = "src_salary",
            sourceName = "Salary"
        ),
        TransactionRecord(
            id = "tx2",
            type = TransactionType.INCOME.name,
            amount = 1000.0,
            dateMillis = 1765100000000L,
            dateKey = "2026-12-05",
            yearMonth = "2026-12",
            year = 2026L,
            description = "Design project",
            paymentMethodId = "pm_bank",
            paymentMethodName = "Bank Transfer",
            sourceId = "src_freelance",
            sourceName = "Freelancing"
        ),
        TransactionRecord(
            id = "tx3",
            type = TransactionType.EXPENSE.name,
            amount = 1500.0,
            dateMillis = 1765200000000L,
            dateKey = "2026-12-06",
            yearMonth = "2026-12",
            year = 2026L,
            description = "Rent",
            paymentMethodId = "pm_bank",
            paymentMethodName = "Bank Transfer",
            categoryId = "cat_living",
            categoryName = "Living"
        ),
        TransactionRecord(
            id = "tx4",
            type = TransactionType.EXPENSE.name,
            amount = 500.0,
            dateMillis = 1765200000000L,
            dateKey = "2026-12-06",
            yearMonth = "2026-12",
            year = 2026L,
            description = "Software tools",
            paymentMethodId = "pm_card",
            paymentMethodName = "Card",
            categoryId = "cat_work",
            categoryName = "Work"
        )
    )

    @Test
    fun monthlyDashboardCalculatesFormulaAndDistributionsCorrectly() {
        val metrics = FinanceAnalytics.computeMonthlyDashboard(
            yearMonth = "2026-12",
            transactions = sampleTransactions,
            incomeSources = listOf(salarySource, freelanceSource),
            expenseCategories = listOf(livingCategory, workCategory),
            budgets = emptyList()
        )

        assertEquals(5000.0, metrics.salaryBaseEarnings, 0.001)
        assertEquals(1000.0, metrics.otherSourcesIncome, 0.001)
        assertEquals(6000.0, metrics.totalIncome, 0.001)
        assertEquals(2000.0, metrics.totalExpenses, 0.001)
        assertEquals(4000.0, metrics.netSavings, 0.001)
        assertEquals(75.0, metrics.expenseCategoryDistribution.first().percentage, 0.001)
        assertEquals(25.0, metrics.expenseCategoryDistribution.last().percentage, 0.001)
    }

    @Test
    fun budgetProgressDetectsWarningAndExceeded() {
        val budgets = listOf(
            BudgetLimit(
                id = "b1",
                yearMonth = "2026-12",
                kind = BudgetKind.CATEGORY.name,
                categoryId = "cat_living",
                categoryName = "Living",
                limitAmount = 1400.0,
                alertThresholdPercent = 80L
            ),
            BudgetLimit(
                id = "b2",
                yearMonth = "2026-12",
                kind = BudgetKind.CATEGORY.name,
                categoryId = "cat_work",
                categoryName = "Work",
                limitAmount = 600.0,
                alertThresholdPercent = 80L
            )
        )

        val progress = FinanceAnalytics.computeBudgetProgress("2026-12", budgets, sampleTransactions)
        val living = progress.first { it.budget.id == "b1" }
        val work = progress.first { it.budget.id == "b2" }

        assertEquals(BudgetHealthStatus.EXCEEDED, living.status)
        assertEquals(BudgetHealthStatus.WARNING, work.status)
    }

    @Test
    fun transactionFilteringSupportsTypeCategoryAndPaymentMethod() {
        val onlyCardExpenses = FinanceAnalytics.filterTransactions(
            sampleTransactions,
            TransactionFilter(
                type = TransactionType.EXPENSE,
                paymentMethodId = "pm_card"
            )
        )
        assertEquals(1, onlyCardExpenses.size)
        assertEquals("tx4", onlyCardExpenses.first().id)
    }
}
