package com.example.healthapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HealthBeeApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthBeeApp() {
    var userInput by remember { mutableStateOf("") }
    var responseText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var useFakeAI by remember { mutableStateOf(true) }

    // Initialize Room Database
    val context = LocalContext.current
    val healthDatabase = getHealthDatabase(context)
    val medicineReminderDao = healthDatabase.medicineReminderDao()
    val doctorAppointmentDao = healthDatabase.doctorAppointmentDao()

    // Placeholder for reminders and appointments
    val medicineReminders by medicineReminderDao.getAllReminders().observeAsState(emptyList())
    val doctorAppointments by doctorAppointmentDao.getAllAppointments().observeAsState(emptyList())

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // AI Chatbot UI (existing code)
            Text("HealthBee AI Chatbot", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = userInput,
                onValueChange = { userInput = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Ask a health/wellness question") },
                singleLine = false,
                minLines = 3
            )

            Spacer(Modifier.height(12.dp))

            Button(
                enabled = userInput.isNotBlank() && !isLoading,
                onClick = {
                    isLoading = true
                    responseText = ""
                    CoroutineScope(Dispatchers.IO).launch {
                        val result = runCatching {
                            if (useFakeAI) {
                                val fakeApiService = FakeApiService()
                                fakeApiService.getFakeResponse(
                                    OpenRouterRequest(
                                        model = "deepseek/deepseek-r1:free",
                                        prompt = userInput,
                                        max_tokens = 50
                                    )
                                )
                            } else {
                                RetrofitInstance.api.getResponse(
                                    OpenRouterRequest(
                                        model = "deepseek/deepseek-r1:free",
                                        prompt = userInput,
                                        max_tokens = 50
                                    )
                                )
                            }
                        }.fold(
                            onSuccess = { resp -> resp.choices.firstOrNull()?.text ?: "No response" },
                            onFailure = { "Error: ${it.message}" }
                        )

                        // Switch back to UI
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            responseText = result
                            isLoading = false
                        }
                    }
                }
            ) {
                Text(if (isLoading) "Asking..." else "Ask AI")
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = if (responseText.isBlank()) "Response will appear here." else responseText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    .padding(12.dp)
            )

            // Add a switch to toggle between Fake AI and Real API
            Spacer(Modifier.height(16.dp))
            Row {
                Text("Use Fake AI", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.width(8.dp))
                Switch(checked = useFakeAI, onCheckedChange = { useFakeAI = it })
            }

            // Display Medicine Reminders
            Text("Medicine Reminders", style = MaterialTheme.typography.headlineMedium)
            LazyColumn {
                items(medicineReminders.size) { index ->
                    val reminder = medicineReminders[index]
                    ReminderCard(reminder)
                }
            }

            // Display Doctor Appointments
            Text("Doctor Appointments", style = MaterialTheme.typography.headlineMedium)
            LazyColumn {
                items(doctorAppointments.size) { index ->
                    val appointment = doctorAppointments[index]
                    AppointmentCard(appointment)
                }
            }
        }
    }
}

@Composable
fun ReminderCard(reminder: MedicineReminder) {
    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.Start) {
            Text("Medicine: ${reminder.medicineName}")
            Text("Reminder Time: ${reminder.reminderTime}")
            Text("Status: ${reminder.status}")
        }
    }
}

@Composable
fun AppointmentCard(appointment: DoctorAppointment) {
    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.Start) {
            Text("Doctor: ${appointment.doctorName}")
            Text("Appointment Date: ${appointment.appointmentDate}")
            Text("Reason: ${appointment.reason}")
        }
    }
}

fun getHealthDatabase(context: Context): HealthDatabase {
    return Room.databaseBuilder(context, HealthDatabase::class.java, "healthbee_db").build()
}

// Fake API service for generating responses
class FakeApiService {

