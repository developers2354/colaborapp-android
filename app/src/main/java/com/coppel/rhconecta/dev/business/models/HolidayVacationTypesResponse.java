package com.coppel.rhconecta.dev.business.models;

import java.util.List;

public class HolidayVacationTypesResponse extends HolidaysBaseResponse {
    private Data data;

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public class Data {
        private List<Response> response;

        public List<Response> getResponse() {
            return response;
        }

        public void setResponse(List<Response> response) {
            this.response = response;
        }
    }

    public class Response {
        private String id;
        private String name;
        private double diasDisponibles;
        /** Último día (yyyy-MM-dd) en que se pueden agendar días de este tipo; null si la API no lo envía. */
        private String fechaLimite;

        public String getFechaLimite() {
            return fechaLimite;
        }

        public void setFechaLimite(String fechaLimite) {
            this.fechaLimite = fechaLimite;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public double getDiasDisponibles() {
            return diasDisponibles;
        }

        public void setDiasDisponibles(double diasDisponibles) {
            this.diasDisponibles = diasDisponibles;
        }
    }
}
