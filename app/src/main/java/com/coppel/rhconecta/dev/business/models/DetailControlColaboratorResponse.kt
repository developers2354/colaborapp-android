package com.coppel.rhconecta.dev.business.models

import java.io.Serializable

class DetailControlColaboratorResponse : ExpensesTravelBaseResponse() {
    var data: Data? = null

    class Data : Serializable {
        var response: Response? = null
    }

    class Response : Serializable {
        var gastoAutorizado: MutableList<DetailRequest?>? = null
        var gastoComprobado: MutableList<DetailRequest?>? = null
        var faltante: MutableList<DetailRequest?>? = null
        var devoluciones: MutableList<Devolution?>? = null
        var saldoTotal: MutableList<Balance?>? = null
        var motivoViaje: MutableList<ReasonTravel?>? = null
        var itinerario: MutableList<Itinerary?>? = null
        var viajerosAdicionales: MutableList<AditionalTraveller?>? = null
        var tipoHospedaje: MutableList<Acomodation?>? = null
        var observaciones: MutableList<Observation?>? = null

        var motivoRechazo: MutableList<MotivoRechazo?>? = null

        var fotoPerfil: MutableList<FotoPerfil?>? = null

        var itinerarioMulticiudad: MutableList<ItinerayMulti?>? = null

        var estado: Int = 0
        var mensaje: String? = null
    }

    class Balance : Serializable {
        var saldo_total: String? = null
    }
}