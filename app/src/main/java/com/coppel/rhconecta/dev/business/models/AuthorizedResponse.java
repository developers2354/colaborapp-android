package com.coppel.rhconecta.dev.business.models;

public class AuthorizedResponse extends ExpensesTravelBaseResponse {

    private Data data;

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {
        /**
         * Uses the shared {@link HolidayResponse} to avoid duplicating the
         * clv_estado / des_mensaje fields that appear across multiple response types.
         */
        private HolidayResponse response;

        public HolidayResponse getResponse() {
            return response;
        }

        public void setResponse(HolidayResponse response) {
            this.response = response;
        }
    }
}
