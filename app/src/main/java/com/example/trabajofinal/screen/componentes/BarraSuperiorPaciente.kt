package com.example.trabajofinal.screen.componentes

import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.example.trabajofinal.AuthState
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.R


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSupPac(
    autenticador: AuthViewModel, 
    navegador: NavController,
    showBackButton: Boolean = false
){
    var muestraMenu by remember { mutableStateOf(false) }
    TopAppBar(
        colors = topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        title = {
            Text(stringResource(id = R.string.app_name))
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = { navegador.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Volver",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = { goHome(autenticador, navegador) }) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Home",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            IconButton(onClick = { muestraMenu = !muestraMenu }) {
                Icon(Icons.Default.MoreVert,
                    contentDescription = "Otras Opciones",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            DropdownMenu(
                expanded = muestraMenu,
                onDismissRequest = { muestraMenu = false },
                modifier=Modifier.background(MaterialTheme.colorScheme.primaryContainer)

            ) {
                DropdownMenuItem(
                    text = { Text(stringResource( R.string.cerrar_sesion),
                        color=MaterialTheme.colorScheme.onPrimaryContainer) },
                    onClick = { 
                        muestraMenu = false 
                        autenticador.signout() 
                        navegador.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )

            }
        }
    )

}

fun goHome(autenticador: AuthViewModel, navegador: NavController){
    val state = autenticador.authState.value
    if (state is AuthState.Authenticated) {
        val destino = if (state.rol == "medico") "home_medico" else "home_paciente"
        if (navegador.currentBackStackEntry?.destination?.route != destino) {
            navegador.navigate(destino) {
                popUpTo(destino) { inclusive = true }
            }
        }
    }
}
