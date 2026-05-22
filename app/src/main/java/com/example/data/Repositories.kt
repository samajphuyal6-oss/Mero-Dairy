package com.example.data

import kotlinx.coroutines.flow.Flow

class DairyRepository(
    private val ownerProfileDao: OwnerProfileDao,
    private val farmerDao: FarmerDao,
    private val milkRecordDao: MilkRecordDao,
    private val paymentDao: PaymentDao
) {
    val ownerProfile: Flow<OwnerProfile?> = ownerProfileDao.getProfileFlow()

    suspend fun getOwnerProfileDirect(): OwnerProfile? {
        return ownerProfileDao.getProfileDirect()
    }

    suspend fun registerOwner(profile: OwnerProfile) {
        ownerProfileDao.insertProfile(profile)
    }

    suspend fun updateOwnerProfile(profile: OwnerProfile) {
        ownerProfileDao.updateProfile(profile)
    }

    // Farmer Operations
    val allFarmers: Flow<List<Farmer>> = farmerDao.getAllFarmers()

    suspend fun getFarmerById(id: Int): Farmer? {
        return farmerDao.getFarmerById(id)
    }

    suspend fun getFarmerByNo(farmerNo: Int): Farmer? {
        return farmerDao.getFarmerByNo(farmerNo)
    }

    suspend fun addFarmer(farmer: Farmer): Long {
        return farmerDao.insertFarmer(farmer)
    }

    suspend fun deleteFarmer(farmer: Farmer) {
        farmerDao.deleteFarmer(farmer)
    }

    // Milk Collection Operations
    val allMilkRecords: Flow<List<MilkRecord>> = milkRecordDao.getAllRecords()

    fun getRecordsForFarmer(farmerId: Int): Flow<List<MilkRecord>> {
        return milkRecordDao.getRecordsForFarmer(farmerId)
    }

    fun getRecordsForDate(dateBs: String): Flow<List<MilkRecord>> {
        return milkRecordDao.getRecordsForDate(dateBs)
    }

    suspend fun addMilkRecord(record: MilkRecord): Long {
        return milkRecordDao.insertRecord(record)
    }

    suspend fun deleteMilkRecord(record: MilkRecord) {
        milkRecordDao.deleteRecord(record)
    }

    suspend fun deleteMilkRecordById(id: Int) {
        milkRecordDao.deleteRecordById(id)
    }

    // Payment Operations
    val allPayments: Flow<List<Payment>> = paymentDao.getAllPayments()

    fun getPaymentsForFarmer(farmerId: Int): Flow<List<Payment>> {
        return paymentDao.getPaymentsForFarmer(farmerId)
    }

    suspend fun addPayment(payment: Payment): Long {
        return paymentDao.insertPayment(payment)
    }

    suspend fun deletePayment(payment: Payment) {
        paymentDao.deletePayment(payment)
    }
}
