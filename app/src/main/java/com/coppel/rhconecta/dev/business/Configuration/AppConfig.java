package com.coppel.rhconecta.dev.business.Configuration;

import static com.coppel.rhconecta.dev.system.context.AppContext.getApplicationContext;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.util.Log;

import com.coppel.rhconecta.dev.CoppelApp;
import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.utils.CustomCallBack;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.gson.JsonObject;


/**
 * Created on 23/08/2016.
 *
 * @author fausto@kokonutstudio
 * @version 1.0
 * <p>
 * Clase para definir las constantes utilizadas en la aplicación.
 */
public class AppConfig {

    public static final int ANDROID_OS = 1;

    public static final String ENDPOINT_WITHDRAWSAVINGS = "ENDPOINT_WITHDRAWSAVINGS";
    public static final String ENDPOINT_BENEFICIOS = "ENDPOINT_BENEFICIOS";
    public static final String ENDPOINT_BENEFITS_STATES = "ENDPOINT_BENEFITS_STATES";
    public static final String ENDPOINT_BENEFITS_CITIES = "ENDPOINT_BENEFITS_CITIES";
    public static final String ENDPOINT_BENEFITS_CATEGORIES = "ENDPOINT_BENEFITS_CATEGORIES";
    public static final String ENDPOINT_BENEFITS_MINI = "ENDPOINT_BENEFITS_MINI";
    public static final String ENDPOINT_BENEFITS_DETAIL = "ENDPOINT_BENEFITS_DETAIL";
    public static final String ENDPOINT_BENEFITS_SEARCH = "ENDPOINT_BENEFITS_SEARCH";
    public static final String ENDPOINT_BENEFITS_ADVERTISING = "ENDPOINT_BENEFITS_ADVERTISING";
    public static final String ENDPOINT_BENEFITS_LOCATION = "ENDPOINT_BENEFITS_LOCATION";
    public static final String ENDPOINT_BENEFITS_DISCOUNT_CODE = "ENDPOINT_BENEFITS_DISCOUNT_CODE";
    public static final String ENDPOINT_BENEFITS_COMPANY_DETAIL = "ENDPOINT_BENEFITS_COMPANY_DETAIL";
    public static final String ENDPOINT_VALIDARFIRMA = "ENDPOINT_VALIDARFIRMA";
    public static final String ENDPOINT_PREVIEW = "ENDPOINT_PREVIEW";
    public static final String ENDPOINT_CARTASGENERAR = "ENDPOINT_CARTASGENERAR";
    public static final String ENDPOINT_CARTASCONFIG = "ENDPOINT_CARTASCONFIG";
    public static final String ENDPOINT_PAYSHEET = "ENDPOINT_PAYSHEET";
    public static final String ENDPOINT_SAVINGS = "ENDPOINT_SAVINGS";
    public static final String ENDPOINT_PROFILE = "ENDPOINT_PROFILE";
    public static final String ENDPOINT_HOME = "ENDPOINT_HOME";
    public static final String ENDPOINT_COMUNICADOS = "ENDPOINT_COMUNICADOS";
    public static final String ENDPOINT_VISIONARIOS = "ENDPOINT_VISIONARIOS";
    public static final String ENDPOINT_STAYHOME = "ENDPOINT_STAYHOME";
    public static final String ENDPOINT_ENCUESTAS = "ENDPOINT_ENCUESTAS";
    public static final String ENDPOINT_PASSWORD_RECOVER = "ENDPOINT_PASSWORD_RECOVER";
    public static final String ENDPOINT_LOGIN = "ENDPOINT_LOGIN";
    public static final String URL_MAIN_LOGIN = "URL_MAIN_LOGIN";
    public static final String URL_MAIN = "URL_MAIN";
    public static final String URL_COVID_SURVEY = "URL_COVID_SURVEY";
    public static final String ENDPOINTS_V2 = "Endpoints_V2";
    public static final String URL_MAIN_V2 = "URL_MAINV2";
    public static final String VERSION_HOME = "VERSION_HOME";
    public static final String VERSION_BENEFITS = "VERSION_BENEFITS";
    public static final String VERSION_PROFILE = "VERSION_PROFILE";
    public static final String ENDPOINT_FINGERPRINTS = "ENDPOINT_FINGERPRINTS";

    public static final String ENDPOINT_EXPENSES_TRAVEL = "ENDPOINT_TRAVEL_EXPENSES";
    public static final String ENDPOINT_TRAVEL_EXPENSES_COLABORATOR = "ENDPOINT_TRAVEL_EXPENSES_COLABORATOR";
    public static final String ENDPOINT_TRAVEL_EXPENSES_GTE = "ENDPOINT_TRAVEL_EXPENSES_GTE";

    public static final String ENDPOINT_HOLIDAYS = "ENDPOINT_HOLIDAYS";
    public static final String ENDPOINT_HOLIDAY_BONUS = "ENDPOINT_HOLIDAY_BONUS";
    public static final String ENDPOINT_COLLAGE = "ENDPOINT_COLLAGE";
    public static final String ENDPOINT_QR = "ENDPOINT_QR";
    public static final String ENDPOINT_BENEFIT_CODE = "ENDPOINT_BENEFIT_CODE";
    public static final String ENDPOINT_SECTION_TIME = "ENDPOINT_SECTION_TIME";
    public static final String ENDPOINT_LOGIN_APPS = "ENDPOINT_LOGIN_APPS";
    public static final String ENDPOINT_ADDITIONALS = "ENDPOINT__ADDITIONALS";

    //VISIONARIOS
    public static final String VISIONARIOS_URL = "VISIONARIOS_URL";
    public static final String APLICACION_KEY = "APLICACION_KEY";


    public static final int CLAVE_LETTER_MAX = 4;

