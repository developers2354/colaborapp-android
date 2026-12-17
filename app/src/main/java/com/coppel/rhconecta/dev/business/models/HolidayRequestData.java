package com.coppel.rhconecta.dev.business.models;

import com.coppel.rhconecta.dev.business.Enums.HolidaysType;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class HolidayRequestData implements Serializable{

    private HolidaysType holidaysType;
    private int opcion;
    private int num_empleado;
    private int num_empconsulta;
    private int num_gerente;
    private int num_suplente;
    private List<HolidayPeriodData> periodos;
    private List<HolidayVacationDateData> vacationDates;
    private  List<HolidayPeriodFolio> periodsChangeStatus;

    private long num_centro;
    private String nom_empleado;
    private int clv_estatus;

    private String des_observaciones;
    private long idu_folio;

    private int num_adicionales;
    private int idu_motivo;
    private String des_motivo;
    private String des_otromotivo;

    private String fec_ini;
    private String fec_fin;

    private int num_mes;
    private int num_anio;

    private int tipo_consulta;

    private String des_comentario;
    private int idu_autorizo;
    private String absenceTypeId;
    private String personId;
    private String assignmentId;
    private String personNumber;
    private String assignmentNumber;
    private String legalEntityId;
    private boolean initialCalendarLoad;
    /** Solicitudes: /team/data incluye las solicitudes escaladas al N+2 (RF27). */
    private boolean includeEscalated;
    @SerializedName("employeeCategory")
    private boolean employeeCategory;
    public boolean isEmployeeCategory() {
        return employeeCategory;
    }
    public void setEmployeeCategory(boolean employeeCategory) {
        this.employeeCategory = employeeCategory;
    }
    public HolidayRequestData(HolidaysType holidaysType, int opcion) {
        this.holidaysType = holidaysType;
        this.opcion = opcion;
    }

    public HolidayRequestData(HolidaysType holidaysType, int opcion, int num_empleado) {
        this.holidaysType = holidaysType;
        this.opcion = opcion;
        this.num_empleado = num_empleado;
    }

    public HolidaysType getHolidaysType() {
        return holidaysType;
    }

    public void setHolidaysType(HolidaysType holidaysType) {
        this.holidaysType = holidaysType;
    }

    public int getOpcion() {
        return opcion;
    }

    public void setOpcion(int opcion) {
        this.opcion = opcion;
    }

    public int getNum_empleado() {
        return num_empleado;
    }

    public void setNum_empleado(int num_empleado) {
        this.num_empleado = num_empleado;
    }

    public int getNum_gerente() {
        return num_gerente;
    }

    public void setNum_gerente(int num_gerente) {
        this.num_gerente = num_gerente;
    }

    public int getNum_suplente() {
        return num_suplente;
    }

    public void setNum_suplente(int num_suplente) {
        this.num_suplente = num_suplente;
    }

    public List<HolidayPeriodData> getPeriodos() {
        return periodos;
    }

    public void setPeriodos(List<HolidayPeriodData> periodos) {
        this.periodos = periodos;
    }

    public List<HolidayVacationDateData> getVacationDates() {
        return vacationDates;
    }

    public void setVacationDates(List<HolidayVacationDateData> vacationDates) {
        this.vacationDates = vacationDates;
    }

    public long getIdu_folio() {
        return idu_folio;
    }

    public void setIdu_folio(long idu_folio) {
        this.idu_folio = idu_folio;
    }

    public List<HolidayPeriodFolio> getPeriodsChangeStatus() {
        return periodsChangeStatus;
    }

    public void setPeriodsChangeStatus(List<HolidayPeriodFolio> periodsChangeStatus) {
        this.periodsChangeStatus = periodsChangeStatus;
    }

    public long getNum_centro() {
        return num_centro;
    }

    public void setNum_centro(long num_centro) {
        this.num_centro = num_centro;
    }

    public String getNom_empleado() {
        return nom_empleado;
    }

    public void setNom_empleado(String nom_empleado) {
        this.nom_empleado = nom_empleado;
    }

    public int getClv_estatus() {
        return clv_estatus;
    }

    public void setClv_estatus(int clv_estatus) {
        this.clv_estatus = clv_estatus;
    }

    public int getNum_adicionales() {
        return num_adicionales;
    }

    public void setNum_adicionales(int num_adicionales) {
        this.num_adicionales = num_adicionales;
    }

    public int getIdu_motivo() {
        return idu_motivo;
    }

    public void setIdu_motivo(int idu_motivo) {
        this.idu_motivo = idu_motivo;
    }

    public String getDes_motivo() {
        return des_motivo;
    }

    public void setDes_motivo(String des_motivo) {
        this.des_motivo = des_motivo;
    }

    public String getDes_otromotivo() {
        return des_otromotivo;
    }

    public void setDes_otromotivo(String des_otromotivo) {
        this.des_otromotivo = des_otromotivo;
    }

    public int getNum_empconsulta() {
        return num_empconsulta;
    }

    public void setNum_empconsulta(int num_empconsulta) {
        this.num_empconsulta = num_empconsulta;
    }

    public String getFec_ini() {
        return fec_ini;
    }

    public void setFec_ini(String fec_ini) {
        this.fec_ini = fec_ini;
    }

    public String getFec_fin() {
        return fec_fin;
    }

    public void setFec_fin(String fec_fin) {
        this.fec_fin = fec_fin;
    }

    public String getDes_observaciones() {
        return des_observaciones;
    }

    public void setDes_observaciones(String des_observaciones) {
        this.des_observaciones = des_observaciones;
    }


    public int getNum_mes() {
        return num_mes;
    }

    public void setNum_mes(int num_mes) {
        this.num_mes = num_mes;
    }

    public int getNum_anio() {
        return num_anio;
    }

    public void setNum_anio(int num_anio) {
        this.num_anio = num_anio;
    }

    public String getDes_comentario() {
        return des_comentario;
    }

    public void setDes_comentario(String des_comentario) {
        this.des_comentario = des_comentario;
    }


    public int getIdu_autorizo() {
        return idu_autorizo;
    }

    public void setIdu_autorizo(int idu_autorizo) {
        this.idu_autorizo = idu_autorizo;
    }


    public int getTipo_consulta() {
        return tipo_consulta;
    }

    public void setTipo_consulta(int tipo_consulta) {
        this.tipo_consulta = tipo_consulta;
    }

    public String getAbsenceTypeId() {
        return absenceTypeId;
    }

    public void setAbsenceTypeId(String absenceTypeId) {
        this.absenceTypeId = absenceTypeId;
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

    public String getPersonNumber() {
        return personNumber;
    }

    public void setPersonNumber(String personNumber) {
        this.personNumber = personNumber;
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

    public boolean isInitialCalendarLoad() {
        return initialCalendarLoad;
    }

    public void setInitialCalendarLoad(boolean initialCalendarLoad) {
        this.initialCalendarLoad = initialCalendarLoad;
    }

    public boolean isIncludeEscalated() {
        return includeEscalated;
    }

    public void setIncludeEscalated(boolean includeEscalated) {
        this.includeEscalated = includeEscalated;
    }
}
