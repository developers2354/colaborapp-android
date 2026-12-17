package com.coppel.rhconecta.dev.business.models

import java.io.Serializable

class HolidaysValidationAditionalDaysResponse : HolidaysBaseResponse() {
    var data: Data? = null

    class Data : Serializable {
        var response: Response? = null
    }

    class Response : Serializable {
        var nun_diasadicionales: Int = 0
        var des_mensaje: String? = null
    }
}