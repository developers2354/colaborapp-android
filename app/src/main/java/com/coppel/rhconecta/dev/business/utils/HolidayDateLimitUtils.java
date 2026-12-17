package com.coppel.rhconecta.dev.business.utils;

import com.coppel.rhconecta.dev.business.Enums.HolidaysType;
import com.coppel.rhconecta.dev.business.models.HolidayRequestData;
import com.coppel.rhconecta.dev.business.models.HolidayVacationTypesResponse;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Fechas límite de vacaciones que envía la API (fechaLimite por tipo): los días solo se pueden usar
 * dentro de su periodo (hasta el día antes del aniversario; pendientes, 6 meses después de cargarse).
 */
public final class HolidayDateLimitUtils {

    /** Tipo "año en curso": el que se envía cuando el gerente o suplente agenda sin elegir tipo. */
    public static final String DEFAULT_ABSENCE_TYPE_ID = "300004866585228";

    private HolidayDateLimitUtils() {
    }

    /** Petición de tipos (con su fecha límite) de otro colaborador, para gerente o suplente. */
    public static HolidayRequestData buildCollaboratorTypesRequest(String numEmpleado, String personId,
                                                                   String assignmentId, String legalEntityId) {
        int employee = 0;
        try {
            employee = Integer.parseInt(numEmpleado);
        } catch (Exception ignored) {
        }
        HolidayRequestData requestData = new HolidayRequestData(HolidaysType.GET_HOLIDAY_TYPES, 0, employee);
        requestData.setPersonId(personId);
        requestData.setAssignmentId(assignmentId);
        requestData.setLegalEntityId(legalEntityId);
        return requestData;
    }

    /** Fecha límite del tipo indicado; si no viene, la más lejana de todos los tipos. */
    public static Calendar getTypeLimitOrLatest(List<HolidayVacationTypesResponse.Response> types, String typeId) {
        if (types != null && typeId != null) {
            for (HolidayVacationTypesResponse.Response type : types) {
                Calendar limit = parseIsoDate(type.getFechaLimite());
                if (typeId.equals(type.getId()) && limit != null) {
                    return limit;
                }
            }
        }
        return getLatestLimit(types);
    }

    /**
     * La fecha límite más lejana de todos los tipos: ningún día se puede agendar después de ella.
     * Se usa al reagendar, donde no se sabe de qué tipo es la ausencia. Null si la API no envía fechas.
     */
    public static Calendar getLatestLimit(List<HolidayVacationTypesResponse.Response> types) {
        String latest = null;
        if (types != null) {
            for (HolidayVacationTypesResponse.Response type : types) {
                String limit = type.getFechaLimite();
                if (parseIsoDate(limit) != null && (latest == null || limit.compareTo(latest) > 0)) {
                    latest = limit;
                }
            }
        }
        return parseIsoDate(latest);
    }

    /** Devuelve la fecha más temprana entre el máximo del calendario y la fecha límite (si hay). */
    public static Calendar capMaxDate(Calendar maxDate, Calendar limit) {
        if (limit != null && limit.before(maxDate)) {
            return limit;
        }
        return maxDate;
    }

    /** yyyy-MM-dd -> Calendar; null si la fecha no es válida. */
    public static Calendar parseIsoDate(String isoDate) {
        if (isoDate == null || isoDate.trim().isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            format.setLenient(false);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(format.parse(isoDate.trim()));
            return calendar;
        } catch (Exception ignored) {
            return null;
        }
    }

    /** yyyy-MM-dd -> dd/MM/yyyy para mostrar; null si la fecha no es válida. */
    public static String formatDate(String isoDate) {
        Calendar date = parseIsoDate(isoDate);
        if (date == null) {
            return null;
        }
        return String.format(Locale.US, "%02d/%02d/%04d",
                date.get(Calendar.DAY_OF_MONTH), date.get(Calendar.MONTH) + 1, date.get(Calendar.YEAR));
    }
}
