package com.coppel.rhconecta.dev.views.utils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TextUtilitiesBonusDateTest {

    @Test
    public void keepsApiFormatWithWeekday() {
        assertEquals("Sábado, 30-08-2025", TextUtilities.sanitizeBonusDate("Sábado, 30-08-2025"));
        assertEquals("Miércoles, 03-03-2027", TextUtilities.sanitizeBonusDate(" Miércoles, 03-03-2027 "));
    }

    @Test
    public void keepsPlainDayMonthYear() {
        assertEquals("30-08-2025", TextUtilities.sanitizeBonusDate("30-08-2025"));
    }

    @Test
    public void keepsIsoDateAndDropsTime() {
        assertEquals("2026-12-10", TextUtilities.sanitizeBonusDate("2026-12-10"));
        assertEquals("2026-12-10", TextUtilities.sanitizeBonusDate("2026-12-10T00:00:00.000Z"));
    }

    @Test
    public void rejectsAnythingElse() {
        assertEquals("", TextUtilities.sanitizeBonusDate(null));
        assertEquals("", TextUtilities.sanitizeBonusDate(""));
        assertEquals("", TextUtilities.sanitizeBonusDate("10/12/2026"));
        assertEquals("", TextUtilities.sanitizeBonusDate("Juan Perez, 30-08-2025 <b>"));
    }
}
