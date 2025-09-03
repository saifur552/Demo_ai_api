package com.example.healthapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface MedicineReminderDao {
    @Insert
    suspend fun insertReminder(medicineReminder: MedicineReminder): Long

    @Update
    suspend fun updateReminder(medicineReminder: MedicineReminder): Int

    @Query("SELECT * FROM medicine_reminders")
    fun getAllReminders(): LiveData<List<MedicineReminder>>
}
