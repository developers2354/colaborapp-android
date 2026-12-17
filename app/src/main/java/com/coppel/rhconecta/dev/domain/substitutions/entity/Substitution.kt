package com.coppel.rhconecta.dev.domain.substitutions.entity

data class Substitution(
    val numEmpleado: String,
    val PersonId: String,
    val nombrePersona: String,
    val fechaAlta: String,
    val fechaFin: String,
    val assignmentIdGerente: String,
    val personIdGerente: String,
    val puesto: String
)
