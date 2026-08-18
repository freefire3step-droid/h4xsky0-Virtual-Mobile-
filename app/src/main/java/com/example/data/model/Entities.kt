package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diamond_packages")
data class DiamondPackageEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val category: String, // "UID Topup", "Membership", "Special Pass", "Custom Pack"
    val diamondCount: Int,
    val bonusDiamonds: Int = 0,
    val originalPriceBdt: Double,
    val priceBdt: Double,
    val isPopular: Boolean = false,
    val isAvailable: Boolean = true,
    val iconType: String = "diamonds", // "diamonds", "weekly", "monthly", "levelup", "crate"
    val sortOrder: Int = 0
)

@Entity(tableName = "payment_methods")
data class PaymentMethodEntity(
    @PrimaryKey
    val id: String,
    val type: String, // "bKash", "Nagad", "Rocket", "Upay"
    val number: String,
    val accountType: String, // "Personal (Send Money)", "Merchant (Payment)", "Agent (Cash In)"
    val feePercentage: Double = 0.0,
    val instructionText: String,
    val colorHex: Long,
    val isEnabled: Boolean = true,
    val sortOrder: Int = 0
)

@Entity(tableName = "topup_orders")
data class TopupOrderEntity(
    @PrimaryKey
    val id: String, // e.g. "TH-82741"
    val playerUid: String,
    val playerNickname: String = "Free Fire Player",
    val packageId: String,
    val packageName: String,
    val diamondAmount: Int,
    val totalBdt: Double,
    val paymentMethod: String,
    val senderNumber: String,
    val transactionId: String,
    val status: String, // "PENDING", "PROCESSING", "COMPLETED", "REJECTED"
    val timestamp: Long = System.currentTimeMillis(),
    val completedTimestamp: Long? = null,
    val adminNote: String? = null,
    val customerContact: String = "",
    val serverRegion: String = "BD (Bangladesh)"
)

@Entity(tableName = "app_users")
data class UserEntity(
    @PrimaryKey
    val uid: String, // Player UID or Phone/Email
    val name: String,
    val phone: String,
    val email: String = "",
    val totalOrders: Int = 1,
    val totalSpentBdt: Double = 0.0,
    val isVip: Boolean = false,
    val isBanned: Boolean = false,
    val joinedTimestamp: Long = System.currentTimeMillis(),
    val lastOrderTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val message: String,
    val date: String,
    val isImportant: Boolean = false,
    val isActive: Boolean = true,
    val tag: String = "UPDATE"
)

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey
    val key: String,
    val value: String
)
