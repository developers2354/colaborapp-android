package com.coppel.rhconecta.dev.business.models;

/**
 * Shared response payload used by multiple Holiday API responses.
 * Contains the common status/message fields returned by the holiday endpoints.
 */
public class HolidayResponse {

    private int clv_estado;
    private String des_mensaje;
    private String des_otromensaje;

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

    public String getDes_otromensaje() {
        return des_otromensaje;
    }

    public void setDes_otromensaje(String des_otromensaje) {
        this.des_otromensaje = des_otromensaje;
    }
}
