package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "owner_profile")
data class OwnerProfile(
    @PrimaryKey val id: Int = 1, // Only one owner profile row allowed
    val username: String,
    val securityPin: String, // 4-digit PIN for simple lock screen
    val dairyName: String,
    val isBiometricEnabled: Boolean = false,
    val fatFactor: Double = 7.0,   // Standard Nepali calculation coefficient for fat
    val snfFactor: Double = 3.5,   // Standard Nepali calculation coefficient for SNF
    val defaultFlatRate: Double = 45.0
)

@Entity(tableName = "farmers")
data class Farmer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val farmerNo: Int, // The manual number/code associated (Kisan id)
    val name: String, // Name of the farmer (Eng / Nep)
    val phone: String, // Farmer's contact phone number
    val customRateType: String = "AUTO", // "AUTO" for Fat/SNF, "FLAT" for fixed rate
    val customFlatRate: Double = 0.0, // Used if flat-rate
    val registrationDateBs: String = ""
)

@Entity(tableName = "milk_records")
data class MilkRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val farmerId: Int, // Foreign key linking to Farmer.id
    val dateBs: String, // Nepali date (e.g., 2083-02-08)
    val dateAd: String, // English date (e.g., 2026-05-22)
    val shift: String, // "Morning" (बिहान) or "Evening" (बेलुका)
    val liters: Double, // Milk quantity in liters
    val fat: Double, // Fat %
    val snf: Double, // Soluble Non-fat %
    val ratePerLiter: Double, // Calculated rate per liter
    val totalAmount: Double, // liters * ratePerLiter
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val farmerId: Int,
    val dateBs: String,
    val amountPaid: Double,
    val remarks: String,
    val timestamp: Long = System.currentTimeMillis()
)
