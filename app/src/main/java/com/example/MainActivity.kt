package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Settings
import com.example.ui.components.HisoraIcons
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.firebase.HisoraRepository
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.signOutUserSuspend
import com.example.data.model.ThemePreference
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TransactionFormSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PlanningScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.HisoraTheme
import com.example.ui.viewmodel.HisoraAppData
import com.example.ui.viewmodel.HisoraViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_TRANSACTIONS = "transactions"
const val ROUTE_PLANNING = "planning"
const val ROUTE_REPORTS = "reports"
const val ROUTE_SETTINGS = "settings"

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val HISORA_DESTINATIONS = listOf(
    NavDestinationItem(ROUTE_DASHBOARD, "Dashboard", HisoraIcons.DashboardFilled, HisoraIcons.DashboardOutlined),
    NavDestinationItem(ROUTE_TRANSACTIONS, "Ledger", HisoraIcons.ReceiptLongFilled, HisoraIcons.ReceiptLongOutlined),
    NavDestinationItem(ROUTE_PLANNING, "Plan", HisoraIcons.CalendarMonthFilled, HisoraIcons.CalendarMonthOutlined),
    NavDestinationItem(ROUTE_REPORTS, "Reports", HisoraIcons.BarChartFilled, HisoraIcons.BarChartOutlined),
    NavDestinationItem(ROUTE_SETTINGS, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HisoraAppRoot()
        }
    }
}

