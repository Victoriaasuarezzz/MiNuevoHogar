package com.example.trabajofinal.screen.paciente

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.screen.componentes.BarraSupPac
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpresarSentimientoScreen(navController: NavHostController, authViewModel: AuthViewModel) {
    var texto by remember { mutableStateOf("") }
    var mensajeRespuesta by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            Column {
                BarraSupPac(autenticador = authViewModel, navegador = navController)

                TopAppBar(
                    title = { Text(text = "Análisis de Bienestar", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = {
                            navController.navigate("home_paciente") {
                                popUpTo("home_paciente") { inclusive = true }
                            }
                        }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Cuéntame cómo te sientes hoy...", style = MaterialTheme.typography.headlineSmall)

            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                modifier = Modifier.fillMaxWidth().height(150.dp).padding(vertical = 16.dp),
                placeholder = { Text("Escribe aquí lo que sientes...") }
            )

            if (cargando) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        if (texto.isNotBlank()) {
                            scope.launch {
                                cargando = true
                                analizarYEnviar(texto) { respuesta, score ->
                                    mensajeRespuesta = respuesta
                                    // Si el sentimiento es muy negativo, generamos alerta FHIR
                                    if (score <= -0.6) {
                                        enviarAlertaMedicoFHIR(texto)
                                    }
                                }
                                cargando = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Analizar mis sentimientos")
                }
            }

            if (mensajeRespuesta.isNotEmpty()) {
                Text(
                    text = mensajeRespuesta,
                    modifier = Modifier.padding(top = 20.dp),
                    textAlign = TextAlign.Center,
                    color = if (mensajeRespuesta.contains("médico")) Color.Red else Color.Black,
                    fontWeight = if (mensajeRespuesta.contains("médico")) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}


suspend fun analizarYEnviar(userText: String, onResult: (String, Double) -> Unit) {
    val apiKey = "AIzaSyA70QP5uHXeubnMw8U8rpSWNLoEGvs3uyM"
    val urlApi = "https://language.googleapis.com/v1/documents:analyzeSentiment?key=$apiKey"

    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val url = URL(urlApi)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")

            val jsonBody = """
                {
                  "document": {
                    "type": "PLAIN_TEXT",
                    "content": "$userText"
                  },
                  "encodingType": "UTF8"
                }
            """.trimIndent()

            conn.outputStream.use { it.write(jsonBody.toByteArray()) }

            if (conn.responseCode == 200) {
                val response = conn.inputStream.bufferedReader().use { it.readText() }
                val score = JSONObject(response).getJSONObject("documentSentiment").getDouble("score")

                val feedback = when {
                    score <= -0.6 -> "Siento mucho que estés así. He avisado a tu médico para que hable contigo pronto. ❤️"
                    score < -0.2 -> "Entiendo que no es un buen momento. Gracias por compartirlo, estoy aquí para escucharte."
                    score > 0.5 -> "¡Me alegra mucho que te sientas así! "
                    else -> "Gracias por compartir cómo te sientes hoy."
                }
                onResult(feedback, score)
            } else {
                onResult("Error al analizar sentimiento", 0.0)
            }
        } catch (e: Exception) {
            onResult("Error de conexión", 0.0)
        }
    }
}


fun enviarAlertaMedicoFHIR(mensaje: String) {
    val db = FirebaseFirestore.getInstance()
    val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: "Anónimo"

    // Formato de fecha ISO 8601 para FHIR
    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
    sdf.timeZone = TimeZone.getTimeZone("UTC")
    val currentTime = sdf.format(Date())


    val fhirAlertaIA = hashMapOf(
        "resourceType" to "Observation",
        "pacienteEmail" to userEmail,
        "status" to "preliminary",
        "code" to mapOf(
            "coding" to listOf(
                mapOf(
                    "system" to "http://snomed.info/sct",
                    "code" to "D000090042",
                    "display" to "Sentiment analysis"
                )
            ),
            "text" to "Análisis de Sentimiento Crítico detectado por IA"
        ),
        "subject" to mapOf(
            "reference" to "Patient/$userEmail"
        ),
        "effectiveDateTime" to currentTime,
        "valueString" to "Estado emocional crítico detectado",
        "note" to listOf(
            mapOf("text" to "Mensaje analizado: $mensaje")
        ),
        "interpretation" to listOf(
            mapOf(
                "coding" to listOf(
                    mapOf(
                        "system" to "http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation",
                        "code" to "HH",
                        "display" to "Critical High"
                    )
                )
            )
        )
    )

    db.collection("AlertasMedicas").add(fhirAlertaIA)
}