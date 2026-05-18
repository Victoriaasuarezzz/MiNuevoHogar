package com.example.trabajofinal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trabajofinal.modelo.Paciente
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PacienteViewModel : ViewModel() {

    private val autenticacion: FirebaseAuth = FirebaseAuth.getInstance()
    private val basedatos: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val datospaciente = MutableStateFlow<Paciente?>(null)
    val patientData: StateFlow<Paciente?> = datospaciente
    private val _saveStatus = MutableStateFlow<SaveStatus>(SaveStatus.Idle)
    val saveStatus: StateFlow<SaveStatus> = _saveStatus


    fun descargaDatosPaciente() {

        val email = autenticacion.currentUser?.email

        viewModelScope.launch {
            basedatos.collection("Pacientes").document(email!!).get()
                .addOnSuccessListener { document ->
                    datospaciente.value = document.toObject(Paciente::class.java)
                }
                .addOnFailureListener {
                    datospaciente.value=Paciente()
                }
        }
    }

    fun subeDatosPaciente(pac: Paciente) {


    }
}
sealed class SaveStatus {
    object Idle : SaveStatus()
    object Loading : SaveStatus()
    object Success : SaveStatus()
    data class Error(val message: String) : SaveStatus()
}