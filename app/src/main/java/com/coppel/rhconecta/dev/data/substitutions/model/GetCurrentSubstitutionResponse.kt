package com.coppel.rhconecta.dev.data.substitutions.model

import com.google.gson.annotations.SerializedName

data class GetCurrentSubstitutionResponse(
    val data: DataContainer? = null,
    val meta: Meta? = null
) {
    data class DataContainer(
        val response: ResponseContainer? = null
    )

    data class ResponseContainer(
        val data: List<SubstitutionItem>? = null,
        val pagination: Pagination? = null
    )

    data class SubstitutionItem(
        val id: Int? = null,
        @SerializedName("numEmpleado")
        val numEmpleado: String? = null,
        @SerializedName("PersonId")
        val PersonId: String? = null,
        @SerializedName("nombrePersona")
        val nombrePersona: String? = null,
        @SerializedName("fechaAlta")
        val fechaAlta: String? = null,
        @SerializedName("fechaFin")
        val fechaFin: String? = null,
        @SerializedName("assignmentIdGerente")
        val assignmentIdGerente: String? = null,
        @SerializedName("personIdGerente")
        val personIdGerente: String? = null,
        val puesto: String? = null,
        val status: Boolean? = null
    )

    data class Pagination(
        val page: Int? = null,
        val size: Int? = null,
        val total: Int? = null,
        val totalPages: Int? = null
    )

    data class Meta(
        val status: String? = null,
        @SerializedName("time_elapsed")
        val timeElapsed: String? = null,
        @SerializedName("id_transaction")
        val idTransaction: String? = null
    )
}
