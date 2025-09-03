package com.example.healthapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class DoctorAppointmentScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DoctorAppointmentUI() }
    }
}

@Composable
fun DoctorAppointmentUI() {
    var doctorName by remember { mutableStateOf("") }
    var appointmentDate by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Set Doctor Appointment", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = doctorName,
            onValueChange = { doctorName = it },
            label = { Text("Doctor Name") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = appointmentDate,
            onValueChange = { appointmentDate = it },
            label = { Text("Appointment Date") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = reason,
            onValueChange = { reason = it },
            label = { Text("Reason for Visit") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                val appointment = DoctorAppointment(doctorName = doctorName, appointmentDate = System.currentTimeMillis(), reason = reason)
                // Add appointment to Room database
            }
        ) {
            Text("Set Appointment")
        }
    }
}
