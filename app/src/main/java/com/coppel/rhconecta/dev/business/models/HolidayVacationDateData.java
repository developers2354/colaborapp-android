package com.coppel.rhconecta.dev.business.models;

import java.io.Serializable;

public class HolidayVacationDateData implements Serializable {

    private String date;
    private double duration;
    private String tipo;
    private String turno;

    public HolidayVacationDateData(String date, double duration, String tipo, String turno) {
        this.date = date;
        this.duration = duration;
        this.tipo = tipo;
        this.turno = turno;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getDuration() {
        return duration;
    }

    public void setDuration(double duration) {
        this.duration = duration;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }
}
