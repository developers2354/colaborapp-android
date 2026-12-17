package com.coppel.rhconecta.dev.domain.substitutions.entity

data class CurrentSubstitution(
    val id: Int,
    val employeeNumber: String,
    val PersonId: String,
    val employeeName: String,
    val startDate: String,
    val endDate: String,
    val managerAssignmentId: String,
    val managerPersonId: String,
    val position: String,
    val status: Boolean
)
