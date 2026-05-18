package com.example.trabajofinal.screen.medico

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.screen.componentes.BarraSupPac
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Locale


data class Actividad(val tipo: String, val descripcion: String, val fechaString: String, val cumplida: Boolean? = null)
data class HijoConActividades(val nombre: String, val fechaNacimiento: String, val actividades: List<Actividad>)
data class MadreConHijosFHIR(val name: String, val email: String, val hijos: List<HijoConActividades>)

// --- ViewModel ---
class InfoHijosViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val _listaMadres = MutableStateFlow<List<MadreConHijosFHIR>>(emptyList())
    val listaMadres = _listaMadres.asStateFlow()

    fun cargarDatos() {
        viewModelScope.launch {
            val pacientesSnap = db.collection("Pacientes").get().await()
            val juegosSnap = db.collection("ResultadosJuegos").get().await()
            val misionesSnap = db.collection("ResultadosMisiones").orderBy("fecha", Query.Direction.DESCENDING).get().await()

            val madres = pacientesSnap.documents.map { doc ->
                val email = doc.id
                val nombreMadre = doc.getString("name") ?: "Sin nombre"
                val hijosRaw = doc.get("extensions_hijos") as? List<Map<String, Any>>

                val hijosConActividades = hijosRaw?.map { hijoMap ->
                    val nombreHijo = hijoMap["nombre"] as? String ?: ""
                    val fechaNacimiento = hijoMap["fechaNacimiento"] as? String ?: ""


                    val juegosDelHijo = juegosSnap.documents.filter { juegoDoc ->
                        val resType = juegoDoc.getString("resourceType")
                        if (resType == "Procedure") {

                            val subject = juegoDoc.get("subject") as? Map<*, *>
                            val ref = subject?.get("reference") as? String
                            val display = subject?.get("display") as? String
                            ref == "Patient/$email" && display == nombreHijo
                        } else {

                            juegoDoc.getString("pacienteEmail") == email && juegoDoc.getString("nombreHijo") == nombreHijo
                        }
                    }.map { juegoDoc ->
                        val esFHIR = juegoDoc.getString("resourceType") == "Procedure"
                        val desc = if (esFHIR) {
                            val code = juegoDoc.get("code") as? Map<*, *>
                            code?.get("text") as? String ?: "Juego"
                        } else {
                            juegoDoc.getString("juego") ?: "Juego"
                        }
                        
                        val fechaStr = if (esFHIR) {
                            juegoDoc.getString("performedDateTime")?.take(10) ?: ""
                        } else {
                            juegoDoc.getTimestamp("fecha")?.toDate()?.let { 
                                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(it) 
                            } ?: ""
                        }
                        
                        Actividad("Juego", desc, fechaStr)
                    }


                    val misionesDelHijo = misionesSnap.documents
                        .filter { it.getString("pacienteEmail") == email && it.getString("nombreHijo") == nombreHijo }
                        .map { 
                            val fecha = it.getTimestamp("fecha")?.toDate()?.let { d ->
                                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(d)
                            } ?: ""
                            Actividad("Misión", it.getString("mision") ?: "", fecha, it.getBoolean("misionCumplida")) 
                        }
                    
                    HijoConActividades(nombreHijo, fechaNacimiento, (juegosDelHijo + misionesDelHijo))
                } ?: emptyList()

                MadreConHijosFHIR(nombreMadre, email, hijosConActividades)
            }
            _listaMadres.value = madres.filter { it.hijos.isNotEmpty() }
        }
    }
}


@Composable
fun InfoHijosMedico(navController: NavController, authViewModel: AuthViewModel) {
    val viewModel: InfoHijosViewModel = viewModel()
    val listaMadres by viewModel.listaMadres.collectAsState()
    var textoBusqueda by remember { mutableStateOf("") }
    
    LaunchedEffect(Unit) { viewModel.cargarDatos() }

    val listaFiltrada = listaMadres.filter { madre ->
        madre.name.contains(textoBusqueda, ignoreCase = true) ||
        madre.hijos.any { hijo -> hijo.nombre.contains(textoBusqueda, ignoreCase = true) }
    }

    Scaffold(topBar = { BarraSupPac(authViewModel, navController) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Actividad Familiar", style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary)
            
            OutlinedTextField(
                value = textoBusqueda,
                onValueChange = { textoBusqueda = it },
                label = { Text("Buscar por nombre de hijo o madre...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            if (listaMadres.isEmpty()) {
                Text("Cargando actividad médica...")
            } else if (listaFiltrada.isEmpty()) {
                Text("No se han encontrado resultados para '$textoBusqueda'")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(listaFiltrada) { madre -> MadreHijosCard(madre) }
                }
            }
        }
    }
}

@Composable
fun MadreHijosCard(madre: MadreConHijosFHIR) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Madre: ${madre.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("ID: ${madre.email}", style = MaterialTheme.typography.bodySmall)
            Divider(Modifier.padding(vertical = 8.dp))

            madre.hijos.forEach { hijo ->
                Text("Hijo: ${hijo.nombre} (${hijo.fechaNacimiento})", fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary)
                if (hijo.actividades.isEmpty()) {
                    Text("  • Sin actividad registrada aún", style = MaterialTheme.typography.bodySmall)
                } else {
                    hijo.actividades.forEach { actividad ->
                        val icono = when(actividad.tipo) {
                            "Juego" -> "✓"
                            else -> ""
                        }
                        Text("  $icono ${actividad.tipo}: ${actividad.descripcion} (${actividad.fechaString})",
                            style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}