package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.utils.NepaliDateUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DairyViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = DairyRepository(
        db.ownerProfileDao(),
        db.farmerDao(),
        db.milkRecordDao(),
        db.paymentDao()
    )

    // Flow representing owner profile
    val ownerProfile: StateFlow<OwnerProfile?> = repository.ownerProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Flows representing farmers, records and payments
    val allFarmers: StateFlow<List<Farmer>> = repository.allFarmers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allMilkRecords: StateFlow<List<MilkRecord>> = repository.allMilkRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allPayments: StateFlow<List<Payment>> = repository.allPayments
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Theme state (default to true for dark mode as requested, but runtime toggleable!)
    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    // Language state: true = Nepali, false = English (default to true/Nepali)
    private val _isNepali = MutableStateFlow(true)
    val isNepali: StateFlow<Boolean> = _isNepali.asStateFlow()

    fun toggleLanguage() {
        _isNepali.value = !_isNepali.value
    }

    fun setNepaliLanguage(enabled: Boolean) {
        _isNepali.value = enabled
    }

    // Checking if an owner profile exists in DB
    private val _isOwnerRegistered = MutableStateFlow<Boolean?>(null)
    val isOwnerRegistered: StateFlow<Boolean?> = _isOwnerRegistered.asStateFlow()

    init {
        checkOwnerRegistration()
    }

    fun checkOwnerRegistration() {
        viewModelScope.launch {
            val profile = repository.getOwnerProfileDirect()
            _isOwnerRegistered.value = (profile != null)
        }
    }

    // Owner operations
    fun registerOwner(username: String, pin: String, dairyName: String) {
        viewModelScope.launch {
            val newProfile = OwnerProfile(
                username = username,
                securityPin = pin,
                dairyName = dairyName,
                isBiometricEnabled = true
            )
            repository.registerOwner(newProfile)
            _isOwnerRegistered.value = true
        }
    }

    fun updateOwnerProfile(profile: OwnerProfile) {
        viewModelScope.launch {
            repository.updateOwnerProfile(profile)
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val profile = repository.getOwnerProfileDirect()
        return profile?.securityPin == pin
    }

    // Farmer operations
    fun addFarmer(farmerNo: Int, name: String, phone: String, customRateType: String, customFlatRate: Double, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val existing = repository.getFarmerByNo(farmerNo)
            if (existing != null) {
                onError("किसान नम्बर $farmerNo पहिले नै अवस्थित छ! (Farmer No already exists!)")
                return@launch
            }
            val newFarmer = Farmer(
                farmerNo = farmerNo,
                name = name,
                phone = phone,
                customRateType = customRateType,
                customFlatRate = customFlatRate,
                registrationDateBs = NepaliDateUtils.getNepaliDate()
            )
            repository.addFarmer(newFarmer)
            onSuccess()
        }
    }

    fun deleteFarmer(farmer: Farmer) {
        viewModelScope.launch {
            repository.deleteFarmer(farmer)
        }
    }

    // Calculate Rate per liter depending on Farmer configuration and Owner parameters
    fun calculateRate(farmer: Farmer, fat: Double, snf: Double, profile: OwnerProfile?): Double {
        val safeProfile = profile ?: OwnerProfile(username = "", securityPin = "", dairyName = "")
        return if (farmer.customRateType == "FLAT") {
            farmer.customFlatRate
        } else {
            // standard compound linear calculation formula: fat % * fatFactor + snf % * snfFactor
            val fatVal = fat * safeProfile.fatFactor
            val snfVal = snf * safeProfile.snfFactor
            val calRate = fatVal + snfVal
            if (calRate > 0) calRate else safeProfile.defaultFlatRate
        }
    }

    // Milk Entry operations
    fun addMilkRecord(
        farmerId: Int,
        farmerNo: Int,
        dateBs: String,
        dateAd: String,
        shift: String,
        liters: Double,
        fat: Double,
        snf: Double,
        ratePerLiter: Double,
        totalAmount: Double,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val newRecord = MilkRecord(
                farmerId = farmerId,
                dateBs = dateBs,
                dateAd = dateAd,
                shift = shift,
                liters = liters,
                fat = fat,
                snf = snf,
                ratePerLiter = ratePerLiter,
                totalAmount = totalAmount
            )
            repository.addMilkRecord(newRecord)
            onSuccess()
        }
    }

    fun deleteMilkRecord(record: MilkRecord) {
        viewModelScope.launch {
            repository.deleteMilkRecord(record)
        }
    }

    // Payment operations
    fun addPayment(farmerId: Int, dateBs: String, amount: Double, remarks: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val pay = Payment(
                farmerId = farmerId,
                dateBs = dateBs,
                amountPaid = amount,
                remarks = remarks
            )
            repository.addPayment(pay)
            onSuccess()
        }
    }

    fun deletePayment(payment: Payment) {
        viewModelScope.launch {
            repository.deletePayment(payment)
        }
    }

    // Calculations & Statistics helpers for UI summary dashboard
    fun getFarmerStatistics(farmerId: Int, records: List<MilkRecord>, payments: List<Payment>): FarmerStats {
        val farmerRecords = records.filter { it.farmerId == farmerId }
        val farmerPayments = payments.filter { it.farmerId == farmerId }

        val totalLiters = farmerRecords.sumOf { it.liters }
        val totalEarnings = farmerRecords.sumOf { it.totalAmount }
        val totalPaid = farmerPayments.sumOf { it.amountPaid }
        val dueAmount = totalEarnings - totalPaid

        return FarmerStats(
            totalLiters = totalLiters,
            totalEarnings = totalEarnings,
            totalPaid = totalPaid,
            dueAmount = dueAmount
        )
    }

    fun getDashboardStats(records: List<MilkRecord>, payments: List<Payment>): DashboardStats {
        val totalLiters = records.sumOf { it.liters }
        val totalEarnings = records.sumOf { it.totalAmount }
        val totalPaid = payments.sumOf { it.amountPaid }
        val dueAmount = totalEarnings - totalPaid

        return DashboardStats(
            totalLiters = totalLiters,
            totalEarnings = totalEarnings,
            totalPaid = totalPaid,
            dueAmount = dueAmount
        )
    }
}

data class FarmerStats(
    val totalLiters: Double,
    val totalEarnings: Double,
    val totalPaid: Double,
    val dueAmount: Double
)

data class DashboardStats(
    val totalLiters: Double,
    val totalEarnings: Double,
    val totalPaid: Double,
    val dueAmount: Double
)
