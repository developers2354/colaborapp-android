package com.coppel.rhconecta.dev.business.models

import java.io.Serializable

class HolidaysPeriodsResponse : HolidaysBaseResponse() {
    var data: Data? = null

    class Data : Serializable {
        var response: Response? = null
    }

    class Response : Serializable {
        var num_totalvacaciones: Double = 0.0
            private set
        var num_diasvacaciones: Double = 0.0
            private set
        var num_diasporautorizar: Double = 0.0
            private set
        var num_diasautorizados: Double = 0.0
            private set
        var num_diasagendados: Double = 0.0
            private set
        var num_decision: Double = 0.0
            private set
        var num_decisionanterior: Double = 0.0
            private set
        var num_adicionales: Double = 0.0
            private set
        var num_adicionalesagregadas: Double = 0.0
            private set
        var num_diasdirectivos: Double = 0.0
            private set
        var employeeCategory: Boolean = false
            private set

        var clv_mediodia: Int = 0
        var fec_primavacacional: String? = null
        var periodos: MutableList<HolidayPeriod?>? = null
        var detalle: MutableList<HolidayPeriod?>? = null
        var empalmes: MutableList<HolidayPeriod?>? = null
        var clv_mensaje: Int = 0
        var des_mensaje: String? = null
        var des_marca: String? = null
        var des_config: String? = null

        var des_nota: String? = null


        fun setNum_totalvacaciones(num_totalvacaciones: Int) {
            this.num_totalvacaciones = num_totalvacaciones.toDouble()
        }

        fun setNum_diasvacaciones(num_diasvacaciones: Int) {
            this.num_diasvacaciones = num_diasvacaciones.toDouble()
        }

        fun setNum_diasporautorizar(num_diasporautorizar: Int) {
            this.num_diasporautorizar = num_diasporautorizar.toDouble()
        }

        fun setNum_diasautorizados(num_diasautorizados: Int) {
            this.num_diasautorizados = num_diasautorizados.toDouble()
        }

        fun setNum_diasagendados(num_diasagendados: Int) {
            this.num_diasagendados = num_diasagendados.toDouble()
        }

        fun setNum_decision(num_decision: Int) {
            this.num_decision = num_decision.toDouble()
        }

        fun setNum_decisionanterior(num_decisionanterior: Int) {
            this.num_decisionanterior = num_decisionanterior.toDouble()
        }

        fun setNum_adicionales(num_adicionales: Int) {
            this.num_adicionales = num_adicionales.toDouble()
        }

        fun setNum_adicionalesagregadas(num_adicionalesagregadas: Int) {
            this.num_adicionalesagregadas = num_adicionalesagregadas.toDouble()
        }

        fun setNum_totalvacaciones(num_totalvacaciones: Double) {
            this.num_totalvacaciones = num_totalvacaciones
        }

        fun setNum_diasvacaciones(num_diasvacaciones: Double) {
            this.num_diasvacaciones = num_diasvacaciones
        }

        fun setNum_diasporautorizar(num_diasporautorizar: Double) {
            this.num_diasporautorizar = num_diasporautorizar
        }

        fun setNum_diasautorizados(num_diasautorizados: Double) {
            this.num_diasautorizados = num_diasautorizados
        }

        fun setNum_diasagendados(num_diasagendados: Double) {
            this.num_diasagendados = num_diasagendados
        }

        fun setNum_decision(num_decision: Double) {
            this.num_decision = num_decision
        }

        fun setNum_decisionanterior(num_decisionanterior: Double) {
            this.num_decisionanterior = num_decisionanterior
        }

        fun setNum_adicionales(num_adicionales: Double) {
            this.num_adicionales = num_adicionales
        }

        fun setNum_adicionalesagregadas(num_adicionalesagregadas: Double) {
            this.num_adicionalesagregadas = num_adicionalesagregadas
        }

        fun setNum_diasdirectivos(num_diasdirectivos: Int) {
            this.num_diasdirectivos = num_diasdirectivos.toDouble()
        }

        fun setNum_diasdirectivos(num_diasdirectivos: Double) {
            this.num_diasdirectivos = num_diasdirectivos
        }

    }
}
