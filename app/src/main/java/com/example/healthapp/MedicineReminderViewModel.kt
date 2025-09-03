package com.example.healthapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class MedicineReminderViewModel(application: Application) : AndroidViewModel(application) {
    private val medicineReminderDao: MedicineReminderDao = HealthDatabase.getDatabase(application).medicineReminderDao()

    val allReminders: LiveData<List<MedicineReminder>> = medicineReminderDao.getAllReminders()

    fun addReminder(reminder: MedicineReminder) {
        viewModelScope.launch {
            medicineReminderDao.insertReminder(reminder)
        }
    }

    fun updateReminder(reminder: MedicineReminder) {
        viewModelScope.launch {
            medicineReminderDao.updateReminder(reminder)
        }
    }
}
