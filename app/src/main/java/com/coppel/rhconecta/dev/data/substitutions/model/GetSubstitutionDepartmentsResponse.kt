package com.coppel.rhconecta.dev.data.substitutions.model

data class GetSubstitutionDepartmentsResponse(
    val data: Data? = null,
    val meta: Meta? = null
) {
    data class Data(
        val response: Response? = null
    )

    data class Response(
        val centros: List<Department>? = emptyList(),
        val clv_mensaje: String? = null,
        val des_mensaje: String? = null
    )

    data class Department(
        val nom_centro: String? = null,
        val num_centro: String? = null
    )

    data class Meta(
        val status: String? = null
    )
}
