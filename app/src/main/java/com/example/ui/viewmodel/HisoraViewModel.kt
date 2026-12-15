package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.HisoraRepository
import com.example.data.firebase.friendlyFirestoreMessage
import com.example.data.model.BudgetKind
import com.example.data.model.BudgetLimit
import com.example.data.model.ExpenseCategory
import com.example.data.model.IncomeSource
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentMethodType
import com.example.data.model.RecurrenceFrequency
import com.example.data.model.RecurringTransaction
import com.example.data.model.ReportPeriod
import com.example.data.model.ThemePreference
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.domain.BudgetProgressItem
import com.example.domain.FinanceAnalytics
import com.example.domain.MonthlyDashboardMetrics
import com.example.domain.PeriodComparisonReport
import com.example.domain.TransactionFilter
import com.example.domain.currentDateKey
import com.example.domain.currentYearMonth
import com.example.domain.shiftYearMonth
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class HisoraAppData(
    val profile: UserProfile?,
    val incomeSources: List<IncomeSource>,
    val expenseCategories: List<ExpenseCategory>,
    val paymentMethods: List<PaymentMethod>,
    val transactions: List<TransactionRecord>,
    val budgets: List<BudgetLimit>,
    val recurringRules: List<RecurringTransaction>
)

class HisoraViewModel(
    private val repository: HisoraRepository,
    private val currentUserId: String,
    private val currentFirebaseUser: FirebaseUser
) : ViewModel() {

    private val _selectedYearMonth = MutableStateFlow(currentYearMonth())
    val selectedYearMonth: StateFlow<String> = _selectedYearMonth.asStateFlow()

    private val _selectedDateKey = MutableStateFlow(currentDateKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val _transactionFilter = MutableStateFlow(TransactionFilter(yearMonth = currentYearMonth()))
    val transactionFilter: StateFlow<TransactionFilter> = _transactionFilter.asStateFlow()

    private val _reportPeriod = MutableStateFlow(ReportPeriod.MONTHLY)
    val reportPeriod: StateFlow<ReportPeriod> = _reportPeriod.asStateFlow()

    private val _reportAnchorMillis = MutableStateFlow(System.currentTimeMillis())
    val reportAnchorMillis: StateFlow<Long> = _reportAnchorMillis.asStateFlow()

    private val _comparisonOffset = MutableStateFlow(-1)
    val comparisonOffset: StateFlow<Int> = _comparisonOffset.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val events = _events.asSharedFlow()

    private val _syncAttempt = MutableStateFlow(0)
    private var hasAutoProcessedRecurring = false

    private fun <T> Flow<T>.toUiState(fallbackError: String): Flow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .retryWhen { cause, attempt ->
                val firestoreError = generateSequence(cause) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && cause is CancellationException) throw cause
                val activeUid = Firebase.auth.currentUser?.uid
                if (activeUid == currentUserId &&
                    firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED &&
                    attempt < 2
                ) {
                    runCatching { currentFirebaseUser.getIdToken(true).await() }
                    delay(350L * (attempt + 1))
                    runCatching { repository.ensureUserInitialized(currentFirebaseUser) }
                    true
                } else {
                    false
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (Firebase.auth.currentUser?.uid != currentUserId) {
                    emit(UiState.Loading)
                } else {
                    emit(UiState.Error(friendlyFirestoreMessage(firestoreError ?: error, fallbackError)))
                }
            }

    private fun buildRawDataFlow(): Flow<HisoraAppData> = combine(
        repository.observeUserProfile(currentUserId),
        repository.observeIncomeSources(currentUserId),
        repository.observeExpenseCategories(currentUserId),
        repository.observePaymentMethods(currentUserId),
        repository.observeTransactions(currentUserId)
    ) { profile, sources, categories, methods, txs ->
        HisoraAppData(
            profile = profile,
            incomeSources = sources,
            expenseCategories = categories,
            paymentMethods = methods,
            transactions = txs,
            budgets = emptyList(),
            recurringRules = emptyList()
        )
    }.combine(repository.observeBudgets(currentUserId)) { data, budgets ->
        data.copy(budgets = budgets)
    }.combine(repository.observeRecurringTransactions(currentUserId)) { data, recurring ->
        data.copy(recurringRules = recurring)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val appDataState: StateFlow<UiState<HisoraAppData>> = _syncAttempt
        .flatMapLatest {
            buildRawDataFlow().toUiState("Unable to load your financial data.")
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(0L),
            initialValue = UiState.Loading
        )

    val dashboardMetrics: StateFlow<MonthlyDashboardMetrics?> = combine(
        appDataState,
        _selectedYearMonth
    ) { state, ym ->
        val data = (state as? UiState.Success)?.data ?: return@combine null
        FinanceAnalytics.computeMonthlyDashboard(
            yearMonth = ym,
            transactions = data.transactions,
            incomeSources = data.incomeSources,
            expenseCategories = data.expenseCategories,
            budgets = data.budgets
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(0L), null)

    val filteredTransactions: StateFlow<List<TransactionRecord>> = combine(
        appDataState,
        _transactionFilter
    ) { state, filter ->
        val data = (state as? UiState.Success)?.data ?: return@combine emptyList()
        FinanceAnalytics.filterTransactions(data.transactions, filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(0L), emptyList())

    val budgetProgress: StateFlow<List<BudgetProgressItem>> = combine(
        appDataState,
        _selectedYearMonth
    ) { state, ym ->
        val data = (state as? UiState.Success)?.data ?: return@combine emptyList()
        FinanceAnalytics.computeBudgetProgress(ym, data.budgets, data.transactions)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(0L), emptyList())

    val periodComparison: StateFlow<PeriodComparisonReport?> = combine(
        appDataState,
        _reportPeriod,
        _reportAnchorMillis,
        _comparisonOffset
    ) { state, period, anchor, offset ->
        val data = (state as? UiState.Success)?.data ?: return@combine null
        FinanceAnalytics.computePeriodComparison(
            period = period,
            anchorMillis = anchor,
            comparisonOffset = offset,
            transactions = data.transactions,
            incomeSources = data.incomeSources,
            expenseCategories = data.expenseCategories
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(0L), null)

    init {
        viewModelScope.launch {
            val initResult = repository.ensureUserInitialized(currentFirebaseUser)
            if (initResult.isFailure) {
                initResult.exceptionOrNull()?.let { err ->
                    _events.tryEmit(friendlyFirestoreMessage(err, "Failed to initialize account defaults."))
                }
            }
        }
        viewModelScope.launch {
            appDataState.collect { state ->
                val data = (state as? UiState.Success)?.data ?: return@collect
                if (!hasAutoProcessedRecurring && data.profile?.autoProcessRecurring == true && data.recurringRules.isNotEmpty()) {
                    hasAutoProcessedRecurring = true
                    val result = repository.processDueRecurringTransactions(currentUserId, data.recurringRules)
                    result.getOrNull()?.let { count ->
                        if (count > 0) {
                            _events.tryEmit("Processed $count recurring transaction(s).")
                        }
                    }
                }
            }
        }
    }

    fun retrySync() {
        viewModelScope.launch {
            _isBusy.value = true
            runCatching { currentFirebaseUser.getIdToken(true).await() }
            val initResult = repository.ensureUserInitialized(currentFirebaseUser)
            if (initResult.isFailure) {
                initResult.exceptionOrNull()?.let { err ->
                    _events.tryEmit(friendlyFirestoreMessage(err, "Failed to initialize account defaults."))
                }
            }
            _syncAttempt.value++
            _isBusy.value = false
        }
    }

    fun selectYearMonth(yearMonth: String) {
        _selectedYearMonth.value = yearMonth
        if (!_selectedDateKey.value.startsWith(yearMonth)) {
            val today = currentDateKey()
            _selectedDateKey.value = if (today.startsWith(yearMonth)) today else "$yearMonth-01"
        }
        if (_transactionFilter.value.yearMonth != null) {
            _transactionFilter.value = _transactionFilter.value.copy(yearMonth = yearMonth)
        }
    }

    fun stepMonth(delta: Int) {
        selectYearMonth(shiftYearMonth(_selectedYearMonth.value, delta))
    }

    fun selectDateKey(dateKey: String) {
        _selectedDateKey.value = dateKey
    }

    fun updateFilter(transform: (TransactionFilter) -> TransactionFilter) {
        _transactionFilter.value = transform(_transactionFilter.value)
    }

    fun clearFilters() {
        _transactionFilter.value = TransactionFilter()
    }

    fun setReportPeriod(period: ReportPeriod) {
        _reportPeriod.value = period
    }

    fun shiftReportAnchor(millisDelta: Long) {
        _reportAnchorMillis.value = _reportAnchorMillis.value + millisDelta
    }

    fun setReportAnchorMillis(millis: Long) {
        _reportAnchorMillis.value = millis
    }

    fun setComparisonOffset(offset: Int) {
        _comparisonOffset.value = offset
    }

    fun notifyMessage(msg: String) {
        _events.tryEmit(msg)
    }

    private fun launchMutation(successMsg: String? = null, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = block()
            _isBusy.value = false
            result.fold(
                onSuccess = { if (successMsg != null) _events.tryEmit(successMsg) },
                onFailure = { err -> _events.tryEmit(friendlyFirestoreMessage(err, "Operation failed.")) }
            )
        }
    }

    fun saveTransaction(
        existingId: String?,
        type: TransactionType,
        amount: Double,
        dateMillis: Long,
        description: String,
        paymentMethod: PaymentMethod,
        incomeSource: IncomeSource?,
        expenseCategory: ExpenseCategory?
    ) = launchMutation(if (existingId == null) "${type.label} added" else "${type.label} updated") {
        repository.saveTransaction(
            userId = currentUserId,
            existingId = existingId,
            type = type,
            amount = amount,
            dateMillis = dateMillis,
            description = description,
            paymentMethod = paymentMethod,
            incomeSource = incomeSource,
            expenseCategory = expenseCategory
        )
    }

    fun deleteTransaction(transactionId: String) = launchMutation("Transaction deleted") {
        repository.deleteTransaction(currentUserId, transactionId)
    }

    fun saveIncomeSource(
        existingId: String?,
        name: String,
        iconKey: String,
        colorHex: String,
        baseEarnings: Boolean,
        active: Boolean,
        sortOrder: Long
    ) = launchMutation(if (existingId == null) "Income source created" else "Income source updated") {
        repository.saveIncomeSource(currentUserId, existingId, name, iconKey, colorHex, baseEarnings, active, sortOrder)
    }

    fun setIncomeSourceStatus(sourceId: String, active: Boolean, archived: Boolean) = launchMutation {
        repository.setIncomeSourceStatus(currentUserId, sourceId, active, archived)
    }

    fun deleteIncomeSource(sourceId: String) = launchMutation("Income source deleted") {
        repository.deleteIncomeSource(currentUserId, sourceId)
    }

    fun reassignAndDeleteIncomeSource(oldSourceId: String, replacement: IncomeSource) =
        launchMutation("Reassigned transactions & deleted source") {
            repository.reassignAndDeleteIncomeSource(currentUserId, oldSourceId, replacement)
        }

    fun saveExpenseCategory(
        existingId: String?,
        name: String,
        iconKey: String,
        colorHex: String,
        active: Boolean,
        sortOrder: Long
    ) = launchMutation(if (existingId == null) "Category created" else "Category updated") {
        repository.saveExpenseCategory(currentUserId, existingId, name, iconKey, colorHex, active, sortOrder)
    }

    fun setExpenseCategoryStatus(categoryId: String, active: Boolean, archived: Boolean) = launchMutation {
        repository.setExpenseCategoryStatus(currentUserId, categoryId, active, archived)
    }

    fun deleteExpenseCategory(categoryId: String) = launchMutation("Category deleted") {
        repository.deleteExpenseCategory(currentUserId, categoryId)
    }

    fun reassignAndDeleteExpenseCategory(oldCategoryId: String, replacement: ExpenseCategory) =
        launchMutation("Reassigned transactions & deleted category") {
            repository.reassignAndDeleteExpenseCategory(currentUserId, oldCategoryId, replacement)
        }

    fun savePaymentMethod(
        existingId: String?,
        name: String,
        methodType: PaymentMethodType,
        iconKey: String,
        colorHex: String,
        active: Boolean,
        sortOrder: Long
    ) = launchMutation(if (existingId == null) "Payment method created" else "Payment method updated") {
        repository.savePaymentMethod(currentUserId, existingId, name, methodType, iconKey, colorHex, active, sortOrder)
    }

    fun setPaymentMethodStatus(methodId: String, active: Boolean, archived: Boolean) = launchMutation {
        repository.setPaymentMethodStatus(currentUserId, methodId, active, archived)
    }

    fun deletePaymentMethod(methodId: String) = launchMutation("Payment method deleted") {
        repository.deletePaymentMethod(currentUserId, methodId)
    }

    fun reassignAndDeletePaymentMethod(oldMethodId: String, replacement: PaymentMethod) =
        launchMutation("Reassigned transactions & deleted payment method") {
            repository.reassignAndDeletePaymentMethod(currentUserId, oldMethodId, replacement)
        }

    fun saveBudget(
        yearMonth: String,
        kind: BudgetKind,
        category: ExpenseCategory?,
        limitAmount: Double,
        alertThresholdPercent: Long
    ) = launchMutation("Budget saved") {
        repository.saveBudget(currentUserId, yearMonth, kind, category, limitAmount, alertThresholdPercent)
    }

    fun deleteBudget(budgetId: String) = launchMutation("Budget removed") {
        repository.deleteBudget(currentUserId, budgetId)
    }

    fun saveRecurringRule(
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
    ) = launchMutation(if (existingId == null) "Recurring rule created" else "Recurring rule updated") {
        repository.saveRecurringRule(
            currentUserId, existingId, type, amount, description, paymentMethod, incomeSource, expenseCategory, frequency, startDateMillis, active
        )
    }

    fun setRecurringActive(ruleId: String, active: Boolean) = launchMutation {
        repository.setRecurringActive(currentUserId, ruleId, active)
    }

    fun deleteRecurringRule(ruleId: String) = launchMutation("Recurring rule deleted") {
        repository.deleteRecurringRule(currentUserId, ruleId)
    }

    fun processDueRecurringNow(rules: List<RecurringTransaction>) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.processDueRecurringTransactions(currentUserId, rules)
            _isBusy.value = false
            res.fold(
                onSuccess = { count ->
                    _events.tryEmit(if (count > 0) "Posted $count due recurring transaction(s)." else "No recurring transactions due right now.")
                },
                onFailure = { err ->
                    _events.tryEmit(friendlyFirestoreMessage(err, "Failed to process recurring items."))
                }
            )
        }
    }

    fun updateUserPreferences(
        displayName: String,
        currencyCode: String,
        currencySymbol: String,
        themePreference: ThemePreference,
        budgetAlertPercent: Long,
        autoProcessRecurring: Boolean,
        weekStartDay: Long
    ) = launchMutation("Preferences saved") {
        repository.updateUserPreferences(
            currentUserId, displayName, currencyCode, currencySymbol, themePreference, budgetAlertPercent, autoProcessRecurring, weekStartDay
        )
    }
}
