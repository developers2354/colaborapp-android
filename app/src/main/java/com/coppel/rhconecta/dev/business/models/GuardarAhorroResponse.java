package com.coppel.rhconecta.dev.business.models;

/**
 * Response model for the "Guardar Ahorro" (save savings) endpoint.
 *
 * <p>The inner {@code response} payload reuses {@link HolidayResponse}, which already
 * carries the {@code des_mensaje} field, eliminating the previously duplicated inner
 * {@code Response} class.
 */
public class GuardarAhorroResponse extends WithDrawSavingBaseResponse {

    private Data data;

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {

        private HolidayResponse response;

        public HolidayResponse getResponse() {
            return response;
        }

        public void setResponse(HolidayResponse response) {
            this.response = response;
        }
    }
}
