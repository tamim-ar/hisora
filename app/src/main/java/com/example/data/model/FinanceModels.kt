package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TransactionType(val label: String) {
    INCOME("Income"),
    EXPENSE("Expense");

    companion object {
        fun fromRaw(raw: String?): TransactionType =
            entries.firstOrNull { it.name == raw } ?: EXPENSE
    }
}

enum class PaymentMethodType(val label: String) {
    CASH("Cash"),
    BANK_TRANSFER("Bank Transfer"),
    MOBILE_BANKING("Mobile Banking"),
    CARD("Card"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String?): PaymentMethodType =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class RecurrenceFrequency(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly");

    companion object {
        fun fromRaw(raw: String?): RecurrenceFrequency =
            entries.firstOrNull { it.name == raw } ?: MONTHLY
    }
}

enum class BudgetKind {
    OVERALL,
    CATEGORY;

    companion object {
        fun fromRaw(raw: String?): BudgetKind =
            entries.firstOrNull { it.name == raw } ?: CATEGORY
    }
}

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromRaw(raw: String?): ThemePreference =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

enum class ReportPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

data class CurrencyOption(
    val code: String,
    val symbol: String,
    val label: String
)

val SUPPORTED_CURRENCIES = listOf(
    CurrencyOption("USD", "$", "US Dollar ($)"),
    CurrencyOption("EUR", "€", "Euro (€)"),
    CurrencyOption("GBP", "£", "British Pound (£)"),
    CurrencyOption("BDT", "৳", "Bangladeshi Taka (৳)"),
    CurrencyOption("INR", "₹", "Indian Rupee (₹)"),
    CurrencyOption("JPY", "¥", "Japanese Yen (¥)"),
    CurrencyOption("CAD", "C$", "Canadian Dollar (C$)"),
    CurrencyOption("AUD", "A$", "Australian Dollar (A$)"),
    CurrencyOption("SGD", "S$", "Singapore Dollar (S$)"),
    CurrencyOption("AED", "د.إ", "UAE Dirham (د.إ)")
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val currencyCode: String = "USD",
    val currencySymbol: String = "$",
    val themePreference: String = ThemePreference.SYSTEM.name,
    val budgetAlertPercent: Long = 80L,
    val autoProcessRecurring: Boolean = true,
    val weekStartDay: Long = 1L,
    val seededDefaults: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedTheme: ThemePreference
        get() = ThemePreference.fromRaw(themePreference)
}

@Keep
@IgnoreExtraProperties
data class IncomeSource(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val iconKey: String = "salary",
    val colorHex: String = "#0D9468",
    val baseEarnings: Boolean = false,
    val active: Boolean = true,
    val archived: Boolean = false,
    val defaultItem: Boolean = false,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExpenseCategory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val iconKey: String = "personal",
    val colorHex: String = "#D1434F",
    val active: Boolean = true,
    val archived: Boolean = false,
    val defaultItem: Boolean = false,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentMethod(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val methodType: String = PaymentMethodType.CASH.name,
    val iconKey: String = "cash",
    val colorHex: String = "#2563EB",
    val active: Boolean = true,
    val archived: Boolean = false,
    val defaultItem: Boolean = false,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedMethodType: PaymentMethodType
        get() = PaymentMethodType.fromRaw(methodType)
}

@Keep
@IgnoreExtraProperties
data class TransactionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = TransactionType.EXPENSE.name,
    val amount: Double = 0.0,
    val dateMillis: Long = 0L,
    val dateKey: String = "",
    val yearMonth: String = "",
    val year: Long = 2026L,
    val description: String = "",
    val paymentMethodId: String = "",
    val paymentMethodName: String = "",
    val sourceId: String? = null,
    val sourceName: String? = null,
    val categoryId: String? = null,
    val categoryName: String? = null,
    val recurringRuleId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedType: TransactionType
        get() = TransactionType.fromRaw(type)
}

@Keep
@IgnoreExtraProperties
data class BudgetLimit(
    @DocumentId val id: String = "",
    val userId: String = "",
    val yearMonth: String = "",
    val kind: String = BudgetKind.CATEGORY.name,
    val categoryId: String? = null,
    val categoryName: String? = null,
    val limitAmount: Double = 0.0,
    val alertThresholdPercent: Long = 80L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedKind: BudgetKind
        get() = BudgetKind.fromRaw(kind)
}

@Keep
@IgnoreExtraProperties
data class RecurringTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = TransactionType.EXPENSE.name,
    val amount: Double = 0.0,
    val description: String = "",
    val paymentMethodId: String = "",
    val paymentMethodName: String = "",
    val sourceId: String? = null,
    val sourceName: String? = null,
    val categoryId: String? = null,
    val categoryName: String? = null,
    val frequency: String = RecurrenceFrequency.MONTHLY.name,
    val startDateMillis: Long = 0L,
    val nextDueDateMillis: Long = 0L,
    val lastProcessedDateMillis: Long? = null,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedType: TransactionType
        get() = TransactionType.fromRaw(type)

    val parsedFrequency: RecurrenceFrequency
        get() = RecurrenceFrequency.fromRaw(frequency)
}
