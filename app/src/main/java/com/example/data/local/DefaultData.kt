package com.example.data.local

import com.example.data.model.AppSettingEntity
import com.example.data.model.DiamondPackageEntity
import com.example.data.model.NoticeEntity
import com.example.data.model.PaymentMethodEntity
import com.example.data.model.TopupOrderEntity
import com.example.data.model.UserEntity

object DefaultData {
    val initialPackages = listOf(
        DiamondPackageEntity(
            id = "pkg_115",
            title = "115 Diamonds",
            category = "UID Topup",
            diamondCount = 115,
            bonusDiamonds = 0,
            originalPriceBdt = 95.0,
            priceBdt = 80.0,
            isPopular = false,
            isAvailable = true,
            iconType = "diamonds",
            sortOrder = 1
        ),
        DiamondPackageEntity(
            id = "pkg_240",
            title = "240 Diamonds",
            category = "UID Topup",
            diamondCount = 240,
            bonusDiamonds = 15,
            originalPriceBdt = 190.0,
            priceBdt = 160.0,
            isPopular = true,
            isAvailable = true,
            iconType = "diamonds",
            sortOrder = 2
        ),
        DiamondPackageEntity(
            id = "pkg_355",
            title = "355 Diamonds",
            category = "UID Topup",
            diamondCount = 355,
            bonusDiamonds = 25,
            originalPriceBdt = 285.0,
            priceBdt = 240.0,
            isPopular = false,
            isAvailable = true,
            iconType = "diamonds",
            sortOrder = 3
        ),
        DiamondPackageEntity(
            id = "pkg_610",
            title = "610 Diamonds",
            category = "UID Topup",
            diamondCount = 610,
            bonusDiamonds = 50,
            originalPriceBdt = 480.0,
            priceBdt = 400.0,
            isPopular = true,
            isAvailable = true,
            iconType = "diamonds",
            sortOrder = 4
        ),
        DiamondPackageEntity(
            id = "pkg_1240",
            title = "1240 Diamonds",
            category = "UID Topup",
            diamondCount = 1240,
            bonusDiamonds = 110,
            originalPriceBdt = 960.0,
            priceBdt = 800.0,
            isPopular = true,
            isAvailable = true,
            iconType = "diamonds",
            sortOrder = 5
        ),
        DiamondPackageEntity(
            id = "pkg_2530",
            title = "2530 Diamonds",
            category = "UID Topup",
            diamondCount = 2530,
            bonusDiamonds = 250,
            originalPriceBdt = 1920.0,
            priceBdt = 1600.0,
            isPopular = false,
            isAvailable = true,
            iconType = "diamonds",
            sortOrder = 6
        ),
        DiamondPackageEntity(
            id = "pkg_weekly",
            title = "Weekly Membership",
            category = "Membership",
            diamondCount = 450,
            bonusDiamonds = 50,
            originalPriceBdt = 200.0,
            priceBdt = 165.0,
            isPopular = true,
            isAvailable = true,
            iconType = "weekly",
            sortOrder = 7
        ),
        DiamondPackageEntity(
            id = "pkg_monthly",
            title = "Monthly Membership",
            category = "Membership",
            diamondCount = 2600,
            bonusDiamonds = 200,
            originalPriceBdt = 950.0,
            priceBdt = 790.0,
            isPopular = true,
            isAvailable = true,
            iconType = "monthly",
            sortOrder = 8
        ),
        DiamondPackageEntity(
            id = "pkg_levelup",
            title = "Level Up Pass",
            category = "Special Pass",
            diamondCount = 800,
            bonusDiamonds = 0,
            originalPriceBdt = 210.0,
            priceBdt = 175.0,
            isPopular = false,
            isAvailable = true,
            iconType = "levelup",
            sortOrder = 9
        ),
        DiamondPackageEntity(
            id = "pkg_evobox",
            title = "Evo Gun 1000 Token",
            category = "Special Pass",
            diamondCount = 1000,
            bonusDiamonds = 100,
            originalPriceBdt = 380.0,
            priceBdt = 320.0,
            isPopular = false,
            isAvailable = true,
            iconType = "crate",
            sortOrder = 10
        )
    )

    val initialPaymentMethods = listOf(
        PaymentMethodEntity(
            id = "pm_bkash",
            type = "bKash",
            number = "01789-456123",
            accountType = "Personal (Send Money)",
            feePercentage = 0.0,
            instructionText = "১. আপনার বিকাশ অ্যাপ থেকে Send Money অপশনে যান।\n২. উপরের বিকাশ নাম্বারে সঠিক টাকা পাঠান।\n৩. রেফারেন্স দিন: FF\n৪. পেমেন্ট সফল হলে প্রাপ্ত TrxID (Transaction ID) নিচে দিন।",
            colorHex = 0xFFE2136E,
            isEnabled = true,
            sortOrder = 1
        ),
        PaymentMethodEntity(
            id = "pm_nagad",
            type = "Nagad",
            number = "01876-543210",
            accountType = "Personal (Send Money)",
            feePercentage = 0.0,
            instructionText = "১. নগদ অ্যাপ অথবা *167# ডায়াল করে Send Money করুন।\n২. উপরের নগদ নাম্বারে টাকা পাঠান।\n৩. সফল ট্রানজেকশনের TrxID নিচে লিখুন।",
            colorHex = 0xFFF97316,
            isEnabled = true,
            sortOrder = 2
        ),
        PaymentMethodEntity(
            id = "pm_rocket",
            type = "Rocket",
            number = "01912-345678-9",
            accountType = "Personal (Send Money)",
            feePercentage = 0.0,
            instructionText = "১. রকেট অ্যাপ ওপেন করে Send Money সিলেক্ট করুন।\n২. ১২ ডিজিটের রকেট নাম্বারে সঠিক টাকা পাঠান।\n৩. TrxID দিয়ে সাবমিট করুন।",
            colorHex = 0xFF8B5CF6,
            isEnabled = true,
            sortOrder = 3
        )
    )

