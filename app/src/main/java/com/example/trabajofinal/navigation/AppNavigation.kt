package com.example.trabajofinal.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.screen.autenticacion.LoginPage
import com.example.trabajofinal.screen.autenticacion.SignUpPage
import com.example.trabajofinal.screen.medico.HomeMedico
import com.example.trabajofinal.screen.medico.HistorialEpdsMedico
import com.example.trabajofinal.screen.medico.InfoMadreMedico
import com.example.trabajofinal.screen.medico.InfoHijosMedico
import com.example.trabajofinal.screen.medico.GraficaEdimburgoScreen
import com.example.trabajofinal.screen.paciente.*

@Composable
fun AppNavigation(authViewModel: AuthViewModel){
    val navController= rememberNavController()
    NavHost(navController = navController, startDestination = "login") {
        composable(route = "login") { LoginPage(navController, authViewModel) }
        composable(route = "signup") { SignUpPage(navController, authViewModel) }
        composable(route = "home_paciente") { HomePaciente(navController, authViewModel) }
        composable(route = "info_paciente") { InfoPaciente(navController, authViewModel) }
        composable(route = "home_medico") { HomeMedico(navController, authViewModel) }
        composable("escala_edimburgo") { EscalaEdimburgoScreen(navController, authViewModel) }
        composable("jugar_contigo") { JugarContigo(navController, authViewModel)}
        composable("ExpresarSentimientoScreen") { ExpresarSentimientoScreen(navController, authViewModel) }


        composable(
            route = "juego_memoria?hijo={hijo}",
            arguments = listOf(navArgument("hijo") { defaultValue = "Hijo"; type = NavType.StringType })
        ) { backStackEntry ->
            val hijo = backStackEntry.arguments?.getString("hijo") ?: "Hijo"
            JuegoMemoriaScreen(navController, authViewModel, hijo)
        }

        composable(
            route = "juego_adivinanza?hijo={hijo}",
            arguments = listOf(navArgument("hijo") { defaultValue = "Hijo"; type = NavType.StringType })
        ) { backStackEntry ->
            val hijo = backStackEntry.arguments?.getString("hijo") ?: "Hijo"
            JuegoAdivinanzasScreen(navController, authViewModel, hijo)
        }

        composable(
            route = "juego_puzzle?hijo={hijo}",
            arguments = listOf(navArgument("hijo") { defaultValue = "Hijo"; type = NavType.StringType })
        ) { backStackEntry ->
            val hijo = backStackEntry.arguments?.getString("hijo") ?: "Hijo"
            JuegoPuzzleScreen(navController, authViewModel, hijo)
        }

        composable(
            route = "juego_laberinto?hijo={hijo}",
            arguments = listOf(navArgument("hijo") { defaultValue = "Hijo"; type = NavType.StringType })
        ) { backStackEntry ->
            val hijo = backStackEntry.arguments?.getString("hijo") ?: "Hijo"
            LaberintoFamiliarScreen(navController, authViewModel)
        }


        composable("expresar_sentimiento") {
            ExpresarSentimientoScreen(navController, authViewModel)
        }

        composable(
            route = "juego_superheroe?hijo={hijo}",
            arguments = listOf(navArgument("hijo") { defaultValue = "Hijo"; type = NavType.StringType })
        ) { backStackEntry ->
            val hijo = backStackEntry.arguments?.getString("hijo") ?: "Hijo"
            JuegoSuperheroeScreen(navController, authViewModel, hijo)
        }


        composable("juego_videos") { BailarFamiliaScreen(navController, authViewModel) }


        composable("medico_historial_epds") { HistorialEpdsMedico(navController, authViewModel) }
        composable("medico_info_madre") { InfoMadreMedico(navController, authViewModel) }
        composable("medico_info_hijos") { InfoHijosMedico(navController, authViewModel) }


        composable(
            route = "grafica_edimburgo?respuestas={respuestas}&email={email}",
            arguments = listOf(
                navArgument("respuestas") { type = NavType.StringType },
                navArgument("email") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val respString = backStackEntry.arguments?.getString("respuestas") ?: ""
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val listaRespuestas = if (respString.isNotEmpty()) respString.split(",").map { it.toInt() } else emptyList()
            GraficaEdimburgoScreen(navController, listaRespuestas, email, authViewModel)
        }
    }
}