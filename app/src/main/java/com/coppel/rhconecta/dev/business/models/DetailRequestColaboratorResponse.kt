package com.coppel.rhconecta.dev.business.models

import java.io.Serializable

class DetailRequestColaboratorResponse : ExpensesTravelBaseResponse() {
    var data: Data? = null

    class Data : Serializable {
        var response: Response? = null
    }

    class Response : Serializable {
        var verDetallesSolicitud: MutableList<DetailRequest?>? = null
        var verDetallesComplemento: MutableList<DetailRequest?>? = null
        var motivoViaje: MutableList<ReasonTravel?>? = null
        var itinerario: MutableList<Itinerary?>? = null
        var itinerarioMulticiudad: MutableList<ItinerayMulti?>? = null
        var viajerosAdicionales: MutableList<AditionalTraveller?>? = null
        var tipoHospedaje: MutableList<Acomodation?>? = null
        var observaciones: MutableList<Observation?>? = null
        var fotoPerfil: MutableList<FotoPerfil?>? = null

        var motivoRechazo: MutableList<MotivoRechazo?>? = null

        var estado: Int = 0
        var mensaje: String? = null

        var isGteRol: Boolean = false
    }
}