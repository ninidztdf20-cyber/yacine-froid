package com.example.domain

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val phone: String? = null,
    val referralCode: String = "",
    val loyaltyPoints: Long = 0L,
    val streakDays: Long = 1L,
    val vipMember: Boolean = false,
    val savedAddresses: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TechnicianProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val phone: String? = null,
    val photoUrl: String? = null,
    val specialties: List<String> = emptyList(),
    val bio: String = "",
    val experienceYears: Long = 0L,
    val completedCount: Long = 0L,
    val available: Boolean = false,
    val availabilityVerified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookedSlot(
    @DocumentId val id: String = "",
    val scheduledDate: String = "",
    val timeSlot: String = "",
    val orderId: String = "",
    val userId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceOrder(
    @DocumentId val id: String = "",
    val orderNumber: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val wilaya: String = "37 - تندوف",
    val commune: String = "تندوف المركز",
    val address: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val deviceType: String = "",
    val brand: String = "",
    val faultTitle: String = "",
    val description: String = "",
    val scheduledDate: String = "",
    val timeSlot: String = "",
    val slotId: String? = null,
    val urgency: String = "normal",
    val couponCode: String? = null,
    val discountPercent: Long = 0L,
    val estimatedMinDzd: Long = 0L,
    val estimatedMaxDzd: Long = 0L,
    val finalPriceDzd: Long = 0L,
    val quoteAmountDzd: Long = 0L,
    val quoteNotes: String? = null,
    val quoteStatus: String = "none", // none | pending | approved | rejected
    val diagnosisNotes: String? = null,
    val usedParts: String? = null,
    val statusHistory: List<String> = emptyList(),
    val status: String = "pending", // pending | accepted | diagnosing | onway | in_progress | quote_pending | done | rejected | cancelled
    val rejectionReason: String? = null,
    val proposedDate: String? = null,
    val proposedTimeSlot: String? = null,
    val proposedNote: String? = null,
    val assignedTechName: String = "",
    val assignedTechUid: String? = null,
    val techLat: Double? = null,
    val techLng: Double? = null,
    val etaText: String? = null,
    val paid: Boolean = false,
    val customerNotes: String? = null,
    val warrantyFromOrderId: String? = null,
    val completedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OrderMessage(
    @DocumentId val id: String = "",
    val orderOwnerUid: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderRole: String = "customer",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomerDevice(
    @DocumentId val id: String = "",
    val userId: String = "",
    val deviceType: String = "",
    val brand: String = "",
    val modelName: String = "",
    val serialNumber: String = "",
    val purchaseYear: Long = 2022L,
    val maintenanceIntervalMonths: Long = 6L,
    val annualPlanActive: Boolean = false,
    val annualVisitsRemaining: Long = 0L,
    val lastServicedDate: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val technicianUid: String? = null,
    val rating: Long = 5L,
    val qualityRating: Long = 5L,
    val speedRating: Long = 5L,
    val priceRating: Long = 5L,
    val cleanlinessRating: Long = 5L,
    val comment: String = "",
    val replyText: String? = null,
    val orderId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InventoryPart(
    @DocumentId val id: String = "",
    val name: String = "",
    val category: String = "",
    val quantity: Long = 0L,
    val minAlertQty: Long = 3L,
    val buyPriceDzd: Long = 0L,
    val sellPriceDzd: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "",
    val technicianAvailable: Boolean = true,
    val ownerNotice: String = "",
    val inspectionFeeDzd: Long = 0L,
    val laborMinDzd: Long = 0L,
    val latestVersionCode: Long = 1L,
    val latestVersionName: String = "1.0",
    val minSupportedVersionCode: Long = 1L,
    val updateHighlights: String = "",
    val apkDownloadUrl: String = "",
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "",
    val seasonalTheme: String = "default", // default | ramadan | eid | summer
    val bannerTitleAr: String = "",
    val bannerOfferAr: String = "",
    val workingHoursAr: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
