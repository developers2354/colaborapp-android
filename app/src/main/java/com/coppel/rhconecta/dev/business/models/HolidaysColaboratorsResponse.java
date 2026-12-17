package com.coppel.rhconecta.dev.business.models;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class HolidaysColaboratorsResponse extends HolidaysBaseResponse {
    private Data data;

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public static class Data implements Serializable {

        @SerializedName("response")
        private JsonElement response;
        private transient Response normalizedResponse;

        public Response getResponse() {
            if (normalizedResponse == null) {
                normalizedResponse = buildResponse();
            }
            return normalizedResponse;
        }

        public void setResponse(JsonElement response) {
            this.response = response;
            this.normalizedResponse = null;
        }

        private Response buildResponse() {
            Response parsedResponse = new Response();
            parsedResponse.setClv_mensaje(0);
            parsedResponse.setDes_mensaje("");
            parsedResponse.setEmpleados(new ArrayList<ColaboratorHoliday>());

            if (response == null || response.isJsonNull()) {
                return parsedResponse;
            }

            Gson gson = new Gson();
            if (response.isJsonArray()) {
                parsedResponse.setEmpleados(parseEmployees(response.getAsJsonArray(), gson));
                return parsedResponse;
            }

            if (response.isJsonObject()) {
                JsonElement employeesElement = response.getAsJsonObject().get("empleados");
                if (employeesElement != null && employeesElement.isJsonArray()) {
                    parsedResponse.setEmpleados(parseEmployees(employeesElement.getAsJsonArray(), gson));
                }

                JsonElement clvMensajeElement = response.getAsJsonObject().get("clv_mensaje");
                if (clvMensajeElement != null && !clvMensajeElement.isJsonNull()) {
                    try {
                        parsedResponse.setClv_mensaje(clvMensajeElement.getAsInt());
                    } catch (Exception ignored) {
                    }
                }

                JsonElement desMensajeElement = response.getAsJsonObject().get("des_mensaje");
                if (desMensajeElement != null && !desMensajeElement.isJsonNull()) {
                    parsedResponse.setDes_mensaje(desMensajeElement.getAsString());
                }
            }

            return parsedResponse;
        }

        private List<ColaboratorHoliday> parseEmployees(JsonArray employeesArray, Gson gson) {
            Type employeeListType = new TypeToken<List<ColaboratorHoliday>>() {}.getType();
            List<ColaboratorHoliday> employees = gson.fromJson(employeesArray, employeeListType);
            if (employees == null) {
                return new ArrayList<>();
            }

            for (int i = 0; i < employees.size() && i < employeesArray.size(); i++) {
                ColaboratorHoliday employee = employees.get(i);
                JsonObject employeeJson = employeesArray.get(i).getAsJsonObject();
                if ((employee.getNom_estatus() == null || employee.getNom_estatus().isEmpty())
                        && employeeJson.has("nomEstatus")
                        && !employeeJson.get("nomEstatus").isJsonNull()) {
                    employee.setNom_estatus(employeeJson.get("nomEstatus").getAsString());
                }

                if ((employee.getColorletra() == null || employee.getColorletra().isEmpty())
                        && employeeJson.has("colorLetra")
                        && !employeeJson.get("colorLetra").isJsonNull()) {
                    employee.setColorletra(employeeJson.get("colorLetra").getAsString());
                }
            }

            return employees;
        }
    }

    public static class Response implements Serializable {
        private List<ColaboratorHoliday> empleados;
        private int clv_mensaje;
        private String des_mensaje;

        public List<ColaboratorHoliday> getEmpleados() {
            return empleados;
        }

        public void setEmpleados(List<ColaboratorHoliday> empleados) {
            this.empleados = empleados;
        }

        public int getClv_mensaje() {
            return clv_mensaje;
        }

        public void setClv_mensaje(int clv_mensaje) {
            this.clv_mensaje = clv_mensaje;
        }

        public String getDes_mensaje() {
            return des_mensaje;
        }

        public void setDes_mensaje(String des_mensaje) {
            this.des_mensaje = des_mensaje;
        }
    }
}
