package com.coppel.rhconecta.dev.data.substitutions.model

data class SaveSubstitutionRequest(
    val numEmpleado: String,
    val personId: String,
    val nombrePersona: String,
    val fechaAlta: String,
    val fechaFin: String,
    val assignmentIdGerente: String,
    val personIdGerente: String,
    val puesto: String
)