    val initialSettings = listOf(
        AppSettingEntity("admin_pin", "1234"),
        AppSettingEntity("diamond_rate_per_100", "70.0"),
        AppSettingEntity("whatsapp_support", "+8801789456123"),
        AppSettingEntity("notice_marquee", "⚡ Topup Hunt Official: 100% Safe UID Topup in 2-5 minutes via bKash & Nagad! Double Diamond Offers Live!"),
        AppSettingEntity("is_store_open", "true"),
        AppSettingEntity("telegram_channel", "https://t.me/TopupHuntBD"),
        AppSettingEntity("bkash_active_number", "01789-456123"),
        AppSettingEntity("nagad_active_number", "01876-543210")
    )

    val initialNotices = listOf(
        NoticeEntity(
            id = "not_1",
            title = "⚡ Superfast Delivery (2-5 Mins)",
            message = "সকল ইউআইডি টপআপ অটোমেটিক সার্ভার দিয়ে ২ থেকে ৫ মিনিটের মধ্যে একাউন্টে যুক্ত হয়ে যায়। সঠিক গেম ইউআইডি (Player UID) প্রদান করুন।",
            date = "Today",
            isImportant = true,
            isActive = true,
            tag = "NOTICE"
        ),
        NoticeEntity(
            id = "not_2",
            title = "🎁 bKash & Nagad Cash Bonus Offer",
            message = "যেকোনো ৫০০ টাকার বেশি টপআপে পান এক্সট্রা ৫০ ডায়মন্ড ফ্রি বোনাস। অফারটি সীমিত সময়ের জন্য প্রযোজ্য।",
            date = "Live Now",
            isImportant = false,
            isActive = true,
            tag = "BONUS"
        ),
        NoticeEntity(
            id = "not_3",
            title = "🛡️ 100% Ban-Proof & Safe In-game Topup",
            message = "গারেনা অফিসিয়াল পার্টনার সার্ভার দ্বারা ডায়মন্ড ডেলিভারি করা হয়। আপনার একাউন্ট সম্পূর্ণ ১০০% নিরাপদ ও ব্যান-প্রুফ।",
            date = "Security",
            isImportant = false,
            isActive = true,
            tag = "SECURITY"
        )
    )

    val initialSampleOrders = listOf(
        TopupOrderEntity(
            id = "TH-98421",
            playerUid = "294819051",
            playerNickname = "OP_RAHUL_YT",
            packageId = "pkg_610",
            packageName = "610 Diamonds",
            diamondAmount = 610,
            totalBdt = 400.0,
            paymentMethod = "bKash",
            senderNumber = "01711223344",
            transactionId = "BKL9482710",
            status = "COMPLETED",
            timestamp = System.currentTimeMillis() - 3600000 * 2,
            completedTimestamp = System.currentTimeMillis() - 3600000 * 2 + 180000,
            adminNote = "Diamonds injected successfully via UID API",
            customerContact = "01711223344"
        ),
        TopupOrderEntity(
            id = "TH-98422",
            playerUid = "583920194",
            playerNickname = "DARK_HUNTER_99",
            packageId = "pkg_weekly",
            packageName = "Weekly Membership",
            diamondAmount = 450,
            totalBdt = 165.0,
            paymentMethod = "bKash",
            senderNumber = "01822334455",
            transactionId = "BK8739104A",
            status = "PENDING",
            timestamp = System.currentTimeMillis() - 600000,
            adminNote = null,
            customerContact = "01822334455"
        ),
        TopupOrderEntity(
            id = "TH-98423",
            playerUid = "109482716",
            playerNickname = "VIP_RAFI",
            packageId = "pkg_1240",
            packageName = "1240 Diamonds",
            diamondAmount = 1240,
            totalBdt = 800.0,
            paymentMethod = "Nagad",
            senderNumber = "01933445566",
            transactionId = "NG7728190K",
            status = "PROCESSING",
            timestamp = System.currentTimeMillis() - 1200000,
            adminNote = "Verifying TrxID with Nagad Merchant API",
            customerContact = "01933445566"
        )
    )

    val initialUsers = listOf(
        UserEntity(
            uid = "294819051",
            name = "OP_RAHUL_YT",
            phone = "01711223344",
            totalOrders = 5,
            totalSpentBdt = 1850.0,
            isVip = true,
            isBanned = false,
            joinedTimestamp = System.currentTimeMillis() - 86400000 * 15
        ),
        UserEntity(
            uid = "583920194",
            name = "DARK_HUNTER_99",
            phone = "01822334455",
            totalOrders = 2,
            totalSpentBdt = 325.0,
            isVip = false,
            isBanned = false,
            joinedTimestamp = System.currentTimeMillis() - 86400000 * 4
        ),
        UserEntity(
            uid = "109482716",
            name = "VIP_RAFI",
            phone = "01933445566",
            totalOrders = 8,
            totalSpentBdt = 4200.0,
            isVip = true,
            isBanned = false,
            joinedTimestamp = System.currentTimeMillis() - 86400000 * 30
        )
    )
}
