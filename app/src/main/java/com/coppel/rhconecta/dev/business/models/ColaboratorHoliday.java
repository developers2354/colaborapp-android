package com.coppel.rhconecta.dev.business.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class ColaboratorHoliday implements Serializable {

    @SerializedName(value = "nom_empleado", alternate = {"displayName"})
    private String nom_empleado;
    @SerializedName(value = "fotoperfil", alternate = {"photo"})
    private String fotoperfil;
    @SerializedName(value = "num_empleado", alternate = {"workerNumber"})
    private String num_empleado;
    @SerializedName(value = "personId", alternate = {"person_id"})
    private String personId;
    @SerializedName(value = "assignmentId", alternate = {"assignment_id"})
    private String assignmentId;
    @SerializedName(value = "assignmentNumber", alternate = {"assignment_number"})
    private String assignmentNumber;
    @SerializedName(value = "legalEntityId", alternate = {"legal_entity_id"})
    private String legalEntityId;
    @SerializedName(value = "color", alternate = {"colorAlerta"})
    private String color;
    private String colorletra;
    private String nom_estatus;
    private long num_centro;
    private boolean hasSplice;

    public ColaboratorHoliday(String nom_empleado, String fotoperfil, String num_empleado, long num_centro, boolean hasSplice) {
        this.nom_empleado = nom_empleado;
        this.fotoperfil = fotoperfil;
        this.num_empleado = num_empleado;
        this.num_centro = num_centro;
        this.hasSplice = hasSplice;
    }

    public ColaboratorHoliday(String nom_empleado, String fotoperfil, String num_empleado) {
        this.nom_empleado = nom_empleado;
        this.fotoperfil = fotoperfil;
        this.num_empleado = num_empleado;
    }

    public ColaboratorHoliday(String nom_empleado, String fotoperfil, String num_empleado,
                              String personId, String assignmentId, String legalEntityId) {
        this.nom_empleado = nom_empleado;
        this.fotoperfil = fotoperfil;
        this.num_empleado = num_empleado;
        this.personId = personId;
        this.assignmentId = assignmentId;
        this.legalEntityId = legalEntityId;
    }

    public String getNom_empleado() {
        return nom_empleado;
    }

    public void setNom_empleado(String nom_empleado) {
        this.nom_empleado = nom_empleado;
    }

    public String getFotoperfil() {
        return fotoperfil;
    }

    public void setFotoperfil(String fotoperfil) {
        this.fotoperfil = fotoperfil;
    }

    public String getNum_empleado() {
        return num_empleado;
    }

    public void setNum_empleado(String num_empleado) {
        this.num_empleado = num_empleado;
    }

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    public String getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(String assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getAssignmentNumber() {
        return assignmentNumber;
    }

    public void setAssignmentNumber(String assignmentNumber) {
        this.assignmentNumber = assignmentNumber;
    }

    public String getLegalEntityId() {
        return legalEntityId;
    }

    public void setLegalEntityId(String legalEntityId) {
        this.legalEntityId = legalEntityId;
    }

    public long getNum_centro() {
        return num_centro;
    }

    public void setNum_centro(long num_centro) {
        this.num_centro = num_centro;
    }


    public boolean isHasSplice() {
        return hasSplice;
    }

    public void setHasSplice(boolean hasSplice) {
        this.hasSplice = hasSplice;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getColorletra() {
        return colorletra;
    }

    public void setColorletra(String colorletra) {
        this.colorletra = colorletra;
    }

    public String getNom_estatus() {
        return nom_estatus;
    }

    public void setNom_estatus(String nom_estatus) {
        this.nom_estatus = nom_estatus;
    }
}
