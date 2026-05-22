package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [OwnerProfile::class, Farmer::class, MilkRecord::class, Payment::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun ownerProfileDao(): OwnerProfileDao
    abstract fun farmerDao(): FarmerDao
    abstract fun milkRecordDao(): MilkRecordDao
    abstract fun paymentDao(): PaymentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dudh_hisab_database"
                )
                .fallbackToDestructiveMigration() // Simple strategy for development
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
