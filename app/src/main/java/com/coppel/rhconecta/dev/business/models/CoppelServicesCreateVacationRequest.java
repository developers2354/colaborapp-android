package com.coppel.rhconecta.dev.business.models;

import java.util.List;

public class CoppelServicesCreateVacationRequest {

    private String personId;
    private String assignmentId;
    private String absenceTypeId;
    private String legalEntityId;
    private List<HolidayVacationDateData> dates;
    private String managerId;
    private String managerName;
    private String createdBy;

    public CoppelServicesCreateVacationRequest(String personId, String assignmentId, String absenceTypeId,
                                               String legalEntityId, List<HolidayVacationDateData> dates) {
        this.personId = personId;
        this.assignmentId = assignmentId;
        this.absenceTypeId = absenceTypeId;
        this.legalEntityId = legalEntityId;
        this.dates = dates;
    }

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    public String getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(String assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getAbsenceTypeId() {
        return absenceTypeId;
    }

    public void setAbsenceTypeId(String absenceTypeId) {
        this.absenceTypeId = absenceTypeId;
    }

    public String getLegalEntityId() {
        return legalEntityId;
    }

    public void setLegalEntityId(String legalEntityId) {
        this.legalEntityId = legalEntityId;
    }

    public List<HolidayVacationDateData> getDates() {
        return dates;
    }

    public void setDates(List<HolidayVacationDateData> dates) {
        this.dates = dates;
    }

    public String getManagerId() {
        return managerId;
    }

    public void setManagerId(String managerId) {
        this.managerId = managerId;
    }

    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}
