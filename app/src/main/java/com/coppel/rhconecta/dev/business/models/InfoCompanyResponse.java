package com.coppel.rhconecta.dev.business.models;

import java.io.Serializable;

public class InfoCompanyResponse implements Serializable {
    private String iempresa;
    private String irequisitos;
    private String idescuento;
    private String inota;
    private String itelefono;
    private int iopcDescApp;
    private int inumDuraciondescuento;

    public String getEmpresa() {
        return iempresa;
    }

    public void setEmpresa(String iempresa) {
        this.iempresa = iempresa;
    }

    public String getRequisitos() {
        return irequisitos;
    }

    public void setRequisitos(String irequisitos) {
        this.irequisitos = irequisitos;
    }

    public String getDescuento() {
        return idescuento;
    }

    public void setDescuento(String idescuento) {
        this.idescuento = idescuento;
    }

    public String getNota() {
        return inota;
    }

    public void setNota(String inota) {
        this.inota = inota;
    }

    public String getTelefono() {
        return itelefono;
    }

    public void setTelefono(String itelefono) {
        this.itelefono = itelefono;
    }

    public int getIopcDescApp() {
        return iopcDescApp;
    }

    public void setIopcDescApp(int iopcDescApp) {
        this.iopcDescApp = iopcDescApp;
    }

    public int getInumDuraciondescuento() {
        return inumDuraciondescuento;
    }

    public void setInumDuraciondescuento(int inumDuraciondescuento) {
        this.inumDuraciondescuento = inumDuraciondescuento;
    }
}
