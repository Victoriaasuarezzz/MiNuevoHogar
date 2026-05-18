package com.example.trabajofinal

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthViewModel: ViewModel(){
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState
    // val medicos: List<String> = listOf("medico1@gmail.com", "medico@gmail.com")


    init {
        checkAuthStatus()
    }

    fun determinarRolUsuario(email: String){

        db.collection("Medicos").document(email ).get()
            .addOnSuccessListener {document ->
                if(document.exists()){
                    _authState.value = AuthState.Authenticated( "medico")
                }
                else {
                    _authState.value = AuthState.Authenticated("paciente")
                }
            }
            .addOnFailureListener {
                _authState.value = AuthState.Authenticated("paciente")
            }

    }
    fun checkAuthStatus(){
        if(auth.currentUser==null){
            _authState.value = AuthState.Unauthenticated
        }else{
            determinarRolUsuario(auth.currentUser!!.email!!)
        }
    }

    fun signup(email:String, password:String){
        if(email.isEmpty() || password.isEmpty()){
            _authState.value = AuthState.Error("Email o contraseña vacíos")
            return
        }

        _authState.value = AuthState.Loading
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if(task.isSuccessful){
                    determinarRolUsuario(email)
                }else{
                    _authState.value = AuthState.Error("Algo ha fallado al hacer registro")
                }
            }
    }

    fun login(email:String, password:String){
        if(email.isEmpty() || password.isEmpty()){
            _authState.value = AuthState.Error("Email o contraseña vacíos")
            return
        }

        _authState.value = AuthState.Loading
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if(task.isSuccessful){
                    determinarRolUsuario(email)
                }else{
                    _authState.value = AuthState.Error("Algo ha fallado al hacer login")
                }
            }
    }


    fun signout(){
        auth.signOut()
        _authState.value = AuthState.Unauthenticated
    }
}



sealed class AuthState{ //Es como un enum de Java
    data class Authenticated(val rol: String): AuthState()
    object Unauthenticated: AuthState()
    object Loading: AuthState()
    data class Error(val message: String) : AuthState()
}