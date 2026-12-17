package com.coppel.rhconecta.dev.business.models;

public class TokenSSORequest {
    private String email;
    private String secret;
    private String num_empleado;
    private Integer opcion;
    private Integer so_dispositivo = 1;//se establece 1 para Android
    public TokenSSORequest(){}

    public TokenSSORequest(String email, String secret, String num_empleado,Integer opcion){
        this.email = email;
        this.secret = secret;
        this.num_empleado = num_empleado;
        this.opcion = opcion;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return secret;
    }

    public void setPassword(String secret) {
        this.secret = secret;
    }

    public String getNum_empleado() {
        return num_empleado;
    }

    public void setNum_empleado(String num_empleado) {
        this.num_empleado = num_empleado;
    }

    public Integer getOpcion() {
        return opcion;
    }

    public void setOpcion(Integer opcion) {
        this.opcion = opcion;
    }

    public Integer getSo_dispositivo() {
        return so_dispositivo;
    }

    public void setSo_dispositivo(Integer so_dispositivo) {
        this.so_dispositivo = so_dispositivo;
    }
}
