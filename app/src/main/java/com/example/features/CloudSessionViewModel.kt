package com.example.features

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.PendingOrderEntity
import com.example.data.repository.SlotAlreadyBookedException
import com.example.data.repository.YacineRepository
import com.example.domain.AppConfig
import com.example.domain.BookedSlot
import com.example.domain.CustomerDevice
import com.example.domain.InventoryPart
import com.example.domain.OrderMessage
import com.example.domain.ServiceOrder
import com.example.domain.ServiceReview
import com.example.domain.TechnicianProfile
import com.example.domain.UiState
import com.example.domain.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CloudSessionViewModel(
    private val context: Context,
    private val userId: String
) : ViewModel() {

    private val repo = YacineRepository(context)
    private val localDb = AppDatabase.getInstance(context)

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _isVerifiedTech = MutableStateFlow(false)
    val isVerifiedTech: StateFlow<Boolean> = _isVerifiedTech.asStateFlow()

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback.asStateFlow()

    val userProfileState: StateFlow<UiState<UserProfile?>> = repo.observeUserProfile()
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { e -> emit(mapFlowError(e, "تعذر تحميل الملف الشخصي")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val myOrdersState: StateFlow<UiState<List<ServiceOrder>>> = repo.observeMyOrders()
        .map<List<ServiceOrder>, UiState<List<ServiceOrder>>> { UiState.Success(it) }
        .catch { e -> emit(mapFlowError(e, "تعذر تحميل الطلبات")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val techniciansState: StateFlow<UiState<List<TechnicianProfile>>> = repo.observeTechnicians()
        .map<List<TechnicianProfile>, UiState<List<TechnicianProfile>>> { UiState.Success(it) }
        .catch { e -> emit(mapFlowError(e, "تعذر تحميل قائمة الفنيين")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val bookedSlotsState: StateFlow<List<BookedSlot>> = repo.observeBookedSlots()
        .catch { error ->
            val ffe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (ffe == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val techOrdersState: StateFlow<UiState<List<ServiceOrder>>> = _isVerifiedTech
        .flatMapLatest { isTech ->
            if (!isTech) flowOf(UiState.Success(emptyList()))
            else repo.observeTechAssignedOrders()
                .map<List<ServiceOrder>, UiState<List<ServiceOrder>>> { UiState.Success(it) }
                .catch { e -> emit(mapFlowError(e, "تعذر تحميل مهام الفني")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Idle)

    val reviewsState: StateFlow<UiState<List<ServiceReview>>> = repo.observeReviews()
        .map<List<ServiceReview>, UiState<List<ServiceReview>>> { UiState.Success(it) }
        .catch { e -> emit(mapFlowError(e, "تعذر تحميل التقييمات")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val devicesState: StateFlow<UiState<List<CustomerDevice>>> = repo.observeDevices()
        .map<List<CustomerDevice>, UiState<List<CustomerDevice>>> { UiState.Success(it) }
        .catch { e -> emit(mapFlowError(e, "تعذر تحميل الأجهزة")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val appConfigState: StateFlow<AppConfig?> = repo.observeAppConfig()
        .catch { error ->
            val ffe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (ffe == null && error is CancellationException) throw error
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val allOrdersAdminState: StateFlow<UiState<List<ServiceOrder>>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else repo.observeAllOrdersAdmin()
                .map<List<ServiceOrder>, UiState<List<ServiceOrder>>> { UiState.Success(it) }
                .catch { e -> emit(mapFlowError(e, "تعذر تحميل جميع الطلبات")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Idle)

    val allUsersAdminState: StateFlow<UiState<List<UserProfile>>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else repo.observeAllUsersAdmin()
                .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
                .catch { e -> emit(mapFlowError(e, "تعذر تحميل الزبائن")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Idle)

    val inventoryAdminState: StateFlow<UiState<List<InventoryPart>>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else repo.observeInventoryAdmin()
                .map<List<InventoryPart>, UiState<List<InventoryPart>>> { UiState.Success(it) }
                .catch { e -> emit(mapFlowError(e, "تعذر تحميل المخزون")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Idle)

    init {
        viewModelScope.launch {
            val user = Firebase.auth.currentUser
            if (user != null && user.uid == userId) {
                repo.ensureUserProfile(user.displayName ?: "عميل ياسين")
                _isAdmin.value = repo.checkIsAdmin()
                _isVerifiedTech.value = repo.checkIsVerifiedTechnician()
                val synced = repo.syncPendingOfflineOrders()
                if (synced > 0) {
                    _actionFeedback.value = "تمت مزامنة $synced طلبات محفوظة محلياً بنجاح"
                }
            }
        }
    }

    private val _busyOrderIds = MutableStateFlow<Set<String>>(emptySet())
    val busyOrderIds: StateFlow<Set<String>> = _busyOrderIds.asStateFlow()

    fun clearFeedback() {
        _actionFeedback.value = null
    }

    private fun runOrderAction(orderId: String, progressMsg: String, block: suspend () -> Result<Unit>, successMsg: String) {
        if (orderId in _busyOrderIds.value) return
        viewModelScope.launch {
            _busyOrderIds.value = _busyOrderIds.value + orderId
            _actionFeedback.value = progressMsg
            try {
                val res = block()
                _actionFeedback.value = if (res.isSuccess) {
                    successMsg
                } else {
                    "فشل التنفيذ: ${res.exceptionOrNull()?.localizedMessage ?: "تحقق من الصلاحية أو الاتصال"}"
                }
            } finally {
                _busyOrderIds.value = _busyOrderIds.value - orderId
            }
        }
    }

    fun updateMyProfile(displayName: String, phone: String?, savedAddresses: List<String>) {
        viewModelScope.launch {
            val cur = (userProfileState.value as? UiState.Success)?.data
            val res = repo.updateUserProfile(
                displayName = displayName,
                phone = phone,
                savedAddresses = savedAddresses,
                loyaltyPoints = cur?.loyaltyPoints ?: 0L,
                streakDays = cur?.streakDays ?: 1L
            )
            _actionFeedback.value = if (res.isSuccess) "تم تحديث معلوماتك الشخصية" else "تعذر تحديث الملف الشخصي"
        }
    }

    fun submitOrder(
        draft: PendingOrderEntity,
        requestedTechUid: String? = null,
        requestedTechName: String? = null,
        onComplete: (synced: Boolean, orderIdOrMsg: String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repo.createOrder(draft, requestedTechUid, requestedTechName)
            if (res.isSuccess) {
                val curProfile = (userProfileState.value as? UiState.Success)?.data
                if (curProfile != null) {
                    repo.updateUserProfile(
                        curProfile.displayName,
                        draft.customerPhone.ifBlank { curProfile.phone },
                        curProfile.savedAddresses,
                        curProfile.loyaltyPoints + 50L,
                        curProfile.streakDays
                    )
                }
                onComplete(true, res.getOrNull().orEmpty())
            } else {
                val ex = res.exceptionOrNull()
                if (ex is SlotAlreadyBookedException) {
                    onComplete(false, ex.message ?: "الموعد محجوز بالفعل")
                } else {
                    localDb.pendingOrderDao().insertPendingOrder(draft)
                    onComplete(false, ex?.localizedMessage ?: "حُفظ الطلب محلياً")
                }
            }
        }
    }

    fun syncOfflineNow() {
        viewModelScope.launch {
            val count = repo.syncPendingOfflineOrders()
            _actionFeedback.value = if (count > 0) "تمت مزامنة $count طلب(ات)" else "لا توجد طلبات معلّقة للمزامنة أو الموعد محجوز"
        }
    }

    fun cancelOrder(order: ServiceOrder) {
        viewModelScope.launch {
            val res = repo.cancelOrderCustomer(order.id, order.slotId, order.statusHistory)
            _actionFeedback.value = if (res.isSuccess) "تم إلغاء الطلب وتحرير الموعد" else "تعذر إلغاء الطلب"
        }
    }

    fun rescheduleOrder(order: ServiceOrder, date: String, slot: String, notes: String?) {
        viewModelScope.launch {
            val res = repo.rescheduleOrderCustomer(order.id, date, slot, notes, order.statusHistory)
            _actionFeedback.value = if (res.isSuccess) "تم تحديث الموعد" else "تعذر تحديث الموعد"
        }
    }

    fun respondToQuote(order: ServiceOrder, approved: Boolean) {
        viewModelScope.launch {
            val res = repo.respondToQuoteCustomer(order.id, approved, order.statusHistory)
            _actionFeedback.value = if (res.isSuccess) {
                if (approved) "تمت الموافقة على عرض السعر" else "تم رفض عرض السعر وإلغاء المهمة"
            } else "تعذر تحديث حالة عرض السعر"
        }
    }

    fun acceptOrderAtomically(order: ServiceOrder, techName: String, adminRole: Boolean) {
        runOrderAction(
            orderId = order.id,
            progressMsg = "جاري التحقق من الموعد وقبول الطلب ${order.orderNumber}...",
            block = { repo.acceptOrderAtomically(order.id, techName, adminRole) },
            successMsg = "تم قبول الطلب ${order.orderNumber} وتأكيد الموعد من الخادم ✓"
        )
    }

    fun refuseOrderAtomically(order: ServiceOrder, reason: String) {
        runOrderAction(
            orderId = order.id,
            progressMsg = "جاري رفض الطلب ${order.orderNumber} وتحرير الموعد...",
            block = { repo.refuseOrderAtomically(order.id, reason) },
            successMsg = "تم رفض الطلب ${order.orderNumber} وتحرير الموعد ✓"
        )
    }

    fun proposeAlternativeSlot(order: ServiceOrder, newDate: String, newSlot: String, note: String) {
        runOrderAction(
            orderId = order.id,
            progressMsg = "جاري إرسال الموعد البديل للعميل...",
            block = { repo.proposeAlternativeSlot(order.id, newDate, newSlot, note, order.statusHistory) },
            successMsg = "تم إرسال الموعد البديل ($newDate $newSlot) بانتظار تأكيد العميل ✓"
        )
    }

    fun confirmProposedSlot(order: ServiceOrder) {
        runOrderAction(
            orderId = order.id,
            progressMsg = "جاري تأكيد الموعد الجديد وحجزه...",
            block = { repo.confirmProposedSlotCustomer(order.id) },
            successMsg = "تم تأكيد موعدك الجديد بنجاح ✓"
        )
    }

    fun updateOrderTechnician(
        order: ServiceOrder,
        status: String,
        diagnosisNotes: String? = null,
        usedParts: String? = null,
        quoteAmountDzd: Long? = null,
        quoteNotes: String? = null,
        etaText: String? = null,
        techLat: Double? = null,
        techLng: Double? = null,
        statusLabel: String
    ) {
        runOrderAction(
            orderId = order.id,
            progressMsg = "جاري تحديث الطلب ${order.orderNumber}...",
            block = {
                repo.updateOrderTechnician(
                    order.id, status, diagnosisNotes, usedParts,
                    quoteAmountDzd, quoteNotes, etaText, techLat, techLng,
                    order.statusHistory, statusLabel
                )
            },
            successMsg = "تم حفظ التحديث على الخادم بنجاح ✓"
        )
    }

    fun toggleMyAvailability(available: Boolean) {
        viewModelScope.launch {
            val res = repo.toggleMyTechAvailability(userId, available)
            _actionFeedback.value = if (res.isSuccess) {
                if (available) "حالتك الآن: متاح للاستلام" else "حالتك الآن: غير متاح"
            } else "تعذر تحديث التوفر"
        }
    }

    fun updateOrderAdmin(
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
    ) {
        viewModelScope.launch {
            val res = repo.updateOrderAdmin(
                orderId, status, assignedTechName, assignedTechUid,
                finalPriceDzd, paid, etaText, currentHistory,
                quoteAmountDzd, quoteNotes, techLat, techLng,
                scheduledDate, timeSlot
            )
            _actionFeedback.value = if (res.isSuccess) "تم تحديث حالة الطلب" else "تعذر التحديث (تحقق من الصلاحية)"
        }
    }

    fun upsertTechnicianAdmin(tech: TechnicianProfile) {
        viewModelScope.launch {
            val res = repo.upsertTechnicianAdmin(tech)
            _actionFeedback.value = if (res.isSuccess) "تم حفظ بيانات الفني" else "تعذر حفظ الفني: ${res.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun deleteTechnicianAdmin(techUid: String) {
        viewModelScope.launch {
            val res = repo.deleteTechnicianAdmin(techUid)
            _actionFeedback.value = if (res.isSuccess) "تم حذف الفني" else "تعذر حذف الفني"
        }
    }

    fun releaseBookedSlotAdmin(slotId: String) {
        viewModelScope.launch {
            val res = repo.releaseBookedSlot(slotId)
            _actionFeedback.value = if (res.isSuccess) "تم تحرير الموعد" else "تعذر تحرير الموعد"
        }
    }

    fun observeOrderChat(orderId: String, orderOwnerUid: String): Flow<List<OrderMessage>> {
        return repo.observeOrderMessages(orderId, orderOwnerUid, _isAdmin.value || _isVerifiedTech.value)
            .catch { error ->
                val ffe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (ffe == null && error is CancellationException) throw error
                emit(emptyList())
            }
    }

    fun sendOrderMessage(orderId: String, orderOwnerUid: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val profile = (userProfileState.value as? UiState.Success)?.data
            val role = if (_isAdmin.value || _isVerifiedTech.value) "technician" else "customer"
            val name = profile?.displayName?.takeIf { it.isNotBlank() } ?: if (role == "technician") "الفني" else "العميل"
            repo.sendOrderMessage(orderId, orderOwnerUid, name, role, text)
        }
    }

    fun addCloudDevice(device: CustomerDevice) {
        viewModelScope.launch {
            val res = repo.addDevice(device)
            _actionFeedback.value = if (res.isSuccess) "تم حفظ الجهاز في السحابة" else "تعذر حفظ الجهاز"
        }
    }

    fun deleteCloudDevice(deviceId: String) {
        viewModelScope.launch { repo.deleteDevice(deviceId) }
    }

    fun addReview(
        authorName: String,
        rating: Long,
        quality: Long,
        speed: Long,
        price: Long,
        cleanliness: Long,
        comment: String,
        orderId: String? = null,
        technicianUid: String? = null
    ) {
        viewModelScope.launch {
            val res = repo.addReview(authorName, rating, quality, speed, price, cleanliness, comment, orderId, technicianUid)
            _actionFeedback.value = if (res.isSuccess) "شكراً لتقييمك!" else (res.exceptionOrNull()?.localizedMessage ?: "تعذر نشر التقييم")
        }
    }

    fun replyReviewAdmin(reviewId: String, reply: String) {
        viewModelScope.launch {
            val res = repo.replyToReviewAdmin(reviewId, reply)
            _actionFeedback.value = if (res.isSuccess) "تم إرسال الرد" else "تعذر الرد"
        }
    }

    fun upsertInventoryPartAdmin(part: InventoryPart) {
        viewModelScope.launch {
            val res = repo.upsertInventoryPartAdmin(part)
            _actionFeedback.value = if (res.isSuccess) "تم حفظ القطعة بالمخزون" else "تعذر الحفظ"
        }
    }

    fun deleteInventoryPartAdmin(partId: String) {
        viewModelScope.launch { repo.deleteInventoryPartAdmin(partId) }
    }

    fun saveAppConfigAdmin(config: AppConfig) {
        viewModelScope.launch {
            val res = repo.saveAppConfigAdmin(config)
            _actionFeedback.value = if (res.isSuccess) "تم تحديث إعدادات التطبيق" else "تعذر تحديث الإعدادات"
        }
    }

    fun toggleUserVipAdmin(targetUid: String, vip: Boolean) {
        viewModelScope.launch { repo.toggleUserVipAdmin(targetUid, vip) }
    }

    fun deleteMyAccountData(onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val res = repo.deleteMyAccountData()
            onDone(res.isSuccess)
        }
    }

    private fun <T> mapFlowError(error: Throwable, fallbackMsg: String): UiState<T> {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) {
            throw error
        }
        val rootError = firestoreError ?: error
        return UiState.Error(rootError.localizedMessage ?: fallbackMsg)
    }
}