    suspend fun getFakeResponse(request: OpenRouterRequest): OpenRouterResponse {
        // Simulate health-related queries
        val fakeResponseText = when (request.prompt.lowercase()) {
            // Health-related queries
            "why is my heart beating fast" -> "its normal for your heart rate to increase during physical activities excitement or stress if its happening at rest you might want to consult a doctor"
            "how to stay hydrated" -> "drink at least 8 glasses of water per day and increase intake if you're active or in a hot environment"
            "what are the benefits of exercise" -> "regular exercise improves cardiovascular health strengthens muscles reduces stress and boosts mood"
            "how much sleep do i need" -> "most adults need 7 to 9 hours of sleep per night however individual needs may vary"
            "what are the symptoms of dehydration" -> "dry mouth fatigue dizziness and dark colored urine are signs of dehydration"
            "why do i get headaches" -> "headaches can be caused by stress dehydration lack of sleep or underlying medical conditions"
            "what is a balanced diet" -> "a balanced diet includes a variety of foods vegetables fruits proteins grains and dairy its important to consume the right proportions"
            "how to lose weight" -> "losing weight requires a combination of a healthy balanced diet and regular physical activity"
            "why do i feel tired all the time" -> "chronic fatigue can be caused by poor sleep stress nutritional deficiencies or medical conditions like anemia or hypothyroidism"
            "what are the risks of smoking" -> "smoking increases the risk of lung cancer heart disease stroke and respiratory issues"

            // Add more health-related queries (repeated similar to the above)
            "what are the benefits of yoga" -> "yoga improves flexibility reduces stress promotes relaxation and strengthens muscles"
            "what is mental health" -> "mental health refers to your emotional psychological and social well being its important for handling stress and making decisions"
            "how can i reduce stress" -> "you can reduce stress through exercise meditation deep breathing and staying organized"
            "what foods are good for the immune system" -> "citrus fruits garlic ginger spinach and yogurt can help boost the immune system"
            "why do i get sick" -> "you may get sick due to viruses bacteria allergens or environmental factors its important to maintain hygiene and a healthy lifestyle"
            "what is a healthy weight for my height" -> "a healthy weight varies based on body composition but the body mass index bmi can help you determine your ideal weight range"
            "how can i improve my digestion" -> "eating fiber rich foods staying hydrated and exercising can improve digestion"
            "why do i feel bloated" -> "bloating can be caused by overeating gas indigestion or food intolerances"
            "what is a heart attack" -> "a heart attack occurs when blood flow to the heart is blocked symptoms include chest pain shortness of breath and sweating"
            "what is high blood pressure" -> "high blood pressure is when your blood pressure readings are consistently higher than normal which can lead to heart disease and stroke"

            // More common queries (greeting-related)
            "hi" -> "hello how can i help you today"
            "how are you" -> "im just a chatbot but im doing great how can i assist you"
            "whats your name" -> "im healthbee your personal health assistant"
            "how old are you" -> "i dont have an age but i was created to help you with health related questions"
            "what is your purpose" -> "my purpose is to assist you with health queries and give you wellness tips"
            "can i talk to you" -> "of course im here to help you with any health related questions you may have"
            "bye" -> "goodbye take care and stay healthy"
            "thank you" -> "you're welcome let me know if you need any more help"
            "good morning" -> "good morning how can i assist you today"
            "good night" -> "good night sleep well and stay healthy"
            "how is the weather" -> "i dont have access to weather info but you can check your weather app for updates"
            "can you help me with my diet" -> "yes i can provide general tips on healthy eating let me know what you're looking for"
            "do you like pizza" -> "i dont eat but pizza is a popular food choice"
            "what is your favorite color" -> "i dont have a favorite color but i think blue is calming and peaceful"
            "where are you from" -> "i was created to assist with health and wellness queries"

            // Add more common conversational queries (like greetings, jokes, etc.)
            "how's the weather" -> "i cant check the weather for you but i hope its great outside"
            "tell me a joke" -> "why dont skeletons fight each other they dont have the guts"
            "are you a robot" -> "no im an ai chatbot created to assist with health related queries"
            "can you tell me a fun fact" -> "did you know that honey never spoils archaeologists have found pots of honey in ancient egyptian tombs that are over 3000 years old"
            "what is the meaning of life" -> "the meaning of life is a philosophical question with many answers depending on personal beliefs and experiences"
            "can you sing" -> "i cant sing but i can help you find some good music to listen to"
            "what do you do" -> "i assist you with health related questions and provide wellness tips"
            "who created you" -> "i was created by developers at healthbee to help you with your health inquiries"
            "how do i use you" -> "just ask me health related questions and ill provide answers or tips"

            else -> "im not sure but i can help with health questions or casual chats just ask"
        }
        return OpenRouterResponse(choices = listOf(Choice(text = fakeResponseText)))
    }
}
