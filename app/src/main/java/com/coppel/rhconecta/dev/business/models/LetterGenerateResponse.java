package com.coppel.rhconecta.dev.business.models;

public class LetterGenerateResponse extends CoppelGeneralParameterResponse {
    private CoppelGeneralParameterResponse.Data<Response> data;

    public CoppelGeneralParameterResponse.Data<Response> getData() {
        return data;
    }

    public void setData(CoppelGeneralParameterResponse.Data<Response> data) {
        this.data = data;
    }

    public class Response {
        private String Mensaje;
        private String pdf;
        private String errorCode;
        private String userMessage;

        public String getMensaje() {
            return Mensaje;
        }

        public void setMensaje(String mensaje) {
            this.Mensaje = mensaje;
        }

        public String getPdf() {
            return pdf;
        }

        public void setPdf(String pdf) {
            this.pdf = pdf;
        }

        public String getErrorCode() {
            return errorCode;
        }

        public void setErrorCode(String errorCode) {
            this.errorCode = errorCode;
        }

        public String getUserMessage() {
            return userMessage;
        }

        public void setUserMessage(String userMessage) {
            this.userMessage = userMessage;
        }
    }

}
