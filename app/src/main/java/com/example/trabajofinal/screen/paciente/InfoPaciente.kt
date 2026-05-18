package com.example.trabajofinal.screen.paciente

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.trabajofinal.AuthState
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.screen.componentes.BarraSupPac
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar


data class Hijo(
    val id: Int = 0,
    val nombre: String = "",
    val fechaNacimiento: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoPaciente(navController: NavController, authViewModel: AuthViewModel) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: ""
    
    var emailMadre by rememberSaveable { mutableStateOf(userEmail) }
    var nombreMadre by rememberSaveable { mutableStateOf("") }
    var numeroTelefono by rememberSaveable { mutableStateOf("") }
    var numeroTelefonoError by rememberSaveable { mutableStateOf("") }

    val numHijosOptions = listOf("0", "1", "2", "3", "4", "5+")
    var numHijosExpandido by remember { mutableStateOf(false) }
    var numHijosSeleccionado by remember { mutableStateOf(numHijosOptions[0]) }
    var listaHijos by remember { mutableStateOf(emptyList<Hijo>()) }


    LaunchedEffect(userEmail) {
        if (userEmail.isNotEmpty()) {
            db.collection("Pacientes").document(userEmail).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {

                        nombreMadre = document.getString("name") ?: document.getString("nombreMadre") ?: ""
                        

                        val telecom = document.get("telecom") as? Map<String, Any>
                        numeroTelefono = telecom?.get("value") as? String ?: document.getString("telefono") ?: ""
                        

                        val hijosData = (document.get("extensions_hijos") ?: document.get("hijos")) as? List<Map<String, Any>>
                        if (hijosData != null) {
                            listaHijos = hijosData.mapIndexed { index, map ->
                                Hijo(
                                    id = index + 1, 
                                    nombre = map["nombre"] as? String ?: "", 
                                    fechaNacimiento = (map["fechaNacimiento"] as? String) ?: (map["edad"] as? String) ?: ""
                                )
                            }
                            numHijosSeleccionado = if (listaHijos.size >= 5) "5+" else listaHijos.size.toString()
                        }
                    }
                }
        }
    }

    LaunchedEffect(numHijosSeleccionado) {
        val num = when (numHijosSeleccionado) {
            "5+" -> 5
            "0" -> 0
            else -> numHijosSeleccionado.toIntOrNull() ?: 0
        }
        val nuevaLista = (0 until num).map { index ->
            listaHijos.getOrElse(index) { Hijo(id = index + 1) }
        }
        listaHijos = nuevaLista
    }

    val authState by authViewModel.authState.observeAsState(initial = AuthState.Loading)
    LaunchedEffect(authState) {
        if (authState is AuthState.Unauthenticated) {
            navController.navigate("login")
        }
    }

    Scaffold(topBar = { BarraSupPac(authViewModel, navController) }) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(state = rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Perfil del Paciente ", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)

            OutlinedTextField(
                value = emailMadre,
                onValueChange = {},
                label = { Text(text = "Correo Electrónico") },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true
            )

            OutlinedTextField(
                value = nombreMadre,
                onValueChange = { nombreMadre = it },
                label = { Text(text = "Nombre Completo ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = numeroTelefono,
                onValueChange = { numeroTelefono = it; numeroTelefonoError = "" },
                label = { Text(text = "Teléfono ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                isError = numeroTelefonoError != "",
                supportingText = { if (numeroTelefonoError != "") Text(text = numeroTelefonoError) },
                modifier = Modifier.fillMaxWidth()
            )


            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            
            Text(text = "Información Familiar", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)

            ExposedDropdownMenuBox(
                expanded = numHijosExpandido,
                onExpandedChange = { numHijosExpandido = !numHijosExpandido },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    readOnly = true,
                    value = numHijosSeleccionado,
                    onValueChange = {},
                    label = { Text("Número de Hijos") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = numHijosExpandido) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = numHijosExpandido,
                    onDismissRequest = { numHijosExpandido = false }
                ) {
                    numHijosOptions.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = { numHijosSeleccionado = selectionOption; numHijosExpandido = false },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                        )
                    }
                }
            }

            listaHijos.forEachIndexed { index, hijo ->
                Text(text = "Hijo ${index + 1}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                
                OutlinedTextField(
                    value = hijo.nombre,
                    onValueChange = { newValue ->
                        listaHijos = listaHijos.toMutableList().apply { this[index] = this[index].copy(nombre = newValue) }
                    },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = hijo.fechaNacimiento,
                        onValueChange = {},
                        label = { Text("Fecha de Nacimiento") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) }
                    )
                    Box(
                        modifier = Modifier.matchParentSize().clickable {
                            val calendar = Calendar.getInstance()
                            DatePickerDialog(context, { _, y, m, d ->
                                val formattedDate = String.format("%02d/%02d/%d", d, m + 1, y)
                                listaHijos = listaHijos.toMutableList().apply {
                                    this[index] = this[index].copy(fechaNacimiento = formattedDate)
                                }
                            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
                        }
                    )
                }
            }

            Button(
                onClick = {
                    if (isPhoneValid(numeroTelefono)) {
                        val datosFhir = hashMapOf(
                            "resourceType" to "Patient",
                            "id" to userEmail,
                            "name" to nombreMadre,
                            "telecom" to mapOf(
                                "system" to "phone",
                                "value" to numeroTelefono,
                                "use" to "mobile"
                            ),
                            "gender" to "female",
                            "extensions_hijos" to listaHijos.map { 
                                mapOf("nombre" to it.nombre, "fechaNacimiento" to it.fechaNacimiento) 
                            },
                            "lastUpdated" to com.google.firebase.Timestamp.now()
                        )

                        db.collection("Pacientes").document(userEmail).set(datosFhir)
                            .addOnSuccessListener {
                                Toast.makeText(context, "Perfil FHIR actualizado correctamente", Toast.LENGTH_SHORT).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Error en la actualización", Toast.LENGTH_SHORT).show()
                            }
                    } else {
                        numeroTelefonoError = "Formato de teléfono no válido"
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
            ) { Text(text = "Guardar ") }
        }
    }
}

fun isPhoneValid(phone: String): Boolean {
    val regex = Regex(pattern = "^(\\+34|0034|34)?[67]\\d{8}\$")
    return regex.matches(input = phone)
}
