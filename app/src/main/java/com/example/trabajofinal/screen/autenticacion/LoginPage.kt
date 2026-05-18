package com.example.trabajofinal.screen.autenticacion

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.trabajofinal.AuthState
import com.example.trabajofinal.AuthViewModel
import com.example.trabajofinal.R

@Composable
fun LoginPage(navController: NavController, authViewModel: AuthViewModel){
    var email by remember{ mutableStateOf(value="") }
    var password by remember{mutableStateOf(value="")}
    val authState=authViewModel.authState.observeAsState()
    val context=LocalContext.current

    LaunchedEffect(authState.value) {
        when(val state = authState.value){
            is AuthState.Authenticated -> {
                if (state.rol=="medico"){
                    navController.navigate("home_medico")
                } else{
                    navController.navigate("home_paciente")
                }
            }
            is AuthState.Error -> Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
            else -> Unit
        }
    }

    Column(
        modifier= Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement= Arrangement.Center,
        horizontalAlignment= Alignment.CenterHorizontally
    ){

        Image(
            painter = painterResource(id = R.drawable.logo_hogar),
            contentDescription = "Logo Mi Nuevo Hogar",
            modifier = Modifier
                .size(200.dp)
                .padding(bottom = 16.dp),
            contentScale = ContentScale.Fit
        )

        Text(
            text = "Bienvenido",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Text(
            text = "Inicia sesión para continuar",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 32.dp)
        )


        OutlinedTextField(
            value= email,
            onValueChange = {email=it},
            label={Text(text="Correo electrónico")},
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(Modifier.height(16.dp))
        

        OutlinedTextField(
            value= password,
            onValueChange = {password=it},
            label={Text(text="Contraseña")},
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true
        )

        Spacer(Modifier.height(24.dp))


        Button(
            onClick = { authViewModel.login(email, password) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = authState.value != AuthState.Loading
        ) {
            if (authState.value == AuthState.Loading) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
            } else {
                Text(text = "Entrar", fontSize = 18.sp)
            }
        }

        Spacer(Modifier.height(16.dp))

        // TEXTO REGISTRO
        TextButton(onClick={navController.navigate(route="signup")}) {
            Text(text="¿No tienes cuenta? Regístrate aquí", fontWeight = FontWeight.SemiBold)
        }
    }
}
