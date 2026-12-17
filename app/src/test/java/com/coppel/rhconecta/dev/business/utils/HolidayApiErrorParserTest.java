package com.coppel.rhconecta.dev.business.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class HolidayApiErrorParserTest {

    @Test
    public void extractsAndShortensNestedDescription() {
        JsonElement response = new JsonParser().parse("{"
                + "\"data\":{\"response\":{\"error\":{"
                + "\"message\":\"Oracle Fusion devolvio un error.\","
                + "\"description\":\"Algunas fechas de esta ausencia se superponen con otra ausencia. "
                + "(ANC-3405005) Details: Elimine o actualice las siguientes fechas de esta ausencia: "
                + "1/12/2026 - 1/12/2026.\""
                + "}}}}");

        assertEquals(
                "Algunas fechas seleccionadas se superponen con otra ausencia.\n\n"
                        + "Fechas en conflicto: 1/12/2026 - 1/12/2026.",
                HolidayApiErrorParser.extractMessage(response)
        );
    }

    @Test
    public void fallsBackToNestedDetail() {
        JsonElement response = new JsonParser().parse("{"
                + "\"data\":{\"response\":{\"error\":{"
                + "\"oracleResponse\":{\"o:errorDetails\":[{"
                + "\"detail\":\"No hay saldo suficiente para realizar la solicitud.\""
                + "}]}}}}}");

        assertEquals(
                "No hay saldo suficiente para realizar la solicitud.",
                HolidayApiErrorParser.extractMessage(response)
        );
    }
}
