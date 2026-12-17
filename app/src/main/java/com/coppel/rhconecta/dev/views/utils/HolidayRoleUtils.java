package com.coppel.rhconecta.dev.views.utils;

import android.content.Context;

/**
 * Manejo del rol activo en el modulo de Vacaciones.
 *
 * Un gerente puede ser a la vez suplente de otro gerente (solo de uno). La API de empleado
 * (GET /employee/{workerNumber}) devuelve roles[] (LIDER / SUPLENTE) y ambos contextos:
 *  - Contexto GERENTE   : personId / assignmentId propios      -> HOLIDAYS_PERSON_ID / HOLIDAYS_ASSIGNMENT_ID
 *  - Contexto SUPLENCIA : personIdGerente / assignmentIdGerente -> HOLIDAYS_MANAGER_PERSON_ID / HOLIDAYS_MANAGER_ASSIGNMENT_ID
 *
 * Todas las pantallas leen el rol activo de SHARED_PREFERENCES_HOLIDAYS_ROLE, por lo que basta con
 * cambiar ese valor para alternar entre "Mi equipo" (MANAGER) y "Suplencia" (SUBSTITUTE).
 */
public final class HolidayRoleUtils {

    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_SUBSTITUTE = "SUBSTITUTE";
    public static final String ROLE_EMPLOYEE = "EMPLOYEE";

    /**
     * Bandera global "Dias adicionales" (funcionalidades.diasAdicionales de GET /employee).
     * Vive solo en memoria (no se persiste) y arranca apagada: fail-closed hasta que la API
     * del propio colaborador confirme que esta encendida.
     */
    private static volatile boolean additionalDaysEnabled = false;

    private HolidayRoleUtils() {
    }

    public static void setAdditionalDaysEnabled(boolean enabled) {
        additionalDaysEnabled = enabled;
    }

    public static boolean isAdditionalDaysEnabled() {
        return additionalDaysEnabled;
    }

    /**
     * Los flags se guardan cifrados (AES via SharedPreferencesExtension.putString), no como
     * booleano en claro (CWE-922). Un valor anterior en claro ("true"/"false") se sigue leyendo
     * y SharedPreferencesExtension.getString lo reescribe cifrado.
     */
    public static void saveRoleFlags(Context context, boolean isManager, boolean isSubstitute) {
        saveFlag(context, AppConstants.SHARED_PREFERENCES_HOLIDAYS_IS_MANAGER, isManager);
        saveFlag(context, AppConstants.SHARED_PREFERENCES_HOLIDAYS_IS_SUBSTITUTE, isSubstitute);
    }

    private static void saveFlag(Context context, String key, boolean value) {
        AppUtilities.saveStringInSharedPreferences(context, key, value ? "1" : "0");
    }

    private static boolean readFlag(Context context, String key) {
        // Acepta "true" de versiones previas: getString lo migra a cifrado al leerlo.
        String value = AppUtilities.getStringFromSharedPreferences(context, key);
        return "1".equals(value) || "true".equalsIgnoreCase(value);
    }

    /** Rol por defecto al entrar a Vacaciones: si es gerente entra como gerente (conserva todos sus permisos). */
    public static String resolveDefaultRole(boolean isManager, boolean isSubstitute) {
        if (isManager) {
            return ROLE_MANAGER;
        }
        if (isSubstitute) {
            return ROLE_SUBSTITUTE;
        }
        return ROLE_EMPLOYEE;
    }

    public static boolean isManager(Context context) {
        return readFlag(context, AppConstants.SHARED_PREFERENCES_HOLIDAYS_IS_MANAGER);
    }

    public static boolean isSubstitute(Context context) {
        return readFlag(context, AppConstants.SHARED_PREFERENCES_HOLIDAYS_IS_SUBSTITUTE);
    }

    /** true cuando el usuario es gerente y ademas suplente de otro gerente. */
    public static boolean hasDualRole(Context context) {
        return isManager(context) && isSubstitute(context);
    }

    /** true cuando el usuario es suplente pero no es gerente. */
    public static boolean isSubstituteOnly(Context context) {
        return isSubstitute(context) && !isManager(context);
    }

    public static String getActiveRole(Context context) {
        String role = AppUtilities.getStringFromSharedPreferences(context, AppConstants.SHARED_PREFERENCES_HOLIDAYS_ROLE);
        return role == null ? "" : role;
    }

    public static boolean isSubstituteRoleActive(Context context) {
        return ROLE_SUBSTITUTE.equalsIgnoreCase(getActiveRole(context));
    }

    /**
     * Opcion "Gerente" del menu de Vacaciones. Si el usuario es gerente usa su propio equipo;
     * si solo es suplente se mantiene el comportamiento anterior (entra con el contexto de suplencia).
     */
    public static void activateManagerOption(Context context) {
        if (isManager(context)) {
            setActiveRole(context, ROLE_MANAGER);
        } else if (isSubstitute(context)) {
            setActiveRole(context, ROLE_SUBSTITUTE);
        }
    }

    /** Opcion "Suplencia" del menu de Vacaciones (solo visible con rol dual). */
    public static void activateSubstituteOption(Context context) {
        if (isSubstitute(context)) {
            setActiveRole(context, ROLE_SUBSTITUTE);
        }
    }

    private static void setActiveRole(Context context, String role) {
        AppUtilities.saveStringInSharedPreferences(context, AppConstants.SHARED_PREFERENCES_HOLIDAYS_ROLE, role);
    }
}
