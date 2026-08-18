package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AppSettingEntity
import com.example.data.model.DiamondPackageEntity
import com.example.data.model.NoticeEntity
import com.example.data.model.PaymentMethodEntity
import com.example.data.model.TopupOrderEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TopupDao {

    // --- Diamond Packages ---
    @Query("SELECT * FROM diamond_packages ORDER BY sortOrder ASC, diamondCount ASC")
    fun getAllPackages(): Flow<List<DiamondPackageEntity>>

    @Query("SELECT * FROM diamond_packages WHERE isAvailable = 1 ORDER BY sortOrder ASC, diamondCount ASC")
    fun getAvailablePackages(): Flow<List<DiamondPackageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackage(pkg: DiamondPackageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackages(packages: List<DiamondPackageEntity>)

    @Update
    suspend fun updatePackage(pkg: DiamondPackageEntity)

    @Delete
    suspend fun deletePackage(pkg: DiamondPackageEntity)

    @Query("DELETE FROM diamond_packages WHERE id = :id")
    suspend fun deletePackageById(id: String)

    // --- Payment Methods ---
    @Query("SELECT * FROM payment_methods ORDER BY sortOrder ASC")
    fun getAllPaymentMethods(): Flow<List<PaymentMethodEntity>>

    @Query("SELECT * FROM payment_methods WHERE isEnabled = 1 ORDER BY sortOrder ASC")
    fun getActivePaymentMethods(): Flow<List<PaymentMethodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentMethod(method: PaymentMethodEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentMethods(methods: List<PaymentMethodEntity>)

    @Update
    suspend fun updatePaymentMethod(method: PaymentMethodEntity)

    // --- Orders ---
    @Query("SELECT * FROM topup_orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<TopupOrderEntity>>

    @Query("SELECT * FROM topup_orders WHERE playerUid = :uid OR senderNumber = :query OR transactionId LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchOrders(uid: String, query: String): Flow<List<TopupOrderEntity>>

    @Query("SELECT * FROM topup_orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: String): TopupOrderEntity?

    @Query("SELECT * FROM topup_orders WHERE status = :status ORDER BY timestamp DESC")
    fun getOrdersByStatus(status: String): Flow<List<TopupOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: TopupOrderEntity)

    @Update
    suspend fun updateOrder(order: TopupOrderEntity)

    @Query("UPDATE topup_orders SET status = :status, adminNote = :note, completedTimestamp = :completedTime WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: String, note: String?, completedTime: Long?)

    @Query("DELETE FROM topup_orders WHERE id = :orderId")
    suspend fun deleteOrder(orderId: String)

    // --- Users ---
    @Query("SELECT * FROM app_users ORDER BY lastOrderTimestamp DESC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM app_users WHERE uid = :uid LIMIT 1")
    suspend fun getUserByUid(uid: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUser(user: UserEntity)

    @Query("UPDATE app_users SET isBanned = :isBanned WHERE uid = :uid")
    suspend fun setUserBannedStatus(uid: String, isBanned: Boolean)

    @Query("UPDATE app_users SET isVip = :isVip WHERE uid = :uid")
    suspend fun setUserVipStatus(uid: String, isVip: Boolean)

    // --- Notices ---
    @Query("SELECT * FROM notices ORDER BY isImportant DESC, id DESC")
    fun getAllNotices(): Flow<List<NoticeEntity>>

    @Query("SELECT * FROM notices WHERE isActive = 1 ORDER BY isImportant DESC, id DESC")
    fun getActiveNotices(): Flow<List<NoticeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: NoticeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotices(notices: List<NoticeEntity>)

    @Update
    suspend fun updateNotice(notice: NoticeEntity)

    @Query("DELETE FROM notices WHERE id = :id")
    suspend fun deleteNotice(id: String)

    // --- Settings / Key-Value Config ---
    @Query("SELECT * FROM app_settings")
    fun getAllSettings(): Flow<List<AppSettingEntity>>

    @Query("SELECT value FROM app_settings WHERE `key` = :key LIMIT 1")
    suspend fun getSetting(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSetting(setting: AppSettingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSettings(settings: List<AppSettingEntity>)
}
