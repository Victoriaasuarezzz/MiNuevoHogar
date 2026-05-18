package com.example.trabajofinal.screen.paciente

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.navigation.NavController
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.R
import com.example.trabajofinal.screen.componentes.BarraSupPac
import com.example.trabajofinal.screen.componentes.BarraSuperiorJuegos
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

data class PiezaPuzzle(val id: Int, val indexOriginal: Int)

@Composable
fun JuegoPuzzleScreen(navController: NavController, authViewModel: AuthViewModel, nombreHijo: String = "Hijo") {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: ""

    var imagenSeleccionada: Int? by remember { mutableStateOf(null) }
    var piezas by remember { mutableStateOf<List<PiezaPuzzle>>(emptyList()) }
    var piezaSeleccionada: PiezaPuzzle? by remember { mutableStateOf(null) }
    var guardadoRealizado by remember { mutableStateOf(false) }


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
                        "code" to "C185143",
                        "display" to "Visual Working Memory"
                    )
                ),
                "text" to "Juego de Puzzle: Estimulación Visoespacial Familiar"
            ),
            "subject" to mapOf(
                "reference" to "Patient/$userEmail",
                "display" to nombreHijo
            ),
            "performedDateTime" to currentTime,
            "note" to listOf(
                mapOf("text" to "El niño completó con éxito el rompecabezas de vinculación familiar.")
            )
        )

        db.collection("ResultadosJuegos")
            .add(fhirProcedure)
            .addOnSuccessListener {
                Toast.makeText(context, "Actividad de estimulación registrada para $nombreHijo", Toast.LENGTH_SHORT).show()
                guardadoRealizado = true
            }
    }

    LaunchedEffect(imagenSeleccionada) {
        if (imagenSeleccionada != null) {
            piezas = (0..7).map { PiezaPuzzle(id = it, indexOriginal = it) }.shuffled()
            guardadoRealizado = false
        }
    }

    val puzleResuelto = piezas.isNotEmpty() && piezas.map { it.indexOriginal } == (0..7).toList()


    LaunchedEffect(puzleResuelto) {
        if (puzleResuelto && !guardadoRealizado && userEmail.isNotEmpty()) {
            guardarResultadoFHIR()
        }
    }

    Scaffold(
        topBar = {
            Column {
                BarraSupPac(autenticador = authViewModel, navegador = navController)
                BarraSuperiorJuegos(navController)
            }
        },
        containerColor = Color(0xFFF5F5F5)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            if (imagenSeleccionada == null) {
                PantallaSeleccion(onImageSelected = { imagenSeleccionada = it })
            } else {
                TableroPuzzle(
                    piezas = piezas,
                    imagenResId = imagenSeleccionada!!,
                    piezaSeleccionada = piezaSeleccionada,
                    onPiezaClick = { piezaClicada ->
                        piezaSeleccionada?.let { piezaActual ->
                            val index1 = piezas.indexOf(piezaActual)
                            val index2 = piezas.indexOf(piezaClicada)
                            val nuevaLista = piezas.toMutableList()
                            nuevaLista[index1] = piezaClicada
                            nuevaLista[index2] = piezaActual
                            piezas = nuevaLista
                            piezaSeleccionada = null
                        } ?: run { piezaSeleccionada = piezaClicada }
                    },
                    puzleResuelto = puzleResuelto,
                    onResetClick = {
                        imagenSeleccionada = null
                        piezas = emptyList()
                        piezaSeleccionada = null
                    }
                )
            }
        }
    }
}

@Composable
fun PantallaSeleccion(onImageSelected: (Int) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Elige qué puzzle quieres montar", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(40.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            SelectorImagenItem("Familia Feliz", R.drawable.puzzle_imagen_1, Color(0xFF4CAF50), onImageSelected)
            SelectorImagenItem("Familia Triste", R.drawable.puzzle_imagen_2, Color(0xFFE91E63), onImageSelected)
        }
    }
}

@Composable
fun SelectorImagenItem(texto: String, resId: Int, color: Color, onSelect: (Int) -> Unit) {
    Column(modifier = Modifier.width(150.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = null,
            modifier = Modifier.aspectRatio(1f).clip(RoundedCornerShape(16.dp)).border(3.dp, color, RoundedCornerShape(16.dp)).clickable { onSelect(resId) },
            contentScale = ContentScale.Crop
        )
        Text(texto, Modifier.padding(top = 8.dp), fontWeight = FontWeight.Medium)
    }
}

@Composable
fun TableroPuzzle(piezas: List<PiezaPuzzle>, imagenResId: Int, piezaSeleccionada: PiezaPuzzle?, onPiezaClick: (PiezaPuzzle) -> Unit, puzleResuelto: Boolean, onResetClick: () -> Unit) {
    val context = LocalContext.current
    val bitmapOriginal = remember(imagenResId) { context.resources.getDrawable(imagenResId, null).toBitmap() }
    val numColumnas = 2
    val numFilas = 4
    val piezaAncho = bitmapOriginal.width / numColumnas
    val piezaAlto = bitmapOriginal.height / numFilas

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        if (puzleResuelto) {
            val mensaje = if (imagenResId == R.drawable.puzzle_imagen_1) "¡Importante! Estar unidos en familia y querer a tus padres." else "¡Ánimo! Intenta acercarte más a tus padres."
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.padding(bottom = 20.dp)) {
                Text(text = mensaje, modifier = Modifier.padding(16.dp), textAlign = TextAlign.Center)
            }
        } else {
            Text("Ordena las piezas", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 20.dp))
        }

        Box(modifier = Modifier.fillMaxWidth(0.9f).border(4.dp, Color.White, RoundedCornerShape(8.dp)).shadow(8.dp)) {
            LazyVerticalGrid(columns = GridCells.Fixed(numColumnas), modifier = Modifier.aspectRatio(bitmapOriginal.width.toFloat() / bitmapOriginal.height.toFloat()), userScrollEnabled = false) {
                items(piezas) { pieza ->
                    val (fila, col) = (pieza.indexOriginal / numColumnas) to (pieza.indexOriginal % numColumnas)
                    val bitmapPieza = Bitmap.createBitmap(bitmapOriginal, col * piezaAncho, fila * piezaAlto, piezaAncho, piezaAlto)
                    val elevation by animateDpAsState(if (pieza.id == piezaSeleccionada?.id) 12.dp else 0.dp)
                    Box(modifier = Modifier.padding(1.dp).clickable { onPiezaClick(pieza) }) {
                        Image(bitmap = bitmapPieza.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxWidth().aspectRatio(piezaAncho.toFloat() / piezaAlto.toFloat()).shadow(elevation).border(if (pieza.id == piezaSeleccionada?.id) 2.dp else 0.dp, Color.Yellow))
                    }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
        Button(onClick = onResetClick) { Text("Volver al Menú") }
    }
}