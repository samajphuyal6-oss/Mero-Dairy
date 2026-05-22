package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface OwnerProfileDao {
    @Query("SELECT * FROM owner_profile WHERE id = 1 LIMIT 1")
    fun getProfileFlow(): Flow<OwnerProfile?>

    @Query("SELECT * FROM owner_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileDirect(): OwnerProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: OwnerProfile)

    @Update
    suspend fun updateProfile(profile: OwnerProfile)
}

@Dao
interface FarmerDao {
    @Query("SELECT * FROM farmers ORDER BY farmerNo ASC")
    fun getAllFarmers(): Flow<List<Farmer>>

    @Query("SELECT * FROM farmers WHERE farmerNo = :farmerNo LIMIT 1")
    suspend fun getFarmerByNo(farmerNo: Int): Farmer?

    @Query("SELECT * FROM farmers WHERE id = :id LIMIT 1")
    suspend fun getFarmerById(id: Int): Farmer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmer(farmer: Farmer): Long

    @Delete
    suspend fun deleteFarmer(farmer: Farmer)
}

@Dao
interface MilkRecordDao {
    @Query("SELECT * FROM milk_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<MilkRecord>>

    @Query("SELECT * FROM milk_records WHERE farmerId = :farmerId ORDER BY timestamp DESC")
    fun getRecordsForFarmer(farmerId: Int): Flow<List<MilkRecord>>

    @Query("SELECT * FROM milk_records WHERE dateBs = :dateBs")
    fun getRecordsForDate(dateBs: String): Flow<List<MilkRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: MilkRecord): Long

    @Delete
    suspend fun deleteRecord(record: MilkRecord)

    @Query("DELETE FROM milk_records WHERE id = :id")
    suspend fun deleteRecordById(id: Int)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY timestamp DESC")
    fun getAllPayments(): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE farmerId = :farmerId ORDER BY timestamp DESC")
    fun getPaymentsForFarmer(farmerId: Int): Flow<List<Payment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment): Long

    @Delete
    suspend fun deletePayment(payment: Payment)
}
