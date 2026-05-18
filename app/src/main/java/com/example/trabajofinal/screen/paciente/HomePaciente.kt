package com.example.trabajofinal.screen.paciente

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.trabajofinal.AuthState
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.R
import com.example.trabajofinal.screen.componentes.BarraSupPac
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.trabajofinal.screen.medico.ButtonIcon

@Composable
fun HomePaciente(navController: NavHostController, authViewModel: AuthViewModel) {


    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondohomepaciente),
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
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // TUS BOTONES ACTUALES
                ButtonIcon(
                    text = stringResource(R.string.hp_personal_info),
                    iconResId = R.drawable.ic_user,
                    onClick = { navController.navigate("info_paciente") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )

                ButtonIcon(
                    text = "Escala Edimburgo",
                    iconResId = R.drawable.ic_escala,
                    onClick = { navController.navigate("escala_edimburgo") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )

                ButtonIcon(
                    text = "Jugar Contigo",
                    iconResId = R.drawable.ic_juego,
                    onClick = { navController.navigate("jugar_contigo") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )

                Spacer(Modifier.height(16.dp))


                ButtonIcon(
                    text = "¿Cómo te sientes hoy?",
                    iconResId = R.drawable.ic_ia_sentimiento, // Asegúrate de tener un icono o usa ic_user temporalmente
                    onClick = { navController.navigate("expresar_sentimiento") },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )
            }
        }
    }
}