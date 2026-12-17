package com.coppel.rhconecta.dev.data.substitutions.model

data class ModifySubstitutionResponse(
    val data: DataContainer? = null,
    val meta: Meta? = null
) {
    data class DataContainer(
        val response: ResponseContainer? = null
    )

    data class ResponseContainer(
        val status: String? = null,
        val message: String? = null,
        val data: PayloadData? = null
    )

    data class PayloadData(
        val id: Int? = null,
        val updated: UpdatedData? = null
    )

    data class UpdatedData(
        val fecha_fin: String? = null,
        val status: Boolean? = null
    )

    data class Meta(
        val status: String? = null
    )
}
