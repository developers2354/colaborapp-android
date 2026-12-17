package com.coppel.rhconecta.dev.business.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class Section implements Serializable {

    // Nuevo BIZ: campo "id"
    // Legacy: campo "idu_seccion"
    @SerializedName(value = "id", alternate = {"idu_seccion"})
    private int id;

    // Nuevo BIZ: campo "nombre"
    // Legacy: campo "seccion_nombre"
    @SerializedName(value = "nombre", alternate = {"seccion_nombre", "seccion"})
    private String nombre;

    // Nuevo BIZ: campo "icono"
    @SerializedName("icono")
    private String icono;

    // Nuevo BIZ: campo "orden"
    @SerializedName("orden")
    private int orden;

    // Nuevo BIZ: campo "activo"
    @SerializedName("activo")
    private boolean activo;

    // Legacy: subsecciones (ya no existe en el nuevo BIZ)
    @SerializedName("subseccion")
    private List<SubSection> subseccion;

    // --- Getters y Setters ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /** @deprecated Usar {@link #getId()} */
    @Deprecated
    public int getIdu_seccion() {
        return id;
    }

    /** @deprecated Usar {@link #setId(int)} */
    @Deprecated
    public void setIdu_seccion(int idu_seccion) {
        this.id = idu_seccion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** @deprecated Usar {@link #getNombre()} */
    @Deprecated
    public String getSeccion_nombre() {
        return nombre;
    }

    /** @deprecated Usar {@link #setNombre(String)} */
    @Deprecated
    public void setSeccion_nombre(String seccion_nombre) {
        this.nombre = seccion_nombre;
    }

    /** @deprecated Usar {@link #getNombre()} */
    @Deprecated
    public String getSeccion() {
        return nombre;
    }

    /** @deprecated Usar {@link #setNombre(String)} */
    @Deprecated
    public void setSeccion(String seccion) {
        this.nombre = seccion;
    }

    public String getIcono() {
        return icono;
    }

    public void setIcono(String icono) {
        this.icono = icono;
    }

    public int getOrden() {
        return orden;
    }

    public void setOrden(int orden) {
        this.orden = orden;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    /** @deprecated El nuevo BIZ no retorna subsecciones */
    @Deprecated
    public List<SubSection> getSubseccion() {
        return subseccion;
    }

    /** @deprecated El nuevo BIZ no retorna subsecciones */
    @Deprecated
    public void setSubseccion(List<SubSection> subseccion) {
        this.subseccion = subseccion;
    }
}
