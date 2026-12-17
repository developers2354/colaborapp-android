package com.coppel.rhconecta.dev.business.models

class VoucherPTUResponse : CoppelGeneralParameterResponse() {
    var data: Data? = null

    inner class Data {
        var response: Response? = null
    }

    inner class Response {
        var datosutilidades: DatosUtilidades? = null
        var datosutilidades2: Array<DatosUtilidades2?>? = null
        var errorCode: String? = null
        var userMessage: String? = null
    }

    inner class DatosUtilidades {
        var apellidomaterno: String? = null
        var apellidopaterno: String? = null
        var centro: Int = 0
        var curp: String? = null
        var descripcioncentro: String? = null
        var descripcionciudad: String? = null
        var descripcionempresa: String? = null
        var descripcionpuesto: String? = null
        var descripcionrutapago: String? = null
        var diastrabajados: Int = 0
        var empresa: Int = 0
        var fechaalta: String? = null
        var fechabaja: String? = null
        var fechafinal: String? = null
        var fechainicio: String? = null
        var fechanomina: String? = null
        var importedespensa: Int = 0
        var importeseguro: Int = 0
        var nombre: String? = null
        var numemp: Int = 0
        var numeroafiliacion: String? = null
        var numerociudad: Int = 0
        var numeropuesto: Int = 0
        var numeroseguros: Int = 0
        var rfc: String? = null
        var rutapago: Int = 0
        var sueldomensual: Int = 0
        var tarjetabanco: String? = null
        var tarjetadespensa: String? = null
        var totalapagar: String? = null
        var totalegresos: String? = null
        var totalingresos: String? = null
        var totalapagar2: String? = null
        var totalegresos2: String? = null
        var totalingresos2: String? = null
    }

    inner class DatosUtilidades2 {
        var bloque: Int = 0
        var descripcionmovimiento: String? = null
        var empresa: Int = 0
        var fechanomina: String? = null
        var importe: String? = null
        var importe2: String? = null
        var numemp: Int = 0
        var orden: Int = 0
        var percepciondeduccion: String? = null
        var tipomovimiento: Int = 0
    }
}