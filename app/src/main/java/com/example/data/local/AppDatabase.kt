package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "pending_orders")
data class PendingOrderEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0L,
    val orderNumber: String,
    val customerName: String,
    val customerPhone: String,
    val wilaya: String,
    val commune: String,
    val address: String,
    val latitude: Double?,
    val longitude: Double?,
    val deviceType: String,
    val brand: String,
    val faultTitle: String,
    val description: String,
    val scheduledDate: String,
    val timeSlot: String,
    val urgency: String,
    val couponCode: String?,
    val discountPercent: Long,
    val estimatedMinDzd: Long,
    val estimatedMaxDzd: Long,
    val warrantyFromOrderId: String?,
    val createdEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_devices")
data class LocalDeviceEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0L,
    val remoteId: String? = null,
    val deviceType: String,
    val brand: String,
    val modelName: String,
    val serialNumber: String,
    val purchaseYear: Int,
    val maintenanceIntervalMonths: Int,
    val annualPlanActive: Boolean = false,
    val annualVisitsRemaining: Int = 0,
    val lastServicedDate: String = ""
)

@Entity(tableName = "local_notifications")
data class LocalNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val body: String,
    val category: String, // order | offer | reminder
    val isRead: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

@Dao
interface PendingOrderDao {
    @Query("SELECT * FROM pending_orders ORDER BY createdEpochMs DESC")
    fun observePendingOrders(): Flow<List<PendingOrderEntity>>

    @Query("SELECT * FROM pending_orders ORDER BY createdEpochMs ASC")
    suspend fun getAllPendingOrders(): List<PendingOrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPendingOrder(order: PendingOrderEntity): Long

    @Query("DELETE FROM pending_orders WHERE localId = :localId")
    suspend fun deleteById(localId: Long)

    @Query("DELETE FROM pending_orders")
    suspend fun clearAll()
}

@Dao
interface LocalDeviceDao {
    @Query("SELECT * FROM local_devices ORDER BY localId DESC")
    fun observeDevices(): Flow<List<LocalDeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: LocalDeviceEntity): Long

    @Query("DELETE FROM local_devices WHERE localId = :localId")
    suspend fun deleteById(localId: Long)

    @Query("DELETE FROM local_devices")
    suspend fun clearAll()
}

@Dao
interface LocalNotificationDao {
    @Query("SELECT * FROM local_notifications ORDER BY timestampMs DESC LIMIT 50")
    fun observeNotifications(): Flow<List<LocalNotificationEntity>>

    @Query("SELECT COUNT(*) FROM local_notifications WHERE isRead = 0")
    fun observeUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: LocalNotificationEntity): Long

    @Query("UPDATE local_notifications SET isRead = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM local_notifications")
    suspend fun clearAll()
}

@Database(
    entities = [PendingOrderEntity::class, LocalDeviceEntity::class, LocalNotificationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pendingOrderDao(): PendingOrderDao
    abstract fun localDeviceDao(): LocalDeviceDao
    abstract fun localNotificationDao(): LocalNotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "yacine_ldf_pro.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
