package com.coppel.rhconecta.dev.business.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class BenefitsDiscountsResponse extends BenefitsBaseResponse {
    private Data data;

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {

        private ResponseWrapper response;

        /** Devuelve la lista de descuentos independientemente de si el servidor
         *  envía response como objeto {Beneficios:[...]} o como lista directa. */
        public List<Discount> getResponse() {
            if (response == null) return null;
            return response.getBeneficios();
        }

        public void setResponse(ResponseWrapper response) {
            this.response = response;
        }
    }

    /** Wrapper para el nuevo formato: response = { "Beneficios": [...], "datosCiudad": null } */
    public static class ResponseWrapper {
        @SerializedName("Beneficios")
        private List<Discount> beneficios;

        public List<Discount> getBeneficios() {
            return beneficios;
        }

        public void setBeneficios(List<Discount> beneficios) {
            this.beneficios = beneficios;
        }
    }

    public static class Discount implements Serializable {
        @SerializedName(value = "idEmpresa", alternate = {"id_empresa", "idempresa"})
        private int idEmpresa;
        @SerializedName(value = "descripcionDes", alternate = {"descripciondes"})
        private String descripciondes;
        /*Este parametro se agrega para los resultados de la busqueda ya que el ws regresa el valor de {descripciondes}
        en una nueva variable con este nombre {descripcionapp}*/
        private String descripcionapp;
        private String descuento;
        private String ruta;


        public String getIdEmpresa() {
            return String.valueOf(idEmpresa);
        }

        public void setIdEmpresa(int idEmpresa) {
            this.idEmpresa = idEmpresa;
        }

        public String getDescripciondes() {
            return descripciondes;
        }

        public void setDescripciondes(String descripciondes) {
            this.descripciondes = descripciondes;
        }

        public String getDescuento() {
            return descuento;
        }

        public void setDescuento(String descuento) {
            this.descuento = descuento;
        }

        public String getRuta() {
            return ruta;
        }

        public void setRuta(String ruta) {
            this.ruta = ruta;
        }

        public String getDescripcionapp() {
            return descripcionapp;
        }

        public void setDescripcionapp(String descripcionapp) {
            this.descripcionapp = descripcionapp;
        }
    }
}