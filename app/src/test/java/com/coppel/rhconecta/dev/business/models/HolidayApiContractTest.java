package com.coppel.rhconecta.dev.business.models;

import com.coppel.rhconecta.dev.business.utils.ServicesGeneralValidations;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class HolidayApiContractTest {
    private final Gson gson = new Gson();

    @Test
    public void teamPreservesSelectedEmployeeIdentifiersAndStatusAliases() {
        HolidaysColaboratorsResponse response = gson.fromJson(envelope("[{"
                + "\"personId\":\"300000000000001\",\"assignmentId\":\"300000000000002\","
                + "\"legalEntityId\":\"300000000000003\",\"assignmentNumber\":\"E12345678\","
                + "\"workerNumber\":\"12345678\",\"displayName\":\"Empleado de prueba\","
                + "\"nomEstatus\":\"Pendiente\",\"colorLetra\":\"#FFFF00\"}]"),
                HolidaysColaboratorsResponse.class);
        ColaboratorHoliday employee = response.getData().getResponse().getEmpleados().get(0);
        assertEquals("300000000000001", employee.getPersonId());
        assertEquals("300000000000002", employee.getAssignmentId());
        assertEquals("300000000000003", employee.getLegalEntityId());
        assertEquals("E12345678", employee.getAssignmentNumber());
        assertEquals("12345678", employee.getNum_empleado());
        assertEquals("Empleado de prueba", employee.getNom_empleado());
        assertEquals("Pendiente", employee.getNom_estatus());
        assertEquals("#FFFF00", employee.getColorletra());
    }

    @Test
    public void workersSearchPreservesLegacyFieldsWithoutInventingSessionIds() {
        HolidaysColaboratorsResponse response = gson.fromJson(envelope("{\"clv_mensaje\":\"0\","
                + "\"empleados\":[{\"num_empleado\":\"12345678\",\"nom_empleado\":\"Empleado\","
                + "\"num_centro\":300000000000010,\"nom_estatus\":\"Pendiente\","
                + "\"colorletra\":\"#000000\"}],\"des_mensaje\":\"\"}"),
                HolidaysColaboratorsResponse.class);
        ColaboratorHoliday employee = response.getData().getResponse().getEmpleados().get(0);
        assertEquals(0, response.getData().getResponse().getClv_mensaje());
        assertEquals(300000000000010L, employee.getNum_centro());
        assertEquals("Pendiente", employee.getNom_estatus());
        assertEquals("#000000", employee.getColorletra());
        assertNull(employee.getPersonId());
        assertNull(employee.getAssignmentId());
        assertNull(employee.getLegalEntityId());
    }

    @Test
    public void departmentsSupportLargeIdsAndKeepLegacyCenterContract() {
        Center department = gson.fromJson("{\"num_centro\":\"300000000000010\"}", Center.class);
        assertEquals(300000000000010L, department.getDepartmentId());
        Center legacyCenter = gson.fromJson("{\"num_centro\":230463}", Center.class);
        assertEquals(230463, legacyCenter.getNum_centro());
        Center all = gson.fromJson("{\"num_centro\":\"-1\"}", Center.class);
        assertEquals(-1L, all.getDepartmentId());
    }

    @Test
    public void summarySupportsDecimalBalancesAndLargeAbsenceIds() {
        HolidaysPeriodsResponse response = gson.fromJson(envelope("{"
                + "\"num_diasvacaciones\":\"34.5\",\"num_totalvacaciones\":\"39\","
                + "\"num_diasdirectivos\":\"2\",\"periodos\":[{"
                + "\"idu_folio\":\"300000000000020\",\"des_estatus\":\"AWAITING\","
                + "\"fec_ini\":\"2026-10-23\",\"fec_fin\":\"2026-10-23\"}]}"),
                HolidaysPeriodsResponse.class);
        assertEquals(34.5, response.getData().getResponse().getNum_diasvacaciones(), 0);
        assertEquals(39, response.getData().getResponse().getNum_totalvacaciones(), 0);
        assertEquals(2, response.getData().getResponse().getNum_diasdirectivos(), 0);
        HolidayPeriod period = response.getData().getResponse().getPeriodos().get(0);
        assertEquals(300000000000020L, period.getIdu_folio());
        assertEquals("AWAITING", period.getDes_estatus());
    }

    @Test
    public void detailAndOverlapsRemainSeparateWithBothDateFormats() {
        HolidaysPeriodsResponse response = gson.fromJson(envelope("{"
                + "\"detalle\":[{\"fec_ini\":\"23-10-2026\",\"idu_folio\":300000000000020}],"
                + "\"empalmes\":[{\"fec_ini\":\"2026-10-23\",\"num_empleado\":12345678},"
                + "{\"fec_ini\":\"2026-10-23\",\"num_empleado\":87654321}]}"),
                HolidaysPeriodsResponse.class);
        assertEquals(1, response.getData().getResponse().getDetalle().size());
        assertEquals(2, response.getData().getResponse().getEmpalmes().size());
        assertEquals("23-10-2026", response.getData().getResponse().getDetalle().get(0).getFec_ini());
        assertEquals("2026-10-23", response.getData().getResponse().getEmpalmes().get(0).getFec_ini());
    }

    @Test
    public void substituteKeepsOwnIdentityAndDelegatedManagerIdentity() {
        HolidayRolCheckResponse response = gson.fromJson(envelope("{"
                + "\"personId\":\"employee-person\",\"assignmentId\":\"employee-assignment\","
                + "\"roles\":[\"COLABORADOR\",\"SUPLENTE\"],"
                + "\"personIdGerente\":\"manager-person\",\"assignmentIdGerente\":\"manager-assignment\"}"),
                HolidayRolCheckResponse.class);
        HolidayRolCheckResponse.Response role = response.getData().getResponse();
        assertFalse(role.isLider());
        assertTrue(role.isSuplente());
        assertEquals("employee-person", role.getPersonId());
        assertEquals("employee-assignment", role.getAssignmentId());
        assertEquals("manager-person", role.getPersonIdGerente());
        assertEquals("manager-assignment", role.getAssignmentIdGerente());
    }

    @Test
    public void managerAndEmployeeRolesDoNotRequireDelegatedIds() {
        for (boolean manager : new boolean[]{true, false}) {
            HolidayRolCheckResponse response = gson.fromJson(envelope("{\"personId\":\"session-person\","
                    + "\"roles\":" + (manager ? "[\"COLABORADOR\",\"LIDER\"]" : "[\"COLABORADOR\"]") + "}"),
                    HolidayRolCheckResponse.class);
            assertEquals(manager, response.getData().getResponse().isLider());
            assertFalse(response.getData().getResponse().isSuplente());
            assertNull(response.getData().getResponse().getPersonIdGerente());
        }
    }

    @Test
    public void actionsDistinguishApproverFromEmployeeAndIncludeEmptyComments() {
        for (String action : new String[]{"APPROVE", "REJECT"}) {
            JsonObject body = gson.toJsonTree(new HolidayVacationActionRequest(
                    "300000000000020", "manager-person", action, "employee-person", "")).getAsJsonObject();
            assertEquals("manager-person", body.get("personId").getAsString());
            assertEquals("employee-person", body.get("employeePersonId").getAsString());
            assertEquals("300000000000020", body.get("absenceId").getAsString());
            assertEquals(action, body.get("action").getAsString());
            assertEquals("", body.get("comments").getAsString());
        }
    }

    @Test
    public void reasonsSupportNewCatalogIncludingZeroId() {
        HolidaysReasonsAditionalDaysResponse response = gson.fromJson(envelope("["
                + "{\"id\":0,\"nombre\":\"Pendientes\"},{\"id\":4,\"nombre\":\"Otro\"}]"),
                HolidaysReasonsAditionalDaysResponse.class);
        assertEquals(2, response.getData().getMotivos().size());
        assertEquals(0, response.getData().getMotivos().get(0).getIdu_motivo());
        assertEquals("Otro", response.getData().getMotivos().get(1).getNom_motivo());
    }

    @Test
    public void creationAccepts201AndOtherSuccessfulHttpCodes() {
        ServicesGeneralValidations validations = new ServicesGeneralValidations();
        for (int code : new int[]{200, 201, 204, 299}) assertTrue(validations.verifySuccessCode(code));
        for (int code : new int[]{199, 300, 400, 401, 500}) assertFalse(validations.verifySuccessCode(code));
    }

    @Test
    public void employeeEnablesAdditionalDaysOnlyWhenFlagIsExplicitlyTrue() {
        assertTrue(employeeWithFeatures(",\"funcionalidades\":{\"diasAdicionales\":true}").isDiasAdicionalesEnabled());
    }

    @Test
    public void employeeHidesAdditionalDaysWhenFlagIsFalse() {
        assertFalse(employeeWithFeatures(",\"funcionalidades\":{\"diasAdicionales\":false}").isDiasAdicionalesEnabled());
    }

    @Test
    public void employeeHidesAdditionalDaysWhenFlagIsMissing() {
        assertFalse(employeeWithFeatures("").isDiasAdicionalesEnabled());
        assertFalse(employeeWithFeatures(",\"funcionalidades\":{}").isDiasAdicionalesEnabled());
        assertFalse(employeeWithFeatures(",\"funcionalidades\":null").isDiasAdicionalesEnabled());
    }

    private HolidayRolCheckResponse.Response employeeWithFeatures(String features) {
        HolidayRolCheckResponse response = gson.fromJson(envelope("{"
                + "\"personId\":\"300000000000001\",\"personNumber\":\"12345678\","
                + "\"roles\":[\"LIDER\"]" + features + "}"),
                HolidayRolCheckResponse.class);
        return response.getData().getResponse();
    }

    private String envelope(String response) {
        return "{\"data\":{\"response\":" + response + "},\"meta\":{\"status\":\"SUCCESS\"}}";
    }
}
