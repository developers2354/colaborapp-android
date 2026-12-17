package com.coppel.rhconecta.dev.business.models

import java.io.Serializable

class HolidayBonusPeriodResponse : HolidaysBaseResponse() {
    var data: Data? = null

    inner class Data {
        var response: Response? = null
    }

    class Response : Serializable {
        var clv_estado: Int = 0
        var des_mensaje: String? = null
        var fechas_primas: MutableList<PeriodDate?>? = null

        inner class PeriodDate {
            var nom_mes: String? = null
            var fec_diames1: String? = null
            var fec_diames2: String? = null
            var fec_quincena1: String? = null
            var fec_quincena2: String? = null
            var des_periodo: String? = null

            fun toMapDateCalendarList(): MutableList<DateCalendar?> {
                val result: MutableList<DateCalendar?> = ArrayList<DateCalendar?>()
                if (fec_diames1 != null && !fec_diames1!!.isEmpty() && fec_quincena1 != null && !fec_quincena1!!.isEmpty()) {
                    val date = DateCalendar(
                        fec_quincena1!!.substring(0, 2),
                        fec_diames1!!.replace(",", ",\n"),
                        fec_quincena1
                    )
                    result.add(date)
                }
                if (fec_diames2 != null && !fec_diames2!!.isEmpty() && fec_quincena2 != null && !fec_quincena2!!.isEmpty()) {
                    val date2 = DateCalendar(
                        fec_quincena2!!.substring(0, 2),
                        fec_diames2!!.replace(",", ",\n"),
                        fec_quincena2
                    )
                    result.add(date2)
                }
                return result
            }
        }
    }
}