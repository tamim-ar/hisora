package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.BudgetKind
import com.example.data.model.BudgetLimit
import com.example.data.model.ExpenseCategory
import com.example.data.model.IncomeSource
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentMethodType
import com.example.data.model.RecurrenceFrequency
import com.example.data.model.RecurringTransaction
import com.example.data.model.ThemePreference
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.domain.advanceRecurrenceMillis
import com.example.domain.dateKeyFromMillis
import com.example.domain.endOfTodayMillis
import com.example.domain.yearFromMillis
import com.example.domain.yearMonthFromMillis
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class HisoraRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUid: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        if (expectedUid != null && uid != expectedUid) {
            throw IllegalStateException("Signed-in user changed; refusing cross-user operation.")
        }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun incomeSourcesCol(uid: String) = userDoc(uid).collection("incomeSources")
    private fun expenseCategoriesCol(uid: String) = userDoc(uid).collection("expenseCategories")
    private fun paymentMethodsCol(uid: String) = userDoc(uid).collection("paymentMethods")
    private fun transactionsCol(uid: String) = userDoc(uid).collection("transactions")
    private fun budgetsCol(uid: String) = userDoc(uid).collection("budgets")
    private fun recurringCol(uid: String) = userDoc(uid).collection("recurringTransactions")

    private fun <T> Flow<T>.guardFirestoreErrors(
        uid: String,
        operationType: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId(userId)
        val docRef = userDoc(uid)
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .guardFirestoreErrors(uid, OperationType.GET, docRef.path)
        )
    }

    fun observeIncomeSources(userId: String): Flow<List<IncomeSource>> = flow {
        val uid = requireUserId(userId)
        val col = incomeSourcesCol(uid)
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(IncomeSource::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<IncomeSource> { it.archived }.thenBy { it.sortOrder }.thenBy { it.name })
                }
                .guardFirestoreErrors(uid, OperationType.LIST, col.path)
        )
    }

    fun observeExpenseCategories(userId: String): Flow<List<ExpenseCategory>> = flow {
        val uid = requireUserId(userId)
        val col = expenseCategoriesCol(uid)
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(ExpenseCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<ExpenseCategory> { it.archived }.thenBy { it.sortOrder }.thenBy { it.name })
                }
                .guardFirestoreErrors(uid, OperationType.LIST, col.path)
        )
    }

    fun observePaymentMethods(userId: String): Flow<List<PaymentMethod>> = flow {
        val uid = requireUserId(userId)
        val col = paymentMethodsCol(uid)
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(PaymentMethod::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<PaymentMethod> { it.archived }.thenBy { it.sortOrder }.thenBy { it.name })
                }
                .guardFirestoreErrors(uid, OperationType.LIST, col.path)
        )
    }

    fun observeTransactions(userId: String): Flow<List<TransactionRecord>> = flow {
        val uid = requireUserId(userId)
        val col = transactionsCol(uid)
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(TransactionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<TransactionRecord> { it.dateMillis }.thenByDescending { it.createdAt?.seconds ?: 0L })
                }
                .guardFirestoreErrors(uid, OperationType.LIST, col.path)
        )
    }

    fun observeBudgets(userId: String): Flow<List<BudgetLimit>> = flow {
        val uid = requireUserId(userId)
        val col = budgetsCol(uid)
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(BudgetLimit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<BudgetLimit> { it.kind }.thenBy { it.categoryName ?: "" })
                }
                .guardFirestoreErrors(uid, OperationType.LIST, col.path)
        )
    }

    fun observeRecurringTransactions(userId: String): Flow<List<RecurringTransaction>> = flow {
        val uid = requireUserId(userId)
        val col = recurringCol(uid)
        emitAll(
            col.snapshots()
                .map { snap ->
                    snap.toObjects(RecurringTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<RecurringTransaction> { it.active }.thenBy { it.nextDueDateMillis })
                }
                .guardFirestoreErrors(uid, OperationType.LIST, col.path)
        )
    }

    suspend fun ensureUserInitialized(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val uid = requireUserId(user.uid)
            val docRef = userDoc(uid)
            val snapshot = docRef.get().await()
            val existingProfile = if (snapshot.exists()) {
                snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null

            val emailPrefix = user.email?.substringBefore("@")?.trim()?.takeIf { it.isNotEmpty() }
            val safeName = (user.displayName?.trim()?.takeIf { it.isNotEmpty() } ?: emailPrefix ?: "Hisora User").take(80)
            val safeEmail = (user.email ?: "").trim().take(120)
            val safePhoto = user.photoUrl?.toString()?.take(500)

            if (!snapshot.exists()) {
                val profilePayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to safePhoto,
                    "currencyCode" to "USD",
                    "currencySymbol" to "$",
                    "themePreference" to ThemePreference.SYSTEM.name,
                    "budgetAlertPercent" to 80L,
                    "autoProcessRecurring" to true,
                    "weekStartDay" to 1L,
                    "seededDefaults" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(profilePayload).await()
            }

            val shouldSeed = existingProfile?.seededDefaults != true
            if (shouldSeed) {
                seedDefaultFinancialTaxonomy(uid)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun seedDefaultFinancialTaxonomy(uid: String) {
        val existingSources = incomeSourcesCol(uid).limit(1).get().await()
        val existingCategories = expenseCategoriesCol(uid).limit(1).get().await()
        val existingMethods = paymentMethodsCol(uid).limit(1).get().await()

        val batch = db.batch()
        if (existingSources.isEmpty) {
            val defaultSources = listOf(
                Triple("src_salary", "Salary", true) to ("salary" to "#0D9468"),
                Triple("src_business", "Business", false) to ("business" to "#2563EB"),
                Triple("src_freelancing", "Freelancing", false) to ("freelance" to "#7C3AED"),
                Triple("src_rental", "Rental Income", false) to ("rental" to "#0891B2"),
                Triple("src_other_income", "Other Income", false) to ("other" to "#65A30D")
            )
            defaultSources.forEachIndexed { idx, (idNameBase, iconColor) ->
                val (id, name, isBase) = idNameBase
                val (iconKey, colorHex) = iconColor
                batch.set(
                    incomeSourcesCol(uid).document(id),
                    mapOf(
                        "userId" to uid,
                        "name" to name,
                        "iconKey" to iconKey,
                        "colorHex" to colorHex,
                        "baseEarnings" to isBase,
                        "active" to true,
                        "archived" to false,
                        "defaultItem" to true,
                        "sortOrder" to idx.toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }

        if (existingCategories.isEmpty) {
            val defaultCategories = listOf(
                Triple("cat_personal", "Personal", "personal" to "#D1434F"),
                Triple("cat_living", "Living", "living" to "#D97706"),
                Triple("cat_loans", "Loans", "loans" to "#7C3AED"),
                Triple("cat_work", "Work", "work" to "#2563EB"),
                Triple("cat_family", "Family", "family" to "#DB2777")
            )
            defaultCategories.forEachIndexed { idx, (id, name, iconColor) ->
                val (iconKey, colorHex) = iconColor
                batch.set(
                    expenseCategoriesCol(uid).document(id),
                    mapOf(
                        "userId" to uid,
                        "name" to name,
                        "iconKey" to iconKey,
                        "colorHex" to colorHex,
                        "active" to true,
                        "archived" to false,
                        "defaultItem" to true,
                        "sortOrder" to idx.toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }

        if (existingMethods.isEmpty) {
            val defaultMethods = listOf(
                Triple("pm_cash", "Cash", PaymentMethodType.CASH) to ("cash" to "#0D9468"),
                Triple("pm_bank", "Bank Transfer", PaymentMethodType.BANK_TRANSFER) to ("bank" to "#2563EB"),
                Triple("pm_mobile", "Mobile Banking", PaymentMethodType.MOBILE_BANKING) to ("mobile" to "#7C3AED"),
                Triple("pm_card", "Card", PaymentMethodType.CARD) to ("card" to "#D97706")
            )
            defaultMethods.forEachIndexed { idx, (idNameType, iconColor) ->
                val (id, name, methodType) = idNameType
                val (iconKey, colorHex) = iconColor
                batch.set(
                    paymentMethodsCol(uid).document(id),
                    mapOf(
                        "userId" to uid,
                        "name" to name,
                        "methodType" to methodType.name,
                        "iconKey" to iconKey,
                        "colorHex" to colorHex,
                        "active" to true,
                        "archived" to false,
                        "defaultItem" to true,
                        "sortOrder" to idx.toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }

        batch.update(
            userDoc(uid),
            mapOf(
                "seededDefaults" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
    }

    suspend fun updateUserPreferences(
        userId: String,
        displayName: String,
        currencyCode: String,
        currencySymbol: String,
        themePreference: ThemePreference,
        budgetAlertPercent: Long,
        autoProcessRecurring: Boolean,
        weekStartDay: Long
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cleanName = displayName.trim().take(80).ifEmpty { "Hisora User" }
            val cleanAlert = budgetAlertPercent.coerceIn(10L, 100L)
            val cleanWeekStart = if (weekStartDay == 7L) 7L else 1L
            userDoc(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "currencyCode" to currencyCode.trim().take(6),
                    "currencySymbol" to currencySymbol.trim().take(5),
                    "themePreference" to themePreference.name,
                    "budgetAlertPercent" to cleanAlert,
                    "autoProcessRecurring" to autoProcessRecurring,
                    "weekStartDay" to cleanWeekStart,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Income Sources CRUD + Archive / Reassign ---

    suspend fun saveIncomeSource(
        userId: String,
        existingId: String?,
        name: String,
        iconKey: String,
        colorHex: String,
        baseEarnings: Boolean,
        active: Boolean,
        sortOrder: Long
    ): Result<Unit> {
        val cleanName = name.trim().take(50)
        val path = "users/$userId/incomeSources/${existingId ?: "new"}"
        return try {
            require(cleanName.isNotEmpty()) { "Source name cannot be empty." }
            val uid = requireUserId(userId)
            if (existingId.isNullOrBlank()) {
                val docRef = incomeSourcesCol(uid).document()
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to cleanName,
                        "iconKey" to iconKey.take(30),
                        "colorHex" to colorHex,
                        "baseEarnings" to baseEarnings,
                        "active" to active,
                        "archived" to false,
                        "defaultItem" to false,
                        "sortOrder" to sortOrder.coerceIn(0L, 10000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                incomeSourcesCol(uid).document(existingId).update(
                    mapOf(
                        "name" to cleanName,
                        "iconKey" to iconKey.take(30),
                        "colorHex" to colorHex,
                        "baseEarnings" to baseEarnings,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setIncomeSourceStatus(userId: String, sourceId: String, active: Boolean, archived: Boolean): Result<Unit> {
        val path = "users/$userId/incomeSources/$sourceId"
        return try {
            val uid = requireUserId(userId)
            incomeSourcesCol(uid).document(sourceId).update(
                mapOf(
                    "active" to active,
                    "archived" to archived,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteIncomeSource(userId: String, sourceId: String): Result<Unit> {
        val path = "users/$userId/incomeSources/$sourceId"
        return try {
            val uid = requireUserId(userId)
            incomeSourcesCol(uid).document(sourceId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun commitBatchOperations(operations: List<(com.google.firebase.firestore.WriteBatch) -> Unit>) {
        if (operations.isEmpty()) return
        for (chunk in operations.chunked(400)) {
            val batch = db.batch()
            chunk.forEach { op -> op(batch) }
            batch.commit().await()
        }
    }

    suspend fun reassignAndDeleteIncomeSource(
        userId: String,
        oldSourceId: String,
        replacement: IncomeSource
    ): Result<Unit> {
        val path = "users/$userId/incomeSources/$oldSourceId"
        return try {
            val uid = requireUserId(userId)
            val replacementName = replacement.name.trim().take(50)
            require(replacement.id.isNotBlank() && replacementName.isNotEmpty()) {
                "Select a valid replacement income source."
            }
            require(oldSourceId != replacement.id) { "Replacement source must differ from deleted source." }
            val txDocs = transactionsCol(uid).whereEqualTo("sourceId", oldSourceId).get().await()
            val recDocs = recurringCol(uid).whereEqualTo("sourceId", oldSourceId).get().await()
            val ops = buildList<(com.google.firebase.firestore.WriteBatch) -> Unit> {
                txDocs.documents.forEach { doc ->
                    add { batch ->
                        batch.update(
                            doc.reference,
                            mapOf(
                                "sourceId" to replacement.id,
                                "sourceName" to replacementName,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                recDocs.documents.forEach { doc ->
                    add { batch ->
                        batch.update(
                            doc.reference,
                            mapOf(
                                "sourceId" to replacement.id,
                                "sourceName" to replacementName,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                add { batch -> batch.delete(incomeSourcesCol(uid).document(oldSourceId)) }
            }
            commitBatchOperations(ops)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Expense Categories CRUD + Archive / Reassign ---

    suspend fun saveExpenseCategory(
        userId: String,
        existingId: String?,
        name: String,
        iconKey: String,
        colorHex: String,
        active: Boolean,
        sortOrder: Long
    ): Result<Unit> {
        val cleanName = name.trim().take(50)
        val path = "users/$userId/expenseCategories/${existingId ?: "new"}"
        return try {
            require(cleanName.isNotEmpty()) { "Category name cannot be empty." }
            val uid = requireUserId(userId)
            if (existingId.isNullOrBlank()) {
                val docRef = expenseCategoriesCol(uid).document()
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to cleanName,
                        "iconKey" to iconKey.take(30),
                        "colorHex" to colorHex,
                        "active" to active,
                        "archived" to false,
                        "defaultItem" to false,
                        "sortOrder" to sortOrder.coerceIn(0L, 10000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                expenseCategoriesCol(uid).document(existingId).update(
                    mapOf(
                        "name" to cleanName,
                        "iconKey" to iconKey.take(30),
                        "colorHex" to colorHex,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setExpenseCategoryStatus(userId: String, categoryId: String, active: Boolean, archived: Boolean): Result<Unit> {
        val path = "users/$userId/expenseCategories/$categoryId"
        return try {
            val uid = requireUserId(userId)
            expenseCategoriesCol(uid).document(categoryId).update(
                mapOf(
                    "active" to active,
                    "archived" to archived,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteExpenseCategory(userId: String, categoryId: String): Result<Unit> {
        val path = "users/$userId/expenseCategories/$categoryId"
        return try {
            val uid = requireUserId(userId)
            expenseCategoriesCol(uid).document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun reassignAndDeleteExpenseCategory(
        userId: String,
        oldCategoryId: String,
        replacement: ExpenseCategory
    ): Result<Unit> {
        val path = "users/$userId/expenseCategories/$oldCategoryId"
        return try {
            val uid = requireUserId(userId)
            val replacementName = replacement.name.trim().take(50)
            require(replacement.id.isNotBlank() && replacementName.isNotEmpty()) {
                "Select a valid replacement expense category."
            }
            require(oldCategoryId != replacement.id) { "Replacement category must differ from deleted category." }
            val txDocs = transactionsCol(uid).whereEqualTo("categoryId", oldCategoryId).get().await()
            val recDocs = recurringCol(uid).whereEqualTo("categoryId", oldCategoryId).get().await()
            val budgetDocs = budgetsCol(uid).whereEqualTo("categoryId", oldCategoryId).get().await()
            val ops = buildList<(com.google.firebase.firestore.WriteBatch) -> Unit> {
                txDocs.documents.forEach { doc ->
                    add { batch ->
                        batch.update(
                            doc.reference,
                            mapOf(
                                "categoryId" to replacement.id,
                                "categoryName" to replacementName,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                recDocs.documents.forEach { doc ->
                    add { batch ->
                        batch.update(
                            doc.reference,
                            mapOf(
                                "categoryId" to replacement.id,
                                "categoryName" to replacementName,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                budgetDocs.documents.forEach { doc ->
                    add { batch -> batch.delete(doc.reference) }
                }
                add { batch -> batch.delete(expenseCategoriesCol(uid).document(oldCategoryId)) }
            }
            commitBatchOperations(ops)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Payment Methods CRUD + Archive / Reassign ---

    suspend fun savePaymentMethod(
        userId: String,
        existingId: String?,
        name: String,
        methodType: PaymentMethodType,
        iconKey: String,
        colorHex: String,
        active: Boolean,
        sortOrder: Long
    ): Result<Unit> {
        val cleanName = name.trim().take(50)
        val path = "users/$userId/paymentMethods/${existingId ?: "new"}"
        return try {
            require(cleanName.isNotEmpty()) { "Payment method name cannot be empty." }
            val uid = requireUserId(userId)
            if (existingId.isNullOrBlank()) {
                val docRef = paymentMethodsCol(uid).document()
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to cleanName,
                        "methodType" to methodType.name,
                        "iconKey" to iconKey.take(30),
                        "colorHex" to colorHex,
                        "active" to active,
                        "archived" to false,
                        "defaultItem" to false,
                        "sortOrder" to sortOrder.coerceIn(0L, 10000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                paymentMethodsCol(uid).document(existingId).update(
                    mapOf(
                        "name" to cleanName,
                        "methodType" to methodType.name,
                        "iconKey" to iconKey.take(30),
                        "colorHex" to colorHex,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setPaymentMethodStatus(userId: String, methodId: String, active: Boolean, archived: Boolean): Result<Unit> {
        val path = "users/$userId/paymentMethods/$methodId"
        return try {
            val uid = requireUserId(userId)
            paymentMethodsCol(uid).document(methodId).update(
                mapOf(
                    "active" to active,
                    "archived" to archived,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePaymentMethod(userId: String, methodId: String): Result<Unit> {
        val path = "users/$userId/paymentMethods/$methodId"
        return try {
            val uid = requireUserId(userId)
            paymentMethodsCol(uid).document(methodId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun reassignAndDeletePaymentMethod(
        userId: String,
        oldMethodId: String,
        replacement: PaymentMethod
    ): Result<Unit> {
        val path = "users/$userId/paymentMethods/$oldMethodId"
        return try {
            val uid = requireUserId(userId)
            val replacementName = replacement.name.trim().take(50)
            require(replacement.id.isNotBlank() && replacementName.isNotEmpty()) {
                "Select a valid replacement payment method."
            }
            require(oldMethodId != replacement.id) { "Replacement payment method must differ." }
            val txDocs = transactionsCol(uid).whereEqualTo("paymentMethodId", oldMethodId).get().await()
            val recDocs = recurringCol(uid).whereEqualTo("paymentMethodId", oldMethodId).get().await()
            val ops = buildList<(com.google.firebase.firestore.WriteBatch) -> Unit> {
                txDocs.documents.forEach { doc ->
                    add { batch ->
                        batch.update(
                            doc.reference,
                            mapOf(
                                "paymentMethodId" to replacement.id,
                                "paymentMethodName" to replacementName,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                recDocs.documents.forEach { doc ->
                    add { batch ->
                        batch.update(
                            doc.reference,
                            mapOf(
                                "paymentMethodId" to replacement.id,
                                "paymentMethodName" to replacementName,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                add { batch -> batch.delete(paymentMethodsCol(uid).document(oldMethodId)) }
            }
            commitBatchOperations(ops)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Transactions CRUD ---

    suspend fun saveTransaction(
        userId: String,
        existingId: String?,
        type: TransactionType,
        amount: Double,
        dateMillis: Long,
        description: String,
        paymentMethod: PaymentMethod,
        incomeSource: IncomeSource?,
        expenseCategory: ExpenseCategory?
    ): Result<Unit> {
        val path = "users/$userId/transactions/${existingId ?: "new"}"
        return try {
            require(amount > 0.0 && amount <= 1_000_000_000.0 && amount.isFinite()) {
                "Amount must be greater than 0."
            }
            require(dateMillis > 0L) { "Invalid transaction date." }
            if (type == TransactionType.INCOME) {
                require(incomeSource != null && incomeSource.id.isNotBlank()) { "Select an income source." }
            } else {
                require(expenseCategory != null && expenseCategory.id.isNotBlank()) { "Select an expense category." }
            }

            val uid = requireUserId(userId)
            val dateKey = dateKeyFromMillis(dateMillis)
            val yearMonth = yearMonthFromMillis(dateMillis)
            val year = yearFromMillis(dateMillis)
            val cleanDesc = description.trim().take(200)

            if (existingId.isNullOrBlank()) {
                val docRef = transactionsCol(uid).document()
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "type" to type.name,
                    "amount" to amount,
                    "dateMillis" to dateMillis,
                    "dateKey" to dateKey,
                    "yearMonth" to yearMonth,
                    "year" to year,
                    "description" to cleanDesc,
                    "paymentMethodId" to paymentMethod.id,
                    "paymentMethodName" to paymentMethod.name.take(50),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (type == TransactionType.INCOME && incomeSource != null) {
                    payload["sourceId"] = incomeSource.id
                    payload["sourceName"] = incomeSource.name.take(50)
                } else if (type == TransactionType.EXPENSE && expenseCategory != null) {
                    payload["categoryId"] = expenseCategory.id
                    payload["categoryName"] = expenseCategory.name.take(50)
                }
                docRef.set(payload).await()
            } else {
                val updateMap = mutableMapOf<String, Any>(
                    "type" to type.name,
                    "amount" to amount,
                    "dateMillis" to dateMillis,
                    "dateKey" to dateKey,
                    "yearMonth" to yearMonth,
                    "year" to year,
                    "description" to cleanDesc,
                    "paymentMethodId" to paymentMethod.id,
                    "paymentMethodName" to paymentMethod.name.take(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (type == TransactionType.INCOME && incomeSource != null) {
                    updateMap["sourceId"] = incomeSource.id
                    updateMap["sourceName"] = incomeSource.name.take(50)
                    updateMap["categoryId"] = FieldValue.delete()
                    updateMap["categoryName"] = FieldValue.delete()
                } else if (type == TransactionType.EXPENSE && expenseCategory != null) {
                    updateMap["categoryId"] = expenseCategory.id
                    updateMap["categoryName"] = expenseCategory.name.take(50)
                    updateMap["sourceId"] = FieldValue.delete()
                    updateMap["sourceName"] = FieldValue.delete()
                }
                transactionsCol(uid).document(existingId).update(updateMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTransaction(userId: String, transactionId: String): Result<Unit> {
        val path = "users/$userId/transactions/$transactionId"
        return try {
            val uid = requireUserId(userId)
            transactionsCol(uid).document(transactionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Budgets CRUD ---

    suspend fun saveBudget(
        userId: String,
        yearMonth: String,
        kind: BudgetKind,
        category: ExpenseCategory?,
        limitAmount: Double,
        alertThresholdPercent: Long
    ): Result<Unit> {
        val docId = if (kind == BudgetKind.OVERALL) {
            "${yearMonth}_OVERALL"
        } else {
            val catId = category?.id?.takeIf { it.isNotBlank() }
                ?: return Result.failure(IllegalArgumentException("Select a category."))
            "${yearMonth}_$catId"
        }
        val path = "users/$userId/budgets/$docId"
        return try {
            require(limitAmount > 0.0 && limitAmount <= 1_000_000_000.0 && limitAmount.isFinite()) {
                "Budget limit must be greater than 0."
            }
            val uid = requireUserId(userId)
            val docRef = budgetsCol(uid).document(docId)
            val existing = docRef.get().await()
            val cleanThreshold = alertThresholdPercent.coerceIn(10L, 100L)

            if (!existing.exists()) {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "yearMonth" to yearMonth,
                    "kind" to kind.name,
                    "limitAmount" to limitAmount,
                    "alertThresholdPercent" to cleanThreshold,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (kind == BudgetKind.CATEGORY && category != null) {
                    payload["categoryId"] = category.id
                    payload["categoryName"] = category.name.take(50)
                }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "yearMonth" to yearMonth,
                    "kind" to kind.name,
                    "limitAmount" to limitAmount,
                    "alertThresholdPercent" to cleanThreshold,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (kind == BudgetKind.CATEGORY && category != null) {
                    updates["categoryId"] = category.id
                    updates["categoryName"] = category.name.take(50)
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBudget(userId: String, budgetId: String): Result<Unit> {
        val path = "users/$userId/budgets/$budgetId"
        return try {
            val uid = requireUserId(userId)
            budgetsCol(uid).document(budgetId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Recurring Transactions CRUD & Processor ---

    suspend fun saveRecurringRule(
        userId: String,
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
    ): Result<Unit> {
        val path = "users/$userId/recurringTransactions/${existingId ?: "new"}"
        return try {
            require(amount > 0.0 && amount <= 1_000_000_000.0 && amount.isFinite()) {
                "Amount must be greater than 0."
            }
            if (type == TransactionType.INCOME) {
                require(incomeSource != null) { "Select an income source." }
            } else {
                require(expenseCategory != null) { "Select an expense category." }
            }
            val uid = requireUserId(userId)
            val cleanDesc = description.trim().take(200)

            if (existingId.isNullOrBlank()) {
                val docRef = recurringCol(uid).document()
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "type" to type.name,
                    "amount" to amount,
                    "description" to cleanDesc,
                    "paymentMethodId" to paymentMethod.id,
                    "paymentMethodName" to paymentMethod.name.take(50),
                    "frequency" to frequency.name,
                    "startDateMillis" to startDateMillis,
                    "nextDueDateMillis" to startDateMillis,
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (type == TransactionType.INCOME && incomeSource != null) {
                    payload["sourceId"] = incomeSource.id
                    payload["sourceName"] = incomeSource.name.take(50)
                } else if (type == TransactionType.EXPENSE && expenseCategory != null) {
                    payload["categoryId"] = expenseCategory.id
                    payload["categoryName"] = expenseCategory.name.take(50)
                }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "type" to type.name,
                    "amount" to amount,
                    "description" to cleanDesc,
                    "paymentMethodId" to paymentMethod.id,
                    "paymentMethodName" to paymentMethod.name.take(50),
                    "frequency" to frequency.name,
                    "startDateMillis" to startDateMillis,
                    "nextDueDateMillis" to startDateMillis,
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (type == TransactionType.INCOME && incomeSource != null) {
                    updates["sourceId"] = incomeSource.id
                    updates["sourceName"] = incomeSource.name.take(50)
                    updates["categoryId"] = FieldValue.delete()
                    updates["categoryName"] = FieldValue.delete()
                } else if (type == TransactionType.EXPENSE && expenseCategory != null) {
                    updates["categoryId"] = expenseCategory.id
                    updates["categoryName"] = expenseCategory.name.take(50)
                    updates["sourceId"] = FieldValue.delete()
                    updates["sourceName"] = FieldValue.delete()
                }
                recurringCol(uid).document(existingId).update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setRecurringActive(userId: String, ruleId: String, active: Boolean): Result<Unit> {
        val path = "users/$userId/recurringTransactions/$ruleId"
        return try {
            val uid = requireUserId(userId)
            recurringCol(uid).document(ruleId).update(
                mapOf(
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteRecurringRule(userId: String, ruleId: String): Result<Unit> {
        val path = "users/$userId/recurringTransactions/$ruleId"
        return try {
            val uid = requireUserId(userId)
            recurringCol(uid).document(ruleId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun processDueRecurringTransactions(
        userId: String,
        rules: List<RecurringTransaction>
    ): Result<Int> {
        val path = "users/$userId/recurringTransactions"
        return try {
            val uid = requireUserId(userId)
            val cutoffMillis = endOfTodayMillis()
            val ops = mutableListOf<(com.google.firebase.firestore.WriteBatch) -> Unit>()
            var createdCount = 0

            for (rule in rules) {
                if (!rule.active || rule.id.isBlank()) continue
                if (!rule.amount.isFinite() || rule.amount <= 0.0 || rule.amount > 1_000_000_000.0) continue
                if (rule.paymentMethodId.isBlank()) continue
                val ruleType = rule.parsedType
                if (ruleType == TransactionType.INCOME && rule.sourceId.isNullOrBlank()) continue
                if (ruleType == TransactionType.EXPENSE && rule.categoryId.isNullOrBlank()) continue

                var dueMillis = rule.nextDueDateMillis
                if (dueMillis <= 0L) continue
                var lastPosted: Long? = rule.lastProcessedDateMillis
                var iterations = 0
                val freq = rule.parsedFrequency
                val safeDesc = rule.description.trim().ifBlank { "Recurring ${ruleType.label}" }.take(200)
                val safeMethodName = rule.paymentMethodName.trim().ifBlank { "Payment" }.take(50)

                while (dueMillis <= cutoffMillis && iterations < 24) {
                    val dateKey = dateKeyFromMillis(dueMillis)
                    val txDocId = "rec_${rule.id}_${dateKey.replace("-", "")}"
                    val txRef = transactionsCol(uid).document(txDocId)
                    val alreadyExists = txRef.get().await().exists()

                    if (!alreadyExists) {
                        val txPayload = mutableMapOf<String, Any>(
                            "userId" to uid,
                            "type" to ruleType.name,
                            "amount" to rule.amount,
                            "dateMillis" to dueMillis,
                            "dateKey" to dateKey,
                            "yearMonth" to yearMonthFromMillis(dueMillis),
                            "year" to yearFromMillis(dueMillis),
                            "description" to safeDesc,
                            "paymentMethodId" to rule.paymentMethodId,
                            "paymentMethodName" to safeMethodName,
                            "recurringRuleId" to rule.id,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        if (ruleType == TransactionType.INCOME && !rule.sourceId.isNullOrBlank()) {
                            txPayload["sourceId"] = rule.sourceId
                            txPayload["sourceName"] = rule.sourceName?.trim()?.takeIf { it.isNotEmpty() }?.take(50) ?: "Income"
                        } else if (ruleType == TransactionType.EXPENSE && !rule.categoryId.isNullOrBlank()) {
                            txPayload["categoryId"] = rule.categoryId
                            txPayload["categoryName"] = rule.categoryName?.trim()?.takeIf { it.isNotEmpty() }?.take(50) ?: "Expense"
                        }
                        ops.add { batch -> batch.set(txRef, txPayload) }
                        createdCount++
                    }
                    lastPosted = dueMillis
                    dueMillis = advanceRecurrenceMillis(dueMillis, freq)
                    iterations++
                }

                if (lastPosted != null && dueMillis != rule.nextDueDateMillis) {
                    val nextDue = dueMillis
                    val postedAt = lastPosted
                    ops.add { batch ->
                        batch.update(
                            recurringCol(uid).document(rule.id),
                            mapOf(
                                "nextDueDateMillis" to nextDue,
                                "lastProcessedDateMillis" to postedAt,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            }

            commitBatchOperations(ops)
            Result.success(createdCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
