package com.coppel.rhconecta.dev.business.models;

import java.io.Serializable;
import java.util.List;

public class ExternalUrlResponse extends CoppelGeneralParameterResponse {

    private Data data;

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {
        /** Uses the shared {@link UrlServiceItem} to avoid duplicating url/flag fields. */
        private List<UrlServiceItem> response;

        public List<UrlServiceItem> getResponse() {
            return response;
        }

        public void setResponse(List<UrlServiceItem> response) {
            this.response = response;
        }
    }

    public class ExternalUrlData implements Serializable {
    }
}