    /*Bloqueo de módulos*/
    public static final String BLOCK_SAVINGS = "BLOCK_SAVINGS";
    public static final String BLOCK_PAYSHEET = "BLOCK_PAYSHEET";
    public static final String BLOCK_CARTASCONFIG = "BLOCK_CARTASCONFIG";
    public static final String BLOCK_BENEFICIOS = "BLOCK_BENEFICIOS";
    public static final String BLOCK_TRAVEL_EXPENSES = "BLOCK_TRAVEL_EXPENSES";
    public static final String BLOCK_HOLIDAYS = "BLOCK_HOLIDAYS";
    public static final String BLOCK_PROFILE = "BLOCK_PROFILE";
    public static final String BLOCK_VISIONARIOS = "BLOCK_VISIONARIOS";
    public static final String BLOCK_STAYHOME = "BLOCK_STAYHOME";
    public static final String BLOCK_COMUNICADOS = "BLOCK_COMUNICADOS";
    public static final String BLOCK_ENCUESTAS = "BLOCK_ENCUESTAS";
    public static final String BLOCK_QR = "BLOCK_QR";
    public static final String BLOCK_COVID_SURVEY = "BLOCK_COVID_SURVEY";
    public static final String MESSAGE_FOR_BLOCK = "MESSAGE_FOR_BLOCK";
    public static final String BLOCK_COCREA = "BLOCK_COCREA";
    public static final String BLOCK_WHEATHER = "BLOCK_WHEATER";
    public static final String BLOCK_FUND_WITHDRAW = "BLOCK_FUND_WITHDRAW";
    public static final String BLOCK_FUND_PAY = "BLOCK_FUND_PAY";
    public static final String BLOCK_FUND_ADDITIONALS = "BLOCK_FUND_ADDITIONALS";
    public static final String BLOCK_LETTER_PROOF = "BLOCK_LETTER_PROOF";
    public static final String BLOCK_LETTER_VISA = "BLOCK_LETTER_VISA";
    public static final String BLOCK_LETTER_CREDIT = "BLOCK_LETTER_CREDIT";
    public static final String BLOCK_LETTER_INFONAVIT = "BLOCK_LETTER_INFONAVIT";
    public static final String BLOCK_LETTER_IMSS = "BLOCK_LETTER_IMSS";
    public static final String BLOCK_LETTER_KINDER = "BLOCK_LETTER_KINDER";
    public static final String BLOCK_VOUCHER_PAYROLL = "BLOCK_VOUCHER_PAYROLL";
    public static final String BLOCK_VOUCHER_BONUS = "BLOCK_VOUCHER_BONUS";
    public static final String BLOCK_VOUCHER_GAS = "BLOCK_VOUCHER_GAS";
    public static final String BLOCK_VOUCHER_PTU = "BLOCK_VOUCHER_PTU";
    public static final String BLOCK_VOUCHER_ALLOWANCE = "BLOCK_VOUCHER_ALLOWANCE";
    public static final String BLOCK_VOUCHER_FUND = "BLOCK_VOUCHER_FUND";
    public static final String BLOCK_TRAVEL_MANAGER_AUTHORIZE = "BLOCK_TRAVEL_MANAGER_AUTHORIZE";
    public static final String BLOCK_TRAVEL_MANAGER_CONTROLS = "BLOCK_TRAVEL_MANAGER_CONTROLS";
    public static final String BLOCK_HOLIDAYS_MANAGER_REQUEST = "BLOCK_HOLIDAYS_MANAGER_REQUEST";
    public static final String BLOCK_HOLIDAYS_MANAGER_CALENDAR = "BLOCK_HOLIDAYS_MANAGER_CALENDAR";
    public static final String BLOCK_HOLIDAYS_MANAGER_ADDITIONAL = "BLOCK_HOLIDAYS_MANAGER_ADDITIONAL";
    public static final String ENDPOINT_VACANCIES = "ENDPOINT_VACANT";
    public static final String BLOCK_VACANCIES = "BLOCK_VACANT";
    public static final String BLOCK_VACANCIES_MESSAGE = "BLOCK_VACANT_MESSAGE";
    public static final String BLOCK_MY_MOVEMENTS = "BLOCK_MYMOVEMENTS";
    public static final String BLOCK_MYMOVEMENTS_MESSAGE = "BLOCK_MYMOVEMENTS_MESSAGE";
    public static final String BLOCK_CELULA = "BLOCK_CELULA_ICON";
    public static final String BLOCK_BADGE = "BLOCK_BADGE";
    public static final String BLOCK_CONVENCION = "BLOCK_CONVENCION";
    public static final String BLOCK_MESSAGE_CALCULATOR = "BLOCK_MESSAGE_CALCULATOR";
    public static final String BLOCK_CALCULATOR = "BLOCK_CALCULATOR";
    public static final String BLOCK_BIENESTAR_INTEGRAL = "BLOCK_BIENESTAR_INTEGRAL";
    public static final String YES = "YES";
    public static final String NO = "NO";

    public static final String BLOCK_MESSAGE_PROFILE = "BLOCK_MESSAGE_PROFILE";
    public static final String BLOCK_MESSAGE_SAVINGS = "BLOCK_MESSAGE_SAVINGS";
    public static final String BLOCK_MESSAGE_PAYSHEET = "BLOCK_MESSAGE_PAYSHEET";
    public static final String BLOCK_MESSAGE_CARTASCONFIG = "BLOCK_MESSAGE_CARTASCONFIG";
    public static final String BLOCK_MESSAGE_BENEFICIOS = "BLOCK_MESSAGE_BENEFICIOS";
    public static final String BLOCK_MESSAGE_TRAVEL_EXPENSES = "BLOCK_MESSAGE_TRAVEL_EXPENSES";
    public static final String BLOCK_MESSAGE_HOLIDAYS = "BLOCK_MESSAGE_HOLIDAYS";
    public static final String BLOCK_MESSAGE_VISIONARIOS = "BLOCK_MESSAGE_VISIONARIOS";
    public static final String BLOCK_MESSAGE_COMUNICADOS = "BLOCK_MESSAGE_COMUNICADOS";
    public static final String BLOCK_MESSAGE_ENCUESTAS = "BLOCK_MESSAGE_ENCUESTAS";
    public static final String BLOCK_MESSAGE_COLLAGE = "BLOCK_MESSAGE_COLLAGE";
    public static final String BLOCK_MESSAGE_QR = "BLOCK_MESSAGE_QR";
    public static final String BLOCK_MESSAGE_STAYHOME = "BLOCK_MESSAGE_STAYHOME";
    public static final String BLOCK_MESSAGE_COVID_SURVEY = "BLOCK_MESSAGE_COVID_SURVEY";
    public static final String BLOCK_FUND_WITHDRAW_MESSAGE = "BLOCK_FUND_WITHDRAW_MESSAGE";
    public static final String BLOCK_FUND_PAY_MESSAGE = "BLOCK_FUND_PAY_MESSAGE";
    public static final String BLOCK_FUND_ADDITIONALS_MESSAGE = "BLOCK_FUND_ADDITIONALS_MESSAGE";
    public static final String BLOCK_LETTER_PROOF_MEESAGE = "BLOCK_LETTER_PROOF_MEESAGE";
    public static final String BLOCK_LETTER_VISA_MEESAGE = "BLOCK_LETTER_VISA_MEESAGE";
    public static final String BLOCK_LETTER_CREDIT_MESSAGE = "BLOCK_LETTER_CREDIT_MESSAGE";
    public static final String BLOCK_LETTER_INFONAVIT_MESSAGE = "BLOCK_LETTER_INFONAVIT_MESSAGE";
    public static final String BLOCK_LETTER_IMSS_MESSAGE = "BLOCK_LETTER_IMSS_MESSAGE";
    public static final String BLOCK_LETTER_KINDER_MESSAGE = "BLOCK_LETTER_KINDER_MESSAGE";
    public static final String BLOCK_VOUCHER_PAYROLL_MESSAGE = "BLOCK_VOUCHER_PAYROLL_MESSAGE";
    public static final String BLOCK_VOUCHER_BONUS_MESSAGE = "BLOCK_VOUCHER_BONUS_MESSAGE";
    public static final String BLOCK_VOUCHER_GAS_MESSAGE = "BLOCK_VOUCHER_GAS_MESSAGE";
    public static final String BLOCK_VOUCHER_PTU_MESSAGE = "BLOCK_VOUCHER_PTU_MESSAGE";
    public static final String BLOCK_VOUCHER_ALLOWANCE_MESSAGE = "BLOCK_VOUCHER_ALLOWANCE_MESSAGE";
    public static final String BLOCK_VOUCHER_FUND_MESSAGE = "BLOCK_VOUCHER_FUND_MESSAGE";
    public static final String BLOCK_TRAVEL_MANAGER_AUTHORIZE_MESSAGE = "BLOCK_TRAVEL_MANAGER_AUTHORIZE_MESSAGE";
    public static final String BLOCK_TRAVEL_MANAGER_CONTROLS_MESSAGE = "BLOCK_TRAVEL_MANAGER_CONTROLS_MESSAGE";
    public static final String BLOCK_HOLIDAYS_MANAGER_REQUEST_MESSAGE = "BLOCK_HOLIDAYS_MANAGER_REQUEST_MESSAGE";
    public static final String BLOCK_HOLIDAYS_MANAGER_CALENDAR_MESSAGE = "BLOCK_HOLIDAYS_MANAGER_CALENDAR_MESSAGE";
    public static final String BLOCK_HOLIDAYS_MANAGER_ADDITIONAL_MESSAGE = "BLOCK_HOLIDAYS_MANAGER_ADDITIONAL_MESSAGE";

