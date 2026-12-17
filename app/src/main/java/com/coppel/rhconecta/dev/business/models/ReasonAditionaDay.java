package com.coppel.rhconecta.dev.business.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class ReasonAditionaDay implements Serializable {

    @SerializedName(value = "idu_motivo", alternate = {"id"})
    private int idu_motivo;
    @SerializedName(value = "nom_motivo", alternate = {"nombre"})
    private String nom_motivo;

    private boolean isSelected;


    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public int getIdu_motivo() {
        return idu_motivo;
    }

    public void setIdu_motivo(int idu_motivo) {
        this.idu_motivo = idu_motivo;
    }

    public String getNom_motivo() {
        return nom_motivo;
    }

    public void setNom_motivo(String nom_motivo) {
        this.nom_motivo = nom_motivo;
    }
}
