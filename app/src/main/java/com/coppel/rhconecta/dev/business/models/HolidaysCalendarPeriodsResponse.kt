package com.coppel.rhconecta.dev.business.models

import java.io.Serializable

class HolidaysCalendarPeriodsResponse : HolidaysBaseResponse() {
    var data: Data? = null

    class Data : Serializable {
        var response: Response? = null
    }

    class Response : Serializable {
        var periodos: MutableList<HolidayPeriod?>? = null
        var empleados: MutableList<ColaboratorHoliday?>? = null
        var clv_mensaje: Int = 0
        var des_mensaje: String? = null
        var des_marca: String? = null
        var des_nota: String? = null
    }
}
