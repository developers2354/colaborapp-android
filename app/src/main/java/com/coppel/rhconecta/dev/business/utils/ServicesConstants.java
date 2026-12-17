package com.coppel.rhconecta.dev.business.utils;

import com.coppel.rhconecta.dev.BuildConfig;
import com.coppel.rhconecta.dev.CoppelApp;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;

import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFICIOS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFIT_CODE;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BONUS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_CARTASCONFIG;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_CARTASGENERAR;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_COLLAGE;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_COMUNICADOS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_ENCUESTAS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_EXPENSES_TRAVEL;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_GAS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_HOLIDAYS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_HOLIDAY_BONUS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_HOME;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_ADDITIONALS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_LOGIN;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_MYMOVEMENTS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_NOMINA;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_NOMINA_AVAILABLE;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_NOMINA_DATES;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_NOMINA_DETAIL;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_PASSWORD_RECOVER;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_PAYSHEET;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_PENSION;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_PREVIEW;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_PROFILE;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_QR;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_SAVINGS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_SAVING_FUND;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_SECTION_TIME;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_STAYHOME;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_TRAVEL_EXPENSES_COLABORATOR;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_TRAVEL_EXPENSES_GTE;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_UTILITIES;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_VACANCIES;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_VALIDARFIRMA;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_VISIONARIOS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_VOUCHERS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_WITHDRAWSAVINGS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_LOGIN_APPS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.URL_MAIN;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.URL_MAIN_V2;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.VERSION_HOME;

public class ServicesConstants {

