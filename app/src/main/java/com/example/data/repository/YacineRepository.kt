package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.LocalNotificationEntity
import com.example.data.local.PendingOrderEntity
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.domain.AppConfig
import com.example.domain.BookedSlot
import com.example.domain.CustomerDevice
import com.example.domain.InventoryPart
import com.example.domain.OrderMessage
import com.example.domain.ServiceOrder
import com.example.domain.ServiceReview
import com.example.domain.TechnicianProfile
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SlotAlreadyBookedException(message: String = "هذا الموعد محجوز بالفعل، يرجى اختيار فترة أخرى") : Exception(message)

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

    private fun buildSlotId(scheduledDate: String, timeSlot: String): String {
        val cleanDate = scheduledDate.trim().replace(Regex("[^0-9\\-]"), "")
        val cleanSlot = timeSlot.trim().replace(Regex("[^a-zA-Z0-9]+"), "_").trim('_')
        return "${cleanDate}_${cleanSlot}".take(80)
    }

    private fun historyEntry(status: String, label: String): String {
        val ts = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        return "$status|$label|$ts"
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

    suspend fun checkIsVerifiedTechnician(): Boolean {
        val user = auth.currentUser ?: return false
        return try {
            val snap = db.collection("technicians").document(user.uid).get().await()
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
                .catch { error -> unwrapAndHandleStreamError(error, OperationType.GET, path, uid) }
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
                .catch { error -> unwrapAndHandleStreamError(error, OperationType.LIST, path, uid) }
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

    // --- Technicians ---
    fun observeTechnicians(): Flow<List<TechnicianProfile>> = flow {
        val uid = requireUserId()
        val path = "technicians"
        emitAll(
            db.collection("technicians")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TechnicianProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.availabilityVerified && it.available }
                }
                .catch { error -> unwrapAndHandleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun upsertTechnicianAdmin(tech: TechnicianProfile): Result<Unit> {
        val docId = tech.id.ifBlank { tech.userId.trim() }.replace(Regex("[^a-zA-Z0-9_\\-]"), "")
        val path = "technicians/$docId"
        return try {
            requireUserId()
            if (docId.isBlank()) return Result.failure(IllegalArgumentException("معرّف الفني (UID) مطلوب"))
            val docRef = db.collection("technicians").document(docId)
            val existing = docRef.get().await()
            val payload = mutableMapOf<String, Any?>(
                "userId" to docId,
                "displayName" to tech.displayName.trim().ifBlank { "فني صيانة" }.take(60),
                "phone" to tech.phone?.trim()?.takeIf { it.isNotBlank() }?.take(25),
                "photoUrl" to tech.photoUrl?.trim()?.takeIf { it.isNotBlank() }?.take(400),
                "specialties" to tech.specialties.take(12),
                "bio" to tech.bio.trim().take(400),
                "experienceYears" to tech.experienceYears.coerceIn(0L, 60L),
                "completedCount" to tech.completedCount.coerceIn(0L, 100000L),
                "available" to tech.available,
                "availabilityVerified" to tech.availabilityVerified,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                docRef.update(payload).await()
            } else {
                payload["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(payload.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTechnicianAdmin(techUid: String): Result<Unit> {
        val path = "technicians/$techUid"
        return try {
            requireUserId()
            db.collection("technicians").document(techUid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleMyTechAvailability(techUid: String, available: Boolean): Result<Unit> {
        val path = "technicians/$techUid"
        return try {
            requireUserId()
            db.collection("technicians").document(techUid)
                .update(mapOf("available" to available, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Booked Slots (server-side double-booking protection) ---
    fun observeBookedSlots(): Flow<List<BookedSlot>> = flow {
        val uid = requireUserId()
        val path = "booked_slots"
        emitAll(
            db.collection("booked_slots")
                .limit(200)
                .snapshots()
                .map { snap -> snap.toObjects(BookedSlot::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> unwrapAndHandleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun releaseBookedSlot(slotId: String): Result<Unit> {
        val path = "booked_slots/$slotId"
        return try {
            requireUserId()
            db.collection("booked_slots").document(slotId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Orders ---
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
                .catch { error -> unwrapAndHandleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeTechAssignedOrders(): Flow<List<ServiceOrder>> = flow {
        val uid = requireUserId()
        val path = "orders"
        emitAll(
            db.collection("orders")
                .whereEqualTo("assignedTechUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ServiceOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> unwrapAndHandleStreamError(error, OperationType.LIST, path, uid) }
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
                .catch { error -> unwrapAndHandleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun createOrder(
        draft: PendingOrderEntity,
        requestedTechUid: String? = null,
        requestedTechName: String? = null
    ): Result<String> {
        var path = "orders"
        return try {
            val uid = requireUserId()
            val orderRef = db.collection("orders").document()
            val slotId = buildSlotId(draft.scheduledDate, draft.timeSlot)
            val slotRef = db.collection("booked_slots").document(slotId)
            path = orderRef.path

            val initialHistory = listOf(historyEntry("pending", "تم إرسال طلب الصيانة"))
            val orderPayload = mapOf(
                "orderNumber" to draft.orderNumber.take(24),
                "userId" to uid,
                "customerName" to draft.customerName.trim().ifBlank { "عميل" }.take(80),
                "customerPhone" to draft.customerPhone.trim().take(25),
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
                "slotId" to slotId,
                "urgency" to draft.urgency,
                "couponCode" to draft.couponCode?.takeIf { it.isNotBlank() }?.take(24),
                "discountPercent" to draft.discountPercent.coerceIn(0L, 50L),
                "estimatedMinDzd" to 0L,
                "estimatedMaxDzd" to 0L,
                "finalPriceDzd" to 0L,
                "quoteAmountDzd" to 0L,
                "quoteStatus" to "none",
                "statusHistory" to initialHistory,
                "status" to "pending",
                "assignedTechUid" to requestedTechUid?.takeIf { it.isNotBlank() },
                "assignedTechName" to requestedTechName?.takeIf { it.isNotBlank() },
                "paid" to false,
                "warrantyFromOrderId" to draft.warrantyFromOrderId?.takeIf { it.isNotBlank() }?.take(64),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            val slotPayload = mapOf(
                "scheduledDate" to draft.scheduledDate.take(16),
                "timeSlot" to draft.timeSlot.take(40),
                "orderId" to orderRef.id,
                "userId" to uid,
                "createdAt" to FieldValue.serverTimestamp()
            )

            // Atomic server-side slot reservation + order creation
            db.runTransaction { tx ->
                val slotSnap = tx.get(slotRef)
                if (slotSnap.exists()) {
                    throw SlotAlreadyBookedException()
                }
                tx.set(slotRef, slotPayload)
                tx.set(orderRef, orderPayload)
            }.await()

            localDb.localNotificationDao().insert(
                LocalNotificationEntity(
                    title = "تم استلام طلبك ${draft.orderNumber}",
                    body = "موعدك ${draft.scheduledDate} (${draft.timeSlot}) — التشخيص مجاني 0 دج.",
                    category = "order"
                )
            )
            Result.success(orderRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: SlotAlreadyBookedException) {
            Result.failure(e)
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

    suspend fun cancelOrderCustomer(orderId: String, slotId: String?, currentHistory: List<String>): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            val newHistory = (currentHistory + historyEntry("cancelled", "تم إلغاء الطلب من طرف العميل")).takeLast(30)
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to "cancelled",
                    "statusHistory" to newHistory,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (!slotId.isNullOrBlank()) {
                runCatching { db.collection("booked_slots").document(slotId).delete().await() }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun rescheduleOrderCustomer(
        orderId: String,
        newDate: String,
        newSlot: String,
        notes: String?,
        currentHistory: List<String>
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            val newHistory = (currentHistory + historyEntry("pending", "تعديل الموعد إلى $newDate ($newSlot)")).takeLast(30)
            val updates = mutableMapOf<String, Any>(
                "scheduledDate" to newDate.take(16),
                "timeSlot" to newSlot.take(40),
                "statusHistory" to newHistory,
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

    suspend fun respondToQuoteCustomer(
        orderId: String,
        approved: Boolean,
        currentHistory: List<String>
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            val nextStatus = if (approved) "in_progress" else "cancelled"
            val label = if (approved) "وافق العميل على عرض السعر" else "رفض العميل عرض السعر"
            val newHistory = (currentHistory + historyEntry(nextStatus, label)).takeLast(30)
            db.collection("orders").document(orderId).update(
                mapOf(
                    "quoteStatus" to (if (approved) "approved" else "rejected"),
                    "status" to nextStatus,
                    "statusHistory" to newHistory,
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

    suspend fun acceptOrderAtomically(
        orderId: String,
        techName: String,
        isAdmin: Boolean
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            val uid = requireUserId()
            val orderRef = db.collection("orders").document(orderId)
            db.runTransaction { tx ->
                val snap = tx.get(orderRef)
                if (!snap.exists()) throw IllegalStateException("الطلب غير موجود على الخادم")
                val curStatus = snap.getString("status").orEmpty()
                if (curStatus != "pending") {
                    throw IllegalStateException("تمت معالجة هذا الطلب مسبقاً ($curStatus)")
                }
                val date = snap.getString("scheduledDate").orEmpty()
                val slot = snap.getString("timeSlot").orEmpty()
                val existingSlotId = snap.getString("slotId")?.takeIf { it.isNotBlank() } ?: buildSlotId(date, slot)
                val ownerUid = snap.getString("userId").orEmpty()
                val slotRef = db.collection("booked_slots").document(existingSlotId)
                val slotSnap = tx.get(slotRef)
                if (slotSnap.exists() && slotSnap.getString("orderId") != orderId) {
                    throw SlotAlreadyBookedException("الفترة ($date $slot) محجوزة لطلب آخر — اقترح موعداً بديلاً")
                }
                if (!slotSnap.exists() && date.isNotBlank() && slot.isNotBlank() && ownerUid.isNotBlank()) {
                    tx.set(
                        slotRef,
                        mapOf(
                            "scheduledDate" to date.take(16),
                            "timeSlot" to slot.take(40),
                            "orderId" to orderId,
                            "userId" to ownerUid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                @Suppress("UNCHECKED_CAST")
                val curHistory = (snap.get("statusHistory") as? List<String>).orEmpty()
                val newHistory = (curHistory + historyEntry("accepted", "قبول الطلب وتأكيد الموعد")).takeLast(30)
                val updates = mutableMapOf<String, Any>(
                    "status" to "accepted",
                    "statusHistory" to newHistory,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (isAdmin) {
                    updates["assignedTechUid"] = snap.getString("assignedTechUid")?.takeIf { it.isNotBlank() } ?: uid
                    updates["assignedTechName"] = snap.getString("assignedTechName")?.takeIf { it.isNotBlank() } ?: techName.take(60)
                }
                tx.update(orderRef, updates)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: SlotAlreadyBookedException) {
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun refuseOrderAtomically(
        orderId: String,
        reason: String
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            val cleanReason = reason.trim().take(300)
            if (cleanReason.length < 3) {
                return Result.failure(IllegalArgumentException("يرجى إدخال سبب واضح للرفض"))
            }
            val orderRef = db.collection("orders").document(orderId)
            var slotIdToDelete: String? = null
            db.runTransaction { tx ->
                val snap = tx.get(orderRef)
                if (!snap.exists()) throw IllegalStateException("الطلب غير موجود")
                val curStatus = snap.getString("status").orEmpty()
                if (curStatus in listOf("done", "cancelled", "rejected")) {
                    throw IllegalStateException("لا يمكن رفض طلب في هذه الحالة ($curStatus)")
                }
                slotIdToDelete = snap.getString("slotId")?.takeIf { it.isNotBlank() }
                @Suppress("UNCHECKED_CAST")
                val curHistory = (snap.get("statusHistory") as? List<String>).orEmpty()
                val newHistory = (curHistory + historyEntry("rejected", "تم رفض الطلب: $cleanReason")).takeLast(30)
                tx.update(
                    orderRef,
                    mapOf(
                        "status" to "rejected",
                        "rejectionReason" to cleanReason,
                        "statusHistory" to newHistory,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            slotIdToDelete?.let { sid ->
                runCatching { db.collection("booked_slots").document(sid).delete().await() }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun proposeAlternativeSlot(
        orderId: String,
        newDate: String,
        newSlot: String,
        note: String,
        currentHistory: List<String>
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            val proposedSlotId = buildSlotId(newDate, newSlot)
            val slotSnap = db.collection("booked_slots").document(proposedSlotId).get().await()
            if (slotSnap.exists() && slotSnap.getString("orderId") != orderId) {
                return Result.failure(SlotAlreadyBookedException("الفترة المقترحة ($newDate $newSlot) محجوزة بالفعل"))
            }
            val cleanNote = note.trim().take(300)
            val histMsg = buildString {
                append("اقتراح موعد بديل: $newDate ($newSlot)")
                if (cleanNote.isNotBlank()) append(" — $cleanNote")
            }
            val newHistory = (currentHistory + historyEntry("pending", histMsg)).takeLast(30)
            val updates = mutableMapOf<String, Any>(
                "proposedDate" to newDate.take(16),
                "proposedTimeSlot" to newSlot.take(40),
                "proposedNote" to cleanNote,
                "statusHistory" to newHistory,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("orders").document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun confirmProposedSlotCustomer(orderId: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            val uid = requireUserId()
            val orderRef = db.collection("orders").document(orderId)
            var oldSlotId: String? = null
            db.runTransaction { tx ->
                val snap = tx.get(orderRef)
                if (!snap.exists()) throw IllegalStateException("الطلب غير موجود")
                val propDate = snap.getString("proposedDate")?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("لا يوجد موعد بديل مقترح حالياً")
                val propSlot = snap.getString("proposedTimeSlot")?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("فترة الموعد البديل غير مكتملة")
                val newSlotId = buildSlotId(propDate, propSlot)
                oldSlotId = snap.getString("slotId")?.takeIf { it.isNotBlank() && it != newSlotId }
                val newSlotRef = db.collection("booked_slots").document(newSlotId)
                val newSlotSnap = tx.get(newSlotRef)
                if (newSlotSnap.exists() && newSlotSnap.getString("orderId") != orderId) {
                    throw SlotAlreadyBookedException("للأسف تم حجز هذا الموعد للتو، تواصل مع ياسين لاقتراح وقت آخر")
                }
                if (!newSlotSnap.exists()) {
                    tx.set(
                        newSlotRef,
                        mapOf(
                            "scheduledDate" to propDate.take(16),
                            "timeSlot" to propSlot.take(40),
                            "orderId" to orderId,
                            "userId" to uid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                @Suppress("UNCHECKED_CAST")
                val curHistory = (snap.get("statusHistory") as? List<String>).orEmpty()
                val newHistory = (curHistory + historyEntry("accepted", "أكد العميل الموعد البديل: $propDate ($propSlot)")).takeLast(30)
                tx.update(
                    orderRef,
                    mapOf(
                        "scheduledDate" to propDate.take(16),
                        "timeSlot" to propSlot.take(40),
                        "slotId" to newSlotId,
                        "proposedDate" to null,
                        "proposedTimeSlot" to null,
                        "proposedNote" to null,
                        "status" to "accepted",
                        "statusHistory" to newHistory,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            oldSlotId?.let { sid ->
                runCatching { db.collection("booked_slots").document(sid).delete().await() }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderTechnician(
        orderId: String,
        status: String,
        diagnosisNotes: String?,
        usedParts: String?,
        quoteAmountDzd: Long?,
        quoteNotes: String?,
        etaText: String?,
        techLat: Double?,
        techLng: Double?,
        currentHistory: List<String>,
        statusLabel: String
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            val orderRef = db.collection("orders").document(orderId)
            db.runTransaction { tx ->
                val snap = tx.get(orderRef)
                if (!snap.exists()) throw IllegalStateException("الطلب غير موجود")
                val curStatus = snap.getString("status").orEmpty()
                val curQuoteStatus = snap.getString("quoteStatus").orEmpty()
                if (curStatus in listOf("done", "cancelled", "rejected")) {
                    throw IllegalStateException("تم إغلاق هذا الطلب مسبقاً ($curStatus)")
                }
                if (status == "in_progress" && curQuoteStatus != "approved") {
                    throw IllegalStateException("لا يمكن بدء الإصلاح المدفوع قبل موافقة العميل على عرض السعر")
                }
                @Suppress("UNCHECKED_CAST")
                val serverHistory = (snap.get("statusHistory") as? List<String>) ?: currentHistory
                val newHistory = (serverHistory + historyEntry(status, statusLabel)).takeLast(30)
                val updates = mutableMapOf<String, Any>(
                    "status" to status,
                    "statusHistory" to newHistory,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (diagnosisNotes != null) updates["diagnosisNotes"] = diagnosisNotes.trim().take(600)
                if (usedParts != null) updates["usedParts"] = usedParts.trim().take(400)
                if (quoteAmountDzd != null && quoteAmountDzd > 0L) {
                    updates["quoteAmountDzd"] = quoteAmountDzd.coerceIn(1L, 1000000L)
                    updates["quoteStatus"] = "pending"
                    if (quoteNotes != null) updates["quoteNotes"] = quoteNotes.trim().take(400)
                }
                if (!etaText.isNullOrBlank()) updates["etaText"] = etaText.trim().take(40)
                if (techLat != null && techLng != null) {
                    updates["techLat"] = techLat
                    updates["techLng"] = techLng
                }
                if (status == "done") updates["completedAt"] = FieldValue.serverTimestamp()
                tx.update(orderRef, updates)
            }.await()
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
        assignedTechUid: String?,
        finalPriceDzd: Long,
        paid: Boolean,
        etaText: String?,
        currentHistory: List<String> = emptyList(),
        quoteAmountDzd: Long? = null,
        quoteNotes: String? = null,
        techLat: Double? = null,
        techLng: Double? = null,
        scheduledDate: String? = null,
        timeSlot: String? = null
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            val uid = requireUserId()
            val statusAr = when (status) {
                "accepted" -> "قبول الطلب وتعيين الفني"
                "diagnosing" -> "بدء التشخيص"
                "onway" -> "الفني في الطريق"
                "in_progress" -> "جاري الإصلاح"
                "quote_pending" -> "تم إرسال عرض سعر للموافقة"
                "done" -> "اكتملت الصيانة"
                "rejected" -> "تم رفض الطلب"
                "cancelled" -> "تم إلغاء الطلب"
                else -> "تحديث الطلب"
            }
            val newHistory = (currentHistory + historyEntry(status, if (!scheduledDate.isNullOrBlank()) "$statusAr ($scheduledDate $timeSlot)" else statusAr)).takeLast(30)
            val updates = mutableMapOf<String, Any?>(
                "status" to status,
                "assignedTechName" to assignedTechName.take(60),
                "assignedTechUid" to (assignedTechUid?.takeIf { it.isNotBlank() } ?: uid),
                "finalPriceDzd" to finalPriceDzd.coerceAtLeast(0L),
                "paid" to paid,
                "etaText" to etaText?.takeIf { it.isNotBlank() }?.take(40),
                "techLat" to techLat,
                "techLng" to techLng,
                "statusHistory" to newHistory,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!scheduledDate.isNullOrBlank()) updates["scheduledDate"] = scheduledDate.take(16)
            if (!timeSlot.isNullOrBlank()) updates["timeSlot"] = timeSlot.take(40)
            if (quoteAmountDzd != null && quoteAmountDzd > 0L) {
                updates["quoteAmountDzd"] = quoteAmountDzd.coerceIn(1L, 1000000L)
                updates["quoteStatus"] = "pending"
                updates["quoteNotes"] = quoteNotes?.trim()?.take(400)
            }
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
        val query = if (isAdmin) baseCol else baseCol.whereEqualTo("orderOwnerUid", uid)
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(OrderMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error -> unwrapAndHandleStreamError(error, OperationType.LIST, path, uid) }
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
                .catch { error -> unwrapAndHandleStreamError(error, OperationType.LIST, path, uid) }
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
                .limit(100)
                .snapshots()
                .map { snap -> snap.toObjects(ServiceReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> unwrapAndHandleStreamError(error, OperationType.LIST, path, uid) }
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
        orderId: String? = null,
        technicianUid: String? = null
    ): Result<Unit> {
        val path = "reviews"
        return try {
            val uid = requireUserId()
            val cleanOrderId = orderId?.trim()?.replace(Regex("[^a-zA-Z0-9_\\-]"), "")?.takeIf { it.isNotBlank() }
            val docRef = if (cleanOrderId != null) {
                db.collection("reviews").document("rev_$cleanOrderId")
            } else {
                db.collection("reviews").document()
            }
            if (cleanOrderId != null) {
                val existing = docRef.get().await()
                if (existing.exists()) {
                    return Result.failure(IllegalStateException("تم تقييم هذا الطلب مسبقاً"))
                }
            }
            val payload = mapOf(
                "userId" to uid,
                "authorName" to authorName.ifBlank { "عميل ياسين" }.take(60),
                "technicianUid" to technicianUid?.takeIf { it.isNotBlank() }?.take(128),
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
                .catch { error -> unwrapAndHandleStreamError(error, OperationType.LIST, path, uid) }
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
                .catch { error -> unwrapAndHandleStreamError(error, OperationType.GET, path, uid) }
        )
    }

    suspend fun saveAppConfigAdmin(config: AppConfig): Result<Unit> {
        val path = "app_config/global"
        return try {
            requireUserId()
            val cleanApkUrl = config.apkDownloadUrl.trim().take(300).let { url ->
                if (url.isBlank() || url.startsWith("https://")) url else ""
            }
            val cleanTheme = config.seasonalTheme.trim().lowercase().let {
                if (it in listOf("default", "ramadan", "eid", "summer")) it else "default"
            }
            val payload = mapOf(
                "technicianAvailable" to config.technicianAvailable,
                "ownerNotice" to config.ownerNotice.trim().take(300),
                "inspectionFeeDzd" to config.inspectionFeeDzd.coerceIn(0L, 50000L),
                "laborMinDzd" to config.laborMinDzd.coerceIn(0L, 100000L),
                "latestVersionCode" to config.latestVersionCode.coerceIn(1L, 99999L),
                "latestVersionName" to config.latestVersionName.trim().take(24).ifBlank { "1.0" },
                "minSupportedVersionCode" to config.minSupportedVersionCode.coerceIn(1L, 99999L),
                "updateHighlights" to config.updateHighlights.trim().take(600),
                "apkDownloadUrl" to cleanApkUrl,
                "maintenanceMode" to config.maintenanceMode,
                "maintenanceMessage" to config.maintenanceMessage.trim().take(300),
                "seasonalTheme" to cleanTheme,
                "bannerTitleAr" to config.bannerTitleAr.trim().take(120),
                "bannerOfferAr" to config.bannerOfferAr.trim().take(160),
                "workingHoursAr" to config.workingHoursAr.trim().take(100),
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
            val devices = db.collection("users").document(uid).collection("devices").get().await()
            devices.documents.forEach { it.reference.delete().await() }
            val orders = db.collection("orders").whereEqualTo("userId", uid).get().await()
            orders.documents.forEach { doc ->
                if (doc.getString("status") == "cancelled") {
                    doc.reference.delete().await()
                }
            }
            db.collection("users").document(uid).delete().await()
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
