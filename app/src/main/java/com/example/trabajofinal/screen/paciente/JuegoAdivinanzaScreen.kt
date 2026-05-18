package com.example.trabajofinal.screen.paciente

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.screen.componentes.BarraSupPac
import com.example.trabajofinal.screen.componentes.BarraSuperiorJuegos
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

data class Adivinanza(
    val pregunta: String,
    val opciones: List<String>,
    val respuestaCorrecta: String,
    val mensajeExito: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JuegoAdivinanzasScreen(navController: NavController, authViewModel: AuthViewModel, nombreHijo: String = "Hijo") {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: ""
    var guardadoRealizado by remember { mutableStateOf(false) }

    val listaAdivinanzas = remember {
        listOf(
            Adivinanza("Son los padres de tus padres y te quieren un montón. ¿Quiénes son?", listOf("👴👵", "👨‍👩‍👦", "🐶"), "👴👵", "¡Muy bien! Los abuelos son pura ternura."),
            Adivinanza("Es el hijo de tus padres y tu compañero de juegos. ¿Quién es?", listOf("🐈", "👦", "🍎"), "👦", "¡Exacto! Tu hermano es tu mejor amigo."),
            Adivinanza("Tiene paredes, tejado y es donde vive tu familia. ¿Qué es?", listOf("🚗", "🌳", "🏠"), "🏠", "¡Eso es! Tu hogar es tu lugar seguro."),
            Adivinanza("Es la hermana de tu madre o de tu padre. ¿Quién es?", listOf("👩‍🦰", "👧", "🍰"), "👩‍🦰", "¡Correcto! Es tu tía, ¡qué alegría verla!"),
            Adivinanza("Ladrando recibe a la familia y siempre quiere jugar. ¿Quién es?", listOf("🐱", "🐰", "🐶"), "🐶", "¡Guau! Tu mascota también es familia."),
            Adivinanza("Te cuida, te mima y te quiere desde que naciste. ¿Quién es?", listOf("👩‍🍳", "👩‍🍼", "🚲"), "👩‍🍼", "¡Sí! Mamá siempre nos cuida con amor."),
            Adivinanza("Trabaja mucho, te enseña cosas y te da grandes abrazos. ¿Quién es?", listOf("👨‍💼", "🧸", "🍦"), "👨‍💼", "¡Genial! Papá siempre está para ayudarte.")
        )
    }

    var indiceActual by remember { mutableStateOf(0) }
    var respuestaSeleccionada by remember { mutableStateOf<String?>(null) }
    var aciertos by remember { mutableStateOf(0) }
    var juegoTerminado by remember { mutableStateOf(false) }

    val adivinanzaActual = listaAdivinanzas[indiceActual]


    fun guardarResultadoFHIR() {
        if (userEmail.isEmpty()) return

        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        val currentTime = sdf.format(Date())

        // ESTRUCTURA HL7 FHIR: PROCEDURE (Rehabilitación/Estimulación Cognitiva)
        val fhirProcedure = hashMapOf(
            "resourceType" to "Procedure",
            "pacienteEmail" to userEmail, // Campo raíz para filtrado rápido
            "nombreHijo" to nombreHijo,    // Campo raíz para identificación rápida
            "status" to "completed",
            "code" to mapOf(
                "coding" to listOf(
                    mapOf(
                        "system" to "http://snomed.info/sct",
                        "code" to "702474001",
                        "display" to "Cognitive rehabilitation (therapy)"
                    )
                ),
                "text" to "Juego de Adivinanzas: Estimulación Cognitiva Familiar"
            ),
            "subject" to mapOf(
                "reference" to "Patient/$userEmail",
                "display" to nombreHijo // Nombre dentro del estándar FHIR
            ),
            "performedDateTime" to currentTime,
            "note" to listOf(
                mapOf("text" to "El niño completó con éxito el set de adivinanzas familiares.")
            )
        )

        db.collection("ResultadosJuegos")
            .add(fhirProcedure)
            .addOnSuccessListener {
                Toast.makeText(context, "¡Actividad registrada para $nombreHijo!", Toast.LENGTH_SHORT).show()
                guardadoRealizado = true
            }
    }


    LaunchedEffect(juegoTerminado) {
        if (juegoTerminado && !guardadoRealizado) {
            guardarResultadoFHIR()
        }
    }

    Scaffold(
        topBar = {
            Column {
                BarraSupPac(autenticador = authViewModel, navegador = navController)
                BarraSuperiorJuegos(navController = navController)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFF0F4F8)).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                progress = (indiceActual + 1).toFloat() / listaAdivinanzas.size,
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                color = Color(0xFF4CAF50),
                trackColor = Color.LightGray
            )
            Text(text = "Pregunta ${indiceActual + 1} de ${listaAdivinanzas.size}", modifier = Modifier.padding(top = 8.dp), style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.weight(1f))

            if (!juegoTerminado) {
                Card(modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(24.dp)), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(24.dp)) {
                    Text(text = adivinanzaActual.pregunta, modifier = Modifier.padding(24.dp), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(32.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    adivinanzaActual.opciones.forEach { opcion ->
                        val esCorrecta = opcion == adivinanzaActual.respuestaCorrecta
                        Button(
                            onClick = { if (respuestaSeleccionada == null) respuestaSeleccionada = opcion },
                            modifier = Modifier.size(90.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    respuestaSeleccionada == opcion && esCorrecta -> Color(0xFFC8E6C9)
                                    respuestaSeleccionada == opcion && !esCorrecta -> Color(0xFFFFCDD2)
                                    else -> Color.White
                                },
                                contentColor = Color.Black
                            ),
                            elevation = ButtonDefaults.buttonElevation(4.dp)
                        ) { Text(opcion, fontSize = 40.sp) }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
                AnimatedVisibility(visible = respuestaSeleccionada != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (respuestaSeleccionada == adivinanzaActual.respuestaCorrecta) {
                            Text(adivinanzaActual.mensajeExito, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = {
                                aciertos++
                                if (indiceActual < listaAdivinanzas.size - 1) { indiceActual++; respuestaSeleccionada = null } else { juegoTerminado = true }
                            }) { Text("¡Siguiente!") }
                        } else {
                            Text("¡Casi! Prueba con otro dibujo 🤔", color = Color.Red)
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = { respuestaSeleccionada = null }, colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)) { Text("Reintentar") }
                        }
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⭐⭐⭐", fontSize = 60.sp)
                    Text("¡ERES UN GENIO!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    Text("Has completado todas las adivinanzas.\n¡Conoces muy bien a tu familia!", textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 16.dp))
                    Button(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth()) { Text("Volver al Menú Principal") }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}