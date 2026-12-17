package com.coppel.rhconecta.dev.business.models;

import java.util.List;

public class HolidayRolCheckResponse extends HolidaysBaseResponse {

    private CoppelGeneralParameterResponse.Data<Response> data;

    public CoppelGeneralParameterResponse.Data<Response> getData() {
        return data;
    }

    public void setData(CoppelGeneralParameterResponse.Data<Response> data) {
        this.data = data;
    }

    public class Response {

        private String personId;
        private String personNumber;
        private String name;
        private String managerName;
        private String assignmentId;
        private String assignmentNumber;
        private String legalEntityId;
        private boolean isDirectivo;
        /** Roles efectivos que calcula la API: COLABORADOR, LIDER, SUPLENTE, ADMIN_PERSONAL, LIQUIDACIONES. */
        private List<String> roles;
        private String assignmentIdGerente;
        private String personIdGerente;
        /** Funcionalidades globales del portal (p. ej. Dias adicionales). Ausente = apagada. */
        private Funcionalidades funcionalidades;

        public Funcionalidades getFuncionalidades() {
            return funcionalidades;
        }

        public void setFuncionalidades(Funcionalidades funcionalidades) {
            this.funcionalidades = funcionalidades;
        }

        /** Fail-closed: solo un true explicito habilita la opcion de Dias adicionales. */
        public boolean isDiasAdicionalesEnabled() {
            return funcionalidades != null && Boolean.TRUE.equals(funcionalidades.getDiasAdicionales());
        }

        public int getDirectivo() {
            return isDirectivo ? 1 : 0;
        }

        public List<String> getRoles() {
            return roles;
        }

        public void setRoles(List<String> roles) {
            this.roles = roles;
        }

        private boolean hasRole(String role) {
            return roles != null && roles.contains(role);
        }

        /** Gerente con equipo a cargo (rol LIDER). */
        public boolean isLider() {
            return hasRole("LIDER");
        }

        /** Suplente vigente de un gerente (rol SUPLENTE). */
        public boolean isSuplente() {
            return hasRole("SUPLENTE");
        }

        public String getPersonId() {
            return personId;
        }

        public void setPersonId(String personId) {
            this.personId = personId;
        }

        public String getPersonNumber() {
            return personNumber;
        }

        public void setPersonNumber(String personNumber) {
            this.personNumber = personNumber;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getManagerName() {
            return managerName;
        }

        public void setManagerName(String managerName) {
            this.managerName = managerName;
        }

        public String getAssignmentId() {
            return assignmentId;
        }

        public void setAssignmentId(String assignmentId) {
            this.assignmentId = assignmentId;
        }

        public String getAssignmentNumber() {
            return assignmentNumber;
        }

        public void setAssignmentNumber(String assignmentNumber) {
            this.assignmentNumber = assignmentNumber;
        }

        public String getLegalEntityId() {
            return legalEntityId;
        }

        public void setLegalEntityId(String legalEntityId) {
            this.legalEntityId = legalEntityId;
        }

        public boolean isDirectivo() {
            return isDirectivo;
        }

        public void setDirectivo(boolean directivo) {
            isDirectivo = directivo;
        }

        public String getAssignmentIdGerente() {
            return assignmentIdGerente;
        }

        public void setAssignmentIdGerente(String assignmentIdGerente) {
            this.assignmentIdGerente = assignmentIdGerente;
        }

        public String getPersonIdGerente() {
            return personIdGerente;
        }

        public void setPersonIdGerente(String personIdGerente) {
            this.personIdGerente = personIdGerente;
        }
    }

    /** Bloque "funcionalidades" de GET /employee. */
    public static class Funcionalidades {

        private Boolean diasAdicionales;

        public Boolean getDiasAdicionales() {
            return diasAdicionales;
        }

        public void setDiasAdicionales(Boolean diasAdicionales) {
            this.diasAdicionales = diasAdicionales;
        }
    }
}
