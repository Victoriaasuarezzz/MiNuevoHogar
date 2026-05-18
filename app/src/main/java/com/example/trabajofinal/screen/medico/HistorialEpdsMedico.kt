package com.example.trabajofinal.screen.medico

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.screen.componentes.BarraSupPac
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone


data class ResultadoEPDS(
    val idDocumento: String = "",
    val pacienteEmail: String = "",
    val puntuacion: Int = 0,
    val fechaFhir: String = "",
    val respuestas: List<Int> = emptyList()
)


class HistorialEpdsViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    var resultados by mutableStateOf<List<ResultadoEPDS>>(emptyList())
        private set

    fun cargarResultados() {
        db.collection("ResultadosEdimburgo")
            .orderBy("effectiveDateTime", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { querySnapshot ->
                resultados = querySnapshot.documents.mapNotNull { doc ->
                    try {

                        val email = doc.getString("pacienteEmail") ?: "Sin email"
                        val total = (doc.get("valueInteger") as? Long)?.toInt() ?: 0
                        val fecha = doc.getString("effectiveDateTime") ?: ""


                        val resRaw = doc.get("respuestasSimples") as? List<*>
                        val listaRespuestas = resRaw?.map { (it as? Long)?.toInt() ?: 0 } ?: emptyList()

                        ResultadoEPDS(
                            idDocumento = doc.id,
                            pacienteEmail = email,
                            puntuacion = total,
                            fechaFhir = fecha,
                            respuestas = listaRespuestas
                        )
                    } catch (e: Exception) { null }
                }
            }
    }

    fun eliminarResultado(idDoc: String, onExito: () -> Unit) {
        db.collection("ResultadosEdimburgo").document(idDoc).delete()
            .addOnSuccessListener {
                onExito()
                cargarResultados()
            }
    }
}


@Composable
fun HistorialEpdsMedico(navController: NavController, authViewModel: AuthViewModel) {
    val viewModel: HistorialEpdsViewModel = viewModel()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.cargarResultados()
    }

    Scaffold(
        topBar = { BarraSupPac(authViewModel, navController) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "Historial de Escalas EPDS",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (viewModel.resultados.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No hay resultados registrados.")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(viewModel.resultados) { resultado ->
                        ResultadoCard(
                            resultado = resultado,
                            navController = navController,
                            onEliminar = {
                                viewModel.eliminarResultado(resultado.idDocumento) {
                                    Toast.makeText(context, "Registro eliminado", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun ResultadoCard(
    resultado: ResultadoEPDS,
    navController: NavController,
    onEliminar: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    val fechaLegible = remember(resultado.fechaFhir) {
        try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = parser.parse(resultado.fechaFhir)
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(date!!)
        } catch (e: Exception) { "Fecha no disponible" }
    }

    val colorFondo = if (resultado.puntuacion >= 13) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("¿Eliminar registro?") },
            text = { Text("Esta acción borrará la gráfica y los datos de forma permanente.") },
            confirmButton = {
                TextButton(onClick = { onEliminar(); showDialog = false }) {
                    Text("Eliminar", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancelar") }
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {

                if (resultado.respuestas.isNotEmpty()) {
                    val respString = resultado.respuestas.joinToString(",")
                    navController.navigate("grafica_edimburgo?respuestas=$respString&email=${resultado.pacienteEmail}")
                }
            },
        colors = CardDefaults.cardColors(containerColor = colorFondo),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Paciente: ${resultado.pacienteEmail}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(text = "Puntuación Total: ${resultado.puntuacion}", style = MaterialTheme.typography.bodyLarge)
                Text(text = "Fecha: $fechaLegible", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                if (resultado.puntuacion >= 13) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "⚠️ RIESGO ELEVADO",
                        color = Color.Red,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tocar para ver análisis gráfico >",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Gray)
            }
        }
    }
}