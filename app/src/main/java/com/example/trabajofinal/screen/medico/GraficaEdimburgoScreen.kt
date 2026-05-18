package com.example.trabajofinal.screen.medico

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.screen.componentes.BarraSupPac
import com.google.firebase.firestore.FirebaseFirestore


// Modelo de datos para la información de contacto
data class InfoContacto(
    val nombre: String = "",
    val email: String = "",
    val telefono: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraficaEdimburgoScreen(
    navController: NavController,
    respuestas: List<Int>,
    email: String,
    authViewModel: AuthViewModel
) {
    val textosPreguntas = listOf(
        "He sido capaz de reírme y ver el lado bueno de las cosas.",
        "He disfrutado mirando al futuro con ilusión.",
        "Me he culpado sin razón cuando las cosas han ido mal.",
        "Me he sentido ansiosa o preocupada sin razón.",
        "He tenido miedo o pánico sin una buena razón.",
        "Me he sentido asustada o con pánico sin motivo.",
        "Las cosas me han superado o abrumado.",
        "Me he sentido triste o con pena.",
        "¿He llorado?",
        "He pensado en autolesionarme."
    )

    var mostrarDialogo by remember { mutableStateOf(false) }
    var infoContacto by remember { mutableStateOf<InfoContacto?>(null) }

    fun obtenerInfoContacto() {
        FirebaseFirestore.getInstance().collection("Pacientes")
            .whereEqualTo("id", email) // En tu FHIR usas "id" para el email
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (!querySnapshot.isEmpty) {
                    val document = querySnapshot.documents[0]


                    val nombre = document.getString("name") ?: "No disponible"


                    val emailDb = document.getString("id") ?: email


                    val telecom = document.get("telecom") as? Map<*, *>
                    val telefono = telecom?.get("value") as? String ?: "No disponible"

                    infoContacto = InfoContacto(
                        nombre = nombre,
                        email = emailDb,
                        telefono = telefono
                    )
                    mostrarDialogo = true
                } else {
                    Log.e("Gráfica", "No se encontró el paciente con id: $email")
                }
            }
    }
    if (mostrarDialogo && infoContacto != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Información de Contacto", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        Text("Paciente:", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text(infoContacto!!.nombre, style = MaterialTheme.typography.bodyLarge)
                    }
                    Column {
                        Text("Email:", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text(infoContacto!!.email, style = MaterialTheme.typography.bodyLarge)
                    }
                    Column {
                        Text("Teléfono:", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text(infoContacto!!.telefono, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { mostrarDialogo = false }) {
                    Text("Cerrar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                BarraSupPac(autenticador = authViewModel, navegador = navController)
                Row(
                    modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Volver", modifier = Modifier.size(24.dp))
                    }
                    Text("Detalle de Respuestas", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Paciente: $email", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 8.dp))
            Spacer(modifier = Modifier.height(20.dp))

            Box(modifier = Modifier.fillMaxWidth().height(280.dp)) {
                Canvas(modifier = Modifier.fillMaxSize().padding(start = 30.dp, bottom = 20.dp)) {
                    val width = size.width
                    val height = size.height
                    drawLine(Color.Black, Offset(0f, 0f), Offset(0f, height), 4f)
                    drawLine(Color.Black, Offset(0f, height), Offset(width, height), 4f)
                    val step = height / 3
                    for (i in 1..3) {
                        drawLine(Color.LightGray, Offset(0f, height - i * step), Offset(width, height - i * step), 2f)
                    }
                }
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxHeight().padding(bottom = 20.dp).width(25.dp),
                        verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.End
                    ) {
                        Text("3", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("2", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("1", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("0", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxSize().padding(start = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom
                    ) {
                        respuestas.forEachIndexed { index, valor ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            ) {
                                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                                    if (valor > 0) {
                                        Box(
                                            modifier = Modifier.width(18.dp).fillMaxHeight(fraction = valor.toFloat() / 3f)
                                                .background(color = Color(0xFF64B5F6), shape = RoundedCornerShape(topStart = 4.dp,
                                                    topEnd = 4.dp))
                                        )
                                    }
                                }
                                TooltipBox(
                                    positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                                    tooltip = { PlainTooltip { Text(textosPreguntas.getOrNull(index) ?: "Pregunta no disponible") } },
                                    state = rememberTooltipState()
                                ) {
                                    Box(modifier = Modifier.height(20.dp), contentAlignment = Alignment.Center) {
                                        Text("P${index + 1}", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(30.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
                Text("Las preguntas sin barra indican una puntuación de 0. Mantén pulsado sobre P1, P2... para ver la pregunta.", modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { obtenerInfoContacto() }, modifier = Modifier.fillMaxWidth()) {
                Text("Contactar con la Paciente")
            }
        }
    }
}