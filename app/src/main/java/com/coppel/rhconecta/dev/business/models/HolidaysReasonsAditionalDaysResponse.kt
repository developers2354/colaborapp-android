package com.coppel.rhconecta.dev.business.models

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import java.io.Serializable

class HolidaysReasonsAditionalDaysResponse : HolidaysBaseResponse() {
    var data: Data? = null

    class Data : Serializable {
        @SerializedName("response")
        private var rawResponse: JsonElement? = null
        @Transient
        private var normalizedResponse: MutableList<Response?>? = null

        fun getResponse(): MutableList<Response?> {
            if (normalizedResponse == null) {
                normalizedResponse = buildResponse()
            }
            return normalizedResponse ?: mutableListOf()
        }

        fun setResponse(response: JsonElement?) {
            rawResponse = response
            normalizedResponse = null
        }

        fun getMotivos(): MutableList<ReasonAditionaDay> {
            val motivos = mutableListOf<ReasonAditionaDay>()
            for (responseItem in getResponse()) {
                val currentMotivos = responseItem?.motivos ?: continue
                for (motivo in currentMotivos) {
                    if (motivo != null) {
                        motivos.add(motivo)
                    }
                }
            }
            return motivos
        }

        private fun buildResponse(): MutableList<Response?> {
            val normalizedList = mutableListOf<Response?>()
            val normalizedItem = Response()
            normalizedItem.idu_estado = 0
            normalizedItem.motivos = mutableListOf()

            val response = rawResponse ?: run {
                normalizedList.add(normalizedItem)
                return normalizedList
            }

            if (response.isJsonArray) {
                val responseArray = response.asJsonArray
                if (isReasonList(responseArray)) {
                    normalizedItem.motivos = parseReasons(responseArray)
                } else if (responseArray.size() > 0 && responseArray[0].isJsonObject) {
                    val firstItem = responseArray[0].asJsonObject
                    if (firstItem.has("motivos") && firstItem.get("motivos").isJsonArray) {
                        normalizedItem.motivos = parseReasons(firstItem.getAsJsonArray("motivos"))
                    }
                    if (firstItem.has("idu_estado") && !firstItem.get("idu_estado").isJsonNull) {
                        try {
                            normalizedItem.idu_estado = firstItem.get("idu_estado").asInt
                        } catch (_: Exception) {
                        }
                    }
                }
            }

            normalizedList.add(normalizedItem)
            return normalizedList
        }

        private fun isReasonList(responseArray: JsonArray): Boolean {
            if (responseArray.size() == 0 || !responseArray[0].isJsonObject) {
                return false
            }

            val firstItem = responseArray[0].asJsonObject
            return firstItem.has("idu_motivo")
                    || firstItem.has("nom_motivo")
                    || firstItem.has("id")
                    || firstItem.has("nombre")
        }

        private fun parseReasons(reasonsArray: JsonArray): MutableList<ReasonAditionaDay?> {
            val type = object : TypeToken<MutableList<ReasonAditionaDay?>>() {}.type
            return Gson().fromJson(reasonsArray, type) ?: mutableListOf()
        }
    }

    class Response : Serializable {
        var motivos: MutableList<ReasonAditionaDay?>? = null
        var idu_estado: Int = 0
    }
}
