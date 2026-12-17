package com.coppel.rhconecta.dev.business.models;

public class VoucherDownloadResponse extends CoppelGeneralParameterResponse {
    private CoppelGeneralParameterResponse.Data<Pdf> data;

    public CoppelGeneralParameterResponse.Data<Pdf> getData() {
        return data;
    }

    public void setData(CoppelGeneralParameterResponse.Data<Pdf> data) {
        this.data = data;
    }

    public class Pdf {

        private String pdf;

        public String getPdf() {
            return pdf;
        }

        public void setPdf(String pdf) {
            this.pdf = pdf;
        }

    }
}
