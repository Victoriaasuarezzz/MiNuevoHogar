package com.example.trabajofinal.screen.componentes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperiorJuegos(navController: NavController) {
    TopAppBar(
        title = { Text(text = "Jugar Contigo", fontWeight = FontWeight.Bold) },
        navigationIcon = {
            IconButton(onClick = { 
                navController.navigate("jugar_contigo") {
                    popUpTo("jugar_contigo") {
                        inclusive = true
                    }
                }
            }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver al menú de juegos")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    )
}
