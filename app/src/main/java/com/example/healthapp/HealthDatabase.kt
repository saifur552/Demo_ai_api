package com.example.healthapp

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MedicineReminder::class, DoctorAppointment::class], version = 1)
abstract class HealthDatabase : RoomDatabase() {
    abstract fun medicineReminderDao(): MedicineReminderDao
    abstract fun doctorAppointmentDao(): DoctorAppointmentDao

    companion object {
        @Volatile
        private var INSTANCE: HealthDatabase? = null

        fun getDatabase(context: Context): HealthDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HealthDatabase::class.java,
                    "healthbee_db"
                ).fallbackToDestructiveMigration() // Disable schema export
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
