package com.coppel.rhconecta.dev.data.substitutions.model

import com.google.gson.JsonElement

data class SearchSubstitutionWorkersResponse(
    val data: Data? = null,
    val meta: Meta? = null
) {
    data class Data(
        val response: Response? = null
    )

    data class Response(
        val clv_mensaje: String? = null,
        val empleados: List<Employee>? = emptyList(),
        val des_mensaje: String? = null
    )

    data class Employee(
        val num_centro: JsonElement? = null,
        val num_empleado: String? = null,
        val nom_empleado: String? = null,
        val puesto: String? = null,
        val PersonId: String? = null
    )

    data class Meta(
        val status: String? = null
    )
}
