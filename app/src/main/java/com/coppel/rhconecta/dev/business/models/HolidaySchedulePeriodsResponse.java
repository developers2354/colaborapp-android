package com.coppel.rhconecta.dev.business.models;

public class HolidaySchedulePeriodsResponse extends HolidaysBaseResponse {

    private Data data;

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {
        /** Uses the shared {@link HolidayResponse} to avoid duplicating status/message fields. */
        private HolidayResponse response;

        public HolidayResponse getResponse() {
            return response;
        }

        public void setResponse(HolidayResponse response) {
            this.response = response;
        }
    }
}
