package com.coppel.rhconecta.dev.business.models;

import java.util.List;

public class HolidaySendPeriodsResponse extends HolidaysBaseResponse {

    private Data data;

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {
        /** Uses the shared {@link HolidayResponse} to avoid duplicating status/message fields. */
        private List<HolidayResponse> response;

        public List<HolidayResponse> getResponse() {
            return response;
        }

        public void setResponse(List<HolidayResponse> response) {
            this.response = response;
        }
    }
}
