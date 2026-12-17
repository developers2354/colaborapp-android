package com.coppel.rhconecta.dev.business.models;

public class HolidayBalanceAddRequest {

    private String personId;
    private String personNumber;
    private String assignmentNumber;
    private String planName;
    private String value;
    private String numGerente;
    private int idu_motivo;
    private String des_motivo;
    private String des_otromotivo;

    public HolidayBalanceAddRequest(String personId, String personNumber, String assignmentNumber, String planName,
                                    String value, String numGerente, int idu_motivo, String des_motivo, String des_otromotivo) {
        this.personId = personId;
        this.personNumber = personNumber;
        this.assignmentNumber = assignmentNumber;
        this.planName = planName;
        this.value = value;
        this.numGerente = numGerente;
        this.idu_motivo = idu_motivo;
        this.des_motivo = des_motivo;
        this.des_otromotivo = des_otromotivo;
    }

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    public String getPersonNumber() {
        return personNumber;
    }

    public void setPersonNumber(String personNumber) {
        this.personNumber = personNumber;
    }

    public String getAssignmentNumber() {
        return assignmentNumber;
    }

    public void setAssignmentNumber(String assignmentNumber) {
        this.assignmentNumber = assignmentNumber;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getNumGerente() {
        return numGerente;
    }

    public void setNumGerente(String numGerente) {
        this.numGerente = numGerente;
    }

    public int getIdu_motivo() {
        return idu_motivo;
    }

    public void setIdu_motivo(int idu_motivo) {
        this.idu_motivo = idu_motivo;
    }

    public String getDes_motivo() {
        return des_motivo;
    }

    public void setDes_motivo(String des_motivo) {
        this.des_motivo = des_motivo;
    }

    public String getDes_otromotivo() {
        return des_otromotivo;
    }

    public void setDes_otromotivo(String des_otromotivo) {
        this.des_otromotivo = des_otromotivo;
    }
}
