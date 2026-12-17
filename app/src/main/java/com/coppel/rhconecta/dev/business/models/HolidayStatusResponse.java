package com.coppel.rhconecta.dev.business.models;

/**
 * Base response class for holiday status operations.
 * Contains the shared Data/Response structure with clv_estado and des_mensaje.
 * Subclassed by {@link HolidayChangeStatusResponse} and {@link HolidaySendAditionalDaysResponse}.
 */
public abstract class HolidayStatusResponse extends HolidaysBaseResponse {

    private Data data;

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {
        private Response response;

        public Response getResponse() {
            return response;
        }

        public void setResponse(Response response) {
            this.response = response;
        }
    }

    public class Response {
        private int clv_estado;
        private String des_mensaje;

        public int getClv_estado() {
            return clv_estado;
        }

        public void setClv_estado(int clv_estado) {
            this.clv_estado = clv_estado;
        }

        public String getDes_mensaje() {
            return des_mensaje;
        }

        public void setDes_mensaje(String des_mensaje) {
            this.des_mensaje = des_mensaje;
        }
    }
}
