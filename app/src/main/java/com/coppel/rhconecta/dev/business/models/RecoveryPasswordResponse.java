package com.coppel.rhconecta.dev.business.models;

public class RecoveryPasswordResponse extends CoppelGeneralParameterResponse {
    private CoppelGeneralParameterResponse.Data<Response> data;

    public CoppelGeneralParameterResponse.Data<Response> getData() {
        return data;
    }

    public void setData(CoppelGeneralParameterResponse.Data<Response> data) {
        this.data = data;
    }

    public class Response {

        private String clv_urlservicio;
        private String flag;

        public String getClv_urlservicio() {
            return clv_urlservicio;
        }

        public void setClv_urlservicio(String clv_urlservicio) {
            this.clv_urlservicio = clv_urlservicio;
        }

        public String getFlag() {
            return flag;
        }

        public void setFlag(String flag) {
            this.flag = flag;
        }

    }
}
