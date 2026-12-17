package com.coppel.rhconecta.dev.business.models;

public class CoppelServicesLettersSignatureRequest {

    private String num_empleado;
    private Integer tipo_carta;

    public String getNum_empleado() {
        return num_empleado;
    }

    public void setNum_empleado(String num_empleado) {
        this.num_empleado = num_empleado;
    }

    public Integer getTipo_carta() {
        return tipo_carta;
    }

    public void setTipo_carta(Integer tipo_carta) {
        this.tipo_carta = tipo_carta;
    }
}
