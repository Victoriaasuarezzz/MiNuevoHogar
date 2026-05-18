package com.example.trabajofinal.screen.paciente

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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


class LaberintoGenerator(val size: Int) {
    private val maze = Array(size) { IntArray(size) { 1 } }
    fun generar(): Array<IntArray> {
        carve(0, 0)
        maze[0][0] = 0
        maze[size - 1][size - 1] = 0
        return maze
    }
    private fun carve(r: Int, c: Int) {
        val dirs = listOf(Pair(-1, 0), Pair(1, 0), Pair(0, -1), Pair(0, 1)).shuffled()
        for ((dr, dc) in dirs) {
            val nr = r + dr * 2
            val nc = c + dc * 2
            if (nr in 0 until size && nc in 0 until size && maze[nr][nc] == 1) {
                maze[r + dr][c + dc] = 0
                maze[nr][nc] = 0
                carve(nr, nc)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaberintoFamiliarScreen(navController: NavController, authViewModel: AuthViewModel, nombreHijo: String = "Hijo") {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: ""
    var guardadoRealizado by remember { mutableStateOf(false) }

    val tamano = 5
    var mapa by remember { mutableStateOf(LaberintoGenerator(tamano).generar()) }
    var filaActual by remember { mutableStateOf(0) }
    var colActual by remember { mutableStateOf(0) }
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
                        "code" to "228546003",
                        "display" to "Orientation training (regime/therapy)"
                    )
                ),
                "text" to "Juego de Laberinto: Entrenamiento en Orientación Espacial"
            ),
            "subject" to mapOf(
                "reference" to "Patient/$userEmail",
                "display" to nombreHijo
            ),
            "performedDateTime" to currentTime,
            "note" to listOf(
                mapOf("text" to "El usuario completó el laberinto familiar exitosamente.")
            )
        )

        db.collection("ResultadosJuegos")
            .add(fhirProcedure)
            .addOnSuccessListener {
                Toast.makeText(context, "Actividad de orientación registrada para $nombreHijo", Toast.LENGTH_SHORT).show()
                guardadoRealizado = true
            }
    }


    LaunchedEffect(juegoTerminado) {
        if (juegoTerminado && !guardadoRealizado) {
            guardarResultadoFHIR()
        }
    }

    fun reiniciarJuego() {
        mapa = LaberintoGenerator(tamano).generar()
        filaActual = 0
        colActual = 0
        juegoTerminado = false
        guardadoRealizado = false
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
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFFDFDFD)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "¡Ayuda al niño a llegar con su familia!",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Box(
                modifier = Modifier
                    .shadow(8.dp, RoundedCornerShape(16.dp))
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Column {
                    for (f in 0 until tamano) {
                        Row {
                            for (c in 0 until tamano) {
                                val esNino = f == filaActual && c == colActual
                                val esFamilia = f == tamano - 1 && c == tamano - 1
                                Box(
                                    modifier = Modifier
                                        .size(55.dp)
                                        .padding(2.dp)
                                        .background(
                                            when {
                                                mapa[f][c] == 1 -> Color(0xFF424242)
                                                esFamilia -> Color(0xFFC8E6C9)
                                                else -> Color(0xFFF5F5F5)
                                            },
                                            RoundedCornerShape(6.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (esNino) Text("👦", fontSize = 28.sp)
                                    else if (esFamilia) Text("👨‍👩‍👦", fontSize = 28.sp)
                                }
                            }
                        }
                    }
                }
            }

            if (juegoTerminado) {
                Text(
                    "¡Lo lograste! Ya estás junto a tu familia.",
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(60.dp))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = { if (!juegoTerminado && filaActual > 0 && mapa[filaActual-1][colActual] == 0) filaActual-- }) {
                    Icon(Icons.Default.KeyboardArrowUp, null, Modifier.size(50.dp), tint = Color(0xFF1976D2))
                }
                Row {
                    IconButton(onClick = { if (!juegoTerminado && colActual > 0 && mapa[filaActual][colActual-1] == 0) colActual-- }) {
                        Icon(Icons.Default.KeyboardArrowLeft, null, Modifier.size(50.dp), tint = Color(0xFF1976D2))
                    }
                    Spacer(modifier = Modifier.width(50.dp))
                    IconButton(onClick = { if (!juegoTerminado && colActual < tamano-1 && mapa[filaActual][colActual+1] == 0) {
                        colActual++
                        if (filaActual == tamano-1 && colActual == tamano-1) juegoTerminado = true
                    }}) {
                        Icon(Icons.Default.KeyboardArrowRight, null, Modifier.size(50.dp), tint = Color(0xFF1976D2))
                    }
                }
                IconButton(onClick = { if (!juegoTerminado && filaActual < tamano-1 && mapa[filaActual+1][colActual] == 0) {
                    filaActual++
                    if (filaActual == tamano-1 && colActual == tamano-1) juegoTerminado = true
                }}) {
                    Icon(Icons.Default.KeyboardArrowDown, null, Modifier.size(50.dp), tint = Color(0xFF1976D2))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = { reiniciarJuego() },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Nuevo Laberinto")
                }
            }
        }
    }
}