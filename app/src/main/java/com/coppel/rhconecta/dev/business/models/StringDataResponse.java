package com.coppel.rhconecta.dev.business.models;

/**
 * Shared inner-data holder for responses whose payload is a single {@code String} field named
 * {@code response}.  Used by {@link BenefitsEmptyResponse} and {@link VoucherSendMailResponse}
 * to avoid duplicating the same boilerplate Data class.
 */
public class StringDataResponse {

    private String response;

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }
}
