package com.example.data.repository

import com.example.data.local.DefaultData
import com.example.data.local.TopupDao
import com.example.data.model.AppSettingEntity
import com.example.data.model.DiamondPackageEntity
import com.example.data.model.NoticeEntity
import com.example.data.model.PaymentMethodEntity
import com.example.data.model.TopupOrderEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlin.math.roundToInt

class TopupRepository(private val dao: TopupDao) {

    val allPackages: Flow<List<DiamondPackageEntity>> = dao.getAllPackages()
    val activePackages: Flow<List<DiamondPackageEntity>> = dao.getAvailablePackages()

    val allPaymentMethods: Flow<List<PaymentMethodEntity>> = dao.getAllPaymentMethods()
    val activePaymentMethods: Flow<List<PaymentMethodEntity>> = dao.getActivePaymentMethods()

    val allOrders: Flow<List<TopupOrderEntity>> = dao.getAllOrders()
    val allUsers: Flow<List<UserEntity>> = dao.getAllUsers()
    val allNotices: Flow<List<NoticeEntity>> = dao.getAllNotices()
    val activeNotices: Flow<List<NoticeEntity>> = dao.getActiveNotices()
    val allSettings: Flow<List<AppSettingEntity>> = dao.getAllSettings()

    suspend fun ensureInitialized() {
        val existing = dao.getAllPackages().firstOrNull()
        if (existing.isNullOrEmpty()) {
            dao.insertPackages(DefaultData.initialPackages)
            dao.insertPaymentMethods(DefaultData.initialPaymentMethods)
            dao.setSettings(DefaultData.initialSettings)
            dao.insertNotices(DefaultData.initialNotices)
            DefaultData.initialSampleOrders.forEach { dao.insertOrder(it) }
            DefaultData.initialUsers.forEach { dao.insertOrUpdateUser(it) }
        }
    }

    // --- Package Operations ---
    suspend fun savePackage(pkg: DiamondPackageEntity) {
        dao.insertPackage(pkg)
    }

    suspend fun updatePackage(pkg: DiamondPackageEntity) {
        dao.updatePackage(pkg)
    }

    suspend fun deletePackage(id: String) {
        dao.deletePackageById(id)
    }

    suspend fun applyRateMultiplier(ratePer100: Double) {
        val currentPackages = dao.getAllPackages().firstOrNull() ?: return
        currentPackages.forEach { pkg ->
            if (pkg.category == "UID Topup") {
                val newPrice = ((pkg.diamondCount / 100.0) * ratePer100).roundToInt().toDouble()
                val newOriginalPrice = (newPrice * 1.18).roundToInt().toDouble()
                dao.updatePackage(pkg.copy(priceBdt = newPrice, originalPriceBdt = newOriginalPrice))
            }
        }
        dao.setSetting(AppSettingEntity("diamond_rate_per_100", ratePer100.toString()))
    }

    // --- Payment Methods ---
    suspend fun updatePaymentMethod(method: PaymentMethodEntity) {
        dao.updatePaymentMethod(method)
    }

    // --- Orders ---
    suspend fun placeOrder(order: TopupOrderEntity): Result<Unit> {
        return try {
            dao.insertOrder(order)
            // Update or create user
            val existingUser = dao.getUserByUid(order.playerUid)
            if (existingUser != null) {
                dao.insertOrUpdateUser(
                    existingUser.copy(
                        name = if (order.playerNickname.isNotBlank() && order.playerNickname != "Free Fire Player") order.playerNickname else existingUser.name,
                        phone = if (order.senderNumber.isNotBlank()) order.senderNumber else existingUser.phone,
                        totalOrders = existingUser.totalOrders + 1,
                        totalSpentBdt = existingUser.totalSpentBdt + order.totalBdt,
                        lastOrderTimestamp = System.currentTimeMillis()
                    )
                )
            } else {
                dao.insertOrUpdateUser(
                    UserEntity(
                        uid = order.playerUid,
                        name = if (order.playerNickname.isNotBlank()) order.playerNickname else "Player_${order.playerUid.takeLast(4)}",
                        phone = order.senderNumber,
                        totalOrders = 1,
                        totalSpentBdt = order.totalBdt,
                        isVip = false,
                        isBanned = false,
                        joinedTimestamp = System.currentTimeMillis(),
                        lastOrderTimestamp = System.currentTimeMillis()
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String, adminNote: String? = null) {
        val completedTime = if (newStatus == "COMPLETED") System.currentTimeMillis() else null
        dao.updateOrderStatus(orderId, newStatus, adminNote, completedTime)
    }

    suspend fun deleteOrder(orderId: String) {
        dao.deleteOrder(orderId)
    }

    // --- Users ---
    suspend fun toggleUserBan(uid: String, isBanned: Boolean) {
        dao.setUserBannedStatus(uid, isBanned)
    }

    suspend fun toggleUserVip(uid: String, isVip: Boolean) {
        dao.setUserVipStatus(uid, isVip)
    }

    // --- Notices ---
    suspend fun saveNotice(notice: NoticeEntity) {
        dao.insertNotice(notice)
    }

    suspend fun updateNotice(notice: NoticeEntity) {
        dao.updateNotice(notice)
    }

    suspend fun deleteNotice(id: String) {
        dao.deleteNotice(id)
    }

    // --- Settings ---
    suspend fun getSetting(key: String, defaultValue: String): String {
        return dao.getSetting(key) ?: defaultValue
    }

    suspend fun saveSetting(key: String, value: String) {
        dao.setSetting(AppSettingEntity(key, value))
    }
}
