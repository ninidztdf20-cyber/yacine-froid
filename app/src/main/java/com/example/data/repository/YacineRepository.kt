package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.LocalNotificationEntity
import com.example.data.local.PendingOrderEntity
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.domain.AppConfig
import com.example.domain.CustomerDevice
import com.example.domain.InventoryPart
import com.example.domain.OrderMessage
import com.example.domain.ServiceOrder
import com.example.domain.ServiceReview
import com.example.domain.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class YacineRepository(
    private val db: FirebaseFirestore,
    private val localDb: AppDatabase
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        AppDatabase.getInstance(context.applicationContext)
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("يجب تسجيل الدخول أولاً للوصول إلى قاعدة البيانات")
    }

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email == "ninidztdf20@gmail.com" && user.isEmailVerified) {
            return true
        }
        return try {
            val snap = db.collection("admins").document(user.uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun ensureUserProfile(displayName: String, phone: String? = null): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.ifBlank { "عميل ياسين" }.take(60)
                val refCode = "YACINE-${uid.take(5).uppercase()}"
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "phone" to phone?.takeIf { it.isNotBlank() },
                    "referralCode" to refCode,
                    "loyaltyPoints" to 0L,
                    "streakDays" to 1L,
                    "vipMember" to false,
                    "savedAddresses" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        displayName: String,
        phone: String?,
        savedAddresses: List<String>,
        loyaltyPoints: Long,
        streakDays: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val updates = mapOf(
                "displayName" to displayName.ifBlank { "عميل ياسين" }.take(60),
                "phone" to phone?.takeIf { it.isNotBlank() }?.take(25),
                "savedAddresses" to savedAddresses.take(10),
                "loyaltyPoints" to loyaltyPoints.coerceAtLeast(0L),
                "streakDays" to streakDays.coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    unwrapAndHandleStreamError(error, OperationType.GET, path, uid)
                }
        )
    }

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users")
                .limit(100)
                .snapshots()
                .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    unwrapAndHandleStreamError(error, OperationType.LIST, path, uid)
                }
        )
    }

    suspend fun toggleUserVipAdmin(targetUid: String, vip: Boolean): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireUserId()
            db.collection("users").document(targetUid)
                .update(mapOf("vipMember" to vip, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeMyOrders(): Flow<List<ServiceOrder>> = flow {
        val uid = requireUserId()
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ServiceOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    unwrapAndHandleStreamError(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeAllOrdersAdmin(): Flow<List<ServiceOrder>> = flow {
        val uid = requireUserId()
        val path = "orders"
        emitAll(
            db.collection("orders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ServiceOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndHandleStreamError(error, OperationType.LIST, path, uid)
                }
        )
    }

    suspend fun createOrder(draft: PendingOrderEntity): Result<String> {
        var path = "orders"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("orders").document()
            path = docRef.path
            val payload = mapOf(
                "orderNumber" to draft.orderNumber.take(24),
                "userId" to uid,
                "customerName" to draft.customerName.trim().ifBlank { "عميل" }.take(80),
                "customerPhone" to draft.customerPhone.trim().ifBlank { "0660000000" }.take(25),
                "wilaya" to draft.wilaya.take(40),
                "commune" to draft.commune.take(60),
                "address" to draft.address.take(200),
                "latitude" to draft.latitude,
                "longitude" to draft.longitude,
                "deviceType" to draft.deviceType.take(60),
                "brand" to draft.brand.take(40),
                "faultTitle" to draft.faultTitle.take(120),
                "description" to draft.description.take(500),
                "scheduledDate" to draft.scheduledDate.take(16),
                "timeSlot" to draft.timeSlot.take(40),
                "urgency" to draft.urgency,
                "couponCode" to draft.couponCode?.takeIf { it.isNotBlank() }?.take(24),
                "discountPercent" to draft.discountPercent.coerceIn(0L, 50L),
                "estimatedMinDzd" to draft.estimatedMinDzd.coerceAtLeast(0L),
                "estimatedMaxDzd" to draft.estimatedMaxDzd.coerceAtLeast(0L),
                "finalPriceDzd" to 0L,
                "status" to "pending",
                "paid" to false,
                "warrantyFromOrderId" to draft.warrantyFromOrderId?.takeIf { it.isNotBlank() }?.take(64),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            localDb.localNotificationDao().insert(
                LocalNotificationEntity(
                    title = "تم استلام طلبك ${draft.orderNumber}",
                    body = "سيتم مراجعة طلب صيانة ${draft.deviceType} والتواصل معك قريباً.",
                    category = "order"
                )
            )
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncPendingOfflineOrders(): Int {
        if (auth.currentUser == null) return 0
        val pending = localDb.pendingOrderDao().getAllPendingOrders()
        var synced = 0
        for (draft in pending) {
            val res = createOrder(draft)
            if (res.isSuccess) {
                localDb.pendingOrderDao().deleteById(draft.localId)
                synced++
            }
        }
        return synced
    }

    suspend fun cancelOrderCustomer(orderId: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to "cancelled",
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

    suspend fun rescheduleOrderCustomer(orderId: String, newDate: String, newSlot: String, notes: String?): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "scheduledDate" to newDate.take(16),
                "timeSlot" to newSlot.take(40),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!notes.isNullOrBlank()) {
                updates["customerNotes"] = notes.take(300)
            }
            db.collection("orders").document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderAdmin(
        orderId: String,
        status: String,
        assignedTechName: String,
        finalPriceDzd: Long,
        paid: Boolean,
        etaText: String?,
        techLat: Double? = null,
        techLng: Double? = null
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            val uid = requireUserId()
            val updates = mutableMapOf<String, Any?>(
                "status" to status,
                "assignedTechName" to assignedTechName.take(60),
                "assignedTechUid" to uid,
                "finalPriceDzd" to finalPriceDzd.coerceAtLeast(0L),
                "paid" to paid,
                "etaText" to etaText?.takeIf { it.isNotBlank() }?.take(40),
                "techLat" to techLat,
                "techLng" to techLng,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (status == "done") {
                updates["completedAt"] = FieldValue.serverTimestamp()
            }
            db.collection("orders").document(orderId)
                .update(updates.filterValues { it != null })
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeOrderMessages(orderId: String, orderOwnerUid: String, isAdmin: Boolean): Flow<List<OrderMessage>> = flow {
        val uid = requireUserId()
        val path = "orders/$orderId/messages"
        val baseCol = db.collection("orders").document(orderId).collection("messages")
        val query = if (isAdmin) {
            baseCol
        } else {
            baseCol.whereEqualTo("orderOwnerUid", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(OrderMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    unwrapAndHandleStreamError(error, OperationType.LIST, path, uid)
                }
        )
    }

    suspend fun sendOrderMessage(
        orderId: String,
        orderOwnerUid: String,
        senderName: String,
        senderRole: String,
        text: String
    ): Result<Unit> {
        val path = "orders/$orderId/messages"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("orders").document(orderId).collection("messages").document()
            val payload = mapOf(
                "orderOwnerUid" to orderOwnerUid,
                "senderUid" to uid,
                "senderName" to senderName.ifBlank { "عميل" }.take(60),
                "senderRole" to senderRole,
                "text" to text.trim().take(600),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeDevices(): Flow<List<CustomerDevice>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/devices"
        emitAll(
            db.collection("users").document(uid).collection("devices")
                .snapshots()
                .map { snap -> snap.toObjects(CustomerDevice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    unwrapAndHandleStreamError(error, OperationType.LIST, path, uid)
                }
        )
    }

    suspend fun addDevice(device: CustomerDevice): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/devices"
        return try {
            val docRef = db.collection("users").document(uid).collection("devices").document()
            val payload = mapOf(
                "userId" to uid,
                "deviceType" to device.deviceType.take(60),
                "brand" to device.brand.take(40),
                "modelName" to device.modelName.takeIf { it.isNotBlank() }?.take(60),
                "serialNumber" to device.serialNumber.takeIf { it.isNotBlank() }?.take(60),
                "purchaseYear" to device.purchaseYear.coerceIn(1990L, 2035L),
                "maintenanceIntervalMonths" to device.maintenanceIntervalMonths.coerceIn(1L, 24L),
                "annualPlanActive" to device.annualPlanActive,
                "annualVisitsRemaining" to device.annualVisitsRemaining.coerceIn(0L, 12L),
                "lastServicedDate" to device.lastServicedDate?.takeIf { it.isNotBlank() }?.take(16),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDevice(deviceId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/devices/$deviceId"
        return try {
            db.collection("users").document(uid).collection("devices").document(deviceId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeReviews(): Flow<List<ServiceReview>> = flow {
        val uid = requireUserId()
        val path = "reviews"
        emitAll(
            db.collection("reviews")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap -> snap.toObjects(ServiceReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    unwrapAndHandleStreamError(error, OperationType.LIST, path, uid)
                }
        )
    }

    suspend fun addReview(
        authorName: String,
        rating: Long,
        qualityRating: Long,
        speedRating: Long,
        priceRating: Long,
        cleanlinessRating: Long,
        comment: String,
        orderId: String? = null
    ): Result<Unit> {
        val path = "reviews"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("reviews").document()
            // NOTE: firestore.rules forbids replyText on review creation
            val payload = mapOf(
                "userId" to uid,
                "authorName" to authorName.ifBlank { "عميل ياسين" }.take(60),
                "rating" to rating.coerceIn(1L, 5L),
                "qualityRating" to qualityRating.coerceIn(1L, 5L),
                "speedRating" to speedRating.coerceIn(1L, 5L),
                "priceRating" to priceRating.coerceIn(1L, 5L),
                "cleanlinessRating" to cleanlinessRating.coerceIn(1L, 5L),
                "comment" to comment.trim().ifBlank { "خدمة ممتازة" }.take(500),
                "orderId" to orderId?.takeIf { it.isNotBlank() }?.take(64),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun replyToReviewAdmin(reviewId: String, replyText: String): Result<Unit> {
        val path = "reviews/$reviewId"
        return try {
            requireUserId()
            db.collection("reviews").document(reviewId).update(
                mapOf(
                    "replyText" to replyText.trim().take(400),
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

    fun observeInventoryAdmin(): Flow<List<InventoryPart>> = flow {
        val uid = requireUserId()
        val path = "inventory"
        emitAll(
            db.collection("inventory")
                .snapshots()
                .map { snap -> snap.toObjects(InventoryPart::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    unwrapAndHandleStreamError(error, OperationType.LIST, path, uid)
                }
        )
    }

    suspend fun upsertInventoryPartAdmin(part: InventoryPart): Result<Unit> {
        val path = "inventory/${part.id.ifBlank { "new" }}"
        return try {
            requireUserId()
            val docRef = if (part.id.isBlank()) {
                db.collection("inventory").document()
            } else {
                db.collection("inventory").document(part.id)
            }
            val payload = mapOf(
                "name" to part.name.trim().take(80),
                "category" to part.category.trim().take(40),
                "quantity" to part.quantity.coerceIn(0L, 100000L),
                "minAlertQty" to part.minAlertQty.coerceIn(0L, 10000L),
                "buyPriceDzd" to part.buyPriceDzd.coerceIn(0L, 1000000L),
                "sellPriceDzd" to part.sellPriceDzd.coerceIn(0L, 1000000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteInventoryPartAdmin(partId: String): Result<Unit> {
        val path = "inventory/$partId"
        return try {
            requireUserId()
            db.collection("inventory").document(partId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeAppConfig(): Flow<AppConfig?> = flow {
        val uid = requireUserId()
        val path = "app_config/global"
        emitAll(
            db.collection("app_config").document("global")
                .snapshots()
                .map { snap -> snap.toObject(AppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    unwrapAndHandleStreamError(error, OperationType.GET, path, uid)
                }
        )
    }

    suspend fun saveAppConfigAdmin(config: AppConfig): Result<Unit> {
        val path = "app_config/global"
        return try {
            requireUserId()
            val payload = mapOf(
                "technicianAvailable" to config.technicianAvailable,
                "ownerNotice" to config.ownerNotice.trim().take(300),
                "inspectionFeeDzd" to config.inspectionFeeDzd.coerceIn(0L, 50000L),
                "laborMinDzd" to config.laborMinDzd.coerceIn(0L, 100000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("global").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMyAccountData(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        return try {
            // Delete devices under users/{uid}/devices
            val devices = db.collection("users").document(uid).collection("devices").get().await()
            devices.documents.forEach { it.reference.delete().await() }
            // Delete cancelled orders owned by user
            val orders = db.collection("orders").whereEqualTo("userId", uid).get().await()
            orders.documents.forEach { doc ->
                if (doc.getString("status") == "cancelled") {
                    doc.reference.delete().await()
                }
            }
            // Delete user profile doc
            db.collection("users").document(uid).delete().await()
            // Clear local Room tables
            localDb.pendingOrderDao().clearAll()
            localDb.localDeviceDao().clearAll()
            localDb.localNotificationDao().clearAll()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }

    private fun unwrapAndHandleStreamError(
        error: Throwable,
        op: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) {
            throw error
        }
        val toLog = firestoreError ?: (error as? Exception)
        if (toLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(toLog, op, path)
        }
        throw error
    }
}
