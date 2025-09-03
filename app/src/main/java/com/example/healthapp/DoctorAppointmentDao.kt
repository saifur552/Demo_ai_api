package com.example.healthapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface DoctorAppointmentDao {
    @Insert
    suspend fun insertAppointment(doctorAppointment: DoctorAppointment): Long

    @Update
    suspend fun updateAppointment(doctorAppointment: DoctorAppointment): Int

    @Query("SELECT * FROM doctor_appointments")
    fun getAllAppointments(): LiveData<List<DoctorAppointment>>
}
