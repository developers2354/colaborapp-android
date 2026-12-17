package com.coppel.rhconecta.dev.business.models;

public class BenefitsEmptyResponse extends BenefitsBaseResponse {

    /** Uses the shared {@link StringDataResponse} to avoid duplicating the single-string data wrapper. */
    private StringDataResponse data;

    public StringDataResponse getData() {
        return data;
    }

    public void setData(StringDataResponse data) {
        this.data = data;
    }
}
