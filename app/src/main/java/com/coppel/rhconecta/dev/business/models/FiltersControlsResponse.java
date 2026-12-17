package com.coppel.rhconecta.dev.business.models;

import java.util.List;

public class FiltersControlsResponse extends ExpensesTravelBaseResponse {

    private CoppelGeneralParameterResponse.Data<Response> data;

    public CoppelGeneralParameterResponse.Data<Response> getData() {
        return data;
    }

    public void setData(CoppelGeneralParameterResponse.Data<Response> data) {
        this.data = data;
    }

    public class Response {
        private List<Center> Centros;
        private List<Estatus> Estatus;

        public List<Center> getCentros() {
            return Centros;
        }

        public void setCentros(List<Center> centros) {
            Centros = centros;
        }

        public List<com.coppel.rhconecta.dev.business.models.Estatus> getEstatus() {
            return Estatus;
        }

        public void setEstatus(List<com.coppel.rhconecta.dev.business.models.Estatus> estatus) {
            Estatus = estatus;
        }
    }
}
