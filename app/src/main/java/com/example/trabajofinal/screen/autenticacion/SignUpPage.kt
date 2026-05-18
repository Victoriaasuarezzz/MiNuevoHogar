package com.example.trabajofinal.screen.autenticacion

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.trabajofinal.AuthState
import com.example.trabajofinal.AuthViewModel


@Composable
fun SignUpPage(navController: NavController, authViewModel: AuthViewModel){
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
            is AuthState.Error ->Toast.makeText(context,(authState.value as AuthState.Error).message,
                Toast.LENGTH_SHORT).show()
            else -> Unit
        }
    }

    Column(
        modifier= Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment= Alignment.CenterHorizontally
    ){

        Icon(
            imageVector= Icons.Filled.Lock,
            contentDescription="Icon SignUp",
            modifier= Modifier.height(60.dp),
            tint= MaterialTheme.colorScheme.primary
        )

        Text(text="SignUp Page", fontSize=32.sp)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value= email,
            onValueChange = {email=it},
            label={Text(text="Email")}
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value= password,
            onValueChange = {password=it},
            label={Text(text="Contraseña")}
        )

        Spacer(Modifier.height(16.dp))
        Button(onClick={authViewModel.signup(email,password)}){Text(text="SignUp")}
        Spacer(Modifier.height(height = 8.dp))
        //TEXTO CLICABLE
        TextButton(onClick={navController.navigate(route="login")})
        {Text(text="Ya tienes una cuenta, Login")}
    }
}