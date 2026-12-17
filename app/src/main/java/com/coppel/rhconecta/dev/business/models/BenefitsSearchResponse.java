package com.coppel.rhconecta.dev.business.models;

public class BenefitsSearchResponse<R> extends BenefitsBaseResponse {

    public Data<R> data;

    public Data<R> getData() {
        return data;
    }

    public void setData(Data<R> data) {
        this.data = data;
    }

    public static class Data<R> {

        private R response;

        public R getResponse() {
            return response;
        }

        public void setResponse(R response) {
            this.response = response;
        }
    }
}
