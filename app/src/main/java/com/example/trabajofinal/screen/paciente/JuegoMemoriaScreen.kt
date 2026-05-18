package com.example.trabajofinal.screen.paciente

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.screen.componentes.BarraSupPac
import com.example.trabajofinal.screen.componentes.BarraSuperiorJuegos
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*


data class CartaMemory(
    val id: Int,
    val contenido: String,
    var estaGirada: Boolean = false,
    var encontrada: Boolean = false
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JuegoMemoriaScreen(navController: NavController, authViewModel: AuthViewModel, nombreHijo: String = "Hijo") {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: ""

    val iconosBase = listOf("👨‍👩‍👦", "🏠", "❤️", "👦")

    var cartas by remember {
        mutableStateOf((iconosBase + iconosBase).shuffled().mapIndexed { index, icono ->
            CartaMemory(id = index, contenido = icono)
        })
    }

    var indicesSeleccionados by remember { mutableStateOf(listOf<Int>()) }
    var juegoTerminado by remember { mutableStateOf(false) }

    fun guardarResultadoFHIR() {
        if (userEmail.isEmpty()) return


        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        val currentTime = sdf.format(Date())


        val fhirProcedure = hashMapOf(
            "resourceType" to "Procedure",
            "pacienteEmail" to userEmail,
            "nombreHijo" to nombreHijo,
            "status" to "completed",
            "code" to mapOf(
                "coding" to listOf(
                    mapOf(
                        "system" to "http://snomed.info/sct",
                        "code" to "70247400",
                        "display" to "Cognitive rehabilitation therapy (regime/therapy)"
                    )
                ),
                "text" to "Juego de Memoria"
            ),
            "subject" to mapOf(
                "reference" to "Patient/$userEmail",
                "display" to nombreHijo
            ),
            "performedDateTime" to currentTime,
            "note" to listOf(
                mapOf("text" to "El niño completó con éxito el juego de parejas.")
            )
        )

        db.collection("ResultadosJuegos")
            .add(fhirProcedure)
            .addOnSuccessListener {
                Toast.makeText(context, "¡Actividad registrada para $nombreHijo!", Toast.LENGTH_SHORT).show()
            }
    }

    fun reiniciarJuego() {
        cartas = (iconosBase + iconosBase).shuffled().mapIndexed { index, icono ->
            CartaMemory(id = index, contenido = icono)
        }
        indicesSeleccionados = emptyList()
        juegoTerminado = false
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
            modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFF8F9FA)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (juegoTerminado) "¡Muy bien, $nombreHijo!" else "Encuentra las parejas",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 24.dp),
                color = if (juegoTerminado) Color(0xFF2E7D32) else Color.Unspecified
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(cartas) { index, carta ->
                    CartaItem(
                        carta = carta,
                        alHacerClick = {
                            if (indicesSeleccionados.size < 2 && !carta.estaGirada && !carta.encontrada) {
                                val nuevasCartas = cartas.toMutableList()
                                nuevasCartas[index] = carta.copy(estaGirada = true)
                                cartas = nuevasCartas
                                val nuevosIndices = indicesSeleccionados + index
                                indicesSeleccionados = nuevosIndices

                                if (nuevosIndices.size == 2) {
                                    scope.launch {
                                        delay(800)
                                        val primera = cartas[nuevosIndices[0]]
                                        val segunda = cartas[nuevosIndices[1]]
                                        val listaFinal = cartas.toMutableList()
                                        if (primera.contenido == segunda.contenido) {
                                            listaFinal[nuevosIndices[0]] = primera.copy(encontrada = true)
                                            listaFinal[nuevosIndices[1]] = segunda.copy(encontrada = true)
                                        } else {
                                            listaFinal[nuevosIndices[0]] = primera.copy(estaGirada = false)
                                            listaFinal[nuevosIndices[1]] = segunda.copy(estaGirada = false)
                                        }
                                        cartas = listaFinal
                                        indicesSeleccionados = emptyList()
                                        if (cartas.all { it.encontrada }) {
                                            juegoTerminado = true
                                            guardarResultadoFHIR()
                                        }
                                    }
                                }
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = { reiniciarJuego() }) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Reiniciar")
                }
            }
        }
    }
}

@Composable
fun CartaItem(carta: CartaMemory, alHacerClick: () -> Unit) {
    val rotation by animateFloatAsState(targetValue = if (carta.estaGirada || carta.encontrada) 180f else 0f)

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (carta.estaGirada || carta.encontrada) Color.White else Color(0xFF1976D2)
            )
            .clickable { alHacerClick() }
            .then(if (carta.encontrada) Modifier.background(Color(0xFFE8F5E9)) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (rotation > 90f) {
            Text(
                text = carta.contenido,
                fontSize = 32.sp,
                modifier = Modifier.graphicsLayer { rotationY = 180f }
            )
        } else {
            Text(
                text = "?",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}