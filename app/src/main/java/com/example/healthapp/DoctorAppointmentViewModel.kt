package com.example.healthapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class DoctorAppointmentViewModel(application: Application) : AndroidViewModel(application) {
    private val doctorAppointmentDao: DoctorAppointmentDao = HealthDatabase.getDatabase(application).doctorAppointmentDao()

    val allAppointments: LiveData<List<DoctorAppointment>> = doctorAppointmentDao.getAllAppointments()

    fun addAppointment(appointment: DoctorAppointment) {
        viewModelScope.launch {
            doctorAppointmentDao.insertAppointment(appointment)
        }
    }
}
