package com.coppel.rhconecta.dev.business.models;

import java.io.Serializable;

public class CoppelGeneralParameterResponse implements Serializable {

    private Meta meta;

    public Meta getMeta() {
        return meta;
    }

    public void setMeta(Meta meta) {
        this.meta = meta;
    }

    public static class Meta implements Serializable {

        private String status;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    public static class Data<R> implements Serializable {

        private R response;

        public R getResponse() {
            return response;
        }

        public void setResponse(R response) {
            this.response = response;
        }
    }
}
