package com.coppel.rhconecta.dev.business.models;

import java.io.Serializable;
import java.util.List;

public class BenefitsCompaniesResponse extends BenefitsBaseResponse {
    private Data data;

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {

        private ResponseWrapper response;

        /** Devuelve la lista de empresas independientemente de si el servidor
         *  envía response como objeto {Detalle:[...]} o como lista directa. */
        public List<Company> getResponse() {
            if (response == null) return null;
            return response.getDetalle();
        }

        public void setResponse(ResponseWrapper response) {
            this.response = response;
        }
    }

    /** Wrapper para el nuevo formato: response = { "Detalle": [...], "datosCiudad": null } */
    public static class ResponseWrapper {
        @com.google.gson.annotations.SerializedName("Detalle")
        private List<Company> detalle;

        public List<Company> getDetalle() {
            return detalle;
        }

        public void setDetalle(List<Company> detalle) {
            this.detalle = detalle;
        }
    }
    
    public static class Company implements Serializable {
        private int activo;
        private String aplica;
        private int cve;
        @com.google.gson.annotations.SerializedName(value = "desDescripcionapp", alternate = {"des_descripcionapp"})
        private String desDescripcionapp;
        private String descuento;
        private String domicilio;
        private String empresa;
        @com.google.gson.annotations.SerializedName(value = "fechaFin", alternate = {"fecha_fin"})
        private String fechaFin;
        @com.google.gson.annotations.SerializedName(value = "fechaIni", alternate = {"fecha_ini"})
        private String fechaIni;
        @com.google.gson.annotations.SerializedName(value = "idEmpresa", alternate = {"id_empresa"})
        private String idEmpresa;
        private String nota;
        private String requisitos;
        private String ruta;
        private int servicios;
        private String telefono;
        private int vigencia;


        public int getActivo() {
            return activo;
        }

        public void setActivo(int activo) {
            this.activo = activo;
        }

        public String getAplica() {
            return aplica;
        }

        public void setAplica(String aplica) {
            this.aplica = aplica;
        }

        public int getCve() {
            return cve;
        }

        public void setCve(int cve) {
            this.cve = cve;
        }

        public String getDesDescripcionapp() {
            return desDescripcionapp;
        }

        public void setDesDescripcionapp(String desDescripcionapp) {
            this.desDescripcionapp = desDescripcionapp;
        }

        public String getDescuento() {
            return descuento;
        }

        public void setDescuento(String descuento) {
            this.descuento = descuento;
        }

        public String getDomicilio() {
            return domicilio;
        }

        public void setDomicilio(String domicilio) {
            this.domicilio = domicilio;
        }

        public String getEmpresa() {
            return empresa;
        }

        public void setEmpresa(String empresa) {
            this.empresa = empresa;
        }

        public String getFechaFin() {
            return fechaFin;
        }

        public void setFechaFin(String fechaFin) {
            this.fechaFin = fechaFin;
        }

        public String getFechaIni() {
            return fechaIni;
        }

        public void setFechaIni(String fechaIni) {
            this.fechaIni = fechaIni;
        }

        public String getIdEmpresa() {
            return idEmpresa;
        }

        public void setIdEmpresa(String idEmpresa) {
            this.idEmpresa = idEmpresa;
        }

        public String getNota() {
            return nota;
        }

        public void setNota(String nota) {
            this.nota = nota;
        }

        public String getRequisitos() {
            return requisitos;
        }

        public void setRequisitos(String requisitos) {
            this.requisitos = requisitos;
        }

        public String getRuta() {
            return ruta;
        }

        public void setRuta(String ruta) {
            this.ruta = ruta;
        }

        public int getServicios() {
            return servicios;
        }

        public void setServicios(int servicios) {
            this.servicios = servicios;
        }

        public String getTelefono() {
            return telefono;
        }

        public void setTelefono(String telefono) {
            this.telefono = telefono;
        }

        public int getVigencia() {
            return vigencia;
        }

        public void setVigencia(int vigencia) {
            this.vigencia = vigencia;
        }
    }
}