    public static final String TITLE_COCREA = "TITLE_COCREA";
    public static final String ENDPOINT_COCREA = "URL_COCREA";
    public static final String ENDPOINT_COCREA_STORE = "URL_COCREA_STORE";

    public static final String BLOCK_COLLAGE = "BLOCK_COLLAGE";

    public static final String TITLE_WHEATHER = "TITLE_WHEATHER";
    public static final String ENDPOINT_WHEATHER = "END_POINT_WEATHER";
    public static final String ENDPOINT_MYMOVEMENTS = "ENDPOINT_MYMOVEMENTS";
    public static final String ENDPOINT_LINEA_DE_DENUNCIA = "URL_LINEA_DE_DENUNCIA";
    public static final String BLOCK_LINEA_DE_DENUNCIA = "BLOCK_LINEA_DE_DENUNCIA";
    public static final String BLOCK_SECTION_TIME = "BLOCK_SECTION_TIME";
    public static final String BLOCK_HUELLASAD = "BLOCK_HUELLASAD";


    //comprobantes
    public static final String VERSION_NOMINA = "clb-nomina-api-version";
    public static final String ENDPOINT_NOMINA = "ENDPOINT_NOMINA";
    public static final String ENDPOINT_NOMINA_AVAILABLE = "ENDPOINT_NOMINA_AVAILABLE";
    public static final String ENDPOINT_NOMINA_DATES = "ENDPOINT_NOMINA_DATES";
    public static final String ENDPOINT_NOMINA_DETAIL = "ENDPOINT_NOMINA_DETAIL";
    public static final String ENDPOINT_SAVING_FUND = "ENDPOINT_SAVING_FUND";
    public static final String ENDPOINT_GAS = "ENDPOINT_GAS";
    public static final String ENDPOINT_UTILITIES = "ENDPOINT_UTILITIES";
    public static final String ENDPOINT_PENSION = "ENDPOINT_PENSION";
    public static final String ENDPOINT_BONUS = "ENDPOINT_BONUS";
    public static final String ENDPOINT_VOUCHERS = "ENDPOINT_VOUCHERS";
    //
    public static final String ENDPOINT_LINKS = "links_externos";
    public static final String ENDPOINT_ZENDESK_CONFIG = "ZENDEX_HORARIO_CONFIG";
    public static final String ENDPOINT_GENERAL_CONFIGURATION = "configuracion_general";
    public static final String ENDPOINT_AES = "AES";
    public static final String FLAG_ICONS = "FLAG_ICONS";
    public static final String USER_ACCESS = "USER_ACCESS";
    public static final String ENDPOINT_CALCULATOR = "ENDPOINT_CALCULATOR";
    public static final String ENDPOINT_CALCULATOR_WEEKS = "ENDPOINT_CALCULATOR_WEEKS";
    public static final String ENDPOINT_CALCULATOR_STEP = "ENDPOINT_CALCULATOR_STEP";
    public static final String ENDPOINT_CALCULATOR_RATING = "ENDPOINT_CALCULATOR_RATING";
    public static final String ENDPOINT_CALCULATOR_ESTIMATE = "ENDPOINT_CALCULATOR_ESTIMATE";
    public static final String BLOCK_LETTER_SELLO = "BLOCK_LETTER_SELLO";
    public static final String ENDPOINTS = "endpoints";
    public static final String APP_CONFIG = "AppConfig";
    public static final String STR_CLB_PERFIL = "clb-perfil";
    public static final String STR_API_VERSION ="api-version";
    /**
     * Se almacenan los endpoints
     */
    public static void setEndpointConfig(FirebaseRemoteConfig mFirebaseRemoteConfig, CustomCallBack callBack) {

        try {
            String fondoConsulta = mFirebaseRemoteConfig.getString(ENDPOINT_WITHDRAWSAVINGS);
            String beneficios = mFirebaseRemoteConfig.getString(ENDPOINT_BENEFICIOS);
            String validarFirma = mFirebaseRemoteConfig.getString(ENDPOINT_VALIDARFIRMA);
            String preview = mFirebaseRemoteConfig.getString(ENDPOINT_PREVIEW);
            String cartasgenerar = mFirebaseRemoteConfig.getString(ENDPOINT_CARTASGENERAR);
            String cartasconfig = mFirebaseRemoteConfig.getString(ENDPOINT_CARTASCONFIG);
            String paysheet = mFirebaseRemoteConfig.getString(ENDPOINT_PAYSHEET);
            String savings = mFirebaseRemoteConfig.getString(ENDPOINT_SAVINGS);
            String qr = mFirebaseRemoteConfig.getString(ENDPOINT_QR);
            String benefitsCompanyDetail = mFirebaseRemoteConfig.getString(ENDPOINT_BENEFITS_COMPANY_DETAIL);
            String benefitCode = mFirebaseRemoteConfig.getString(ENDPOINT_BENEFIT_CODE);
            String loginApps = mFirebaseRemoteConfig.getString(ENDPOINT_LOGIN_APPS);
            String sectionTime = mFirebaseRemoteConfig.getString(ENDPOINT_SECTION_TIME);
            String profile = mFirebaseRemoteConfig.getString(ENDPOINT_PROFILE);
            String home = mFirebaseRemoteConfig.getString(ENDPOINT_HOME);
            String comunicados = mFirebaseRemoteConfig.getString(ENDPOINT_COMUNICADOS);
            
            String endpointsV2Str = mFirebaseRemoteConfig.getString(ENDPOINTS_V2);
            if (endpointsV2Str != null && !endpointsV2Str.isEmpty()) {
                AppUtilities.saveJsonObjectInSharedPreferences(getApplicationContext(), ENDPOINTS_V2, endpointsV2Str);
                org.json.JSONObject endpointsV2Json = new org.json.JSONObject(endpointsV2Str);
                try {
                    if (endpointsV2Json.has("clb-home")) {
                        org.json.JSONObject clbHome = endpointsV2Json.getJSONObject("clb-home");
                        String apiVersionHome = clbHome.getString(STR_API_VERSION);
                        org.json.JSONObject endpointsObj = clbHome.getJSONObject(ENDPOINTS);
                        home = endpointsObj.getString("home");
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), VERSION_HOME, apiVersionHome);
                    } else {
                        // Fallback local si Firebase no carga clb-home
                        String savedVersionHome = AppUtilities.getStringFromSharedPreferences(getApplicationContext(), VERSION_HOME);
                        if (savedVersionHome == null || savedVersionHome.isEmpty()) {
                            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), VERSION_HOME, "v2");
                        }
                        String savedHome = AppUtilities.getStringFromSharedPreferences(getApplicationContext(), ENDPOINT_HOME);
                        if (savedHome == null || savedHome.isEmpty()) {
                            home = "/home/api/visionarios/home";
                            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_HOME, home);
                        }
                    }
                } catch (Exception e) {
                    Log.e(APP_CONFIG, "Error parseando clb-home de Endpoints_V2", e);
                }
                try {
                    if (endpointsV2Json.has("clb-benefits")) {
                        org.json.JSONObject clbBenefits = endpointsV2Json.getJSONObject("clb-benefits");
                        String apiVersionBenefits = clbBenefits.getString(STR_API_VERSION);
                        org.json.JSONObject endpointsBenefitsObj = clbBenefits.getJSONObject(ENDPOINTS);

                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BENEFITS_STATES, endpointsBenefitsObj.optString("states", ""));
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BENEFITS_CITIES, endpointsBenefitsObj.optString("citiesByState", ""));
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BENEFITS_CATEGORIES, endpointsBenefitsObj.optString("categoriesByCity", ""));
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BENEFITS_MINI, endpointsBenefitsObj.optString("miniBenefits", ""));
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BENEFITS_DETAIL, endpointsBenefitsObj.optString("benefitDetail", ""));
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BENEFITS_SEARCH, endpointsBenefitsObj.optString("search", ""));
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BENEFITS_ADVERTISING, endpointsBenefitsObj.optString("advertising", ""));
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BENEFITS_LOCATION, endpointsBenefitsObj.optString("location", ""));
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BENEFITS_DISCOUNT_CODE, endpointsBenefitsObj.optString("discountCode", ""));

                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), VERSION_BENEFITS, apiVersionBenefits);
                    }
                } catch (Exception e) {
                    Log.e(APP_CONFIG, "Error parseando clb-benefits de Endpoints_V2", e);
                }
                try {
                    if (endpointsV2Json.has(STR_CLB_PERFIL)) {
                        org.json.JSONObject clbPerfilBiz = endpointsV2Json.getJSONObject(STR_CLB_PERFIL);
                        String apiVersionProfile = clbPerfilBiz.getString(STR_API_VERSION);
                        org.json.JSONObject endpointsPerfilObj = clbPerfilBiz.getJSONObject(ENDPOINTS);
                        profile = endpointsPerfilObj.optString("profile", profile);
                        String fingerprintsEndpoint = endpointsPerfilObj.optString("fingerprints", "");
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_PROFILE, profile);
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_FINGERPRINTS, fingerprintsEndpoint);
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), VERSION_PROFILE, apiVersionProfile);
                    }
                } catch (Exception e) {
                    Log.e(APP_CONFIG, "Error parseando clb-perfil de Endpoints_V2", e);
                    FirebaseCrashlytics.getInstance().recordException(e);
                }
                if (endpointsV2Json.has("clb-cartas")) {
                    org.json.JSONObject clbCartas = endpointsV2Json.getJSONObject("clb-cartas");
                    String apiVersionCartas = clbCartas.optString(STR_API_VERSION, "");
                    org.json.JSONObject endpointsCartasObj = clbCartas.optJSONObject(ENDPOINTS);
                    if (endpointsCartasObj != null) {
                        String tmpCartasconfig = endpointsCartasObj.optString("initial-data", "");
                        String tmpCartasgenerar = endpointsCartasObj.optString("generate-letter", "");
                        String tmpPreview = endpointsCartasObj.optString("preview", "");
                        String tmpValidarFirma = endpointsCartasObj.optString("remaining-letters", "");
                        if (!tmpCartasconfig.isEmpty()) cartasconfig = tmpCartasconfig;
                        if (!tmpCartasgenerar.isEmpty()) cartasgenerar = tmpCartasgenerar;
                        if (!tmpPreview.isEmpty()) preview = tmpPreview;
                        if (!tmpValidarFirma.isEmpty()) validarFirma = tmpValidarFirma;
                    }
                    if (!apiVersionCartas.isEmpty()) {
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), "VERSION_LETTERS", apiVersionCartas);
                    }
                }
                try {
                    if (endpointsV2Json.has("clb-nomina")) {
                        org.json.JSONObject clbNomina = endpointsV2Json.getJSONObject("clb-nomina");
                        String apiVersionNomina = clbNomina.optString(STR_API_VERSION, "v2");
                        org.json.JSONObject endpointsObj = clbNomina.getJSONObject(ENDPOINTS);
                        String nominaAvailable = endpointsObj.optString("available", "");
                        String nominaDates = endpointsObj.optString("dates", "");
                        String nominaDetail = endpointsObj.optString("detail", "");
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_NOMINA_AVAILABLE, nominaAvailable);
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_NOMINA_DATES, nominaDates);
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_NOMINA_DETAIL, nominaDetail);
                        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), VERSION_NOMINA, apiVersionNomina);
                        // Actualizar campos estáticos de ServicesConstants en tiempo real
                        com.coppel.rhconecta.dev.business.utils.ServicesConstants.GET_AVAILABLE_VOUCHERS = nominaAvailable;
                        com.coppel.rhconecta.dev.business.utils.ServicesConstants.GET_PAYROLL_VOUCHER = nominaDates;
                        com.coppel.rhconecta.dev.business.utils.ServicesConstants.GET_VOUCHER = nominaDetail;
                    }
                } catch (Exception e) {
                    Log.e(APP_CONFIG, "Error parseando clb-nomina de Endpoints_V2", e);
                }
            }
            String visionarios = mFirebaseRemoteConfig.getString(ENDPOINT_VISIONARIOS);
            String stayHome = mFirebaseRemoteConfig.getString(ENDPOINT_STAYHOME);
            String encuestas = mFirebaseRemoteConfig.getString(ENDPOINT_ENCUESTAS);
            String passrecover = mFirebaseRemoteConfig.getString(ENDPOINT_PASSWORD_RECOVER);
            String login = mFirebaseRemoteConfig.getString(ENDPOINT_LOGIN);
            String mainLogin = mFirebaseRemoteConfig.getString(URL_MAIN_LOGIN);
            String urlMain = mFirebaseRemoteConfig.getString(URL_MAIN);
            String urlMainV2 = mFirebaseRemoteConfig.getString(URL_MAIN_V2);
            String urlWheather = mFirebaseRemoteConfig.getString(ENDPOINT_WHEATHER);
            String myMovementsEndPoint = mFirebaseRemoteConfig.getString(ENDPOINT_MYMOVEMENTS);

            String huellasAdicionales = mFirebaseRemoteConfig.getString(ENDPOINT_ADDITIONALS);
            String vacanciesEndPoint = mFirebaseRemoteConfig.getString(ENDPOINT_VACANCIES);

            String calculatorEndpoint = mFirebaseRemoteConfig.getString(ENDPOINT_CALCULATOR);
            String calculatorEndpointWeek = mFirebaseRemoteConfig.getString(ENDPOINT_CALCULATOR_WEEKS);
            String calculatorEndpointStep = mFirebaseRemoteConfig.getString(ENDPOINT_CALCULATOR_STEP);
            String calculatorEndpointRating = mFirebaseRemoteConfig.getString(ENDPOINT_CALCULATOR_RATING);
            String calculatorEndpointEstimate = mFirebaseRemoteConfig.getString(ENDPOINT_CALCULATOR_ESTIMATE);


            String urlCoCrea = mFirebaseRemoteConfig.getString(ENDPOINT_COCREA);
            String urlCoCreaSite = mFirebaseRemoteConfig.getString(ENDPOINT_COCREA_STORE);

            String expensesTravel = mFirebaseRemoteConfig.getString(ENDPOINT_EXPENSES_TRAVEL);
            String expensesTravelColaborator = mFirebaseRemoteConfig.getString(ENDPOINT_TRAVEL_EXPENSES_COLABORATOR);
            String expensesTravelGte = mFirebaseRemoteConfig.getString(ENDPOINT_TRAVEL_EXPENSES_GTE);
            String holidays = mFirebaseRemoteConfig.getString(ENDPOINT_HOLIDAYS);
            String holidayBonus = mFirebaseRemoteConfig.getString(ENDPOINT_HOLIDAY_BONUS);
            String collage = mFirebaseRemoteConfig.getString(ENDPOINT_COLLAGE);

            String urlLineaDenuncia = mFirebaseRemoteConfig.getString(ENDPOINT_LINEA_DE_DENUNCIA);

            //comprobantes
            String payrollVoucher = mFirebaseRemoteConfig.getString(ENDPOINT_NOMINA);
            String savingFund = mFirebaseRemoteConfig.getString(ENDPOINT_SAVING_FUND);
            String gas = mFirebaseRemoteConfig.getString(ENDPOINT_GAS);
            String pension = mFirebaseRemoteConfig.getString(ENDPOINT_PENSION);
            String utilities = mFirebaseRemoteConfig.getString(ENDPOINT_UTILITIES);
            String bonus = mFirebaseRemoteConfig.getString(ENDPOINT_BONUS);
            String vouchers = mFirebaseRemoteConfig.getString(ENDPOINT_VOUCHERS);

            //LINK EXTERNOS
            String linksExternos = mFirebaseRemoteConfig.getString(ENDPOINT_LINKS);

            //ZENDESK CONFIGURACION
            String zendeskConfiguration = mFirebaseRemoteConfig.getString(ENDPOINT_ZENDESK_CONFIG);

            //GENERAL CONFIGURATION
            String generalConfiguration = mFirebaseRemoteConfig.getString(ENDPOINT_GENERAL_CONFIGURATION);
            String aesConfiguration = mFirebaseRemoteConfig.getString(ENDPOINT_AES);
            String flagIcons = mFirebaseRemoteConfig.getString(FLAG_ICONS);
            String userAccess = mFirebaseRemoteConfig.getString(USER_ACCESS);

            //VISIONARIOS
            String visionariosUrl = mFirebaseRemoteConfig.getString(VISIONARIOS_URL);
            String aplicacionKey = mFirebaseRemoteConfig.getString(APLICACION_KEY);

            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_WITHDRAWSAVINGS, fondoConsulta);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BENEFICIOS, beneficios);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_VALIDARFIRMA, validarFirma);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_PREVIEW, preview);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_CARTASGENERAR, cartasgenerar);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_CARTASCONFIG, cartasconfig);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_PAYSHEET, paysheet);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_SAVINGS, savings);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_PROFILE, profile);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_HOME, home);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_COMUNICADOS, comunicados);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_VISIONARIOS, visionarios);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_STAYHOME, stayHome);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_ENCUESTAS, encuestas);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_PASSWORD_RECOVER, passrecover);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_LOGIN, login);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), URL_MAIN_LOGIN, mainLogin);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), URL_MAIN, urlMain);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), URL_MAIN_V2, urlMainV2);
            //AppUtilities.saveStringInSharedPreferences(getApplicationContext(), URL_MAIN, "https://colabapp.coppel.io"); //Modificaciones Antonio
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_EXPENSES_TRAVEL, expensesTravel);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_TRAVEL_EXPENSES_COLABORATOR, expensesTravelColaborator);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_TRAVEL_EXPENSES_GTE, expensesTravelGte);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_HOLIDAYS, holidays);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_HOLIDAY_BONUS, holidayBonus);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_QR, qr);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BENEFITS_COMPANY_DETAIL, benefitsCompanyDetail);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BENEFIT_CODE, benefitCode);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_LOGIN_APPS, loginApps);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_SECTION_TIME, sectionTime);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_COLLAGE, collage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_COCREA, urlCoCrea);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_COCREA_STORE, urlCoCreaSite);

            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_ADDITIONALS, huellasAdicionales);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_WHEATHER, urlWheather);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_VACANCIES, vacanciesEndPoint);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_MYMOVEMENTS, myMovementsEndPoint);
            //VISIONARIOS
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), VISIONARIOS_URL, visionariosUrl);
            //AppUtilities.saveStringInSharedPreferences(getApplicationContext(), VISIONARIOS_URL, "https://colabapp.coppel.io"); //Modificaciones Antonio
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), APLICACION_KEY, aplicacionKey);

            //CALCULATOR
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(),ENDPOINT_CALCULATOR, calculatorEndpoint);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_CALCULATOR_WEEKS, calculatorEndpointWeek);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_CALCULATOR_STEP, calculatorEndpointStep);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_CALCULATOR_RATING, calculatorEndpointRating);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_CALCULATOR_ESTIMATE, calculatorEndpointEstimate);

            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_LINEA_DE_DENUNCIA, urlLineaDenuncia);

            //Comprobantes
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_NOMINA, payrollVoucher);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_SAVING_FUND, savingFund);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_GAS, gas);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_PENSION, pension);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_UTILITIES, utilities);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_BONUS, bonus);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), ENDPOINT_VOUCHERS, vouchers);

            //LINKS Externos
            AppUtilities.saveJsonObjectInSharedPreferences(getApplicationContext(), ENDPOINT_LINKS, linksExternos);

            //Horarios Zendesk
            AppUtilities.saveJsonObjectInSharedPreferences(getApplicationContext(), ENDPOINT_ZENDESK_CONFIG, zendeskConfiguration);

            //General configuration
            AppUtilities.saveJsonObjectInSharedPreferences(getApplicationContext(), ENDPOINT_GENERAL_CONFIGURATION, generalConfiguration);
            //AES CONFIGURATION
            AppUtilities.saveJsonObjectInSharedPreferences(getApplicationContext(), ENDPOINT_AES, aesConfiguration);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), FLAG_ICONS, flagIcons);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), USER_ACCESS, userAccess);

            /*Bloquear modulos*/
            String blockSaving = mFirebaseRemoteConfig.getString(BLOCK_SAVINGS);
            String blockPaysheet = mFirebaseRemoteConfig.getString(BLOCK_PAYSHEET);
            String blockLetters = mFirebaseRemoteConfig.getString(BLOCK_CARTASCONFIG);
            String blockBenefits = mFirebaseRemoteConfig.getString(BLOCK_BENEFICIOS);
            String blockTravel = mFirebaseRemoteConfig.getString(BLOCK_TRAVEL_EXPENSES);
            String blockHoliday = mFirebaseRemoteConfig.getString(BLOCK_HOLIDAYS);
            String blockProfile = mFirebaseRemoteConfig.getString(BLOCK_PROFILE);
            String blockVisionarios = mFirebaseRemoteConfig.getString(BLOCK_VISIONARIOS);
            String blockStayhome = mFirebaseRemoteConfig.getString(BLOCK_STAYHOME);
            String blockCommunication = mFirebaseRemoteConfig.getString(BLOCK_COMUNICADOS);
            String blockSurveys = mFirebaseRemoteConfig.getString(BLOCK_ENCUESTAS);
            String blockMessage = mFirebaseRemoteConfig.getString(MESSAGE_FOR_BLOCK);
            String blockCollage = mFirebaseRemoteConfig.getString(BLOCK_COLLAGE);
            String blockGr = mFirebaseRemoteConfig.getString(BLOCK_QR);
            String blockCoCrea = mFirebaseRemoteConfig.getString(BLOCK_COCREA);
            String blockTitleCoCrea = mFirebaseRemoteConfig.getString(TITLE_COCREA);
            String blockWheather = mFirebaseRemoteConfig.getString(BLOCK_WHEATHER);
            String blockCovidSurvey = mFirebaseRemoteConfig.getString(BLOCK_COVID_SURVEY);
            String blockTitleWheather = mFirebaseRemoteConfig.getString(TITLE_WHEATHER);
            String blockFundWithdram = mFirebaseRemoteConfig.getString(BLOCK_FUND_WITHDRAW);
            String blockFundPay = mFirebaseRemoteConfig.getString(BLOCK_FUND_PAY);
            String blockFundAdditionals = mFirebaseRemoteConfig.getString(BLOCK_FUND_ADDITIONALS);
            String blockLetterProof = mFirebaseRemoteConfig.getString(BLOCK_LETTER_PROOF);
            String blockLetterVisa = mFirebaseRemoteConfig.getString(BLOCK_LETTER_VISA);
            String blockLetterCredit = mFirebaseRemoteConfig.getString(BLOCK_LETTER_CREDIT);
            String blockLetterInfonavit = mFirebaseRemoteConfig.getString(BLOCK_LETTER_INFONAVIT);
            String blockLetterIMSS = mFirebaseRemoteConfig.getString(BLOCK_LETTER_IMSS);
            String blockLetterKinder = mFirebaseRemoteConfig.getString(BLOCK_LETTER_KINDER);
            String blockVoucherPayroll = mFirebaseRemoteConfig.getString(BLOCK_VOUCHER_PAYROLL);
            String blockVoucherBonus = mFirebaseRemoteConfig.getString(BLOCK_VOUCHER_BONUS);
            String blockVoucherGas = mFirebaseRemoteConfig.getString(BLOCK_VOUCHER_GAS);
            String blockVoucherPTU = mFirebaseRemoteConfig.getString(BLOCK_VOUCHER_PTU);
            String blockVoucherAllowance = mFirebaseRemoteConfig.getString(BLOCK_VOUCHER_ALLOWANCE);
            String blockVoucherFund = mFirebaseRemoteConfig.getString(BLOCK_VOUCHER_FUND);
            String blockTravelManagerAuthorize = mFirebaseRemoteConfig.getString(BLOCK_TRAVEL_MANAGER_AUTHORIZE);
            String blockTravelManagerControls = mFirebaseRemoteConfig.getString(BLOCK_TRAVEL_MANAGER_CONTROLS);
            String blockHolidaysRequest = mFirebaseRemoteConfig.getString(BLOCK_HOLIDAYS_MANAGER_REQUEST);
            String blockHolidaysCalendar = mFirebaseRemoteConfig.getString(BLOCK_HOLIDAYS_MANAGER_CALENDAR);
            String blockHolidaysAdditonal = mFirebaseRemoteConfig.getString(BLOCK_HOLIDAYS_MANAGER_ADDITIONAL);
            String blockMessageProfile = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_PROFILE);
            String blockMessageSavings = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_SAVINGS);
            String blockMessagePaysheet = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_PAYSHEET);
            String blockMessageLetterConfig = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_CARTASCONFIG);
            String blockMessageBenefits = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_BENEFICIOS);
            String blockMessageTravelExpenses = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_TRAVEL_EXPENSES);
            String blockMessageHolidays = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_HOLIDAYS);
            String blockMessageVisionarios = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_VISIONARIOS);
            String blockMessageComunicados = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_COMUNICADOS);
            String blockMessageSurvey = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_ENCUESTAS);
            String blockMessageCollage = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_COLLAGE);
            String blockMessageQR = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_QR);
            String blockMessageStayhome = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_STAYHOME);
            String blockMessageCovid = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_COVID_SURVEY);
            String blockFundWithdramMessage = mFirebaseRemoteConfig.getString(BLOCK_FUND_WITHDRAW_MESSAGE);
            String blockFundPayMessage = mFirebaseRemoteConfig.getString(BLOCK_FUND_PAY_MESSAGE);
            String blockFundEdditionalsMessage = mFirebaseRemoteConfig.getString(BLOCK_FUND_ADDITIONALS_MESSAGE);
            String blockLetterProofMessage = mFirebaseRemoteConfig.getString(BLOCK_LETTER_PROOF_MEESAGE);
            String blockLetterVisaMessage = mFirebaseRemoteConfig.getString(BLOCK_LETTER_VISA_MEESAGE);
            String blockLetterCreditMessage = mFirebaseRemoteConfig.getString(BLOCK_LETTER_CREDIT_MESSAGE);
            String blockLetterInfonavitMessage = mFirebaseRemoteConfig.getString(BLOCK_LETTER_INFONAVIT_MESSAGE);
            String blockLetterIMSSMessage = mFirebaseRemoteConfig.getString(BLOCK_LETTER_IMSS_MESSAGE);
            String blockLetterKinderMessage = mFirebaseRemoteConfig.getString(BLOCK_LETTER_KINDER_MESSAGE);
            String blockVoucherPayrollMessage = mFirebaseRemoteConfig.getString(BLOCK_VOUCHER_PAYROLL_MESSAGE);
            String blockVoucherBonusMessage = mFirebaseRemoteConfig.getString(BLOCK_VOUCHER_BONUS_MESSAGE);
            String blockVoucherGasMessage = mFirebaseRemoteConfig.getString(BLOCK_VOUCHER_GAS_MESSAGE);
            String blockVoucherPTUMessage = mFirebaseRemoteConfig.getString(BLOCK_VOUCHER_PTU_MESSAGE);
            String blockVoucherAllowanceMessage = mFirebaseRemoteConfig.getString(BLOCK_VOUCHER_ALLOWANCE_MESSAGE);
            String blockVoucherFundMessage = mFirebaseRemoteConfig.getString(BLOCK_VOUCHER_FUND_MESSAGE);
            String blockTravelManagerAuthorizeMessage = mFirebaseRemoteConfig.getString(BLOCK_TRAVEL_MANAGER_AUTHORIZE_MESSAGE);
            String blockTravelManagerControlsMessage = mFirebaseRemoteConfig.getString(BLOCK_TRAVEL_MANAGER_CONTROLS_MESSAGE);
            String blockHolidaysRequestMessage = mFirebaseRemoteConfig.getString(BLOCK_HOLIDAYS_MANAGER_REQUEST_MESSAGE);
            String blockHolidaysCalendarMessage = mFirebaseRemoteConfig.getString(BLOCK_HOLIDAYS_MANAGER_CALENDAR_MESSAGE);
            String blockHolidaysAdditonalMessage = mFirebaseRemoteConfig.getString(BLOCK_HOLIDAYS_MANAGER_ADDITIONAL_MESSAGE);
            String blockVacancies = mFirebaseRemoteConfig.getString(BLOCK_VACANCIES);
            String blockVacanciesMessage = mFirebaseRemoteConfig.getString(BLOCK_VACANCIES_MESSAGE);
            String blockMyMovements = mFirebaseRemoteConfig.getString(BLOCK_MY_MOVEMENTS);
            String blockMyMovementsMessage = mFirebaseRemoteConfig.getString(BLOCK_MYMOVEMENTS_MESSAGE);
            String blockLineaDenuncia = mFirebaseRemoteConfig.getString(BLOCK_LINEA_DE_DENUNCIA);
            String blockSectionTime = mFirebaseRemoteConfig.getString(BLOCK_SECTION_TIME );
            String blockHuellasAd = mFirebaseRemoteConfig.getString(BLOCK_HUELLASAD );
            String blockCalculator = mFirebaseRemoteConfig.getString(BLOCK_CALCULATOR);
            String blockCalculatorMessage = mFirebaseRemoteConfig.getString(BLOCK_MESSAGE_CALCULATOR);
            String blockCelula = mFirebaseRemoteConfig.getString(BLOCK_CELULA);
            String blockBadge = mFirebaseRemoteConfig.getString(BLOCK_BADGE);
            String blockConvencion = mFirebaseRemoteConfig.getString(BLOCK_CONVENCION);
            String blockSello = mFirebaseRemoteConfig.getString(BLOCK_LETTER_SELLO);
            String blockBienestarIntegral = mFirebaseRemoteConfig.getString(BLOCK_BIENESTAR_INTEGRAL);

            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_PROFILE, blockMessageProfile);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_SAVINGS, blockMessageSavings);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_PAYSHEET, blockMessagePaysheet);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_CARTASCONFIG, blockMessageLetterConfig);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_BENEFICIOS, blockMessageBenefits);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_TRAVEL_EXPENSES, blockMessageTravelExpenses);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_HOLIDAYS, blockMessageHolidays);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_VISIONARIOS, blockMessageVisionarios);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_COMUNICADOS, blockMessageComunicados);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_ENCUESTAS, blockMessageSurvey);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_COLLAGE, blockMessageCollage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_QR, blockMessageQR);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_STAYHOME, blockMessageStayhome);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_COVID_SURVEY, blockMessageCovid);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_FUND_WITHDRAW_MESSAGE, blockFundWithdramMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_FUND_PAY_MESSAGE, blockFundPayMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_FUND_ADDITIONALS_MESSAGE, blockFundEdditionalsMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LETTER_PROOF_MEESAGE, blockLetterProofMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LETTER_VISA_MEESAGE, blockLetterVisaMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LETTER_CREDIT_MESSAGE, blockLetterCreditMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LETTER_INFONAVIT_MESSAGE, blockLetterInfonavitMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LETTER_IMSS_MESSAGE, blockLetterIMSSMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LETTER_KINDER_MESSAGE, blockLetterKinderMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VOUCHER_PAYROLL_MESSAGE, blockVoucherPayrollMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VOUCHER_BONUS_MESSAGE, blockVoucherBonusMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VOUCHER_GAS_MESSAGE, blockVoucherGasMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VOUCHER_PTU_MESSAGE, blockVoucherPTUMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VOUCHER_ALLOWANCE_MESSAGE, blockVoucherAllowanceMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VOUCHER_FUND_MESSAGE, blockVoucherFundMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_TRAVEL_MANAGER_AUTHORIZE_MESSAGE, blockTravelManagerAuthorizeMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_TRAVEL_MANAGER_CONTROLS_MESSAGE, blockTravelManagerControlsMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_HOLIDAYS_MANAGER_REQUEST_MESSAGE, blockHolidaysRequestMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_HOLIDAYS_MANAGER_CALENDAR_MESSAGE, blockHolidaysCalendarMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_HOLIDAYS_MANAGER_ADDITIONAL_MESSAGE, blockHolidaysAdditonalMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VACANCIES_MESSAGE, blockVacanciesMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VACANCIES, blockVacancies);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_CELULA, blockCelula);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_BADGE, blockBadge);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_CONVENCION, blockConvencion);

            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_SAVINGS, blockSaving);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_PAYSHEET, blockPaysheet);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_CARTASCONFIG, blockLetters);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_BENEFICIOS, blockBenefits);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_TRAVEL_EXPENSES, blockTravel);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_HOLIDAYS, blockHoliday);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_PROFILE, blockProfile);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VISIONARIOS, blockVisionarios);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_STAYHOME, blockStayhome);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_COMUNICADOS, blockCommunication);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_ENCUESTAS, blockSurveys);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), MESSAGE_FOR_BLOCK, blockMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_COLLAGE, blockCollage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_QR, blockGr);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_COVID_SURVEY, blockCovidSurvey);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), TITLE_COCREA, blockTitleCoCrea);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_COCREA, blockCoCrea);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), TITLE_WHEATHER, blockTitleWheather);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_WHEATHER, blockWheather);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_FUND_WITHDRAW, blockFundWithdram);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_FUND_PAY, blockFundPay);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_FUND_ADDITIONALS, blockFundAdditionals);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LETTER_PROOF, blockLetterProof);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LETTER_VISA, blockLetterVisa);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LETTER_CREDIT, blockLetterCredit);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LETTER_INFONAVIT, blockLetterInfonavit);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LETTER_IMSS, blockLetterIMSS);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LETTER_KINDER, blockLetterKinder);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VOUCHER_PAYROLL, blockVoucherPayroll);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VOUCHER_BONUS, blockVoucherBonus);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VOUCHER_GAS, blockVoucherGas);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VOUCHER_PTU, blockVoucherPTU);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VOUCHER_ALLOWANCE, blockVoucherAllowance);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_VOUCHER_FUND, blockVoucherFund);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_TRAVEL_MANAGER_AUTHORIZE, blockTravelManagerAuthorize);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_TRAVEL_MANAGER_CONTROLS, blockTravelManagerControls);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_HOLIDAYS_MANAGER_REQUEST, blockHolidaysRequest);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_HOLIDAYS_MANAGER_CALENDAR, blockHolidaysCalendar);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_HOLIDAYS_MANAGER_ADDITIONAL, blockHolidaysAdditonal);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MY_MOVEMENTS, blockMyMovements);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MYMOVEMENTS_MESSAGE, blockMyMovementsMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LINEA_DE_DENUNCIA, blockLineaDenuncia);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_SECTION_TIME, blockSectionTime);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_HUELLASAD, blockHuellasAd);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_CALCULATOR, blockCalculator);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_MESSAGE_CALCULATOR, blockCalculatorMessage);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_LETTER_SELLO, blockSello);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), BLOCK_BIENESTAR_INTEGRAL, blockBienestarIntegral);
            com.coppel.rhconecta.dev.business.utils.ServicesConstants.updateConstants();
            callBack.onComplete("Ok");
        } catch (Exception e) {
            callBack.onFail(e.getMessage());
        }
    }

    /**
     * Snapshot en vivo del endpoint de perfil (url base, path, versión), leído directo de la
     * instancia ya activada de FirebaseRemoteConfig -- sin red adicional, usa el cache local
     * del SDK -- en el momento exacto de armar cada request. Existe para NO depender de que
     * setEndpointConfig() ya haya terminado su ciclo async de escritura en SharedPreferences,
     * y para NO usar valores hardcodeados como fallback: un fallback fijo (ej. "v1") queda
     * obsoleto en cuanto el backend cambie de versión activa, invirtiendo el mismo bug en vez
     * de resolverlo.
     */
    public static class ProfileEndpointConfig {
        public final String urlBase;
        public final String path;
        public final String apiVersion;
        public final String fingerprintsPath;

        ProfileEndpointConfig(String urlBase, String path, String apiVersion, String fingerprintsPath) {
            this.urlBase = urlBase;
            this.path = path;
            this.apiVersion = apiVersion;
            this.fingerprintsPath = fingerprintsPath;
        }
    }

    /**
     * Lee en vivo, directo de la instancia ya activada de FirebaseRemoteConfig (sin red
     * adicional, caché local del SDK), el "api-version" del bloque anidado indicado dentro de
     * ENDPOINTS_V2 (ej. "clb-home", "clb-benefits", "clb-nomina", "clb-cartas"). Mismo criterio
     * que getProfileEndpointLive(): evita depender de que setEndpointConfig() ya haya terminado
     * de escribir su copia en SharedPreferences, y no hay ningún valor hardcodeado aquí -- el
     * llamador decide el último recurso si esto retorna null.
     */
    public static String getApiVersionLive(String clbKey) {
        try {
            String endpointsV2Str = FirebaseRemoteConfig.getInstance().getString(ENDPOINTS_V2);
            if (endpointsV2Str == null || endpointsV2Str.isEmpty()) return null;
            org.json.JSONObject endpointsV2Json = new org.json.JSONObject(endpointsV2Str);
            if (!endpointsV2Json.has(clbKey)) return null;
            return endpointsV2Json.getJSONObject(clbKey).optString(STR_API_VERSION, null);
        } catch (Exception e) {
            FirebaseCrashlytics.getInstance().recordException(e);
            return null;
        }
    }

    /**
     * Lee en vivo, directo de la instancia ya activada de FirebaseRemoteConfig (sin red
     * adicional, caché local del SDK), el path de un endpoint de Visionarios/StayHome anidado
     * dentro del bloque "clb-visionarios" de ENDPOINTS_V2 (ej. "videos", "stayhome",
     * "comunicados", "encuestas"). A diferencia de la versión anterior de este método, que leía
     * la key plana ENDPOINT_VISIONARIOS/ENDPOINT_STAYHOME (huérfana -- nunca poblada con el valor
     * real; el path v2 correcto vive anidado, igual que la versión de API de Home/Beneficios/
     * Cartas/Nómina/Perfil), este lee del mismo bloque JSON que getApiVersionLive().
     */
    private static String getVisionariosNestedEndpointLive(String endpointKey) {
        try {
            String endpointsV2Str = FirebaseRemoteConfig.getInstance().getString(ENDPOINTS_V2);
            if (endpointsV2Str == null || endpointsV2Str.isEmpty()) return null;
            org.json.JSONObject endpointsV2Json = new org.json.JSONObject(endpointsV2Str);
            if (!endpointsV2Json.has("clb-visionarios")) return null;
            org.json.JSONObject clbVisionarios = endpointsV2Json.getJSONObject("clb-visionarios");
            return clbVisionarios.getJSONObject(ENDPOINTS).optString(endpointKey, null);
        } catch (Exception e) {
            FirebaseCrashlytics.getInstance().recordException(e);
            return null;
        }
    }

    public static String getVisionariosEndpointLive() {
        return getVisionariosNestedEndpointLive("videos");
    }

    /**
     * Lee en vivo, directo de la instancia ya activada de FirebaseRemoteConfig (sin red
     * adicional, caché local del SDK), el path del endpoint de stay-home. Mismo criterio que
     * getVisionariosEndpointLive().
     */
    public static String getStayHomeEndpointLive() {
        return getVisionariosNestedEndpointLive("stayhome");
    }

    public static ProfileEndpointConfig getProfileEndpointLive() {
        FirebaseRemoteConfig remoteConfig = FirebaseRemoteConfig.getInstance();
        String urlBase = remoteConfig.getString(URL_MAIN_V2);
        String path = remoteConfig.getString(ENDPOINT_PROFILE);
        String apiVersion = null;
        String fingerprintsPath = null;
        try {
            String endpointsV2Str = remoteConfig.getString(ENDPOINTS_V2);
            if (endpointsV2Str != null && !endpointsV2Str.isEmpty()) {
                org.json.JSONObject endpointsV2Json = new org.json.JSONObject(endpointsV2Str);
                if (endpointsV2Json.has(STR_CLB_PERFIL)) {
                    org.json.JSONObject clbPerfil = endpointsV2Json.getJSONObject(STR_CLB_PERFIL);
                    apiVersion = clbPerfil.optString(STR_API_VERSION, null);
                    org.json.JSONObject clbPerfilEndpoints = clbPerfil.getJSONObject(ENDPOINTS);
                    String pathOverride = clbPerfilEndpoints.optString("profile", "");
                    if (!pathOverride.isEmpty()) path = pathOverride;
                    String fingerprintsOverride = clbPerfilEndpoints.optString("fingerprints", "");
                    if (!fingerprintsOverride.isEmpty()) fingerprintsPath = fingerprintsOverride;
                }
            }
        } catch (Exception e) {
            FirebaseCrashlytics.getInstance().recordException(e);
        }
        return new ProfileEndpointConfig(urlBase, path, apiVersion, fingerprintsPath);
    }

    public static void updateEndpoints(FirebaseRemoteConfig mFirebaseRemoteConfig, String key) {
        String value = mFirebaseRemoteConfig.getString(key);

        if (value.startsWith("{") && value.endsWith("}")) {
            // El valor es un JSON.
            Log.i("updateEndpoints","El valor es un JSON.");
            AppUtilities.saveJsonObjectInSharedPreferences(getApplicationContext(), key, value);
        } else {
            // El valor no es un JSON.
            Log.i("updateEndpoints","El valor no es un JSON.");
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), key, value);
        }
        com.coppel.rhconecta.dev.business.utils.ServicesConstants.updateConstants();
    }

   /* public static void setConfigurationDefault(){
        Preferencias prefs = MegaDesignApp.getInstance().getPrefs();
        prefs.saveData(WELCOME_ENABLED,true);
        prefs.saveData(TUTORIAL_ENABLED,true);
        prefs.saveData(MAINTENANCE_ENABLED,false);
        prefs.saveData(START_FACEBOOK,true);
        prefs.saveData(START_TWITTER,true);
        prefs.saveData(START_GOOGLE,true);
        prefs.saveData(NOTICE_PRIVACY,true);
        prefs.saveData(PROFILE_ENABLED,true);
        prefs.saveData(CONTACT_ENABLED,true);
        prefs.saveData(FAQ_ENABLED,true);
        prefs.saveData(CONTENT_ENABLED,true);
        prefs.saveData(DASHBOARD_BANNER_ENABLED,true);
        prefs.saveData(DASHBOARD_MESSAGE,true);
        prefs.saveData(DASHBOARD_CONTENT,true);
    }*/


    /**
     * PushSnackBar Configuration
     */
    public static PushSnackBarConfig getPushSnackBar(Context context) {
        PushSnackBarConfig pushSnackBarConfig = new PushSnackBarConfig(R.layout.push_snackbar_layout);
        //  pushSnackBarConfig.setView(new AVLoadingIndicatorView(context));
        pushSnackBarConfig.setName("PushSnackBar");
        pushSnackBarConfig.setColorText(CoppelApp.getContext().getResources().getColor(R.color.colorBackgroundCoppelBlanco));
        pushSnackBarConfig.setColor(CoppelApp.getContext().getResources().getColor(R.color.colorRed));

        if(context != null) {
            return pushSnackBarConfig;
        }
        return pushSnackBarConfig;
    }

    public static String getVersionApp() {
        PackageManager manager = CoppelApp.getContext().getPackageManager();
        PackageInfo info = null;
        try {
            info = manager.getPackageInfo(CoppelApp.getContext().getPackageName(), 0);
            return info.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            //e.printStackTrace();
            return "";
        }
    }

    /**
     * Etiqueta de ambiente para mostrar junto a la versión (ej. en el splashscreen), a partir del
     * build type real de Gradle (BuildConfig.BUILD_TYPE) — no hay nada hardcodeado, cambia solo si
     * cambia el build type con el que se compiló. En producción (build type "release") regresa
     * cadena vacía para no mostrar ningún detalle de ambiente, igual que el comportamiento actual.
     */
    public static String getEnvironmentLabel() {
        switch (com.coppel.rhconecta.dev.BuildConfig.BUILD_TYPE) {
            case "debug":
                return "DEV";
            case "development":
                return "QA";
            case "staging":
                return "STAGING";
            default:
                return "";
        }
    }
}
