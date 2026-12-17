package com.coppel.rhconecta.dev.business.models;

public class HolidayVacationCancelRequest {
    private String absenceId;
    private String des_comentario;
    private String personId;

    public HolidayVacationCancelRequest(String absenceId, String des_comentario, String personId) {
        this.absenceId = absenceId;
        this.des_comentario = des_comentario;
        this.personId = personId;
    }

    public String getAbsenceId() {
        return absenceId;
    }

    public void setAbsenceId(String absenceId) {
        this.absenceId = absenceId;
    }

    public String getDes_comentario() {
        return des_comentario;
    }

    public void setDes_comentario(String des_comentario) {
        this.des_comentario = des_comentario;
    }

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }
}
