package com.example.trabajofinal.screen.paciente

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.trabajofinal.R
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.screen.componentes.BarraSupPac
import com.example.trabajofinal.screen.componentes.BarraSuperiorJuegos
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class SuperheroeViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val _uiState = MutableStateFlow<SuperheroeUiState>(SuperheroeUiState.Loading)
    val uiState: StateFlow<SuperheroeUiState> = _uiState

    private val misiones = listOf(
        "dale un abrazo muy fuerte a tu hermanito/a.",
        "canta una canción divertida para que tu hermanito/a se ría.",
        "ayuda a mamá o papá a darle el biberón o la comida.",
        "cuéntale un cuento a tu hermanito/a antes de dormir.",
        "búscale su juguete favorito cuando lo pierda.",
        "hazle una caricia suave en la carita o en la mano.",
        "ayuda a ordenarle los juguetes después de jugar."
    )

    fun cargarMisionDelDia(emailPaciente: String, nombreHijo: String) {
        viewModelScope.launch {
            val hoy = Calendar.getInstance()
            val misionDelDia = misiones[hoy.get(Calendar.DAY_OF_YEAR) % misiones.size]
            val idDocumento = "${nombreHijo}_${hoy.get(Calendar.YEAR)}-${hoy.get(Calendar.MONTH)}-${hoy.get(Calendar.DAY_OF_MONTH)}"

            db.collection("ResultadosJuegos").document(idDocumento).get().addOnSuccessListener { document ->
                if (document.exists()) {
                    val cumplida = document.getString("status") == "completed"
                    _uiState.value = SuperheroeUiState.MisionYaRespondida(misionDelDia, cumplida)
                } else {
                    _uiState.value = SuperheroeUiState.MisionPendiente(misionDelDia)
                }
            }
        }
    }

    fun guardarRespuesta(emailPaciente: String, nombreHijo: String, mision: String, cumplida: Boolean) {
        viewModelScope.launch {
            val hoy = Calendar.getInstance()
            val idDocumento = "${nombreHijo}_${hoy.get(Calendar.YEAR)}-${hoy.get(Calendar.MONTH)}-${hoy.get(Calendar.DAY_OF_MONTH)}"

            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            val currentTime = sdf.format(Date())

            val fhirProcedure = hashMapOf(
                "resourceType" to "Procedure",
                "pacienteEmail" to emailPaciente, // Campo raíz para consultas fáciles
                "nombreHijo" to nombreHijo,       // Campo raíz para identificación rápida
                "status" to if (cumplida) "completed" else "not-done",
                "code" to mapOf(
                    "coding" to listOf(
                        mapOf(
                            "system" to "http://snomed.info/sct",
                            "code" to "302259009",
                            "display" to "Cognitive skills training (regime/therapy)"
                        )
                    ),
                    "text" to "Misión Superhéroe: Entrenamiento en Habilidades Sociales"
                ),
                "subject" to mapOf(
                    "reference" to "Patient/$emailPaciente",
                    "display" to nombreHijo // Nombre dentro del estándar FHIR
                ),
                "performedDateTime" to currentTime,
                "note" to listOf(
                    mapOf("text" to "Misión: $mision")
                )
            )

            db.collection("ResultadosJuegos").document(idDocumento).set(fhirProcedure)
                .addOnSuccessListener {
                    _uiState.value = SuperheroeUiState.MisionYaRespondida(mision, cumplida)
                }
        }
    }
}

sealed interface SuperheroeUiState {
    object Loading : SuperheroeUiState
    data class MisionPendiente(val mision: String) : SuperheroeUiState
    data class MisionYaRespondida(val mision: String, val cumplida: Boolean) : SuperheroeUiState
}

@Composable
fun JuegoSuperheroeScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    nombreHijo: String
) {
    val viewModel: SuperheroeViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val email = FirebaseAuth.getInstance().currentUser?.email

    LaunchedEffect(key1 = nombreHijo, key2 = email) {
        if (nombreHijo.isNotEmpty() && !email.isNullOrEmpty()) {
            viewModel.cargarMisionDelDia(email, nombreHijo)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondohomepaciente),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Scaffold(
            topBar = {
                Column {
                    BarraSupPac(authViewModel, navController)
                    BarraSuperiorJuegos(navController)
                }
            },
            containerColor = Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (email.isNullOrEmpty()) {
                    CircularProgressIndicator()
                } else {
                    when (val missionState = uiState) {
                        is SuperheroeUiState.Loading -> CircularProgressIndicator()
                        is SuperheroeUiState.MisionPendiente -> {
                            PantallaMision(mision = missionState.mision, onRespuesta = { misionCumplida ->
                                viewModel.guardarRespuesta(email, nombreHijo, missionState.mision, misionCumplida)
                            })
                        }
                        is SuperheroeUiState.MisionYaRespondida -> {
                            PantallaResultado(misionCumplida = missionState.cumplida)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaMision(mision: String, onRespuesta: (Boolean) -> Unit) {
    Image(
        painter = painterResource(id = R.drawable.superheroes),
        contentDescription = "Superhéroes",
        modifier = Modifier.height(200.dp)
    )
    Spacer(Modifier.height(24.dp))
    Card(
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "¡Hola, superhéroe!",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Tu misión de hoy es...",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = mision,
                fontSize = 22.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                lineHeight = 28.sp
            )
        }
    }
    Spacer(Modifier.height(32.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        Button(
            onClick = { onRespuesta(true) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(50.dp)
        ) {
            Text("¡Misión Cumplida!", fontWeight = FontWeight.Bold)
        }
        Button(
            onClick = { onRespuesta(false) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text("No lo conseguí", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PantallaResultado(misionCumplida: Boolean) {
    val imagen = if (misionCumplida) R.drawable.superheroe_contento else R.drawable.superheroe_triste
    val texto = if (misionCumplida) "¡GENIAL! ¡Eres un superhéroe increíble!" else "¡No te preocupes! Mañana tendrás otra oportunidad."
    val colorTexto = if (misionCumplida) Color(0xFF2E7D32) else Color(0xFFC62828)

    Card(
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = imagen),
                contentDescription = "Resultado",
                modifier = Modifier.height(250.dp)
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = texto,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Black,
                color = colorTexto
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Vuelve mañana para tu próxima misión.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium
            )
        }
    }
}