package com.example.trabajofinal.screen.medico

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.screen.componentes.BarraSupPac
import com.google.firebase.firestore.FirebaseFirestore


data class PerfilMadreUI(
    val email: String = "",
    val nombre: String = "",
    val telefono: String = ""
)

class InfoMadreViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    var pacientes by mutableStateOf<List<PerfilMadreUI>>(emptyList())
        private set
    fun cargarPacientes() {
        db.collection("Pacientes").get()
            .addOnSuccessListener { querySnapshot ->
                val listaTemp = mutableListOf<PerfilMadreUI>()
                for (doc in querySnapshot.documents) {
                    val email = doc.id
                    val nombre = doc.getString("name") ?: "Sin nombre"
                    val telecom = doc.get("telecom") as? Map<*, *>
                    val telefono = telecom?.get("value") as? String ?: "No disponible"
                    
                    listaTemp.add(PerfilMadreUI(email, nombre, telefono))
                }
                pacientes = listaTemp
            }
    }
}

@Composable
fun InfoMadreMedico(navController: NavController, authViewModel: AuthViewModel) {
    val viewModel: InfoMadreViewModel = viewModel()
    var textoBusqueda by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        viewModel.cargarPacientes()
    }
    val pacientesFiltrados = viewModel.pacientes.filter {
        it.nombre.contains(textoBusqueda, ignoreCase = true)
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
                text = "Registro de Madres (FHIR)",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = textoBusqueda,
                onValueChange = { textoBusqueda = it },
                label = { Text("Buscar por nombre...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            if (viewModel.pacientes.isEmpty()) {
                Text(text = "Cargando datos médicos...")
            } else if (pacientesFiltrados.isEmpty()) {
                Text(text = "No se han encontrado perfiles para '$textoBusqueda'")
            } else {
                LazyColumn {
                    items(pacientesFiltrados) { paciente ->
                        MadreCard(paciente)
                    }
                }
            }
        }
    }
}

@Composable
fun MadreCard(paciente: PerfilMadreUI) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Nombre: ${paciente.nombre}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "ID / Email: ${paciente.email}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Teléfono: ${paciente.telefono}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}