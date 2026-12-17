package com.coppel.rhconecta.dev.business.models;

import java.util.List;

public class HolidayEditVacationRequest {

    private String absenceId;
    private String personId;
    private String comments;
    private List<HolidayVacationDateData> dates;

    public HolidayEditVacationRequest(String absenceId, String personId, String comments, List<HolidayVacationDateData> dates) {
        this.absenceId = absenceId;
        this.personId = personId;
        this.comments = comments;
        this.dates = dates;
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

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public List<HolidayVacationDateData> getDates() {
        return dates;
    }

    public void setDates(List<HolidayVacationDateData> dates) {
        this.dates = dates;
    }
}
