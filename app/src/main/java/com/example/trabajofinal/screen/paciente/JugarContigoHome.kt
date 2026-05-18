package com.example.trabajofinal.screen.paciente

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.navigation.NavHostController
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.R
import com.example.trabajofinal.screen.componentes.BarraSupPac
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun JugarContigo(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    val db = FirebaseFirestore.getInstance()
    val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: ""
    
    var mostrarSelector by remember { mutableStateOf(false) }
    var listaHijos by remember { mutableStateOf<List<String>>(emptyList()) }
    
    var hijoSeleccionado by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(userEmail) {
        if (userEmail.isNotEmpty()) {
            db.collection("Pacientes").document(userEmail).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        // ACTUALIZACIÓN FHIR: Buscamos en 'extensions_hijos' o en 'hijos' (antiguo)
                        val hijosData = (document.get("extensions_hijos") ?: document.get("hijos")) as? List<Map<String, Any>>
                        
                        if (hijosData != null && hijosData.isNotEmpty()) {
                            listaHijos = hijosData.map { it["nombre"] as? String ?: "Hijo" }
                            
                            if (hijoSeleccionado.isEmpty()) {
                                if (listaHijos.size > 1) {
                                    mostrarSelector = true
                                } else {
                                    hijoSeleccionado = listaHijos[0]
                                }
                            }
                        }
                    }
                }
        }
    }

    if (mostrarSelector) {
        AlertDialog(
            onDismissRequest = { if(hijoSeleccionado.isNotEmpty()) mostrarSelector = false },
            title = { Text("¿Quién va a jugar?") },
            text = {
                Column {
                    listaHijos.forEach { nombre ->
                        Button(
                            onClick = {
                                hijoSeleccionado = nombre
                                mostrarSelector = false
                            },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Text(nombre)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondo_jugar_contigo_home),
            contentDescription = "Fondo de pantalla",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Scaffold(
            topBar = { BarraSupPac(authViewModel, navController) },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (hijoSeleccionado.isEmpty()) "Jugar Contigo" else "Jugando con: $hijoSeleccionado",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .shadow(elevation = 8.dp, spotColor = Color.Black)
                )

                if (listaHijos.size > 1) {
                    TextButton(onClick = { mostrarSelector = true }) {
                        Icon(Icons.Default.Sync, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Cambiar de niño", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(24.dp))
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ){
                        BotonJuego(
                            texto = "Memoria",
                            iconoResId = R.drawable.ic_juego_memoria,
                            onClick = { navController.navigate("juego_memoria?hijo=$hijoSeleccionado") },
                        )
                        Spacer(modifier = Modifier.width(24.dp))
                        BotonJuego(
                            texto = "Puzzle",
                            iconoResId = R.drawable.ic_juego_puzzle,
                            onClick = { navController.navigate("juego_puzzle?hijo=$hijoSeleccionado") },
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        BotonJuego(
                            texto = "Adivinanza",
                            iconoResId = R.drawable.ic_juego_adivinanza,
                            onClick = { navController.navigate("juego_adivinanza?hijo=$hijoSeleccionado") },
                        )
                        Spacer(modifier = Modifier.width(24.dp))
                        BotonJuego(
                            texto = "Laberinto",
                            iconoResId = R.drawable.ic_juego_laberinto,
                            onClick = { navController.navigate("juego_laberinto?hijo=$hijoSeleccionado") },
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        BotonJuego(
                            texto = "Misión Superhéroe",
                            iconoResId = R.drawable.ic_juego_superheroe, 
                            onClick = { navController.navigate("juego_superheroe?hijo=$hijoSeleccionado") }
                        )
                        Spacer(modifier = Modifier.width(24.dp))
                        BotonJuego(
                            texto = "Baile en Familia",
                            iconoResId = R.drawable.ic_bailar,
                            onClick = { navController.navigate("juego_videos") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BotonJuego(
    texto: String,
    iconoResId: Int,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(140.dp),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f)
        ),
        contentPadding = PaddingValues(8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                painter = painterResource(id = iconoResId),
                contentDescription = texto,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = texto,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold
            )
        }
    }
}