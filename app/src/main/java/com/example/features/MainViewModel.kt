package com.example.features

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppPreferences
import com.example.core.HardwareHelpers
import com.example.core.NotificationHelper
import com.example.core.UserPrefsState
import com.example.data.local.AppDatabase
import com.example.data.local.LocalDeviceEntity
import com.example.data.local.LocalNotificationEntity
import com.example.data.local.PendingOrderEntity
import com.example.data.remote.AladhanTimings
import com.example.data.remote.OpenMeteoCurrent
import com.example.data.remote.TindoufNetworkClient
import com.example.data.repository.AiDiagnosticRepository
import com.example.domain.ServiceCatalog
import com.example.domain.UiState
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MainViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)
    private val localDb = AppDatabase.getInstance(application)
    private val aiRepo = AiDiagnosticRepository()

    val prefsState: StateFlow<UserPrefsState> = prefs.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserPrefsState())

    val isOnline: StateFlow<Boolean> = HardwareHelpers.observeNetworkConnected(application)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val pendingOrders: StateFlow<List<PendingOrderEntity>> = localDb.pendingOrderDao()
        .observePendingOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val localDevices: StateFlow<List<LocalDeviceEntity>> = localDb.localDeviceDao()
        .observeDevices()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<LocalNotificationEntity>> = localDb.localNotificationDao()
        .observeNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val unreadNotificationsCount: StateFlow<Int> = localDb.localNotificationDao()
        .observeUnreadCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    private val _weatherState = MutableStateFlow<UiState<OpenMeteoCurrent>>(UiState.Loading)
    val weatherState: StateFlow<UiState<OpenMeteoCurrent>> = _weatherState.asStateFlow()

    private val _prayerState = MutableStateFlow<UiState<AladhanTimings>>(UiState.Loading)
    val prayerState: StateFlow<UiState<AladhanTimings>> = _prayerState.asStateFlow()

    private val _aiState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val aiState: StateFlow<UiState<String>> = _aiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.recordDailyVisit()
        }
        viewModelScope.launch {
            while (isActive) {
                refreshWeatherAndPrayers()
                delay(30 * 60 * 1000L) // Refresh every 30 minutes
            }
        }
    }

    fun refreshWeatherAndPrayers() {
        viewModelScope.launch {
            try {
                val res = TindoufNetworkClient.weatherService.getCurrentWeather()
                val cur = res.current
                if (cur != null) {
                    _weatherState.value = UiState.Success(cur)
                } else {
                    _weatherState.value = UiState.Error("بيانات الطقس غير متاحة")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _weatherState.value = UiState.Error("تعذر جلب طقس تندوف")
            }
        }
        viewModelScope.launch {
            try {
                val res = TindoufNetworkClient.prayerService.getTindoufPrayers()
                val timings = res.data?.timings
                if (timings != null) {
                    _prayerState.value = UiState.Success(timings)
                } else {
                    _prayerState.value = UiState.Error("مواقيت الصلاة غير متاحة")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _prayerState.value = UiState.Error("تعذر جلب مواقيت تندوف")
            }
        }
    }

    fun runLocalRuleDiagnosis(deviceType: String, symptomText: String) {
        _aiState.value = UiState.Success(ServiceCatalog.localSymptomDiagnosis(deviceType, symptomText))
    }

    fun runGeminiDiagnosis(deviceType: String, brand: String, symptomText: String, bitmap: Bitmap?) {
        viewModelScope.launch {
            _aiState.value = UiState.Loading
            try {
                var last = ""
                aiRepo.streamDiagnosis(
                    deviceType = deviceType,
                    brand = brand,
                    symptomText = symptomText,
                    faultImage = bitmap,
                    language = prefsState.value.language
                ).collect { streamed ->
                    last = streamed
                    _aiState.value = UiState.Success(streamed)
                }
                if (last.isBlank()) {
                    _aiState.value = UiState.Error("لم يتم استلام رد من المساعد الذكي")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiState.value = UiState.Error(e.localizedMessage ?: "تعذر الاتصال بالمساعد الذكي Gemini")
            }
        }
    }

    fun resetAiState() {
        _aiState.value = UiState.Idle
    }

    suspend fun saveOfflineDraft(draft: PendingOrderEntity): Long {
        val id = localDb.pendingOrderDao().insertPendingOrder(draft)
        localDb.localNotificationDao().insert(
            LocalNotificationEntity(
                title = "تم حفظ الطلب محلياً (${draft.orderNumber})",
                body = "سيتم رفعه تلقائياً عند تسجيل الدخول وتوفر الإنترنت.",
                category = "order"
            )
        )
        NotificationHelper.showNotification(
            getApplication(),
            NotificationHelper.CHANNEL_ORDERS,
            "حفظ محلي للطلب ${draft.orderNumber}",
            "طلب صيانة ${draft.deviceType} جاهز للمزامنة."
        )
        return id
    }

    fun addLocalDevice(device: LocalDeviceEntity) {
        viewModelScope.launch {
            localDb.localDeviceDao().insertDevice(device)
            localDb.localNotificationDao().insert(
                LocalNotificationEntity(
                    title = "تمت إضافة ${device.deviceType}",
                    body = "سيتم تذكيرك كل ${device.maintenanceIntervalMonths} أشهر للصيانة الوقائية.",
                    category = "reminder"
                )
            )
        }
    }

    fun deleteLocalDevice(localId: Long) {
        viewModelScope.launch { localDb.localDeviceDao().deleteById(localId) }
    }

    fun markNotificationsRead() {
        viewModelScope.launch { localDb.localNotificationDao().markAllRead() }
    }

    fun setHasSeenOnboarding(seen: Boolean) = viewModelScope.launch { prefs.setHasSeenOnboarding(seen) }
    fun setLanguage(lang: String) = viewModelScope.launch { prefs.setLanguage(lang) }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefs.setThemeMode(mode) }
    fun setAccentId(id: String) = viewModelScope.launch { prefs.setAccentId(id) }
    fun setDynamicColor(enabled: Boolean) = viewModelScope.launch { prefs.setUseDynamicColor(enabled) }
    fun toggleFavoriteService(id: String) = viewModelScope.launch { prefs.toggleFavoriteService(id) }
    fun recordRecentService(id: String) = viewModelScope.launch { prefs.recordRecentService(id) }
    fun addSavedAddress(address: String) = viewModelScope.launch { prefs.addSavedAddress(address) }
    fun removeSavedAddress(address: String) = viewModelScope.launch { prefs.removeSavedAddress(address) }
    fun setDefaultAddress(address: String) = viewModelScope.launch { prefs.setDefaultAddress(address) }
    fun setPrayerLock(enabled: Boolean) = viewModelScope.launch { prefs.setPrayerLockEnabled(enabled) }
    fun setBiometricLock(enabled: Boolean) = viewModelScope.launch { prefs.setBiometricLockEnabled(enabled) }
    fun setTechnicianMode(active: Boolean) = viewModelScope.launch { prefs.setTechnicianModeActive(active) }
}
