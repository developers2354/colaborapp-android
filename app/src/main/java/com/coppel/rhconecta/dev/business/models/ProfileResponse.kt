package com.coppel.rhconecta.dev.business.models

import java.io.Serializable

class ProfileResponse : CoppelGeneralParameterResponse(), Serializable {
    var data: Data? = null

    class Data : Serializable {
        var response: Array<Response?>? = null
    }

    class Response : Serializable {
        var antiguedad: String? = null
        var centro: String? = null
        var ciudad: Int = 0
        var colaborador: String? = null
        var curp: String? = null
        var empresa: Int = 0
        var erh: Int = 0
        var esBaja: Int = 0
        var esGte: Int = 0
        var esSuplente: Int = 0
        var suplente: Int = 0
        var estado: Int = 0
        var fechaIngreso: String? = null
        var gte: Int = 0
        var nombre: String? = null
        var nombreCentro: String? = null
        var nombreCiudad: String? = null
        var nombreColaborador: String? = null
        var nombreEmpresa: String? = null
        var nombreErh: String? = null
        var nombreGte: String? = null
        var nombrePuesto: String? = null
        var nombreRegion: String? = null
        var nombreSeccion: String? = null
        var nss: String? = null
        var puesto: String? = null
        var region: Int = 0
        var rfc: String? = null
        var seccion: Int = 0

        var apellidom: String? = null
        var apellidop: String? = null

        // Kotlin generará getApellidoM() automáticamente si la propiedad se llama apellidoM
        // Pero como en tu Java la variable era 'apellidom' y el getter era 'getApellidoM',
        // usamos @get:JvmName para que Java no note el cambio.

        @get:JvmName("getApellidoM")
        @set:JvmName("setApellidoM")
        var apellidoM: String?
            get() = apellidom
            set(value) { apellidom = value }

        @get:JvmName("getApellidoP")
        @set:JvmName("setApellidoP")
        var apellidoP: String?
            get() = apellidop
            set(value) { apellidop = value }

        var tipoNomina: Int = 0
        var tipoNominaDescripcion: String = "-"
        var esFilial: Int = 0
        var correo: String? = null
        var fechaNacimiento: String? = null
        var fotoPerfil: String? = null
        var idEstado: String? = null
        var sexo: String? = null
        var errorCode: String? = null
        var userMessage: String? = null
        var seccionesApp: List<Section>? = null
        var token: String? = null
    }
}