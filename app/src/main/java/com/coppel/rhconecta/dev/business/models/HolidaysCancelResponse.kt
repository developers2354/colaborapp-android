package com.coppel.rhconecta.dev.business.models

import java.io.Serializable

class HolidaysCancelResponse : HolidaysBaseResponse() {
    var data: Data? = null

    class Data : Serializable {
        var response: MutableList<Response?>? = null
    }

    class Response : Serializable {
        var clv_estado: Int = 0
        var des_mensaje: String? = null
    }
}