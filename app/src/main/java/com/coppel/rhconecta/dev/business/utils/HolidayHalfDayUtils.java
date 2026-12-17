package com.coppel.rhconecta.dev.business.utils;

import com.coppel.rhconecta.dev.business.models.HolidayPeriod;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Vacaciones: determina si un dia de un periodo es medio dia para pintarlo en el calendario.
 * - Si el periodo trae el detalle dia por dia (halfDayDates), se usa ese dato.
 * - Si no (resumen general), solo se sabe con certeza cuando el periodo es de un solo dia y dura menos de 1.
 */
public final class HolidayHalfDayUtils {

    private HolidayHalfDayUtils() {
    }

    public static boolean isHalfDay(HolidayPeriod period, Calendar date, boolean singleDayPeriod) {
        if (period == null || date == null) {
            return false;
        }
        List<String> halfDayDates = period.getHalfDayDates();
        if (halfDayDates != null && !halfDayDates.isEmpty()) {
            return halfDayDates.contains(String.format(Locale.US, "%04d-%02d-%02d",
                    date.get(Calendar.YEAR), date.get(Calendar.MONTH) + 1, date.get(Calendar.DAY_OF_MONTH)));
        }
        return singleDayPeriod && getDuration(period.getNum_dias()) < 1 && getDuration(period.getNum_dias()) > 0;
    }

    /**
     * Indica si la fecha forma parte real del periodo. Un periodo reagendado puede tener huecos
     * (ej. inicio 13, fin 18, solo con dias 13 y 18), asi que si el periodo trae sus fechas reales
     * (absenceDates) solo cuentan esas. Sin ese dato se toma todo el rango inicio-fin, como antes.
     */
    public static boolean isAbsenceDay(HolidayPeriod period, Calendar date) {
        if (period == null || date == null) {
            return true;
        }
        List<String> absenceDates = period.getAbsenceDates();
        if (absenceDates == null || absenceDates.isEmpty()) {
            return true;
        }
        return absenceDates.contains(toIsoDate(date));
    }

    /** Fecha en formato yyyy-MM-dd, el mismo que usan halfDayDates y absenceDates. */
    public static String toIsoDate(Calendar date) {
        return String.format(Locale.US, "%04d-%02d-%02d",
                date.get(Calendar.YEAR), date.get(Calendar.MONTH) + 1, date.get(Calendar.DAY_OF_MONTH));
    }

    public static double getDuration(String numDays) {
        if (numDays == null || numDays.trim().isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(numDays.trim().split("\\s+")[0]);
        } catch (Exception ignored) {
            return 0;
        }
    }

    public static boolean isSameDay(Calendar first, Calendar second) {
        return first.get(Calendar.YEAR) == second.get(Calendar.YEAR)
                && first.get(Calendar.DAY_OF_YEAR) == second.get(Calendar.DAY_OF_YEAR);
    }
}
