package com.coppel.rhconecta.dev.business.models;

public class HolidayVacationActionRequest {

    private String absenceId;
    private String personId;
    private String action;
    private String employeePersonId;
    private String comments;
    // Nombre de quien autoriza/rechaza (gerente o suplente). Opcional en la API; se muestra como "autorizo".
    private String autorizo;

    public HolidayVacationActionRequest(String absenceId, String personId, String action, String employeePersonId, String comments) {
        this.absenceId = absenceId;
        this.personId = personId;
        this.action = action;
        this.employeePersonId = employeePersonId;
        this.comments = comments;
    }

    public String getAbsenceId() {
        return absenceId;
    }

    public void setAbsenceId(String absenceId) {
        this.absenceId = absenceId;
    }

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEmployeePersonId() {
        return employeePersonId;
    }

    public void setEmployeePersonId(String employeePersonId) {
        this.employeePersonId = employeePersonId;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getAutorizo() {
        return autorizo;
    }

    public void setAutorizo(String autorizo) {
        this.autorizo = autorizo;
    }
}