@Composable
fun HisoraAppRoot(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val rootContext = LocalContext.current
    val credentialManager = remember(rootContext) { CredentialManager.create(rootContext) }
    var isSigningOut by remember { mutableStateOf(false) }
    var skipAutoSignIn by remember { mutableStateOf(false) }
    var authSessionEpoch by remember { mutableIntStateOf(0) }

    LaunchedEffect(isSigningOut) {
        if (isSigningOut) {
            kotlinx.coroutines.yield()
            try {
                signOutUserSuspend(credentialManager)
            } finally {
                authSessionEpoch++
                isSigningOut = false
            }
        }
    }

    val user = currentUser
    if (isSigningOut) {
        HisoraTheme(themePreference = ThemePreference.SYSTEM) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text("Signing out...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    } else if (user == null) {
        HisoraTheme(themePreference = ThemePreference.SYSTEM) {
            AuthScreen(
                allowAutoSignIn = !skipAutoSignIn,
                onAuthSuccess = {
                    skipAutoSignIn = false
                }
            )
        }
    } else {
        val uid = user.uid
        val parentOwner = LocalViewModelStoreOwner.current
        key(uid, authSessionEpoch) {
            val sessionStore = remember(uid, authSessionEpoch) { ViewModelStore() }
            val sessionOwner = remember(sessionStore, parentOwner, rootContext) {
                object : ViewModelStoreOwner, HasDefaultViewModelProviderFactory {
                    override val viewModelStore: ViewModelStore = sessionStore
                    override val defaultViewModelProviderFactory: ViewModelProvider.Factory
                        get() = (parentOwner as? HasDefaultViewModelProviderFactory)?.defaultViewModelProviderFactory
                            ?: (rootContext.applicationContext as? Application)?.let { app ->
                                ViewModelProvider.AndroidViewModelFactory.getInstance(app)
                            }
                            ?: ViewModelProvider.NewInstanceFactory()
                    override val defaultViewModelCreationExtras: CreationExtras
                        get() = (parentOwner as? HasDefaultViewModelProviderFactory)?.defaultViewModelCreationExtras
                            ?: MutableCreationExtras().apply {
                                (rootContext.applicationContext as? Application)?.let { app ->
                                    set(APPLICATION_KEY, app)
                                }
                            }
                }
            }
            DisposableEffect(sessionStore) {
                onDispose {
                    sessionStore.clear()
                }
            }
            CompositionLocalProvider(LocalViewModelStoreOwner provides sessionOwner) {
                AuthenticatedHisoraShell(
                    currentUserId = uid,
                    sessionEpoch = authSessionEpoch,
                    currentUser = user,
                    onRequestSignOut = {
                        if (!isSigningOut) {
                            skipAutoSignIn = true
                            isSigningOut = true
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedHisoraShell(
    currentUserId: String,
    sessionEpoch: Int,
    currentUser: FirebaseUser,
    onRequestSignOut: () -> Unit
) {
    val appContext = LocalContext.current.applicationContext
    val viewModel: HisoraViewModel = viewModel(
        key = "${currentUserId}_$sessionEpoch",
        factory = viewModelFactory {
            initializer {
                val resContext = this[APPLICATION_KEY] ?: appContext
                val databaseId = resContext.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                HisoraViewModel(HisoraRepository(db), currentUserId, currentUser)
            }
        }
    )

    val appDataState by viewModel.appDataState.collectAsStateWithLifecycle()
    val dashboardMetrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val filteredTransactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
    val budgetProgress by viewModel.budgetProgress.collectAsStateWithLifecycle()
    val periodComparison by viewModel.periodComparison.collectAsStateWithLifecycle()
    val selectedYearMonth by viewModel.selectedYearMonth.collectAsStateWithLifecycle()
    val selectedDateKey by viewModel.selectedDateKey.collectAsStateWithLifecycle()
    val transactionFilter by viewModel.transactionFilter.collectAsStateWithLifecycle()
    val reportPeriod by viewModel.reportPeriod.collectAsStateWithLifecycle()
    val reportAnchorMillis by viewModel.reportAnchorMillis.collectAsStateWithLifecycle()
    val comparisonOffset by viewModel.comparisonOffset.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val themePref = (appDataState as? UiState.Success)?.data?.profile?.parsedTheme ?: ThemePreference.SYSTEM

    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_DASHBOARD

    var showTransactionSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionRecord?>(null) }
    var sheetInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var sheetInitialDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun openAddTransaction(type: TransactionType, dateMillis: Long = System.currentTimeMillis()) {
        editingTransaction = null
        sheetInitialType = type
        sheetInitialDateMillis = dateMillis
        showTransactionSheet = true
    }

    fun openEditTransaction(tx: TransactionRecord) {
        editingTransaction = tx
        sheetInitialType = tx.parsedType
        sheetInitialDateMillis = tx.dateMillis
        showTransactionSheet = true
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    HisoraTheme(themePreference = themePref) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 640.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    val activeTitle = HISORA_DESTINATIONS.firstOrNull { it.route == currentRoute }?.label ?: "Hisora"
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = HisoraIcons.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (currentRoute == ROUTE_DASHBOARD) "Hisora" else activeTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar {
                            HISORA_DESTINATIONS.forEach { dest ->
                                val selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == dest.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (appDataState is UiState.Success && (currentRoute == ROUTE_DASHBOARD || currentRoute == ROUTE_TRANSACTIONS)) {
                        FloatingActionButton(
                            onClick = { openAddTransaction(TransactionType.EXPENSE) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_add_transaction")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add transaction")
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail {
                            HISORA_DESTINATIONS.forEach { dest ->
                                val selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == dest.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (isBusy) {
                                LinearProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                            }

                            when (val state = appDataState) {
                                UiState.Loading -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            CircularProgressIndicator()
                                            Text("Loading your Hisora ledger...", style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }

                                is UiState.Error -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            EmptyStateCard(
                                                title = "Unable to sync data",
                                                subtitle = state.message,
                                                actionLabel = "Retry Sync",
                                                onAction = { viewModel.retrySync() }
                                            )
                                            OutlinedButton(
                                                onClick = onRequestSignOut
                                            ) {
                                                Text("Sign Out")
                                            }
                                        }
                                    }
                                }

                                is UiState.Success -> {
                                    val data: HisoraAppData = state.data
                                    NavHost(
                                        navController = navController,
                                        startDestination = ROUTE_DASHBOARD,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        composable(ROUTE_DASHBOARD) {
                                            val m = dashboardMetrics
                                            if (m != null) {
                                                DashboardScreen(
                                                    appData = data,
                                                    metrics = m,
                                                    selectedYearMonth = selectedYearMonth,
                                                    onStepMonth = viewModel::stepMonth,
                                                    onSelectYearMonth = viewModel::selectYearMonth,
                                                    onQuickAddTransaction = { t -> openAddTransaction(t) },
                                                    onEditTransaction = ::openEditTransaction,
                                                    onNavigateToLedger = { navigateTo(ROUTE_TRANSACTIONS) }
                                                )
                                            }
                                        }

                                        composable(ROUTE_TRANSACTIONS) {
                                            TransactionsScreen(
                                                appData = data,
                                                filteredTransactions = filteredTransactions,
                                                filter = transactionFilter,
                                                onUpdateFilter = viewModel::updateFilter,
                                                onClearFilters = viewModel::clearFilters,
                                                onAddTransaction = { t -> openAddTransaction(t) },
                                                onEditTransaction = ::openEditTransaction
                                            )
                                        }

                                        composable(ROUTE_PLANNING) {
                                            PlanningScreen(
                                                appData = data,
                                                selectedYearMonth = selectedYearMonth,
                                                selectedDateKey = selectedDateKey,
                                                budgetProgress = budgetProgress,
                                                onStepMonth = viewModel::stepMonth,
                                                onSelectYearMonth = viewModel::selectYearMonth,
                                                onSelectDateKey = viewModel::selectDateKey,
                                                onAddTransactionForDate = ::openAddTransaction,
                                                onEditTransaction = ::openEditTransaction,
                                                onSaveBudget = viewModel::saveBudget,
                                                onDeleteBudget = viewModel::deleteBudget,
                                                onSaveRecurring = viewModel::saveRecurringRule,
                                                onToggleRecurringActive = viewModel::setRecurringActive,
                                                onDeleteRecurring = viewModel::deleteRecurringRule,
                                                onProcessRecurringNow = { viewModel.processDueRecurringNow(data.recurringRules) }
                                            )
                                        }

                                        composable(ROUTE_REPORTS) {
                                            ReportsScreen(
                                                appData = data,
                                                reportPeriod = reportPeriod,
                                                anchorMillis = reportAnchorMillis,
                                                comparisonOffset = comparisonOffset,
                                                comparisonReport = periodComparison,
                                                onSelectPeriod = viewModel::setReportPeriod,
                                                onSetAnchorMillis = viewModel::setReportAnchorMillis,
                                                onSetComparisonOffset = viewModel::setComparisonOffset,
                                                onNotify = viewModel::notifyMessage
                                            )
                                        }

                                        composable(ROUTE_SETTINGS) {
                                            SettingsScreen(
                                                appData = data,
                                                onSaveProfilePreferences = viewModel::updateUserPreferences,
                                                onSaveSource = viewModel::saveIncomeSource,
                                                onSetSourceStatus = viewModel::setIncomeSourceStatus,
                                                onDeleteSource = viewModel::deleteIncomeSource,
                                                onReassignDeleteSource = viewModel::reassignAndDeleteIncomeSource,
                                                onSaveCategory = viewModel::saveExpenseCategory,
                                                onSetCategoryStatus = viewModel::setExpenseCategoryStatus,
                                                onDeleteCategory = viewModel::deleteExpenseCategory,
                                                onReassignDeleteCategory = viewModel::reassignAndDeleteExpenseCategory,
                                                onSaveMethod = viewModel::savePaymentMethod,
                                                onSetMethodStatus = viewModel::setPaymentMethodStatus,
                                                onDeleteMethod = viewModel::deletePaymentMethod,
                                                onReassignDeleteMethod = viewModel::reassignAndDeletePaymentMethod,
                                                onSignOut = onRequestSignOut
                                            )
                                        }
                                    }

                                    if (showTransactionSheet) {
                                        TransactionFormSheet(
                                            initialTransaction = editingTransaction,
                                            initialType = sheetInitialType,
                                            initialDateMillis = sheetInitialDateMillis,
                                            currencySymbol = data.profile?.currencySymbol ?: "$",
                                            incomeSources = data.incomeSources,
                                            expenseCategories = data.expenseCategories,
                                            paymentMethods = data.paymentMethods,
                                            onSave = { existingId, type, amount, dateMillis, desc, method, src, cat ->
                                                viewModel.saveTransaction(
                                                    existingId, type, amount, dateMillis, desc, method, src, cat
                                                )
                                                showTransactionSheet = false
                                            },
                                            onDelete = if (editingTransaction != null) {
                                                { id ->
                                                    viewModel.deleteTransaction(id)
                                                    showTransactionSheet = false
                                                }
                                            } else null,
                                            onDismiss = { showTransactionSheet = false }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
