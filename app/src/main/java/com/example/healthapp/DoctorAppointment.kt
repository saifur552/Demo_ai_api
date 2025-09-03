package com.example.healthapp

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "doctor_appointments")
data class DoctorAppointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "doctor_name") val doctorName: String,
    @ColumnInfo(name = "appointment_date") val appointmentDate: Long,
    @ColumnInfo(name = "reason") val reason: String
)
