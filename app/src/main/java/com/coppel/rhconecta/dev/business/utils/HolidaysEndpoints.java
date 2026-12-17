package com.coppel.rhconecta.dev.business.utils;

import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;

import org.json.JSONObject;

/**
 * URLs de la API de vacaciones de MuleSoft (xapi-vacaciones-v2), configuradas unicamente en
 * Firebase Remote Config, parametro ENDPOINT_HOLIDAYS_MULESOFT. No hay valores en el codigo.
 *
 * <pre>
 * {
 *   "url-base": "https://<dominio-de-xapi-vacaciones>",
 *   "api-version": "v1",
 *   "endpoints": { "summary": "/employee/vacations/summary", ... }
 * }
 * </pre>
 *
 * URL final = url-base + "/api/" + api-version + endpoint.
 * Se lee en vivo de la instancia ya activada de Remote Config (sin red, cache local del SDK).
 * Si el parametro, la url-base, la api-version o el endpoint no estan configurados se lanza
 * {@link NotConfiguredException}; los llamadores la convierten en un error controlado.
 */
public final class HolidaysEndpoints {

    /** Llave del parametro en Firebase Remote Config. */
    public static final String REMOTE_CONFIG_KEY = "ENDPOINT_HOLIDAYS_MULESOFT";

    // Llaves del objeto "endpoints" en Firebase
    public static final String EMPLOYEE = "employee";
    public static final String SUMMARY = "summary";
    public static final String DEPARTMENTS = "departments";
    public static final String CREATE = "create";
    public static final String DETAILS = "details";
    public static final String CANCEL = "cancel";
    public static final String ACTION = "action";
    public static final String BALANCE_ADD = "balance-add";
    public static final String REASONS = "reasons";
    public static final String TYPES = "types";
    public static final String TEAM_DATA = "team-data";
    public static final String WORKERS_SEARCH = "workers-search";
    public static final String EMPLOYEE_PHOTO = "employee-photo";
    public static final String SUBSTITUTES = "substitutes";

    /** La configuracion de vacaciones no existe o esta incompleta en Firebase. */
    public static class NotConfiguredException extends RuntimeException {
        public NotConfiguredException(String message) {
            super(message);
        }
    }

    private HolidaysEndpoints() {
    }

    /**
     * URL completa del endpoint indicado (ej. HolidaysEndpoints.get(HolidaysEndpoints.SUMMARY)).
     *
     * @throws NotConfiguredException si falta el parametro o alguno de sus valores.
     */
    public static String get(String endpointKey) {
        JSONObject config = getRemoteConfig();
        if (config == null) {
            throw notConfigured("no existe el parametro " + REMOTE_CONFIG_KEY);
        }
        String urlBase = requireValue(config, "url-base");
        String apiVersion = requireValue(config, "api-version");
        JSONObject endpoints = config.optJSONObject("endpoints");
        if (endpoints == null) {
            throw notConfigured("falta \"endpoints\"");
        }
        String path = requireValue(endpoints, endpointKey);

        return trimTrailingSlash(urlBase) + "/api/" + apiVersion + ensureLeadingSlash(path);
    }

    /** Devuelve el error si el endpoint no esta configurado, o null si se puede usar. */
    public static NotConfiguredException checkConfigured(String endpointKey) {
        try {
            get(endpointKey);
            return null;
        } catch (NotConfiguredException e) {
            return e;
        }
    }

    private static JSONObject getRemoteConfig() {
        try {
            String config = FirebaseRemoteConfig.getInstance().getString(REMOTE_CONFIG_KEY);
            if (config == null || config.trim().isEmpty()) {
                return null;
            }
            return new JSONObject(config.trim());
        } catch (Exception e) {
            FirebaseCrashlytics.getInstance().recordException(e);
            return null;
        }
    }

    private static String requireValue(JSONObject json, String key) {
        String value = json.optString(key, "").trim();
        if (value.isEmpty()) {
            throw notConfigured("falta \"" + key + "\"");
        }
        return value;
    }

    private static NotConfiguredException notConfigured(String detail) {
        NotConfiguredException exception = new NotConfiguredException(
                "Configuracion de vacaciones incompleta en Firebase (" + REMOTE_CONFIG_KEY + "): " + detail);
        FirebaseCrashlytics.getInstance().recordException(exception);
        return exception;
    }

    private static String trimTrailingSlash(String value) {
        String result = value.trim();
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private static String ensureLeadingSlash(String value) {
        return value.startsWith("/") ? value : "/" + value;
    }
}
