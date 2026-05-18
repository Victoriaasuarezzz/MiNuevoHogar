package com.example.trabajofinal.modelo

import java.util.Date

class Paciente {data class  paciente(val nombre:String="", val apellidos:String="",
                                     val telefono:String="", val sexo:String="No especificado",
                                     val fechaNacimiento: Date?= null)}