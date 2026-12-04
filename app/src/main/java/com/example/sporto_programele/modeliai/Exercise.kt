package com.example.sporto_programele.modeliai
data class Exercise(
    val pavadinimas: String,
    val svoris: Int,
    val pakartojimai: Int,
    val serijos: Int,
    val apimtis: Int,
    val atliktas: Boolean = false
)

