package com.coppel.rhconecta.dev.business.models

import java.io.Serializable

open class HolidayBonusResponse : HolidaysBaseResponse() {
    var data: Data? = null

    inner class Data {
        var response: Response? = null
    }

    class Response : Serializable {
        var fec_primavacacional: String? = null
        var fec_diaprimavacacional: String? = null
        var clv_estado: Int = 0
        var des_mensaje: String? = null
    }
}