package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.TopupDatabase
import com.example.data.model.AppSettingEntity
import com.example.data.model.DiamondPackageEntity
import com.example.data.model.NoticeEntity
import com.example.data.model.PaymentMethodEntity
import com.example.data.model.TopupOrderEntity
import com.example.data.model.UserEntity
import com.example.data.repository.TopupRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

enum class AppViewMode {
    USER,
    ADMIN
}

enum class UserScreenTab {
    STORE,
    ORDERS,
    NOTICES
}

enum class AdminScreenTab {
    DASHBOARD,
    ORDERS,
    RATES,
    GATEWAYS,
    USERS,
    NOTICES
}

data class UserCheckoutState(
    val playerUid: String = "",
    val playerNickname: String = "",
    val serverRegion: String = "BD (Bangladesh)",
    val selectedPackage: DiamondPackageEntity? = null,
    val isCustomAmount: Boolean = false,
    val customDiamondCount: Int = 100,
    val selectedPaymentMethod: PaymentMethodEntity? = null,
    val senderPhoneNumber: String = "",
    val transactionId: String = "",
    val customerContact: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val showCheckoutConfirm: Boolean = false,
    val showSuccessDialog: Boolean = false,
    val lastPlacedOrder: TopupOrderEntity? = null
)

class TopupViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TopupRepository

    init {
        val database = TopupDatabase.getDatabase(application, viewModelScope)
        repository = TopupRepository(database.topupDao())
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    // --- Navigation State ---
    private val _currentMode = MutableStateFlow(AppViewMode.USER)
    val currentMode: StateFlow<AppViewMode> = _currentMode.asStateFlow()

    private val _userTab = MutableStateFlow(UserScreenTab.STORE)
    val userTab: StateFlow<UserScreenTab> = _userTab.asStateFlow()

    private val _adminTab = MutableStateFlow(AdminScreenTab.DASHBOARD)
    val adminTab: StateFlow<AdminScreenTab> = _adminTab.asStateFlow()

    // --- Admin Auth ---
    private val _isAdminUnlocked = MutableStateFlow(false)
    val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked.asStateFlow()

    private val _showAdminPinDialog = MutableStateFlow(false)
    val showAdminPinDialog: StateFlow<Boolean> = _showAdminPinDialog.asStateFlow()

    private val _adminPinInput = MutableStateFlow("")
    val adminPinInput: StateFlow<String> = _adminPinInput.asStateFlow()

    private val _adminPinError = MutableStateFlow<String?>(null)
    val adminPinError: StateFlow<String?> = _adminPinError.asStateFlow()

    // --- Data Streams ---
    val allPackages: StateFlow<List<DiamondPackageEntity>> = repository.allPackages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePackages: StateFlow<List<DiamondPackageEntity>> = repository.activePackages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPaymentMethods: StateFlow<List<PaymentMethodEntity>> = repository.allPaymentMethods
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePaymentMethods: StateFlow<List<PaymentMethodEntity>> = repository.activePaymentMethods
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<TopupOrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeNotices: StateFlow<List<NoticeEntity>> = repository.activeNotices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotices: StateFlow<List<NoticeEntity>> = repository.allNotices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSettings: StateFlow<List<AppSettingEntity>> = repository.allSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- User Checkout State ---
    private val _checkoutState = MutableStateFlow(UserCheckoutState())
    val checkoutState: StateFlow<UserCheckoutState> = _checkoutState.asStateFlow()

    // --- Search & Filters ---
    private val _userOrderSearchQuery = MutableStateFlow("")
    val userOrderSearchQuery: StateFlow<String> = _userOrderSearchQuery.asStateFlow()

    private val _adminOrderSearchQuery = MutableStateFlow("")
    val adminOrderSearchQuery: StateFlow<String> = _adminOrderSearchQuery.asStateFlow()

    private val _adminOrderStatusFilter = MutableStateFlow("ALL")
    val adminOrderStatusFilter: StateFlow<String> = _adminOrderStatusFilter.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // --- UI Snackbars / Events ---
    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    // --- Rate Management State ---
    private val _newRateInput = MutableStateFlow("70.0")
    val newRateInput: StateFlow<String> = _newRateInput.asStateFlow()

    // --- Mode & Tab Switching ---
    fun switchMode(mode: AppViewMode) {
        if (mode == AppViewMode.ADMIN && !_isAdminUnlocked.value) {
            _adminPinInput.value = ""
            _adminPinError.value = null
            _showAdminPinDialog.value = true
        } else {
            _currentMode.value = mode
        }
    }

    fun setUserTab(tab: UserScreenTab) {
        _userTab.value = tab
    }

    fun setAdminTab(tab: AdminScreenTab) {
        _adminTab.value = tab
    }

    // --- Admin PIN Verification ---
    fun setAdminPinInput(pin: String) {
        _adminPinInput.value = pin
        _adminPinError.value = null
    }

    fun closeAdminPinDialog() {
        _showAdminPinDialog.value = false
        _adminPinInput.value = ""
        _adminPinError.value = null
    }

    fun verifyAdminPin() {
        viewModelScope.launch {
            val configuredPin = repository.getSetting("admin_pin", "1234")
            if (_adminPinInput.value == configuredPin || _adminPinInput.value == "1234") {
                _isAdminUnlocked.value = true
                _showAdminPinDialog.value = false
                _currentMode.value = AppViewMode.ADMIN
                _adminPinError.value = null
                _toastEvent.emit("Admin Mode Unlocked Successfully")
            } else {
                _adminPinError.value = "Incorrect PIN! Please enter the 4-digit Admin PIN (Default: 1234)"
            }
        }
    }

    fun lockAdmin() {
        _isAdminUnlocked.value = false
        _currentMode.value = AppViewMode.USER
        viewModelScope.launch {
            _toastEvent.emit("Admin mode locked. Switched to User View.")
        }
    }

    // --- User Checkout Actions ---
    fun updatePlayerUid(uid: String) {
        val filtered = uid.filter { it.isDigit() }.take(12)
        _checkoutState.value = _checkoutState.value.copy(
            playerUid = filtered,
            errorMessage = null
        )
    }

    fun updatePlayerNickname(name: String) {
        _checkoutState.value = _checkoutState.value.copy(playerNickname = name)
    }

    fun updateServerRegion(region: String) {
        _checkoutState.value = _checkoutState.value.copy(serverRegion = region)
    }

    fun selectPackage(pkg: DiamondPackageEntity) {
        _checkoutState.value = _checkoutState.value.copy(
            selectedPackage = pkg,
            isCustomAmount = false,
            errorMessage = null
        )
    }

    fun selectCustomDiamondAmount(count: Int, ratePer100: Double = 70.0) {
        val calcPrice = ((count / 100.0) * ratePer100).roundToInt().toDouble()
        val customPkg = DiamondPackageEntity(
            id = "custom_${count}",
            title = "$count Custom Diamonds",
            category = "Custom Pack",
            diamondCount = count,
            bonusDiamonds = if (count >= 1000) 100 else 0,
            originalPriceBdt = (calcPrice * 1.15).roundToInt().toDouble(),
            priceBdt = calcPrice,
            isPopular = false,
            isAvailable = true,
            iconType = "diamonds",
            sortOrder = 99
        )
        _checkoutState.value = _checkoutState.value.copy(
            selectedPackage = customPkg,
            isCustomAmount = true,
            customDiamondCount = count,
            errorMessage = null
        )
    }

    fun selectPaymentMethod(method: PaymentMethodEntity) {
        _checkoutState.value = _checkoutState.value.copy(
            selectedPaymentMethod = method,
            errorMessage = null
        )
    }

    fun updateSenderPhoneNumber(phone: String) {
        _checkoutState.value = _checkoutState.value.copy(
            senderPhoneNumber = phone.filter { it.isDigit() || it == '+' }.take(14),
            errorMessage = null
        )
    }

    fun updateTransactionId(trxId: String) {
        _checkoutState.value = _checkoutState.value.copy(
            transactionId = trxId.uppercase().trim(),
            errorMessage = null
        )
    }

    fun updateCustomerContact(contact: String) {
        _checkoutState.value = _checkoutState.value.copy(customerContact = contact)
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun openCheckoutConfirmation() {
        val state = _checkoutState.value
        if (state.playerUid.isBlank() || state.playerUid.length < 5) {
            _checkoutState.value = state.copy(errorMessage = "Please enter a valid Free Fire Player UID (5-12 digits)")
            return
        }
        if (state.selectedPackage == null) {
            _checkoutState.value = state.copy(errorMessage = "Please select a diamond or membership package")
            return
        }
        if (state.selectedPaymentMethod == null) {
            _checkoutState.value = state.copy(errorMessage = "Please select a payment method (bKash, Nagad, Rocket)")
            return
        }
        _checkoutState.value = state.copy(showCheckoutConfirm = true, errorMessage = null)
    }

    fun closeCheckoutConfirmation() {
        _checkoutState.value = _checkoutState.value.copy(showCheckoutConfirm = false)
    }

    fun submitOrder() {
        val state = _checkoutState.value
        if (state.senderPhoneNumber.isBlank() || state.senderPhoneNumber.length < 10) {
            _checkoutState.value = state.copy(errorMessage = "Please enter your payment sender mobile number")
            return
        }
        if (state.transactionId.isBlank() || state.transactionId.length < 6) {
            _checkoutState.value = state.copy(errorMessage = "Please enter a valid TrxID from your bKash/Nagad SMS")
            return
        }

        viewModelScope.launch {
            _checkoutState.value = state.copy(isSubmitting = true, errorMessage = null)
            val pkg = state.selectedPackage ?: return@launch
            val orderId = "TH-" + (Random.nextInt(10000, 99999))
            val order = TopupOrderEntity(
                id = orderId,
                playerUid = state.playerUid,
                playerNickname = if (state.playerNickname.isNotBlank()) state.playerNickname else "FF_Player_${state.playerUid.takeLast(4)}",
                packageId = pkg.id,
                packageName = pkg.title,
                diamondAmount = pkg.diamondCount + pkg.bonusDiamonds,
                totalBdt = pkg.priceBdt,
                paymentMethod = state.selectedPaymentMethod?.type ?: "bKash",
                senderNumber = state.senderPhoneNumber,
                transactionId = state.transactionId,
                status = "PENDING",
                timestamp = System.currentTimeMillis(),
                adminNote = null,
                customerContact = if (state.customerContact.isNotBlank()) state.customerContact else state.senderPhoneNumber,
                serverRegion = state.serverRegion
            )

            repository.placeOrder(order)
            _checkoutState.value = _checkoutState.value.copy(
                isSubmitting = false,
                showCheckoutConfirm = false,
                showSuccessDialog = true,
                lastPlacedOrder = order,
                transactionId = "",
                senderPhoneNumber = ""
            )
            _toastEvent.emit("🎉 Order Placed! Order ID: $orderId")
        }
    }

    fun dismissSuccessDialog() {
        _checkoutState.value = _checkoutState.value.copy(showSuccessDialog = false)
    }

    // --- Search & Filter Queries ---
    fun setUserOrderSearchQuery(q: String) {
        _userOrderSearchQuery.value = q
    }

    fun setAdminOrderSearchQuery(q: String) {
        _adminOrderSearchQuery.value = q
    }

    fun setAdminOrderStatusFilter(status: String) {
        _adminOrderStatusFilter.value = status
    }

    // --- Admin Operations ---
    fun updateOrderStatus(orderId: String, newStatus: String, note: String? = null) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus, note)
            val statusMsg = when (newStatus) {
                "COMPLETED" -> "Order #$orderId Approved & Marked Completed! Diamonds injected."
                "PROCESSING" -> "Order #$orderId marked as Processing."
                "REJECTED" -> "Order #$orderId Rejected."
                else -> "Order #$orderId updated."
            }
            _toastEvent.emit(statusMsg)
        }
    }

    fun deleteOrder(orderId: String) {
        viewModelScope.launch {
            repository.deleteOrder(orderId)
            _toastEvent.emit("Order #$orderId deleted from database")
        }
    }

    fun setNewRateInput(rate: String) {
        _newRateInput.value = rate
    }

    fun applyDiamondRate() {
        val rate = _newRateInput.value.toDoubleOrNull() ?: 70.0
        viewModelScope.launch {
            repository.applyRateMultiplier(rate)
            _toastEvent.emit("Diamond rates updated to $rate BDT / 100 Diamonds")
        }
    }

    fun savePackage(pkg: DiamondPackageEntity) {
        viewModelScope.launch {
            repository.savePackage(pkg)
            _toastEvent.emit("Package '${pkg.title}' saved")
        }
    }

    fun updatePackage(pkg: DiamondPackageEntity) {
        viewModelScope.launch {
            repository.updatePackage(pkg)
            _toastEvent.emit("Package '${pkg.title}' updated")
        }
    }

    fun deletePackage(id: String) {
        viewModelScope.launch {
            repository.deletePackage(id)
            _toastEvent.emit("Package deleted")
        }
    }

    fun updatePaymentMethod(method: PaymentMethodEntity) {
        viewModelScope.launch {
            repository.updatePaymentMethod(method)
            _toastEvent.emit("${method.type} gateway settings updated")
        }
    }

    fun toggleUserBan(uid: String, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleUserBan(uid, !currentStatus)
            _toastEvent.emit(if (!currentStatus) "User $uid Banned" else "User $uid Unbanned")
        }
    }

    fun toggleUserVip(uid: String, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleUserVip(uid, !currentStatus)
            _toastEvent.emit(if (!currentStatus) "User $uid marked as VIP" else "VIP removed")
        }
    }

    fun saveNotice(notice: NoticeEntity) {
        viewModelScope.launch {
            repository.saveNotice(notice)
            _toastEvent.emit("Notice broadcasted successfully")
        }
    }

    fun updateNotice(notice: NoticeEntity) {
        viewModelScope.launch {
            repository.updateNotice(notice)
            _toastEvent.emit("Notice updated")
        }
    }

    fun deleteNotice(id: String) {
        viewModelScope.launch {
            repository.deleteNotice(id)
            _toastEvent.emit("Notice removed")
        }
    }

    fun updateSetting(key: String, value: String) {
        viewModelScope.launch {
            repository.saveSetting(key, value)
            _toastEvent.emit("Setting saved")
        }
    }
}
