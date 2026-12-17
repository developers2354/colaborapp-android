package com.coppel.rhconecta.dev.business.models;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class BenefitsAdvertisingResponse extends BenefitsBaseResponse {
    private Data data;

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {

        private ResponseWrapper response;

        /** Devuelve la lista de publicidad independientemente de si el servidor
         *  envía response como objeto {Publicidad:[...]} o como lista directa. */
        public List<Advertising> getResponse() {
            if (response == null) return null;
            return response.getPublicidad();
        }

        public void setResponse(ResponseWrapper response) {
            this.response = response;
        }
    }

    /** Wrapper para el nuevo formato: response = { "Beneficios": [...], "datosCiudad": null }
     *  ("Publicidad" se conserva como alterno por compatibilidad con otras variantes del endpoint). */
    public static class ResponseWrapper {
        @SerializedName(value = "Beneficios", alternate = {"Publicidad"})
        private List<Advertising> publicidad;

        public List<Advertising> getPublicidad() {
            return publicidad;
        }

        public void setPublicidad(List<Advertising> publicidad) {
            this.publicidad = publicidad;
        }
    }

    public static class Advertising {
        private int id;
        private String empresa;
        private String descuento;
        private String direccion;
        private String nota;
        private String ruta;
        private String telefono;


        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getEmpresa() {
            return empresa;
        }

        public void setEmpresa(String empresa) {
            this.empresa = empresa;
        }

        public String getDescuento() {
            return descuento;
        }

        public void setDescuento(String descuento) {
            this.descuento = descuento;
        }

        public String getDireccion() {
            return direccion;
        }

        public void setDireccion(String direccion) {
            this.direccion = direccion;
        }

        public String getNota() {
            return nota;
        }

        public void setNota(String nota) {
            this.nota = nota;
        }

        public String getRuta() {
            return ruta;
        }

        public void setRuta(String ruta) {
            this.ruta = ruta;
        }

        public String getTelefono() {
            return telefono;
        }

        public void setTelefono(String telefono) {
            this.telefono = telefono;
        }
    }
}
