package com.example.features

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.PendingOrderEntity
import com.example.data.repository.YacineRepository
import com.example.domain.AppConfig
import com.example.domain.CustomerDevice
import com.example.domain.InventoryPart
import com.example.domain.OrderMessage
import com.example.domain.ServiceOrder
import com.example.domain.ServiceReview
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
                val synced = repo.syncPendingOfflineOrders()
                if (synced > 0) {
                    _actionFeedback.value = "تمت مزامنة $synced طلبات محفوظة محلياً بنجاح"
                }
            }
        }
    }

    fun clearFeedback() {
        _actionFeedback.value = null
    }

    fun submitOrder(draft: PendingOrderEntity, onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val res = repo.createOrder(draft)
            if (res.isSuccess) {
                // Reward +50 loyalty points on user profile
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
                // Offline fallback: store in Room so nothing is lost
                localDb.pendingOrderDao().insertPendingOrder(draft)
                onComplete(false, res.exceptionOrNull()?.localizedMessage ?: "حُفظ الطلب محلياً")
            }
        }
    }

    fun syncOfflineNow() {
        viewModelScope.launch {
            val count = repo.syncPendingOfflineOrders()
            if (count > 0) {
                _actionFeedback.value = "تمت مزامنة $count طلب(ات)"
            }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            val res = repo.cancelOrderCustomer(orderId)
            _actionFeedback.value = if (res.isSuccess) "تم إلغاء الطلب" else "تعذر إلغاء الطلب"
        }
    }

    fun rescheduleOrder(orderId: String, date: String, slot: String, notes: String?) {
        viewModelScope.launch {
            val res = repo.rescheduleOrderCustomer(orderId, date, slot, notes)
            _actionFeedback.value = if (res.isSuccess) "تم تحديث الموعد" else "تعذر تحديث الموعد"
        }
    }

    fun updateOrderAdmin(
        orderId: String,
        status: String,
        assignedTechName: String,
        finalPriceDzd: Long,
        paid: Boolean,
        etaText: String?,
        techLat: Double? = null,
        techLng: Double? = null
    ) {
        viewModelScope.launch {
            val res = repo.updateOrderAdmin(
                orderId, status, assignedTechName, finalPriceDzd, paid, etaText, techLat, techLng
            )
            _actionFeedback.value = if (res.isSuccess) "تم تحديث حالة الطلب" else "تعذر التحديث (تحقق من صلاحية الفني)"
        }
    }

    fun observeOrderChat(orderId: String, orderOwnerUid: String): Flow<List<OrderMessage>> {
        return repo.observeOrderMessages(orderId, orderOwnerUid, _isAdmin.value)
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
            val role = if (_isAdmin.value) "technician" else "customer"
            val name = if (_isAdmin.value) "ياسين (فني)" else (profile?.displayName ?: "الزبون")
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
        orderId: String? = null
    ) {
        viewModelScope.launch {
            val res = repo.addReview(authorName, rating, quality, speed, price, cleanliness, comment, orderId)
            _actionFeedback.value = if (res.isSuccess) "شكراً لتقييمك!" else "تعذر نشر التقييم"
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