    public static final String REGEX_EMAIL = "[a-zA-Z0-9._+-]+@[a-zA-Z]+\\.+[a-z]+";
    public static final String REGEX_SECRET = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=\\S+$).{8,}$";

    /**
     * LOCAL TESTING ENVIROMENT (V2)
     */
    public static final boolean IS_LOCAL_TESTING = false;
    public static final String LOCAL_BASE_URL = "http://10.0.2.2:8080";

    /**
     * TESTING ENVIROMENT
     */
    public static final String AUTHORIZATION = "https://apisp.coppel.com:9000/";

    public static final String GET_PROFILE_LOCAL = "v1/visionarios/perfil";
    public static final String GET_HOME_LOCAL = "v1/visionarios/home";
    public static final String GET_COMUNICADOS_LOCAL = "v1/visionarios/comunicados";
    public static final String GET_SAVINGS_LOCAL = "v1/fondo/consultasyretiros";
    public static final String GET_VOUCHERS_LOCAL = "v1/comprobantes/iconos";
    public static final String GET_NOMINA_LOCAL = "v1/comprobantes/nomina";
    public static final String GET_VOUCHER_SAVINGFUND_LOCAL = "v1/comprobantes/fondoAhorro";
    public static final String GET_MYMOVEMENTS_LOCAL = "v1/fondo/movimientos";
    public static final String GET_LETTER_LOCAL = "v1/cartaslaborales/consultas";
    public static final String GET_BONUS_LOCAL = "v1/comprobantes/aguinaldo";
    public static final String GET_VIDEOS_LOCAL = "v1/visionarios/videos";
    public static final String GET_STAYHOME_LOCAL = "v1/visionarios/stayhome";
    public static final String GET_BENEFITS_LOCAL = "v1/beneficios/consulta";
    public static final String GET_HOLIDAYS_LOCAL = "v1/vacaciones/consulta";
    public static final String GET_HOLIDAY_BONUS_LOCAL = "v1/primavacacional/consulta";
    public static final String GET_TRAVEL_EXPENSES_COLABORATOR_LOCAL = "v1/gastosdeviaje/colaborador";
    public static final String GET_TRAVEL_EXPENSES_GTE_LOCAL = "v1/gastosdeviaje/gerente";

    // ── FALLBACKS ─────────────────────────────────────────────────────────────────
    // Valores hardcodeados por flavor (debug/development/release) para cuando
    // Firebase Remote Config no ha cargado aún (ej: primer login, post-logout).
    // ─────────────────────────────────────────────────────────────────────────────
    // Al agregar un nuevo servicio migrado a V2, solo agrega su FALLBACK_* aquí.
    public static final String FALLBACK_URL_MAIN_V2              = BuildConfig.URL_V2;
    public static final String FALLBACK_ENDPOINT_HOME            = "/home/api/visionarios/home";
    public static final String FALLBACK_ENDPOINT_VISIONARIOS_VIDEOS   = "/visionarios/api/visionarios/videos";
    public static final String FALLBACK_ENDPOINT_VISIONARIOS_STAYHOME = "/visionarios/api/visionarios/stayhome";
    public static final String FALLBACK_VERSION_VISIONARIOS      = "v2";
    public static final String FALLBACK_ENDPOINT_PROFILE         = "/profile/api/profile";
    public static final String FALLBACK_ENDPOINT_FINGERPRINTS    = "/profile/api/fingerprints/query";
    public static final String FALLBACK_VERSION                  = "v2";
    public static final String FALLBACK_VERSION_NOMINA           = "v2";
    public static final String FALLBACK_ENDPOINT_NOMINA_AVAILABLE = "/payroll/api/payroll-receipts/available";
    public static final String FALLBACK_ENDPOINT_NOMINA_DATES    = "/payroll/api/payroll-receipts/dates";
    public static final String FALLBACK_ENDPOINT_NOMINA_DETAIL   = "/payroll/api/payroll-receipts/detail";
    public static final String FALLBACK_ENDPOINT_CARTASCONFIG    = "/letters/api/initial-data";
    public static final String FALLBACK_ENDPOINT_CARTASGENERAR   = "/letters/api/generate-letter";
    public static final String FALLBACK_ENDPOINT_PREVIEW         = "/letters/api/preview";
    public static final String FALLBACK_ENDPOINT_VALIDARFIRMA    = "/letters/api/remaining-letters";
    public static final String FALLBACK_VERSION_LETTERS          = "v2";
    public static final String FALLBACK_ENDPOINT_BENEFITS_STATES        = "/benefits/api/business/states";
    public static final String FALLBACK_ENDPOINT_BENEFITS_CITIES        = "/benefits/api/business/cities/{stateId}";
    public static final String FALLBACK_ENDPOINT_BENEFITS_CATEGORIES    = "/benefits/api/business/categories/{cityId}";
    public static final String FALLBACK_ENDPOINT_BENEFITS_MINI          = "/benefits/api/business/mini/{cityId}/{cve}";
    public static final String FALLBACK_ENDPOINT_BENEFITS_DETAIL        = "/benefits/api/business/detail/{cityId}/{companyId}";
    public static final String FALLBACK_ENDPOINT_BENEFITS_SEARCH        = "/benefits/api/business/search";
    public static final String FALLBACK_ENDPOINT_BENEFITS_ADVERTISING   = "/benefits/api/business/advertising/{companyId}";
    public static final String FALLBACK_ENDPOINT_BENEFITS_LOCATION      = "/benefits/api/business/location";
    public static final String FALLBACK_ENDPOINT_BENEFITS_DISCOUNT_CODE = "/benefits/api/business/discount-code";
    public static final String FALLBACK_ENDPOINT_BENEFITS_COMPANY_DETAIL = "/benefits/api/business/company-detail/{companyId}";
    public static final String FALLBACK_VERSION_BENEFITS         = "v2";

    /**
     * Retorna el valor de la SharedPreference indicada, o el fallback si está vacía/nula.
     */
    private static String getOrFallback(String key, String fallback) {
        try {
            android.content.Context ctx = CoppelApp.getContext();
            if (ctx == null) return (fallback != null) ? fallback : "";
            String value = AppUtilities.getStringFromSharedPreferences(ctx, key);
            return (value != null && !value.isEmpty()) ? value : ((fallback != null) ? fallback : "");
        } catch (Exception e) {
            return (fallback != null) ? fallback : "";
        }
    }

    public static String URL_BASE = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), URL_MAIN);
    public static String URL_MAIN_V2 = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.URL_MAIN_V2, FALLBACK_URL_MAIN_V2);
    public static String VERSION_HOME = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.VERSION_HOME, FALLBACK_VERSION);
    public static String VERSION_BENEFITS = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.VERSION_BENEFITS, FALLBACK_VERSION_BENEFITS);
    public static String VERSION_NOMINA = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.VERSION_NOMINA, FALLBACK_VERSION_NOMINA);
    public static String GET_LOGIN = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_LOGIN);
    public static String GET_PROFILE = getOrFallback(ENDPOINT_PROFILE, FALLBACK_ENDPOINT_PROFILE);
    public static String GET_FINGERPRINTS = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_FINGERPRINTS, FALLBACK_ENDPOINT_FINGERPRINTS);
    public static String VERSION_PROFILE_CONST = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.VERSION_PROFILE, FALLBACK_VERSION);
    public static String GET_HOME = getOrFallback(ENDPOINT_HOME, FALLBACK_ENDPOINT_HOME);
    public static String GET_HELP_DESK_SERVICE_AVAILABILITY = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_COLLAGE);
    public static String GET_COMUNICADOS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_COMUNICADOS);
    public static String GET_VISIONARIOS = getOrFallback(ENDPOINT_VISIONARIOS, FALLBACK_ENDPOINT_VISIONARIOS_VIDEOS);
    public static String GET_VISIONARIOS_STAY_HOME = getOrFallback(ENDPOINT_STAYHOME, FALLBACK_ENDPOINT_VISIONARIOS_STAYHOME);
    public static String GET_ENCUESTAS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_ENCUESTAS);
    public static String GET_LETTERS_VALIDATE_SIGNATURE = getOrFallback(ENDPOINT_VALIDARFIRMA, FALLBACK_ENDPOINT_VALIDARFIRMA);
    public static String GET_CONFIG = getOrFallback(ENDPOINT_CARTASCONFIG, FALLBACK_ENDPOINT_CARTASCONFIG);
    public static String GET_LETTER_PREVIEW = getOrFallback(ENDPOINT_PREVIEW, FALLBACK_ENDPOINT_PREVIEW);
    public static String GET_LETTER_GENERATE = getOrFallback(ENDPOINT_CARTASGENERAR, FALLBACK_ENDPOINT_CARTASGENERAR);
    public static String VERSION_LETTERS = getOrFallback("VERSION_LETTERS", FALLBACK_VERSION_LETTERS);
    public static String GET_VOUCHER = getOrFallback(ENDPOINT_NOMINA_DETAIL, FALLBACK_ENDPOINT_NOMINA_DETAIL);
    public static String GET_LOANSAVINGFUND = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_SAVINGS);
    public static String GET_RECOVERY_PASSWORD = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_PASSWORD_RECOVER);
    public static String GET_BENEFITS = getOrFallback(ENDPOINT_BENEFICIOS, GET_BENEFITS_LOCAL);
    public static String GET_BENEFITS_STATES = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_STATES, FALLBACK_ENDPOINT_BENEFITS_STATES);
    public static String GET_BENEFITS_CITIES = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_CITIES, FALLBACK_ENDPOINT_BENEFITS_CITIES);
    public static String GET_BENEFITS_CATEGORIES = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_CATEGORIES, FALLBACK_ENDPOINT_BENEFITS_CATEGORIES);
    public static String GET_BENEFITS_MINI = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_MINI, FALLBACK_ENDPOINT_BENEFITS_MINI);
    public static String GET_BENEFITS_DETAIL = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_DETAIL, FALLBACK_ENDPOINT_BENEFITS_DETAIL);
    public static String GET_BENEFITS_SEARCH = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_SEARCH, FALLBACK_ENDPOINT_BENEFITS_SEARCH);
    public static String GET_BENEFITS_ADVERTISING = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_ADVERTISING, FALLBACK_ENDPOINT_BENEFITS_ADVERTISING);
    public static String GET_BENEFITS_LOCATION = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_LOCATION, FALLBACK_ENDPOINT_BENEFITS_LOCATION);
    public static String GET_BENEFITS_DISCOUNT_CODE = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_DISCOUNT_CODE, FALLBACK_ENDPOINT_BENEFITS_DISCOUNT_CODE);
    public static String GET_BENEFITS_COMPANY_DETAIL = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_COMPANY_DETAIL, FALLBACK_ENDPOINT_BENEFITS_COMPANY_DETAIL);
    public static String GET_WITHDRAWSAVINGS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_WITHDRAWSAVINGS);
    public static String WS_LOGOUT = getOrFallback(ENDPOINT_PROFILE, FALLBACK_ENDPOINT_PROFILE);

    public static String GET_HUELLAS_ADICIONALES = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_ADDITIONALS);

    public static String GET_EXPENSES_TRAVEL = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_EXPENSES_TRAVEL);
    public static String GET_EXPENSES_TRAVEL_COLABORATOR = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_TRAVEL_EXPENSES_COLABORATOR);
    public static String GET_EXPENSES_TRAVEL_GTE = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_TRAVEL_EXPENSES_GTE);
    public static String GET_ENDPOINT_HOLIDAYS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_HOLIDAYS);
    public static String GET_ENDPOINT_HOLIDAY_BONUS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_HOLIDAY_BONUS);
    public static String GET_ENDPOINT_COLLAGES = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_COLLAGE);
    public static String GET_ENDPOINT_VACANCIES = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_VACANCIES);
    public static String GET_ENDPOINT_BENEFIT_CODE = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_BENEFIT_CODE);
    public static String GET_ENDPOINT_QR = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_QR);
    public static String GET_ENDPOINT_SECTION_TIME = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_SECTION_TIME);
    public static String GET_ENDPOINT_LOGIN_APPS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_LOGIN_APPS);
    // AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BENEFICIOS,beneficios);
    public static String GET_MY_MOVEMENTS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_MYMOVEMENTS);

    //Comprobantes
    public static String GET_AVAILABLE_VOUCHERS = getOrFallback(ENDPOINT_NOMINA_AVAILABLE, FALLBACK_ENDPOINT_NOMINA_AVAILABLE);
    public static String GET_PAYROLL_VOUCHER = getOrFallback(ENDPOINT_NOMINA_DATES, FALLBACK_ENDPOINT_NOMINA_DATES);
    public static String GET_SAVING_FUND_VOUCHER = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_SAVING_FUND);
    public static String GET_GAS_VOUCHER = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_GAS);
    public static String GET_PENSION_VOUCHER = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_PENSION);
    public static String GET_UTILITIES_VOUCHER = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_UTILITIES);
    public static String GET_BONUS_VOUCHER = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_BONUS);
    public static String GET_VOUCHERS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_VOUCHERS);


    /**
     * PROD ENVIROMENT
     */
   /* public static final String URL_BASE = "https://apipos.coppel.cloud/";
    public static final String GET_LOGIN = "appcoppel/api/v1/inicioSesion";
    public static final String GET_PROFILE = "rhconecta/api/v2/perfilColaboradorConsulta";
    public static final String GET_LETTERS_VALIDATE_SIGNATURE = "rhconecta/api/v2/cartasValidarFirma";
    public static final String GET_CONFIG = "rhconecta/api/v2/cartasConfig";
    public static final String GET_VOUCHER = "rhconecta/api/v2/comprobantesNomina";
    public static final String GET_LOANSAVINGFUND = "rhconecta/api/v2/fondoAhorroConsulta";
    public static final String  = "rhconecta/api/v2/recuperacontra";*/

    public static final String SUCCESS = "SUCCESS";

    public static final int PETITION_PAYROLL_VOUCHER_LIST = 1;
    public static final int PETITION_PAYROLL_VOUCHER_SELECTED = 3;

    public static final int PETITION_PAYROLL_VOUCHER_LIST_V2 = 4;

    public static final int CONSTANCE_TYPE_PAYROLL = 1;
    public static final int CONSTANCE_TYPE_SAVING_FUND = 2;
    public static final int CONSTANCE_TYPE_GAS = 3;
    public static final int CONSTANCE_TYPE_PAYROLL_PTU = 4;
    public static final int CONSTANCE_TYPE_ALIMONY = 5;
    public static final int CONSTANCE_TYPE_BONUS = 6;

    public static final int SHIPPING_OPTION_GET = 0;
    public static final int SHIPPING_OPTION_DOWNLOAD_PDF = 1;
    public static final int SHIPPING_OPTION_SEND_EMAIL = 2;
    public static final int TIME_OUT = 60;

    public static void updateConstants() {
        URL_BASE = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), URL_MAIN);
        URL_MAIN_V2 = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.URL_MAIN_V2, FALLBACK_URL_MAIN_V2);
        VERSION_HOME = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.VERSION_HOME, FALLBACK_VERSION);
        VERSION_BENEFITS = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.VERSION_BENEFITS, FALLBACK_VERSION_BENEFITS);
        VERSION_NOMINA = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.VERSION_NOMINA, FALLBACK_VERSION_NOMINA);
        GET_LOGIN = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_LOGIN);
        GET_PROFILE = getOrFallback(ENDPOINT_PROFILE, FALLBACK_ENDPOINT_PROFILE);
        GET_FINGERPRINTS = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_FINGERPRINTS, FALLBACK_ENDPOINT_FINGERPRINTS);
        VERSION_PROFILE_CONST = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.VERSION_PROFILE, FALLBACK_VERSION);
        GET_HOME = getOrFallback(ENDPOINT_HOME, FALLBACK_ENDPOINT_HOME);
        GET_HELP_DESK_SERVICE_AVAILABILITY = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_COLLAGE);
        GET_COMUNICADOS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_COMUNICADOS);
        GET_VISIONARIOS = getOrFallback(ENDPOINT_VISIONARIOS, FALLBACK_ENDPOINT_VISIONARIOS_VIDEOS);
        GET_VISIONARIOS_STAY_HOME = getOrFallback(ENDPOINT_STAYHOME, FALLBACK_ENDPOINT_VISIONARIOS_STAYHOME);
        GET_ENCUESTAS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_ENCUESTAS);
        GET_LETTERS_VALIDATE_SIGNATURE = getOrFallback(ENDPOINT_VALIDARFIRMA, FALLBACK_ENDPOINT_VALIDARFIRMA);
        GET_CONFIG = getOrFallback(ENDPOINT_CARTASCONFIG, FALLBACK_ENDPOINT_CARTASCONFIG);
        GET_LETTER_PREVIEW = getOrFallback(ENDPOINT_PREVIEW, FALLBACK_ENDPOINT_PREVIEW);
        GET_LETTER_GENERATE = getOrFallback(ENDPOINT_CARTASGENERAR, FALLBACK_ENDPOINT_CARTASGENERAR);
        VERSION_LETTERS = getOrFallback("VERSION_LETTERS", FALLBACK_VERSION_LETTERS);
        GET_VOUCHER = getOrFallback(ENDPOINT_NOMINA_DETAIL, FALLBACK_ENDPOINT_NOMINA_DETAIL);
        GET_LOANSAVINGFUND = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_SAVINGS);
        GET_RECOVERY_PASSWORD = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_PASSWORD_RECOVER);
        GET_BENEFITS = getOrFallback(ENDPOINT_BENEFICIOS, GET_BENEFITS_LOCAL);
        GET_BENEFITS_STATES = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_STATES, FALLBACK_ENDPOINT_BENEFITS_STATES);
        GET_BENEFITS_CITIES = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_CITIES, FALLBACK_ENDPOINT_BENEFITS_CITIES);
        GET_BENEFITS_CATEGORIES = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_CATEGORIES, FALLBACK_ENDPOINT_BENEFITS_CATEGORIES);
        GET_BENEFITS_MINI = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_MINI, FALLBACK_ENDPOINT_BENEFITS_MINI);
        GET_BENEFITS_DETAIL = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_DETAIL, FALLBACK_ENDPOINT_BENEFITS_DETAIL);
        GET_BENEFITS_SEARCH = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_SEARCH, FALLBACK_ENDPOINT_BENEFITS_SEARCH);
        GET_BENEFITS_ADVERTISING = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_ADVERTISING, FALLBACK_ENDPOINT_BENEFITS_ADVERTISING);
        GET_BENEFITS_LOCATION = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_LOCATION, FALLBACK_ENDPOINT_BENEFITS_LOCATION);
        GET_BENEFITS_DISCOUNT_CODE = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_DISCOUNT_CODE, FALLBACK_ENDPOINT_BENEFITS_DISCOUNT_CODE);
        GET_BENEFITS_COMPANY_DETAIL = getOrFallback(com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_BENEFITS_COMPANY_DETAIL, FALLBACK_ENDPOINT_BENEFITS_COMPANY_DETAIL);
        GET_WITHDRAWSAVINGS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_WITHDRAWSAVINGS);
        WS_LOGOUT = getOrFallback(ENDPOINT_PROFILE, FALLBACK_ENDPOINT_PROFILE);
        GET_HUELLAS_ADICIONALES = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_ADDITIONALS);
        GET_EXPENSES_TRAVEL = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_EXPENSES_TRAVEL);
        GET_EXPENSES_TRAVEL_COLABORATOR = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_TRAVEL_EXPENSES_COLABORATOR);
        GET_EXPENSES_TRAVEL_GTE = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_TRAVEL_EXPENSES_GTE);
        GET_ENDPOINT_HOLIDAYS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_HOLIDAYS);
        GET_ENDPOINT_HOLIDAY_BONUS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_HOLIDAY_BONUS);
        GET_ENDPOINT_COLLAGES = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_COLLAGE);
        GET_ENDPOINT_VACANCIES = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_VACANCIES);
        GET_ENDPOINT_BENEFIT_CODE = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_BENEFIT_CODE);
        GET_ENDPOINT_QR = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_QR);
        GET_ENDPOINT_SECTION_TIME = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_SECTION_TIME);
        GET_ENDPOINT_LOGIN_APPS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_LOGIN_APPS);
        GET_MY_MOVEMENTS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_MYMOVEMENTS);
        GET_AVAILABLE_VOUCHERS = getOrFallback(ENDPOINT_NOMINA_AVAILABLE, FALLBACK_ENDPOINT_NOMINA_AVAILABLE);
        GET_PAYROLL_VOUCHER = getOrFallback(ENDPOINT_NOMINA_DATES, FALLBACK_ENDPOINT_NOMINA_DATES);
        GET_SAVING_FUND_VOUCHER = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_SAVING_FUND);
        GET_GAS_VOUCHER = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_GAS);
        GET_PENSION_VOUCHER = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_PENSION);
        GET_UTILITIES_VOUCHER = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_UTILITIES);
        GET_BONUS_VOUCHER = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_BONUS);
        GET_VOUCHERS = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), ENDPOINT_VOUCHERS);
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Lectura en vivo de la versión de API por dominio, en vez de depender de los
    // campos VERSION_* de arriba (snapshot que solo se refresca cuando updateConstants()
    // ya corrió). Ver AppConfig.getApiVersionLive() -- un fallback hardcodeado
    // (FALLBACK_VERSION_*) queda obsoleto en cuanto el backend cambie de versión activa.
    // El campo VERSION_* cacheado queda solo como último recurso si Remote Config no
    // tiene el dato activado todavía.
    // ─────────────────────────────────────────────────────────────────────────────
    public static String getVersionHomeLive() {
        String live = com.coppel.rhconecta.dev.business.Configuration.AppConfig.getApiVersionLive("clb-home");
        return (live != null && !live.isEmpty()) ? live : VERSION_HOME;
    }

    public static String getVersionBenefitsLive() {
        String live = com.coppel.rhconecta.dev.business.Configuration.AppConfig.getApiVersionLive("clb-benefits");
        return (live != null && !live.isEmpty()) ? live : VERSION_BENEFITS;
    }

    public static String getVersionNominaLive() {
        String live = com.coppel.rhconecta.dev.business.Configuration.AppConfig.getApiVersionLive("clb-nomina");
        return (live != null && !live.isEmpty()) ? live : VERSION_NOMINA;
    }

    public static String getVersionLettersLive() {
        String live = com.coppel.rhconecta.dev.business.Configuration.AppConfig.getApiVersionLive("clb-cartas");
        return (live != null && !live.isEmpty()) ? live : VERSION_LETTERS;
    }



    public static String getVisionariosEndpointLive() {
        String live = com.coppel.rhconecta.dev.business.Configuration.AppConfig.getVisionariosEndpointLive();
        return (live != null && !live.isEmpty()) ? live : GET_VISIONARIOS;
    }

    public static String getStayHomeEndpointLive() {
        String live = com.coppel.rhconecta.dev.business.Configuration.AppConfig.getStayHomeEndpointLive();
        return (live != null && !live.isEmpty()) ? live : GET_VISIONARIOS_STAY_HOME;
    }

    public static String getVersionVisionariosLive() {
        String live = com.coppel.rhconecta.dev.business.Configuration.AppConfig.getApiVersionLive("clb-visionarios");
        return (live != null && !live.isEmpty()) ? live : FALLBACK_VERSION_VISIONARIOS;
    }
}
