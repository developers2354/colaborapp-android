package com.coppel.rhconecta.dev.business.models

class GuardarAbonoResponse : WithDrawSavingBaseResponse() {
    var data: Data? = null

    inner class Data {
        var response: Response? = null
    }

    inner class Response {
        var clv_clave: Int = 0
        var clv_folio: String? = null
        var des_mensaje: String? = null
        var fec_captura: String? = null
        var hrs_captura: String? = null
    }
}