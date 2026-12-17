package com.coppel.rhconecta.dev.business.interactors;

import android.os.SystemClock;
import android.os.Looper;
import android.os.Handler;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.getVersionApp;
import static com.coppel.rhconecta.dev.views.utils.AppUtilities.getStringFromSharedPreferences;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;

import com.coppel.rhconecta.dev.CoppelApp;
import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.Enums.BenefitsType;
import com.coppel.rhconecta.dev.business.Enums.ExpensesTravelType;
import com.coppel.rhconecta.dev.business.Enums.HolidaysType;
import com.coppel.rhconecta.dev.business.Enums.WithDrawSavingType;
import com.coppel.rhconecta.dev.business.interfaces.IServiceListener;
import com.coppel.rhconecta.dev.business.interfaces.IServicesRetrofitMethods;
import com.coppel.rhconecta.dev.business.models.*;
import com.coppel.rhconecta.dev.business.utils.HolidayApiErrorParser;
import com.coppel.rhconecta.dev.business.utils.JsonManager;
import com.coppel.rhconecta.dev.business.utils.ServicesConstants;
import com.coppel.rhconecta.dev.business.utils.HolidaysEndpoints;
import com.coppel.rhconecta.dev.business.utils.HolidayActionEvents;
import com.coppel.rhconecta.dev.business.utils.ServicesError;
import com.coppel.rhconecta.dev.business.utils.ServicesGeneralValidations;
import com.coppel.rhconecta.dev.business.utils.ServicesRequestType;
import com.coppel.rhconecta.dev.business.utils.ServicesResponse;
import com.coppel.rhconecta.dev.business.utils.ServicesRetrofitManager;
import com.coppel.rhconecta.dev.business.utils.ServicesUtilities;
import com.coppel.rhconecta.dev.views.utils.AppConstants;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.coppel.rhconecta.dev.views.utils.HolidayRoleUtils;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.perf.FirebasePerformance;
import com.google.firebase.perf.metrics.Trace;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.SocketTimeoutException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class ServicesInteractor {

    // URLs de la API de vacaciones: se configuran en Firebase (parametro ENDPOINT_HOLIDAYS_MULESOFT).
    // Ver HolidaysEndpoints para el formato y los valores de respaldo.
    private static final String HOLIDAYS_ABSENCE_TYPE_ID = "300004866585228";
    private static final String HOLIDAYS_ROLE_MANAGER = "MANAGER";
    private static final String HOLIDAYS_ROLE_SUBSTITUTE = "SUBSTITUTE";
    private static final String HOLIDAYS_ACTION_APPROVE = "APPROVE";
    private static final String HOLIDAYS_ACTION_REJECT = "REJECT";
    private static final String HOLIDAYS_CREATED_BY_MANAGER = "MANAGER";
    private static final String HOLIDAYS_ADDITIONAL_DAYS_PLAN_NAME = "Plan Vacaciones Dias Adicionales";

    private <T> String getSafeResponseBody(retrofit2.Response<T> response) {
        if (response == null || response.body() == null) {
            return "";
        }
        return response.body().toString();
    }

    /**
     * Shared handler for ExpensesTravel onResponse callbacks.
     * Parses the JSON response into the appropriate subclass, checks the status,
     * and delegates to {@link #getExpensesTravelResponse} or {@link #sendGenericError}.
     */
    private void handleExpensesTravelResponse(Response<JsonObject> response,
                                              ExpensesTravelRequestData requestData) {
        try {
            ExpensesTravelBaseResponse parsed = (ExpensesTravelBaseResponse)
                    servicesUtilities.parseToObjectClass(
                            getSafeResponseBody(response),
                            getExpensesTravelTypeResponse(requestData.getExpensesTravelType()));
            if (parsed.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                getExpensesTravelResponse(parsed, response.code());
            } else {
                crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
                crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                sendGenericError(ServicesRequestType.EXPENSESTRAVEL, response);
            }
        } catch (Exception e) {
            crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
            crashlytics.recordException(e);
            sendGenericError(ServicesRequestType.EXPENSESTRAVEL, response);
        }
    }

    /**
     * Shared handler for Holidays onResponse callbacks.
     * Parses the JSON response into the appropriate subclass, checks the status,
     * and delegates to {@link #getHolidayResponse} or {@link #sendGenericError}.
     */
    private void handleHolidayResponse(Response<JsonObject> response,
                                       HolidayRequestData requestData) {
        try {
            HolidaysBaseResponse parsed = (HolidaysBaseResponse)
                    servicesUtilities.parseToObjectClass(
                            getSafeResponseBody(response),
                            getHolidaysTypeResponse(requestData.getHolidaysType()));
            if (parsed.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                getHolidayResponse(parsed, response.code());
            } else {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                sendGenericError(ServicesRequestType.HOLIDAYS, response);
            }
        } catch (Exception e) {
            crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
            crashlytics.recordException(e);
            sendGenericError(ServicesRequestType.HOLIDAYS, response);
        }
    }

    private Context context;
    private Retrofit retrofit;
    private Retrofit retrofitLocal;
    private IServiceListener iServiceListener;
    private IServicesRetrofitMethods iServicesRetrofitMethods;
    private IServicesRetrofitMethods iServicesRetrofitMethodsLocal;
    private ServicesGeneralValidations servicesGeneralValidations;
    private ServicesUtilities servicesUtilities;
    private String token;
    private FirebaseCrashlytics crashlytics = FirebaseCrashlytics.getInstance();
    private FirebaseAnalytics analytics = null;

    public ServicesInteractor(Context context) {
        analytics = FirebaseAnalytics.getInstance(context);
        crashlytics.setUserId(getStringFromSharedPreferences(context, AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR));
        this.context = context;
        servicesUtilities = new ServicesUtilities();
        retrofit = ServicesRetrofitManager.getInstance().getRetrofitAPI();
        retrofitLocal = ServicesRetrofitManager.getInstance().getRetrofitAPILocal();
        iServicesRetrofitMethods = retrofit.create(IServicesRetrofitMethods.class);
        iServicesRetrofitMethodsLocal = retrofitLocal.create(IServicesRetrofitMethods.class);
        servicesGeneralValidations = new ServicesGeneralValidations();
    }

    /** Reconstruye el cliente Retrofit con el interceptor de headers comunes,
     *  inyectando la versión de API indicada en el header X-Coppel-Version.
     *  Este método es genérico: la resolución de qué versión usar es
     *  responsabilidad de cada método de solicitud (nómina, cartas, etc.). */
    private void refreshRetrofitWithToken(String apiVersion) {
        if (token != null && !token.isEmpty()) {
            retrofit = ServicesRetrofitManager.getInstance().getRetrofitAPI(token, apiVersion);
            iServicesRetrofitMethods = retrofit.create(IServicesRetrofitMethods.class);
        }
    }

    /** Resuelve la versión del API de nómina leyendo en vivo el bloque clb-nomina de
     *  ENDPOINTS_V2 desde la instancia ya activada de FirebaseRemoteConfig (ver
     *  ServicesConstants.getVersionNominaLive()/AppConfig.getApiVersionLive()); el valor
     *  cacheado en SharedPreferences queda solo como último recurso, sin fallback
     *  hardcodeado. */
    private String getPayrollApiVersion() {
        return ServicesConstants.getVersionNominaLive();
    }

    /* *******************************************************************************************************************************************************
     *****************************************************               Login            ********************************************************************
     *********************************************************************************************************************************************************/

    /**
     * Validates if the data are correct
     *
     * @param email               User email
     * @param secret            User secret
     *                            <p>
     *                            Update 2 Noviembre 2018
     * @param executeInBackground flag to indicate if login is execute in background
     */
    public void getLoginValidation(String email, String secret, boolean executeInBackground, String reCatchaTocken) {
        getLogin(email, secret, executeInBackground, reCatchaTocken);
    }

    /**
     * Make a request to get login
     *
     * @param email    User email
     * @param secret User secret
     */
    private void getLogin(String email, String secret, final boolean executeInBackground, String reCatchaTocken) {
        crashlytics.log(email);
        final int type = ServicesRequestType.LOGIN;
        Trace rastreo = FirebasePerformance.getInstance().newTrace("Cargar_Login");
        rastreo.start();
        iServicesRetrofitMethods.getLogin(ServicesConstants.GET_LOGIN, buildLoginRequest(email, secret, reCatchaTocken)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                rastreo.stop();
                try {
                    LoginResponse loginResponse = (LoginResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), LoginResponse.class);
                    if (loginResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        crashlytics.setUserId(loginResponse.getData().getResponse().getCliente());
                        getLoginResponse(loginResponse, response.code(), type);
                    } else {
                        sendGenericError(type, response, executeInBackground);
                        crashlytics.log(ServicesConstants.GET_LOGIN);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));

                    }
                } catch (Exception e) {
                    Log.i("prueba", "CATCH GET LOGIN");
                    crashlytics.log(ServicesConstants.GET_LOGIN);
                    crashlytics.recordException(e);
                    sendGenericError(type, response, executeInBackground);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                rastreo.stop();
                crashlytics.log(ServicesConstants.GET_LOGIN);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, type));
            }
        });
    }

    /**
     * Checks that the response code is equal to 200
     *
     * @param response Server response
     * @param code     Code response
     * @param type     Services Request Type
     */
    public void getLoginResponse(LoginResponse response, int code, int type) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(type);

        if (response != null && servicesGeneralValidations.verifySuccessCode(code)) {
            getLoginSuccess(response, type);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_login), servicesError));
        }
    }

    /**
     * Handles a successful response of the Login method
     *
     * @param response Server response
     * @param type     Services Request Type
     */
    public void getLoginSuccess(LoginResponse response, int type) {
        ServicesResponse<LoginResponse> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(response);
        servicesResponse.setType(type);
        iServiceListener.onResponse(servicesResponse);
    }

    /**
     * Constructs the model to be sent for the login request
     *
     * @param email    User email
     * @param secret User secret
     * @return CoppelServicesLoginRequest Request model
     */
    public CoppelServicesLoginRequest buildLoginRequest(String email, String secret, String reCatchaTocken) {
        CoppelServicesLoginRequest coppelServicesLoginRequest = new CoppelServicesLoginRequest();

        coppelServicesLoginRequest.setEmail(email);
        coppelServicesLoginRequest.setPassword(secret);
        coppelServicesLoginRequest.setApp("rhconecta");
        coppelServicesLoginRequest.setVersion(getVersionApp());
        return coppelServicesLoginRequest;
    }

    /* *******************************************************************************************************************************************************
     *****************************************************          Profile          *************************************************************************
     *********************************************************************************************************************************************************/

    /**
     * Validates if the data are correct
     *
     * @param employeeNumber User Number
     * @param employeeEmail  User email
     * @param token          User token
     */
    public void getProfileValidation(String employeeNumber, String employeeEmail, String token) {
        this.token = token;
        getProfile(employeeNumber, employeeEmail, 1);
    }

    public void getProfileValidationLogin(String employeeNumber, String employeeEmail, String token) {
        this.token = token;
        getProfile(employeeNumber, employeeEmail, 1);
        //getProfile(employeeNumber, employeeEmail,3);
    }

    /**
     * Make a request to get profile
     *
     * @param employeeNumber User Number
     * @param employeeEmail  User email
     */
    private void getProfile(String employeeNumber, String employeeEmail, int option) {
        final int type = ServicesRequestType.PROFILE;
        Trace rastreo = FirebasePerformance.getInstance().newTrace("Cargar_Perfil");
        rastreo.start();
        // Se lee en vivo de FirebaseRemoteConfig (sin red adicional, cache local del SDK) en vez
        // de depender de que AppConfig.setEndpointConfig() ya haya terminado de escribir su copia
        // en SharedPreferences, y sin fallback hardcodeado: un valor fijo (ej. "v1") queda
        // obsoleto en cuanto el backend cambie de versión activa, invirtiendo el mismo bug en vez
        // de resolverlo.
        com.coppel.rhconecta.dev.business.Configuration.AppConfig.ProfileEndpointConfig liveConfig =
                com.coppel.rhconecta.dev.business.Configuration.AppConfig.getProfileEndpointLive();
        String url;
        if (liveConfig.urlBase != null && !liveConfig.urlBase.isEmpty() && liveConfig.path != null && !liveConfig.path.isEmpty()) {
            url = liveConfig.urlBase + liveConfig.path;
            Log.d("PROFILE_URL", "[PROFILE] Firebase (live): " + url);
        } else {
            // Último recurso: lo último que sí llegó a cachearse en SharedPreferences (se
            // autocorrige en cuanto corra un fetch exitoso), no un valor inventado.
            String urlMainV2 = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), com.coppel.rhconecta.dev.business.Configuration.AppConfig.URL_MAIN_V2);
            String endpointProfile = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_PROFILE);
            url = (urlMainV2 != null ? urlMainV2 : "") + (endpointProfile != null ? endpointProfile : "");
            Log.d("PROFILE_URL", "[PROFILE] Cache SharedPreferences: " + url);
        }
        String versionProfile = liveConfig.apiVersion;
        if (versionProfile == null || versionProfile.isEmpty()) {
            versionProfile = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), com.coppel.rhconecta.dev.business.Configuration.AppConfig.VERSION_PROFILE);
        }
        iServicesRetrofitMethods.getProfile(url, token, versionProfile, "2024-03-25T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55", buildProfileRequest(employeeNumber, employeeEmail, option)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                rastreo.stop();
                try {
                    ProfileResponse profileResponse = (ProfileResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), ProfileResponse.class);
                    if (profileResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {

                        analytics.setUserProperty("CENTRO", profileResponse.getData().getResponse()[0].getCentro());
                        analytics.setUserProperty("NOM_EMPRESA", profileResponse.getData().getResponse()[0].getNombreEmpresa());
                        analytics.setUserProperty("ES_FILIAL", (String.valueOf(profileResponse.getData().getResponse()[0].getEsFilial())));
                        analytics.setUserProperty("PUESTO", (profileResponse.getData().getResponse()[0].getNombrePuesto()));

                        getProfileResponse(profileResponse, response.code(), type);
                    } else {
                        sendGenericError(type, response);
                        crashlytics.log("Ruta:" + url + ", numero_de_empleado:" + employeeNumber + ", email:" + employeeEmail + ", opcion:" + option);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));

                    }

                } catch (Exception e) {
                    crashlytics.log("Ruta:" + url + ", numero_de_empleado:" + employeeNumber + ", email:" + employeeEmail + ", opcion:" + option);
                    crashlytics.recordException(e);
                    sendGenericError(type, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                rastreo.stop();
                crashlytics.log("Ruta:" + url + ", numero_de_empleado:" + employeeNumber + ", email:" + employeeEmail + ", opcion:" + option);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, type));
            }
        });
    }

    /**
     * Checks that the response code is equal to 200
     *
     * @param response Server response
     * @param code     Code response
     * @param type     Services Request Type
     */
    public void getProfileResponse(ProfileResponse response, int code, int type) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(type);

        if (response != null && servicesGeneralValidations.verifySuccessCode(code)) {
            getProfileSuccess(response, type);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_profile), servicesError));
        }
    }

    /**
     * Handles a successful response of the Profile method
     *
     * @param response Server response
     * @param type     Services Request Type
     */
    public void getProfileSuccess(ProfileResponse response, int type) {
        ServicesResponse<ProfileResponse> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(response);
        servicesResponse.setType(type);
        iServiceListener.onResponse(servicesResponse);
    }

    /**
     * Constructs the model to be sent for the profile request
     *
     * @param employeeNumber User Number
     * @param employeeEmail  User emai
     * @return CoppelServicesProfileRequest Request model
     */
    public CoppelServicesProfileRequest buildProfileRequest(String employeeNumber, String employeeEmail, int option) {
        CoppelServicesProfileRequest coppelServicesProfileRequest = new CoppelServicesProfileRequest();
        coppelServicesProfileRequest.setNum_empleado(employeeNumber);
        coppelServicesProfileRequest.setCorreo(employeeEmail);
        coppelServicesProfileRequest.setVersion(getVersionApp());
        //Se agrega parámetro de opcion 09/04/2019
        coppelServicesProfileRequest.setOpcion(option);
        String tokenFirebase = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), AppConstants.SHARED_PREFERENCES_FIREBASE_TOKEN);

        if (tokenFirebase == null || tokenFirebase.isEmpty()) {
            tokenFirebase = fetchFirebaseTokenFailsafe();
        }

        //Fix 14 de julio 2026, se envia el id_firebase al servicio del perfil
        if (tokenFirebase != null && !tokenFirebase.isEmpty()) {
            coppelServicesProfileRequest.setId_firebase(tokenFirebase);
        }

        String requestAsString = JsonManager.madeJsonFromObject(coppelServicesProfileRequest).toString();

        return coppelServicesProfileRequest;
    }

    /**
     * Best-effort synchronous fetch of the cached FCM token when SharedPreferences hasn't been
     * populated yet (e.g. cold start racing with SplashScreenActivity's async token fetch).
     * Never allowed to block the profile/logout flow beyond a short timeout.
     */
    private String fetchFirebaseTokenFailsafe() {
        try {
            String token = Tasks.await(FirebaseMessaging.getInstance().getToken(), 1500, TimeUnit.MILLISECONDS);
            if (token != null && !token.isEmpty()) {
                AppUtilities.saveStringInSharedPreferences(CoppelApp.getContext(), AppConstants.SHARED_PREFERENCES_FIREBASE_TOKEN, token);
            }
            return token;
        } catch (Exception e) {
            return null;
        }
    }

    /* *******************************************************************************************************************************************************
     *****************************************************          Cerrar sesión          *************************************************************************
     *********************************************************************************************************************************************************/

    /**
     * Validates if the data are correct
     *
     * @param employeeNumber User Number
     * @param employeeEmail  User email
     * @param token          User token
     */
    public void getLogoutValidation(String employeeNumber, String employeeEmail, String token) {
        this.token = token;
        logOut(employeeNumber, employeeEmail, 2);
        //logOut(employeeNumber, employeeEmail,3);
    }

    /**
     * Make a request to get profile
     *
     * @param employeeNumber User Number
     * @param employeeEmail  User email
     */
    private void logOut(String employeeNumber, String employeeEmail, int option) {
        final int type = ServicesRequestType.LOGOUT;
        // Mismo criterio que getProfile(): lectura en vivo de FirebaseRemoteConfig primero, sin
        // fallback hardcodeado -- ver comentario ahí.
        com.coppel.rhconecta.dev.business.Configuration.AppConfig.ProfileEndpointConfig liveConfigLogout =
                com.coppel.rhconecta.dev.business.Configuration.AppConfig.getProfileEndpointLive();
        String logoutUrl;
        if (liveConfigLogout.urlBase != null && !liveConfigLogout.urlBase.isEmpty() && liveConfigLogout.path != null && !liveConfigLogout.path.isEmpty()) {
            logoutUrl = liveConfigLogout.urlBase + liveConfigLogout.path;
            Log.d("PROFILE_URL", "[LOGOUT] Firebase (live): " + logoutUrl);
        } else {
            String urlMainV2Logout = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), com.coppel.rhconecta.dev.business.Configuration.AppConfig.URL_MAIN_V2);
            String endpointProfileLogout = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_PROFILE);
            logoutUrl = (urlMainV2Logout != null ? urlMainV2Logout : "") + (endpointProfileLogout != null ? endpointProfileLogout : "");
            Log.d("PROFILE_URL", "[LOGOUT] Cache SharedPreferences: " + logoutUrl);
        }
        String versionProfileLogout = liveConfigLogout.apiVersion;
        if (versionProfileLogout == null || versionProfileLogout.isEmpty()) {
            versionProfileLogout = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), com.coppel.rhconecta.dev.business.Configuration.AppConfig.VERSION_PROFILE);
        }
        iServicesRetrofitMethods.logout(logoutUrl, token, versionProfileLogout, "2024-03-25T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55", buildProfileRequest(employeeNumber, employeeEmail, option)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {
                    LogoutResponse logoutResponse = (LogoutResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), LogoutResponse.class);
                    if (logoutResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        crashlytics.setUserId("");
                        getLogoutResponse(logoutResponse, response.code(), type);
                    } else {
                        sendGenericError(type, response);
                        crashlytics.log(ServicesConstants.WS_LOGOUT);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.WS_LOGOUT);
                    crashlytics.recordException(e);
                    sendGenericError(type, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.WS_LOGOUT);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, type));
            }
        });
    }

    /**
     * Checks that the response code is equal to 200
     *
     * @param response Server response
     * @param code     Code response
     * @param type     Services Request Type
     */
    public void getLogoutResponse(LogoutResponse response, int code, int type) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(type);

        if (response != null && servicesGeneralValidations.verifySuccessCode(code)) {
            getLogoutSuccess(response, type);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_profile), servicesError));
        }
    }

    /**
     * Handles a successful response of the Profile method
     *
     * @param response Server response
     * @param type     Services Request Type
     */
    public void getLogoutSuccess(LogoutResponse response, int type) {
        ServicesResponse<LogoutResponse> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(response);
        servicesResponse.setType(type);
        iServiceListener.onResponse(servicesResponse);
    }

    /* *******************************************************************************************************************************************************
     ***************************************************          Payroll Voucher      ***********************************************************************
     *********************************************************************************************************************************************************/

    /**
     * Validates if the data are correct
     *
     * @param employeeNumber User Number
     * @param typePetition   Type Petition
     * @param token          User token
     */
    public void getPayrollVoucherValidation(String employeeNumber, int typePetition, String token) {
        this.token = token;
        getPayrollVoucher(employeeNumber, typePetition, token);
    }


    public void getPayrollVoucherSelected(String employeeNumber, int typePetition, int typeSelected, String token) {
        this.token = token;
        getPayrollVoucher(employeeNumber, typePetition, typeSelected, token);
    }

    /** Helper para construir URL de comprobantes: URL_MAIN_V2 + endpoint, con fallback al nuevo API Apigee. */
    private String buildVoucherUrl(String endpointKey, String fallbackEndpoint) {
        String urlMainV2 = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(),
                com.coppel.rhconecta.dev.business.Configuration.AppConfig.URL_MAIN_V2);
        if (urlMainV2 == null || urlMainV2.isEmpty()) {
            urlMainV2 = ServicesConstants.FALLBACK_URL_MAIN_V2;
        }
        String endpoint = AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), endpointKey);
        if (endpoint != null && !endpoint.isEmpty()) {
            return urlMainV2 + endpoint;
        }
        // fallbackEndpoint ya es la ruta relativa del nuevo API (ej: /payroll/api/payroll-receipts/dates)
        return urlMainV2 + fallbackEndpoint;
    }

    /**
     * Make a request to get available payroll receipts (nuevo endpoint /payroll-receipts/available)
     *
     * @param employeeNumber User Number
     * @param typePetition   Type Petition (no usado en el nuevo contrato, se mantiene por compatibilidad)
     * @param token          User token
     */
    private void getPayrollVoucher(String employeeNumber, int typePetition, final String token) {

        final int type = ServicesRequestType.PAYROLL_VOUCHER;
        String url = buildVoucherUrl(
                com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_NOMINA_AVAILABLE,
                ServicesConstants.FALLBACK_ENDPOINT_NOMINA_AVAILABLE);

        long numEmpleado;
        try {
            numEmpleado = Long.parseLong(employeeNumber);
        } catch (NumberFormatException e) {
            numEmpleado = 0L;
        }

        refreshRetrofitWithToken(getPayrollApiVersion());
        iServicesRetrofitMethods.getPayrollReceiptsAvailable(url, new PayrollReceiptsAvailableRequest(numEmpleado)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    VoucherResponseGeneric voucherResponse = (VoucherResponseV2) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), VoucherResponseV2.class);
                    if (voucherResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getPayrollVoucherResponse(voucherResponse, response.code(), type);
                    } else {
                        sendGenericError(type, response);
                        crashlytics.log(url);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                    }
                } catch (Exception e) {
                    crashlytics.log(url);
                    crashlytics.recordException(e);
                    sendGenericError(type, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(url);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, type));
            }
        });
    }


    private void getPayrollVoucher(String employeeNumber, int typePetition, int typeSelected, final String token) {
        String service = "";
        switch (typeSelected) {
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
                service = buildVoucherUrl(
                        com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_NOMINA_DATES,
                        ServicesConstants.FALLBACK_ENDPOINT_NOMINA_DATES);
                break;
        }
        final int type = ServicesRequestType.PAYROLL_VOUCHER;
        refreshRetrofitWithToken(getPayrollApiVersion());
        iServicesRetrofitMethods.getPayrollReceiptsDates(service, new com.coppel.rhconecta.dev.business.models.PayrollReceiptsDatesRequest(employeeNumber, typeSelected)).enqueue(new Callback<JsonObject>() {
            //iServicesRetrofitMethods.getPayrollVoucher(ServicesConstants.GET_VOUCHER,token, buildPayrollVoucherRequest(employeeNumber, typePetition,typeSelected)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {
                    VoucherResponseGeneric voucherResponse = (VoucherResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), VoucherResponse.class);
                    ((VoucherResponse) voucherResponse).setTypeSelected(typeSelected);
                    if (voucherResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getPayrollVoucherResponse(voucherResponse, response.code(), type);
                    } else {
                        sendGenericError(type, response);
                        crashlytics.log(ServicesConstants.GET_VOUCHER);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_VOUCHER);
                    crashlytics.recordException(e);
                    sendGenericError(type, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_VOUCHER);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, type));
            }
        });
    }


    /**
     * Checks that the response code is equal to 200
     *
     * @param response Server response
     * @param code     Code response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherResponse(VoucherResponseGeneric response, int code, int type) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.PAYROLL_VOUCHER);

        if (response != null && servicesGeneralValidations.verifySuccessCode(code)) {
            getPayrollVoucherSuccess(response, type);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_voucher), servicesError));
        }
    }

    /**
     * Handles a successful response of the Voucher method
     *
     * @param response Server response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherSuccess(VoucherResponseGeneric response, int type) {
        ServicesResponse<VoucherResponseGeneric> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(response);
        servicesResponse.setType(type);
        iServiceListener.onResponse(servicesResponse);
    }

    /**
     * Constructs the model to be sent for the voucher request
     *
     * @param employeeNumber User Number
     * @param typePetition   Type Petition
     * @return CoppelServicesPayrollVoucherRequest Request model
     */
    public CoppelServicesPayrollVoucherRequest buildPayrollVoucherRequest(String employeeNumber, int typePetition) {
        CoppelServicesPayrollVoucherRequest coppelServicesPayrollVoucherRequest = new CoppelServicesPayrollVoucherRequest();

        coppelServicesPayrollVoucherRequest.setNum_empleado(employeeNumber);
        coppelServicesPayrollVoucherRequest.setOpcion(typePetition);

        return coppelServicesPayrollVoucherRequest;
    }

    public CoppelServicesPayrollVoucherSelectedRequest buildPayrollVoucherRequest(String employeeNumber, int typePetition, int typeSelected) {
        CoppelServicesPayrollVoucherSelectedRequest coppelServicesPayrollVoucherRequest = new CoppelServicesPayrollVoucherSelectedRequest();

        coppelServicesPayrollVoucherRequest.setNum_empleado(employeeNumber);
        coppelServicesPayrollVoucherRequest.setOpcion(typePetition);
        coppelServicesPayrollVoucherRequest.setTipo_Constancia(typeSelected);

        return coppelServicesPayrollVoucherRequest;
    }

    /* *******************************************************************************************************************************************************
     **************************************************         Payroll Voucher Detail       *****************************************************************
     *********************************************************************************************************************************************************/

    /**
     * Validates if the data are correct
     *
     * @param employeeNumber User Number
     * @param email          User email
     * @param typeConstancy  Type Constancy
     * @param request        Type Request
     * @param shippingOption Type ShippingOption
     * @param date           Date
     * @param data           Extra Data
     * @param token          User token
     */
    public void getPayrollVoucherDetailValidation(String employeeNumber, String email, int typeConstancy, int request, int shippingOption, String date, CoppelServicesPayrollVoucherDetailRequest.PayrollVoucherDetailGenericData data, String token) {
        this.token = token;
        getPayrollVoucherDetail(employeeNumber, email, typeConstancy, request, shippingOption, date, data, token);
    }

    /**
     * Make a request to get voucher detail
     *
     * @param employeeNumber User Number
     * @param email          User email
     * @param typeConstancy  Type Constancy
     * @param request        Type Request
     * @param shippingOption Type ShippingOption
     * @param date           Date
     * @param data           Extra Data
     * @param token          User token
     */
    private void getPayrollVoucherDetail(String employeeNumber, String email, final int typeConstancy, int request, final int shippingOption, String date, CoppelServicesPayrollVoucherDetailRequest.PayrollVoucherDetailGenericData data, String token) {
        String service = "";
        switch (typeConstancy) {
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
                service = buildVoucherUrl(
                        com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_NOMINA_DETAIL,
                        ServicesConstants.FALLBACK_ENDPOINT_NOMINA_DETAIL);
                break;
        }
        refreshRetrofitWithToken(getPayrollApiVersion());
        iServicesRetrofitMethods.getPayrollVoucherDetail(service, token, "2024-03-25T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55", buildPayrollVoucherDetailRequest(employeeNumber, email, typeConstancy, request, shippingOption, date, data)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                if (typeConstancy == 1) {
                    if (shippingOption == 0) {
                        try {
                            VoucherRosterResponse voucherRosterResponse = (VoucherRosterResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), VoucherRosterResponse.class);
                            if (voucherRosterResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                                getPayrollVoucherRosterDetailResponse(voucherRosterResponse, response.code(), ServicesRequestType.PAYROLL_VOUCHER_ROSTER_DETAIL);
                            } else {
                                crashlytics.log(ServicesConstants.GET_VOUCHER + " typeConstancy == 1");
                                crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                                sendGenericError(ServicesRequestType.PAYROLL_VOUCHER_ROSTER_DETAIL, response);
                            }
                        } catch (Exception e) {
                            crashlytics.log(ServicesConstants.GET_VOUCHER + " tpeConstancy == 1");
                            crashlytics.recordException(e);
                            sendGenericError(ServicesRequestType.PAYROLL_VOUCHER_ROSTER_DETAIL, response);
                        }
                    } else if (shippingOption == 1) {
                        getDownloadVoucher(response, ServicesRequestType.PAYROLL_VOUCHER_ROSTER_DOWNLOAD_DETAIL);
                    } else if (shippingOption == 2) {
                        getSendDetail(response, ServicesRequestType.PAYROLL_VOUCHER_ROSTER_SENDMAIL_DETAIL);
                    }

                } else if (typeConstancy == 2) {
                    if (shippingOption == 0) {
                        try {
                            VoucherSavingFundResponse voucherSavingFundResponse = (VoucherSavingFundResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), VoucherSavingFundResponse.class);
                            if (voucherSavingFundResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                                getPayrollVoucherSavingFundDetailResponse(voucherSavingFundResponse, response.code(), ServicesRequestType.PAYROLL_VOUCHER_SAVINGFUND_DETAIL);
                            } else {
                                crashlytics.log(ServicesConstants.GET_VOUCHER + " typeConstancy == 2");
                                crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                                sendGenericError(ServicesRequestType.PAYROLL_VOUCHER_SAVINGFUND_DETAIL, response);
                            }
                        } catch (Exception e) {
                            crashlytics.log(ServicesConstants.GET_VOUCHER + " tpeConstancy == 2");
                            crashlytics.recordException(e);
                            sendGenericError(ServicesRequestType.PAYROLL_VOUCHER_SAVINGFUND_DETAIL, response);
                        }
                    } else if (shippingOption == 1) {
                        getDownloadVoucher(response, ServicesRequestType.PAYROLL_VOUCHER_SAVINGFUND_DOWNLOAD_DETAIL);
                    } else if (shippingOption == 2) {
                        getSendDetail(response, ServicesRequestType.PAYROLL_VOUCHER_SAVINGFUND_SENDMAIL_DETAIL);
                    }

                } else if (typeConstancy == 3) {
                    if (shippingOption == 0) {
                        try {
                            VoucherGasResponse voucherGasResponse = (VoucherGasResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), VoucherGasResponse.class);
                            if (voucherGasResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                                getPayrollVoucherGasDetailResponse(voucherGasResponse, response.code(), ServicesRequestType.PAYROLL_VOUCHER_GAS_DETAIL);
                            } else {
                                crashlytics.log(ServicesConstants.GET_VOUCHER + " typeConstancy == 3");
                                crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                                sendGenericError(ServicesRequestType.PAYROLL_VOUCHER_GAS_DETAIL, response);
                            }
                        } catch (Exception e) {
                            crashlytics.log(ServicesConstants.GET_VOUCHER + " tpeConstancy == 3");
                            crashlytics.recordException(e);
                            sendGenericError(ServicesRequestType.PAYROLL_VOUCHER_GAS_DETAIL, response);
                        }
                    } else if (shippingOption == 1) {
                        getDownloadVoucher(response, ServicesRequestType.PAYROLL_VOUCHER_GAS_DOWNLOAD_DETAIL);
                    } else if (shippingOption == 2) {
                        getSendDetail(response, ServicesRequestType.PAYROLL_VOUCHER_GAS_SENDMAIL_DETAIL);
                    }

                } else if (typeConstancy == 4) {
                    if (shippingOption == 0) {
                        try {
                            VoucherPTUResponse voucherPTUResponse = (VoucherPTUResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), VoucherPTUResponse.class);
                            if (voucherPTUResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                                getPayrollVoucherPTUDetailResponse(voucherPTUResponse, response.code(), ServicesRequestType.PAYROLL_VOUCHER_PTU_DETAIL);
                            } else {
                                crashlytics.log(ServicesConstants.GET_VOUCHER + " typeConstancy == 4");
                                crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                                sendGenericError(ServicesRequestType.PAYROLL_VOUCHER_PTU_DETAIL, response);
                            }
                        } catch (Exception e) {
                            crashlytics.log(ServicesConstants.GET_VOUCHER + " tpeConstancy == 4");
                            crashlytics.recordException(e);
                            sendGenericError(ServicesRequestType.PAYROLL_VOUCHER_PTU_DETAIL, response);
                        }
                    } else if (shippingOption == 1) {
                        getDownloadVoucher(response, ServicesRequestType.PAYROLL_VOUCHER_PTU_DOWNLOAD_DETAIL);
                    } else if (shippingOption == 2) {
                        getSendDetail(response, ServicesRequestType.PAYROLL_VOUCHER_PTU_SENDMAIL_DETAIL);
                    }

                } else if (typeConstancy == 5) {
                    if (shippingOption == 0) {
                        try {
                            VoucherAlimonyResponse voucherAlimonyResponse = (VoucherAlimonyResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), VoucherAlimonyResponse.class);
                            if (voucherAlimonyResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                                getPayrollVoucherAlimonyDetailResponse(voucherAlimonyResponse, response.code(), ServicesRequestType.PAYROLL_VOUCHER_ALIMONY_DETAIL);
                            } else {
                                crashlytics.log(ServicesConstants.GET_VOUCHER + " typeConstancy == 5");
                                crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                                sendGenericError(ServicesRequestType.PAYROLL_VOUCHER_ALIMONY_DETAIL, response);
                            }
                        } catch (Exception e) {
                            crashlytics.log(ServicesConstants.GET_VOUCHER + " tpeConstancy == 5");
                            crashlytics.recordException(e);
                            sendGenericError(ServicesRequestType.PAYROLL_VOUCHER_ALIMONY_DETAIL, response);
                        }
                    } else if (shippingOption == 1) {
                        getDownloadVoucher(response, ServicesRequestType.PAYROLL_VOUCHER_ALIMONY_DOWNLOAD_DETAIL);
                    } else if (shippingOption == 2) {
                        getSendDetail(response, ServicesRequestType.PAYROLL_VOUCHER_ALIMONY_SENDMAIL_DETAIL);
                    }

                } else if (typeConstancy == 6) {
                    if (shippingOption == 0) {
                        try {
                            VoucherBonusResponse voucherBonusResponse = (VoucherBonusResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), VoucherBonusResponse.class);
                            if (voucherBonusResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                                getPayrollVoucherBonusDetailResponse(voucherBonusResponse, response.code(), ServicesRequestType.PAYROLL_VOUCHER_BONUS_DETAIL);
                            } else {
                                crashlytics.log(ServicesConstants.GET_VOUCHER + " typeConstancy == 6");
                                crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                                sendGenericError(ServicesRequestType.PAYROLL_VOUCHER_BONUS_DETAIL, response);
                            }
                        } catch (Exception e) {
                            crashlytics.log(ServicesConstants.GET_VOUCHER + " tpeConstancy == 6");
                            crashlytics.recordException(e);
                            sendGenericError(ServicesRequestType.PAYROLL_VOUCHER_BONUS_DETAIL, response);
                        }
                    } else if (shippingOption == 1) {
                        getDownloadVoucher(response, ServicesRequestType.PAYROLL_VOUCHER_BONUS_DOWNLOAD_DETAIL);
                    } else if (shippingOption == 2) {
                        getSendDetail(response, ServicesRequestType.PAYROLL_VOUCHER_BONUS_SENDMAIL_DETAIL);
                    }
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_VOUCHER);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.PAYROLL_VOUCHER_DETAIL));
            }
        });
    }

    /**
     * Checks that the response code is equal to 200
     *
     * @param response Server response
     * @param code     Code response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherRosterDetailResponse(VoucherRosterResponse response, int code, int type) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(type);

        if (response != null && servicesGeneralValidations.verifySuccessCode(code)) {
            getPayrollVoucherRosterDetailSuccess(response, type);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_voucher), servicesError));
        }
    }

    /**
     * Checks that the response code is equal to 200
     *
     * @param response Server response
     * @param code     Code response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherSavingFundDetailResponse(VoucherSavingFundResponse response, int code, int type) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(type);

        if (response != null && servicesGeneralValidations.verifySuccessCode(code)) {
            getPayrollVoucherSavingFundDetailSuccess(response, type);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_voucher), servicesError));
        }
    }

    /**
     * Checks that the response code is equal to 200
     *
     * @param response Server response
     * @param code     Code response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherGasDetailResponse(VoucherGasResponse response, int code, int type) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(type);

        if (response != null && servicesGeneralValidations.verifySuccessCode(code)) {
            getPayrollVoucherGasDetailSuccess(response, type);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_voucher), servicesError));
        }
    }

    /**
     * Checks that the response code is equal to 200
     *
     * @param response Server response
     * @param code     Code response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherPTUDetailResponse(VoucherPTUResponse response, int code, int type) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(type);

        if (response != null && servicesGeneralValidations.verifySuccessCode(code)) {
            getPayrollVoucherPTUDetailSuccess(response, type);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_voucher), servicesError));
        }
    }

    /**
     * Checks that the response code is equal to 200
     *
     * @param response Server response
     * @param code     Code response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherAlimonyDetailResponse(VoucherAlimonyResponse response, int code, int type) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.PAYROLL_VOUCHER_ALIMONY_DETAIL);

        if (response != null && servicesGeneralValidations.verifySuccessCode(code)) {
            getPayrollVoucherAlimonyDetailSuccess(response, type);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_voucher), servicesError));
        }
    }

    /**
     * Checks that the response code is equal to 200
     *
     * @param response Server response
     * @param code     Code response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherBonusDetailResponse(VoucherBonusResponse response, int code, int type) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(type);

        if (response != null && servicesGeneralValidations.verifySuccessCode(code)) {
            getPayrollVoucherBonusDetailSuccess(response, type);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_voucher), servicesError));
        }
    }

    /**
     * Handles a successful response of the Voucher Roster Detail method
     *
     * @param response Server response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherRosterDetailSuccess(VoucherRosterResponse response, int type) {
        ServicesResponse<VoucherRosterResponse> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(response);
        servicesResponse.setType(type);
        iServiceListener.onResponse(servicesResponse);
    }

    /**
     * Handles a successful response of the Voucher Saving Fund Detail method
     *
     * @param response Server response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherSavingFundDetailSuccess(VoucherSavingFundResponse response, int type) {
        ServicesResponse<VoucherSavingFundResponse> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(response);
        servicesResponse.setType(type);
        iServiceListener.onResponse(servicesResponse);
    }

    /**
     * Handles a successful response of the Voucher Gas Detail method
     *
     * @param response Server response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherGasDetailSuccess(VoucherGasResponse response, int type) {
        ServicesResponse<VoucherGasResponse> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(response);
        servicesResponse.setType(type);
        iServiceListener.onResponse(servicesResponse);

    }

    /**
     * Handles a successful response of the Voucher PTU Detail method
     *
     * @param response Server response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherPTUDetailSuccess(VoucherPTUResponse response, int type) {
        ServicesResponse<VoucherPTUResponse> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(response);
        servicesResponse.setType(type);
        iServiceListener.onResponse(servicesResponse);
    }

    /**
     * Handles a successful response of the Voucher Alimony Detail method
     *
     * @param response Server response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherAlimonyDetailSuccess(VoucherAlimonyResponse response, int type) {
        ServicesResponse<VoucherAlimonyResponse> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(response);
        servicesResponse.setType(type);
        iServiceListener.onResponse(servicesResponse);
    }

    /**
     * Handles a successful response of the Voucher Bonus Detail method
     *
     * @param response Server response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherBonusDetailSuccess(VoucherBonusResponse response, int type) {
        ServicesResponse<VoucherBonusResponse> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(response);
        servicesResponse.setType(type);
        iServiceListener.onResponse(servicesResponse);
    }

    /**
     * Constructs the model to be sent for the Payroll Voucher Detail request
     *
     * @param employeeNumber User Number
     * @param email          User email
     * @param typeConstancy  Type Constancy
     * @param request        Type Request
     * @param shippingOption Type ShippingOption
     * @param date           Date
     * @param data           Extra Data
     * @return General Request model
     */
    public CoppelServicesPayrollVoucherDetailRequest buildPayrollVoucherDetailRequest(String employeeNumber, String email, int typeConstancy, int request, int shippingOption, String date, CoppelServicesPayrollVoucherDetailRequest.PayrollVoucherDetailGenericData data) {
        CoppelServicesPayrollVoucherDetailRequest coppelServicesPayrollVoucherDetailRequest = new CoppelServicesPayrollVoucherDetailRequest();

        long numEmpleado;
        try {
            numEmpleado = Long.parseLong(employeeNumber);
        } catch (NumberFormatException e) {
            numEmpleado = 0L;
        }

        coppelServicesPayrollVoucherDetailRequest.setNum_empleado(numEmpleado);
        coppelServicesPayrollVoucherDetailRequest.setCorreo(email);
        coppelServicesPayrollVoucherDetailRequest.setTipo_Constancia(typeConstancy);
        coppelServicesPayrollVoucherDetailRequest.setOpcionEnvio(String.valueOf(shippingOption));
        coppelServicesPayrollVoucherDetailRequest.setFecha(date);
        coppelServicesPayrollVoucherDetailRequest.setDatos(data);

        return coppelServicesPayrollVoucherDetailRequest;
    }

    /* *******************************************************************************************************************************************************
     ***************************************************        Send Voucher Mail          *******************************************************************
     *********************************************************************************************************************************************************/

    public void getSendDetail(Response<JsonObject> response, int servicesRequestType) {

        try {
            CoppelGeneralParameterResponse coppelGeneralParameterResponse = (CoppelGeneralParameterResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), CoppelGeneralParameterResponse.class);
            if (coppelGeneralParameterResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                VoucherSendMailResponse voucherSendMailResponse = (VoucherSendMailResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), VoucherSendMailResponse.class);
                setPayrollVoucherToEmailResponse(voucherSendMailResponse, response.code(), servicesRequestType);
            } else {
                sendGenericError(servicesRequestType, response);
                crashlytics.log("public void getSendDetail");
                crashlytics.recordException(new Exception(getSafeResponseBody(response)));
            }

        } catch (Exception e) {
            crashlytics.log("public void getSendDetail");
            crashlytics.recordException(e);
            sendGenericError(servicesRequestType, response);
        }
    }

    /**
     * Checks that the response code is equal to 200
     *
     * @param response Server response
     * @param code     Code response
     * @param type     Services Request Type
     */
    private void setPayrollVoucherToEmailResponse(VoucherSendMailResponse response, int code, int type) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(type);

        if (response != null && servicesGeneralValidations.verifySuccessCode(code)) {
            getPayrollVoucherSendMailSuccess(response, type);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_voucher_send_mail), servicesError));
        }
    }

    /**
     * Handles a successful response of the Send Mail method
     *
     * @param response Server response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherSendMailSuccess(VoucherSendMailResponse response, int type) {
        ServicesResponse<VoucherSendMailResponse> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(response);
        servicesResponse.setType(type);
        iServiceListener.onResponse(servicesResponse);
    }

    /* *******************************************************************************************************************************************************
     ***************************************************        Download Voucher           *******************************************************************
     *********************************************************************************************************************************************************/

    public void getDownloadVoucher(Response<JsonObject> response, int servicesRequestType) {
        try {
            CoppelGeneralParameterResponse coppelGeneralParameterResponse = (CoppelGeneralParameterResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), CoppelGeneralParameterResponse.class);
            if (coppelGeneralParameterResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                VoucherDownloadResponse voucherDownloadResponse = (VoucherDownloadResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), VoucherDownloadResponse.class);
                setPayrollVoucherDownloadResponse(voucherDownloadResponse, response.code(), servicesRequestType);
            } else {
                crashlytics.log("public void getDownloadVoucher");
                crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                sendGenericError(servicesRequestType, response);
            }

        } catch (Exception e) {
            crashlytics.log("public void getDownloadVoucher");
            crashlytics.recordException(e);
            sendGenericError(servicesRequestType, response);
        }
    }

    /**
     * Checks that the response code is equal to 200
     *
     * @param response Server response
     * @param code     Code response
     * @param type     Services Request Type
     */
    private void setPayrollVoucherDownloadResponse(VoucherDownloadResponse response, int code, int type) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(type);

        if (response != null && servicesGeneralValidations.verifySuccessCode(code)) {
            getPayrollVoucherDownloadSuccess(response, type);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_voucher_download), servicesError));
        }
    }

    /**
     * Handles a successful response of the Download Voucher method
     *
     * @param response Server response
     * @param type     Services Request Type
     */
    public void getPayrollVoucherDownloadSuccess(VoucherDownloadResponse response, int type) {
        ServicesResponse<VoucherDownloadResponse> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(response);
        servicesResponse.setType(type);
        iServiceListener.onResponse(servicesResponse);
    }

    /* *******************************************************************************************************************************************************
     ***************************************************        Loans / Saving Fund          *****************************************************************
     *********************************************************************************************************************************************************/

    /**
     * Validates if the data are correct
     *
     * @param employeeNumber User Number
     * @param token          User token
     */
    public void getLoansSavingFundValidation(String employeeNumber, String token) {
        this.token = token;
        getLoansSavingFund(employeeNumber, token);
    }

    /**
     * Make a request to get Loans/SavingFund
     *
     * @param employeeNumber User Number
     * @param token          User token
     */
    private void getLoansSavingFund(String employeeNumber, String token) {

        String url = (ServicesConstants.GET_LOANSAVINGFUND == null || ServicesConstants.GET_LOANSAVINGFUND.isEmpty()) ? ServicesConstants.GET_SAVINGS_LOCAL : ServicesConstants.GET_LOANSAVINGFUND;
        iServicesRetrofitMethods.getLoansSavingFund(url, token, "2024-03-25T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55", buildPayrollVoucherRequest(employeeNumber)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {
                    LoanSavingFundResponse loanSavingFundResponse = (LoanSavingFundResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), LoanSavingFundResponse.class);
                    if (loanSavingFundResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getLoanSavingFundResponse(loanSavingFundResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_LOANSAVINGFUND);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.LOAN_SAVINGFUND, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_LOANSAVINGFUND);
                    crashlytics.recordException(e);
                    if (response.body() == null) {
                        ServicesError servicesError = new ServicesError();
                        servicesError.setType(ServicesRequestType.TIME_OUT_REQUEST);
                        iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, response.code(), context.getString(R.string.error_login), servicesError));
                    } else {
                        sendGenericError(ServicesRequestType.LOAN_SAVINGFUND, response);
                    }
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_LOANSAVINGFUND);
                crashlytics.recordException(new Exception(t.getMessage()));
                ServicesError error = servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.LOAN_SAVINGFUND);
                if (t instanceof SocketTimeoutException) {
                    error.setType(ServicesRequestType.TIME_OUT_REQUEST);
                }
                iServiceListener.onError(error);
            }
        });
    }

    /**
     * Checks whether the server response is successful or error
     *
     * @param response Server response
     */
    public void getLoanSavingFundResponse(LoanSavingFundResponse response, int code) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.LOAN_SAVINGFUND);

        if (servicesGeneralValidations.verifySuccessCode(code)) {
            getLoanSavingFundSuccess(response);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_profile), servicesError));
        }
    }

    /**
     * Handles a successful response of the Loans/SavingFund method
     *
     * @param response Server response
     */
    public void getLoanSavingFundSuccess(LoanSavingFundResponse response) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.LOAN_SAVINGFUND);

        if (response != null) {

            LoanSavingFundResponse voucherResponse = response;

            if (voucherResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                ServicesResponse<LoanSavingFundResponse> servicesResponse = new ServicesResponse<>();
                servicesResponse.setResponse(voucherResponse);
                servicesResponse.setType(ServicesRequestType.LOAN_SAVINGFUND);
                iServiceListener.onResponse(servicesResponse);
            } else {
                servicesError.setMessage(voucherResponse.getData().getResponse().getUserMessage());
                iServiceListener.onError(servicesError);
            }

        } else {
            servicesError.setMessage(context.getString(R.string.error_voucher));
            iServiceListener.onError(servicesError);
        }
    }

    /**
     * Constructs the model to be sent for the Loans/SavingFund request
     *
     * @param employeeNumber User Number
     * @return General Request model
     */
    public CoppelServicesLoanSavingFundRequest buildPayrollVoucherRequest(String employeeNumber) {

        //coppelServicesLoanSavingFundRequest.setNum_empleado(employeeNumber);
        return new CoppelServicesLoanSavingFundRequest(employeeNumber, 1);
    }

    /* *******************************************************************************************************************************************************
     ***************************************************        Recovery Password          *******************************************************************
     *********************************************************************************************************************************************************/

    /**
     * Make a request to get url recover secret
     */
    public void getRecoverPassword(int clave) {

        iServicesRetrofitMethods.getRecoveryPassword(ServicesConstants.GET_RECOVERY_PASSWORD, buildRecoveryPasswordRequest(clave)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                int type = ServicesRequestType.RECOVERY_PASSWORD;
                try {
                    RecoveryPasswordResponse recoveryPasswordResponse = (RecoveryPasswordResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), RecoveryPasswordResponse.class);

                    if (recoveryPasswordResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {

                        getRecoveryPasswordResponse(recoveryPasswordResponse, response.code(), type);

                    } else {
                        crashlytics.log(ServicesConstants.GET_RECOVERY_PASSWORD);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(type, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_RECOVERY_PASSWORD);
                    crashlytics.recordException(e);
                    sendGenericError(type, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_RECOVERY_PASSWORD);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.RECOVERY_PASSWORD));
            }
        });
    }

    /**
     * Checks that the response code is equal to 200
     *
     * @param response Server response
     * @param code     Code response
     * @param type     Services Request Type
     */
    public void getRecoveryPasswordResponse(RecoveryPasswordResponse response, int code, int type) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(type);

        if (response != null && servicesGeneralValidations.verifySuccessCode(code)) {
            getRecoveryPasswordSuccess(response, type);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_recover_secret), servicesError));
        }
    }

    /**
     * Handles a successful response of the Recovery Password method
     *
     * @param response Server response
     * @param type     Services Request Type
     */
    public void getRecoveryPasswordSuccess(RecoveryPasswordResponse response, int type) {
        ServicesResponse<RecoveryPasswordResponse> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(response);
        servicesResponse.setType(type);
        iServiceListener.onResponse(servicesResponse);
    }

    /**
     * Constructs the model to be sent for the recovery secret
     *
     * @return General Request model
     */
    public CoppelServicesRecoveryPasswordRequest buildRecoveryPasswordRequest(int clave) {
        CoppelServicesRecoveryPasswordRequest coppelServicesRecoveryPasswordRequest = new CoppelServicesRecoveryPasswordRequest();
        coppelServicesRecoveryPasswordRequest.setSolicitud(2);
        coppelServicesRecoveryPasswordRequest.setClave(clave);
        return coppelServicesRecoveryPasswordRequest;
    }

    /* *******************************************************************************************************************************************************
     ***************************************************          Letters Validate Signature          ********************************************************
     *********************************************************************************************************************************************************/

    /**
     * Validates if the data are correct
     *
     * @param employeeNumber User Number
     */
    /*public void getLettersValidateSignatureValidation(String employeeNumber,String token) {
        this.token = token;
        final ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.LETTERSVALIDATIONSIGNATURE);
        //String validation = servicesGeneralValidations.validatePassword(secret, context);
        String validation = ServicesConstants.SUCCESS;
        if (validation.equals(ServicesConstants.SUCCESS)) {
            getLettersValidateSignature(employeeNumber);
        } else {
            servicesError.setMessage(validation);
            iServiceListener.onError(servicesError);
        }
    }*/
    public void getLettersValidateSignatureValidation(String employeeNumber, String token) {
        this.token = token;
        refreshRetrofitWithToken(ServicesConstants.getVersionLettersLive());
        getLettersValidateSignature(employeeNumber);
    }

    /**
     * Make a request to get Letters Validate Signature
     *
     * @param employeeNumber User Number
     */
    private void getLettersValidateSignature(String employeeNumber) {
        String url = ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_LETTERS_VALIDATE_SIGNATURE;

        String version = ServicesConstants.getVersionLettersLive() != null && !ServicesConstants.getVersionLettersLive().isEmpty() ? ServicesConstants.getVersionLettersLive() : null;
        iServicesRetrofitMethods.getLettersValidationSignature(url, version, buildLettersSignatureRequest(employeeNumber, url)).enqueue(new Callback<LetterSignatureResponse>() {
            @Override
            public void onResponse(Call<LetterSignatureResponse> call, Response<LetterSignatureResponse> response) {

                getLettersValidationSignatureResponse(response);
            }

            @Override
            public void onFailure(Call<LetterSignatureResponse> call, Throwable t) {
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.LETTERSVALIDATIONSIGNATURE));
            }
        });
    }

    /**
     * Checks whether the server response is successful or error
     *
     * @param response Server response
     */
    public void getLettersValidationSignatureResponse(Response<LetterSignatureResponse> response) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.LETTERSVALIDATIONSIGNATURE);

        if (servicesGeneralValidations.verifySuccessCode(response.code())) {
            getLettersSignatureValidationSuccess(response);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, response.code(), context.getString(R.string.error_letters), servicesError));
        }
    }

    /**
     * Handles a successful response of the Letters Signature Validation method
     *
     * @param response Server response
     */
    public void getLettersSignatureValidationSuccess(Response<LetterSignatureResponse> response) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.LETTERSVALIDATIONSIGNATURE);

        if (response != null && response.body() != null) {

            LetterSignatureResponse letterSignatureResponse = response.body();

            if (letterSignatureResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {

                ServicesResponse<LetterSignatureResponse> servicesResponse = new ServicesResponse<>();
                servicesResponse.setResponse(letterSignatureResponse);
                servicesResponse.setType(ServicesRequestType.LETTERSVALIDATIONSIGNATURE);
                iServiceListener.onResponse(servicesResponse);

            } else {
                servicesError.setMessage(letterSignatureResponse.getData().getResponse().getUserMessage());
                iServiceListener.onError(servicesError);
            }

        } else {
            servicesError.setMessage(context.getString(R.string.error_profile));
            iServiceListener.onError(servicesError);
        }
    }

    /**
     * Constructs the model to be sent for the letters validation signature request
     *
     * @param employeeNumber User Number
     * @return General Request model
     */
    public CoppelServicesLettersSignatureRequest buildLettersSignatureRequest(String employeeNumber, String url) {
        CoppelServicesLettersSignatureRequest coppelServicesLettersSignatureRequest = new CoppelServicesLettersSignatureRequest();
        coppelServicesLettersSignatureRequest.setNum_empleado(employeeNumber);
        coppelServicesLettersSignatureRequest.setTipo_carta(null);

        return coppelServicesLettersSignatureRequest;
    }

    /* *******************************************************************************************************************************************************
     ***********************************************          Letters Config          ************************************************************************
     *********************************************************************************************************************************************************/

    /**
     * Validates if the data are correct
     *
     * @param numEmpleado User Number
     * @param tipoCarta   Type letter
     */

    public void getLettersConfigValidation(String numEmpleado, int tipoCarta, String token) {
        this.token = token;
        refreshRetrofitWithToken(ServicesConstants.getVersionLettersLive());
        getLettersConfig(numEmpleado, tipoCarta);
    }


    /**
     * Make a request to get Letters Validate Signature
     *
     * @param numEmpleado User Number
     */
    private void getLettersConfig(String numEmpleado, int tipoCarta) {
        String url = ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_CONFIG;

        String version = ServicesConstants.getVersionLettersLive() != null && !ServicesConstants.getVersionLettersLive().isEmpty() ? ServicesConstants.getVersionLettersLive() : null;
        iServicesRetrofitMethods.getLettersConfig(url, version, buildLettersConfigRequest(numEmpleado, tipoCarta, url)).enqueue(new Callback<LetterConfigResponse>() {
            @Override
            public void onResponse(Call<LetterConfigResponse> call, Response<LetterConfigResponse> response) {
                getLettersConfigResponse(response);
            }

            @Override
            public void onFailure(Call<LetterConfigResponse> call, Throwable t) {
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.LETTERSCONFIG));
            }
        });
    }

    /**
     * Checks whether the server response is successful or error
     *
     * @param response Server response
     */
    public void getLettersConfigResponse(Response<LetterConfigResponse> response) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.LETTERSCONFIG);

        if (servicesGeneralValidations.verifySuccessCode(response.code())) {
            getLettersConfigSuccess(response);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, response.code(), context.getString(R.string.error_letters), servicesError));
        }
    }

    /**
     * Handles a successful response of the Letters Config method
     *
     * @param response Server response
     */
    public void getLettersConfigSuccess(Response<LetterConfigResponse> response) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.LETTERSCONFIG);

        if (response != null && response.body() != null) {

            LetterConfigResponse letterConfigResponse = response.body();

            if (letterConfigResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {

                ServicesResponse<LetterConfigResponse> servicesResponse = new ServicesResponse<>();
                servicesResponse.setResponse(letterConfigResponse);
                servicesResponse.setType(ServicesRequestType.LETTERSCONFIG);
                iServiceListener.onResponse(servicesResponse);

            } else {
                servicesError.setMessage(letterConfigResponse.getData().getResponse().getUserMessage());
                iServiceListener.onError(servicesError);
            }

        } else {
            servicesError.setMessage(context.getString(R.string.error_profile));
            iServiceListener.onError(servicesError);
        }
    }

    /**
     * Constructs the model to be sent for the letters validation signature request
     *
     * @param employeeNumber User Number
     * @param tipoCarta      Type letter
     * @return General Request model
     */
    public CoppelServicesLettersConfigRequest buildLettersConfigRequest(String employeeNumber, int tipoCarta, String url) {
        CoppelServicesLettersConfigRequest coppelServicesLettersConfigRequest = new CoppelServicesLettersConfigRequest();
        coppelServicesLettersConfigRequest.setNum_empleado(employeeNumber);
        coppelServicesLettersConfigRequest.setTipo_carta(tipoCarta);
        coppelServicesLettersConfigRequest.setDatos(null);
        
        return coppelServicesLettersConfigRequest;
    }


    /* *******************************************************************************************************************************************************
     ***********************************************          Letters Preview          ************************************************************************
     *********************************************************************************************************************************************************/

    /**
     * Validates if the data are correct
     *
     * @param numEmpleado User Number
     * @param tipoCarta   Type letter
     * @param fields      fields to letter
     * @param token       user token
     */
    public void getLettersPreview(String numEmpleado, int tipoCarta, Map<String, Object> fields, String token) {
        this.token = token;
        refreshRetrofitWithToken(ServicesConstants.getVersionLettersLive());
        getLetterPreview(numEmpleado, tipoCarta, fields);
    }


    /**
     * Make a request to get Letters Preview
     *
     * @param numEmpleado User Number
     */
    private void getLetterPreview(String numEmpleado, int tipoCarta, Map<String, Object> fields) {
        String url = ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_LETTER_PREVIEW;

        String version = ServicesConstants.getVersionLettersLive() != null && !ServicesConstants.getVersionLettersLive().isEmpty() ? ServicesConstants.getVersionLettersLive() : null;
        iServicesRetrofitMethods.getLettersPreview(url, version, buildLetterPreviewRequest(numEmpleado, tipoCarta, fields, url)).enqueue(new Callback<LetterPreviewResponse>() {
            @Override
            public void onResponse(Call<LetterPreviewResponse> call, Response<LetterPreviewResponse> response) {
                getLetterPreviewResponse(response);
            }

            @Override
            public void onFailure(Call<LetterPreviewResponse> call, Throwable t) {
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.LETTERSCONFIG));
            }
        });
    }


    /**
     * Checks whether the server response is successful or error
     *
     * @param response Server response
     */
    public void getLetterPreviewResponse(Response<LetterPreviewResponse> response) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.LETTERPREVIEW);

        if (servicesGeneralValidations.verifySuccessCode(response.code())) {
            getLetterPreviewSuccess(response);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, response.code(), context.getString(R.string.error_letters), servicesError));
        }
    }


    /**
     * Handles a successful response of the Letters Config method
     *
     * @param response Server response
     */
    public void getLetterPreviewSuccess(Response<LetterPreviewResponse> response) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.LETTERPREVIEW);

        if (response != null && response.body() != null) {

            LetterPreviewResponse letterPreviewResponse = response.body();

            if (letterPreviewResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {

                ServicesResponse<LetterPreviewResponse> servicesResponse = new ServicesResponse<>();
                servicesResponse.setResponse(letterPreviewResponse);
                servicesResponse.setType(ServicesRequestType.LETTERPREVIEW);
                iServiceListener.onResponse(servicesResponse);

            } else {
                servicesError.setMessage(letterPreviewResponse.getData().getResponse().getUserMessage());
                iServiceListener.onError(servicesError);
            }

        } else {
            servicesError.setMessage(context.getString(R.string.error_profile));
            iServiceListener.onError(servicesError);
        }
    }

    /**
     * Constructs the model to be sent for the letters validation signature request
     *
     * @param employeeNumber User Number
     * @param tipoCarta      Type letter
     * @param fields         fields to letter
     * @return General Request model
     */
    public CoppelServicesLettersPreviewRequest buildLetterPreviewRequest(String employeeNumber, int tipoCarta, Map<String, Object> fields, String url) {
        CoppelServicesLettersPreviewRequest coppelServicesLettersPreviewRequest = new CoppelServicesLettersPreviewRequest();
        coppelServicesLettersPreviewRequest.setNum_empleado(employeeNumber);
        coppelServicesLettersPreviewRequest.setTipo_carta(tipoCarta);
        coppelServicesLettersPreviewRequest.setDatos(fields);
        coppelServicesLettersPreviewRequest.setOpcionEnvio(null);
        coppelServicesLettersPreviewRequest.setCorreo(null);

        Gson gson = new Gson();
        String json = gson.toJson(coppelServicesLettersPreviewRequest);
        return coppelServicesLettersPreviewRequest;
    }



    /* *******************************************************************************************************************************************************
     ***********************************************          Letters Generate          ************************************************************************
     *********************************************************************************************************************************************************/

    /**
     * Validates if the data are correct
     *
     * @param numEmpleado User Number
     * @param tipoCarta   Type letter
     * @param fields      fields to letter
     * @param token       user token
     */
    public <T> void getLettersGenerate(String numEmpleado, int tipoCarta, int opcionEnvio, String correo, Map<String, T> fields, String token) {
        this.token = token;
        refreshRetrofitWithToken(ServicesConstants.getVersionLettersLive());
        getLetterGenerate(numEmpleado, tipoCarta, opcionEnvio, correo, fields);
    }

    /**
     * Make a request to get Letters Generate
     *
     * @param numEmpleado User Number
     */
    private <T> void getLetterGenerate(String numEmpleado, int tipoCarta, final int opcionEnvio, String correo, Map<String, T> data) {
        String url = ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_LETTER_GENERATE;

        String version = ServicesConstants.getVersionLettersLive() != null && !ServicesConstants.getVersionLettersLive().isEmpty() ? ServicesConstants.getVersionLettersLive() : null;
        iServicesRetrofitMethods.getLettersGenerate(url, version, buildLetterGenerateRequest(numEmpleado, tipoCarta, opcionEnvio, correo, data, url)).enqueue(new Callback<LetterGenerateResponse>() {
            @Override
            public void onResponse(Call<LetterGenerateResponse> call, Response<LetterGenerateResponse> response) {
                getLetterGenerateResponse(response, opcionEnvio);
            }

            @Override
            public void onFailure(Call<LetterGenerateResponse> call, Throwable t) {
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t,
                        opcionEnvio == ServicesConstants.SHIPPING_OPTION_SEND_EMAIL ?
                                ServicesRequestType.LETTERGENERATE_SENDMAIL : ServicesRequestType.LETTERGENERATE_DOWNLOADMAIL));
            }
        });
    }

    /**
     * Checks whether the server response is successful or error
     *
     * @param response Server response
     */
    public void getLetterGenerateResponse(Response<LetterGenerateResponse> response, int opcionEnvio) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(opcionEnvio == ServicesConstants.SHIPPING_OPTION_SEND_EMAIL ?
                ServicesRequestType.LETTERGENERATE_SENDMAIL : ServicesRequestType.LETTERGENERATE_DOWNLOADMAIL);

        if (servicesGeneralValidations.verifySuccessCode(response.code())) {
            getLetterGenerateSuccess(response, opcionEnvio);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, response.code(), context.getString(R.string.error_letters), servicesError));
        }
    }

    /**
     * Handles a successful response of the Letters Config method
     *
     * @param response Server response
     */
    public void getLetterGenerateSuccess(Response<LetterGenerateResponse> response, int opcionEnvio) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(opcionEnvio == ServicesConstants.SHIPPING_OPTION_SEND_EMAIL ?
                ServicesRequestType.LETTERGENERATE_SENDMAIL : ServicesRequestType.LETTERGENERATE_DOWNLOADMAIL);

        if (response != null && response.body() != null) {

            LetterGenerateResponse letterGenerateResponse = response.body();
            if (letterGenerateResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                ServicesResponse<LetterGenerateResponse> servicesResponse = new ServicesResponse<>();
                servicesResponse.setResponse(letterGenerateResponse);
                servicesResponse.setType(opcionEnvio == ServicesConstants.SHIPPING_OPTION_SEND_EMAIL ?
                        ServicesRequestType.LETTERGENERATE_SENDMAIL : ServicesRequestType.LETTERGENERATE_DOWNLOADMAIL);
                iServiceListener.onResponse(servicesResponse);
            } else {
                servicesError.setMessage(letterGenerateResponse.getData().getResponse().getUserMessage());
                iServiceListener.onError(servicesError);
            }
        } else {
            servicesError.setMessage(context.getString(R.string.error_profile));
            iServiceListener.onError(servicesError);
        }
    }

    /**
     * Constructs the model to be sent for the letters validation signature request
     *
     * @param employeeNumber User Number
     * @param tipoCarta      Type letter
     * @param data           fields to letter
     * @return General Request model
     */
    public <T> CoppelServicesLettersGenerateRequest buildLetterGenerateRequest(String employeeNumber, int tipoCarta, int opcionEnvio, String correo, Map<String, T> data, String url) {
        CoppelServicesLettersGenerateRequest coppelServicesLettersGenerateRequest = new CoppelServicesLettersGenerateRequest();
        coppelServicesLettersGenerateRequest.setNum_empleado(employeeNumber);
        coppelServicesLettersGenerateRequest.setTipo_carta(tipoCarta);
        coppelServicesLettersGenerateRequest.setCorreo(correo);
        coppelServicesLettersGenerateRequest.setOpcionEnvio(opcionEnvio);
        coppelServicesLettersGenerateRequest.setDatos(data);

        Gson gson = new Gson();
        String json = gson.toJson(coppelServicesLettersGenerateRequest);

        return coppelServicesLettersGenerateRequest;
    }

    /******************************************************/
    /* *******************************************************************************************************************************************************
     ***************************************************        Benefits          *****************************************************************
     *********************************************************************************************************************************************************/

    /**
     * Validates if the data are correct
     *
     * @param benefitsRequestData BenefitsRequestData Number
     * @param token               User token
     */
    public void getBenefits(BenefitsRequestData benefitsRequestData, String token) {
        this.token = token;
        String urlBenefits = (ServicesConstants.GET_BENEFITS == null || ServicesConstants.GET_BENEFITS.isEmpty()) ? ServicesConstants.GET_BENEFITS_LOCAL : ServicesConstants.GET_BENEFITS;
        String urlStates = (ServicesConstants.GET_BENEFITS_STATES == null || ServicesConstants.GET_BENEFITS_STATES.isEmpty()) ? urlBenefits : ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_BENEFITS_STATES;
        String urlCities = (ServicesConstants.GET_BENEFITS_CITIES == null || ServicesConstants.GET_BENEFITS_CITIES.isEmpty()) ? urlBenefits : (ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_BENEFITS_CITIES)
                .replace("{stateId}", benefitsRequestData.getNum_estado() != null ? benefitsRequestData.getNum_estado() : "");
        String urlCategories = (ServicesConstants.GET_BENEFITS_CATEGORIES == null || ServicesConstants.GET_BENEFITS_CATEGORIES.isEmpty()) ? urlBenefits : (ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_BENEFITS_CATEGORIES)
                .replace("{cityId}", benefitsRequestData.getNum_ciudad() != null ? benefitsRequestData.getNum_ciudad() : "");
        String urlMini = (ServicesConstants.GET_BENEFITS_MINI == null || ServicesConstants.GET_BENEFITS_MINI.isEmpty()) ? urlBenefits : (ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_BENEFITS_MINI)
                .replace("{cityId}", benefitsRequestData.getNum_ciudad() != null ? benefitsRequestData.getNum_ciudad() : "")
                .replace("{cve}", benefitsRequestData.getClave_servicio() != null ? benefitsRequestData.getClave_servicio() : "");
        String urlDetail = (ServicesConstants.GET_BENEFITS_DETAIL == null || ServicesConstants.GET_BENEFITS_DETAIL.isEmpty()) ? urlBenefits : (ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_BENEFITS_DETAIL)
                .replace("{cityId}", benefitsRequestData.getNum_ciudad() != null ? benefitsRequestData.getNum_ciudad() : "")
                .replace("{companyId}", benefitsRequestData.getIdempresa() != null ? benefitsRequestData.getIdempresa() : "");
        String urlSearch = (ServicesConstants.GET_BENEFITS_SEARCH == null || ServicesConstants.GET_BENEFITS_SEARCH.isEmpty()) ? urlBenefits : (ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_BENEFITS_SEARCH)
                + "?cityId=" + (benefitsRequestData.getNum_ciudad() != null ? benefitsRequestData.getNum_ciudad() : "")
                + "&q=" + (benefitsRequestData.getDes_busqueda() != null ? benefitsRequestData.getDes_busqueda() : "");
        String urlAdvertising = (ServicesConstants.GET_BENEFITS_ADVERTISING == null || ServicesConstants.GET_BENEFITS_ADVERTISING.isEmpty()) ? urlBenefits : (ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_BENEFITS_ADVERTISING)
                .replace("{companyId}", benefitsRequestData.getIdempresa() != null ? benefitsRequestData.getIdempresa() : "");
        String city = benefitsRequestData.getLatitud() != null ? benefitsRequestData.getLatitud() : "";
        String state = benefitsRequestData.getLongitud() != null ? benefitsRequestData.getLongitud() : "";
        String urlLocation = (ServicesConstants.GET_BENEFITS_LOCATION == null || ServicesConstants.GET_BENEFITS_LOCATION.isEmpty()) ? urlBenefits : ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_BENEFITS_LOCATION + "?city=" + city + "&state=" + state;
        switch (benefitsRequestData.getSolicitud()) {
            case 1:
                getBenefitsStatesRequest(benefitsRequestData, token, urlStates);
                break;
            case 2:
                getBenefitsCitiesRequest(benefitsRequestData, token, urlCities);
                break;
            case 3:
                getBenefitsCategoriesRequest(benefitsRequestData, token, urlCategories);
                break;
            case 4:
                getBenefitsDiscountsRequest(benefitsRequestData, token, urlMini);
                break;
            case 5:
                getBenefitsCompanyRequest(benefitsRequestData, token, urlDetail);
                break;
            case 6:
                getBenefitsSearchRequest(benefitsRequestData, token, urlSearch);
                break;
            case 7:
                getBenefitsAdvertisingRequest(benefitsRequestData, token, urlAdvertising);
                break;

            case 8:
                getBenefitsCategoriesLocationRequest(benefitsRequestData, token, urlLocation);
                break;
        }
    }

    public void getBenefitsMiniRequest(String token) {
        this.token = token;
        String urlBenefits = (ServicesConstants.GET_BENEFITS == null || ServicesConstants.GET_BENEFITS.isEmpty()) ? ServicesConstants.GET_BENEFITS_LOCAL : ServicesConstants.GET_BENEFITS;
        String urlMini = (ServicesConstants.GET_BENEFITS_MINI == null || ServicesConstants.GET_BENEFITS_MINI.isEmpty()) ? urlBenefits : ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_BENEFITS_MINI;
        int type = ServicesRequestType.BENEFITS;
        iServicesRetrofitMethods.getBenefitsMini(urlMini, token, ServicesConstants.getVersionBenefitsLive(), "2024-11-21T17:38:35.244Z", "-107.3878548565145", "24.71091049381455", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    BenefitsBaseResponse benefitsBaseResponse = (BenefitsBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), BenefitsDiscountsResponse.class);
                    if (benefitsBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getBenefitsResponse(benefitsBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_BENEFITS_MINI);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(type, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_BENEFITS_MINI);
                    crashlytics.recordException(e);
                    sendGenericError(type, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_BENEFITS_MINI);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, type));
            }
        });
    }

    private void getBenefitsAdvertisingRequest(BenefitsRequestData benefitsRequestData, String token, String url) {
        iServicesRetrofitMethods.getBenefitsAdvertising(url, token, ServicesConstants.getVersionBenefitsLive(), "2024-11-21T17:38:35.244Z", "-107.3878548565145", "24.71091049381455", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    BenefitsBaseResponse benefitsBaseResponse = (BenefitsBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getBenefitsResponse(benefitsRequestData.getBenefits_type()));
                    if (benefitsBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getBenefitsResponse(benefitsBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_BENEFITS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.BENEFITS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_BENEFITS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.BENEFITS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_BENEFITS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.BENEFITS));
            }
        });
    }

    private void getBenefitsStatesRequest(BenefitsRequestData benefitsRequestData, String token, String url) {
        iServicesRetrofitMethods.getBenefitsStates(url, token, ServicesConstants.getVersionBenefitsLive(), "2024-11-21T17:38:35.244Z", "-107.3878548565145", "24.71091049381455", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {

                    BenefitsBaseResponse benefitsBaseResponse = (BenefitsBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getBenefitsResponse(benefitsRequestData.getBenefits_type()));
                    //getBenefitsResponse(benefitsRequestData.getBenefits_type());
                    if (benefitsBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getBenefitsResponse(benefitsBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_BENEFITS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.BENEFITS, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_BENEFITS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.BENEFITS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_BENEFITS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.BENEFITS));
            }
        });
    }

    private void getBenefitsCitiesRequest(BenefitsRequestData benefitsRequestData, String token, String url) {
        iServicesRetrofitMethods.getBenefitsCity(url, token, ServicesConstants.getVersionBenefitsLive(), "2024-11-21T17:38:35.244Z", "-107.3878548565145", "24.71091049381455", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            //iServicesRetrofitMethodsLocal.getBenefitsCity("consulta", token, (CoppelServicesBenefitsCityRequest) buildBenefitsRequest(benefitsRequestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {

                    BenefitsBaseResponse benefitsBaseResponse = (BenefitsBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getBenefitsResponse(benefitsRequestData.getBenefits_type()));
                    //getBenefitsResponse(benefitsRequestData.getBenefits_type());
                    if (benefitsBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getBenefitsResponse(benefitsBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_BENEFITS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.BENEFITS, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_BENEFITS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.BENEFITS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_BENEFITS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.BENEFITS));
            }
        });
    }

    /**
     * Make a request to get Loans/SavingFund
     *
     * @param benefitsRequestData BenefitsRequestData Number
     * @param token               User token
     */
    private void getBenefitsCategoriesRequest(BenefitsRequestData benefitsRequestData, String token, String url) {
        iServicesRetrofitMethods.getBenefitsCategories(url, token, ServicesConstants.getVersionBenefitsLive(), "2024-11-21T17:38:35.244Z", "-107.3878548565145", "24.71091049381455", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            //iServicesRetrofitMethodsLocal.getBenefitsCategories("consulta",token,(CoppelServicesBenefitsCategoriesRequest) buildBenefitsRequest(benefitsRequestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {

                    BenefitsBaseResponse benefitsBaseResponse = (BenefitsBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getBenefitsResponse(benefitsRequestData.getBenefits_type()));
                    //getBenefitsResponse(benefitsRequestData.getBenefits_type());
                    if (benefitsBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getBenefitsResponse(benefitsBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_BENEFITS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.BENEFITS, response);

                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_BENEFITS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.BENEFITS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_BENEFITS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.BENEFITS));
            }
        });
    }


    private void getBenefitsCategoriesLocationRequest(BenefitsRequestData benefitsRequestData, String token, String url) {
        iServicesRetrofitMethods.getBenefitsCategoriesLocation(url, token, ServicesConstants.getVersionBenefitsLive(), "2024-11-21T17:38:35.244Z", "-107.3878548565145", "24.71091049381455", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            //iServicesRetrofitMethodsLocal.getBenefitsCategoriesLocation("consulta",token,(CoppelServicesBenefitsCategoriesLocationRequest) buildBenefitsRequest(benefitsRequestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {

                    BenefitsBaseResponse benefitsBaseResponse = (BenefitsBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getBenefitsResponse(benefitsRequestData.getBenefits_type()));
                    //getBenefitsResponse(benefitsRequestData.getBenefits_type());
                    if (benefitsBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getBenefitsResponse(benefitsBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_BENEFITS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.BENEFITS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_BENEFITS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.BENEFITS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_BENEFITS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.BENEFITS));
            }
        });
    }

    private void getBenefitsDiscountsRequest(BenefitsRequestData benefitsRequestData, String token, String url) {
        iServicesRetrofitMethods.getBenefitsDiscounts(url, token, ServicesConstants.getVersionBenefitsLive(), "2024-11-21T17:38:35.244Z", "-107.3878548565145", "24.71091049381455", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            //iServicesRetrofitMethodsLocal.getBenefitsDiscounts("consulta",token,(CoppelServicesBenefitsDiscountsRequest) buildBenefitsRequest(benefitsRequestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    BenefitsBaseResponse benefitsBaseResponse = (BenefitsBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getBenefitsResponse(benefitsRequestData.getBenefits_type()));
                    //getBenefitsResponse(benefitsRequestData.getBenefits_type());
                    if (benefitsBaseResponse == null) {
                        BenefitsEmptyResponse benefitsEmptyResponse = (BenefitsEmptyResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), BenefitsEmptyResponse.class);
                        getBenefitsResponse(benefitsEmptyResponse, response.code());
                    } else if (benefitsBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getBenefitsResponse(benefitsBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_BENEFITS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.BENEFITS, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_BENEFITS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.BENEFITS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_BENEFITS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.BENEFITS));
            }
        });
    }


    private void getBenefitsCompanyRequest(BenefitsRequestData benefitsRequestData, String token, String url) {
        iServicesRetrofitMethods.getBenefitsCompany(url, token, ServicesConstants.getVersionBenefitsLive(), "2024-11-21T17:38:35.244Z", "-107.3878548565145", "24.71091049381455", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            //iServicesRetrofitMethodsLocal.getBenefitsCompany("consulta",token,(CoppelServicesBenefitsCompanyRequest) buildBenefitsRequest(benefitsRequestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    BenefitsBaseResponse benefitsBaseResponse = (BenefitsBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getBenefitsResponse(benefitsRequestData.getBenefits_type()));
                    //getBenefitsResponse(benefitsRequestData.getBenefits_type());
                    if (benefitsBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getBenefitsResponse(benefitsBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_BENEFITS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.BENEFITS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_BENEFITS);
                    crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                    sendGenericError(ServicesRequestType.BENEFITS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_BENEFITS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.BENEFITS));
            }
        });
    }

    private void getBenefitsSearchRequest(BenefitsRequestData benefitsRequestData, String token, String url) {
        iServicesRetrofitMethods.getBenefitsSearch(url, token, ServicesConstants.getVersionBenefitsLive(), "2024-11-21T17:38:35.244Z", "-107.3878548565145", "24.71091049381455", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            //iServicesRetrofitMethodsLocal.getBenefitsCompany("consulta",token,(CoppelServicesBenefitsCompanyRequest) buildBenefitsRequest(benefitsRequestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {
                    BenefitsBaseResponse benefitsBaseResponse;
                    JsonElement json = new JsonParser().parse(getSafeResponseBody(response));
                    JsonArray listCategories = json.getAsJsonObject().getAsJsonObject("data")
                            .getAsJsonObject("response").getAsJsonArray("Categorias");

                    if (listCategories.size() == 1 && listCategories.get(0).getAsJsonObject().get("cve").getAsInt() == 0) {
                        benefitsBaseResponse = new Gson().fromJson(json.getAsJsonObject().toString(), BenefitsSearchEmptyResponse.class);
                    } else {
                        benefitsBaseResponse = (BenefitsBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getBenefitsResponse(benefitsRequestData.getBenefits_type()));
                    }
                    if (benefitsBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getBenefitsResponse(benefitsBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_BENEFITS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.BENEFITS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_BENEFITS);
                    crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                    sendGenericError(ServicesRequestType.BENEFITS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_BENEFITS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.BENEFITS));
            }
        });
    }

    /**
     * Checks whether the server response is successful or error
     *
     * @param response Server response
     */
    public void getBenefitsResponse(BenefitsBaseResponse response, int code) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.BENEFITS);

        if (servicesGeneralValidations.verifySuccessCode(code)) {
            getBenefitsSuccess(response);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_profile), servicesError));
        }
    }

    /**
     * Handles a successful response of the Loans/SavingFund method
     *
     * @param response Server response
     */
    public void getBenefitsSuccess(BenefitsBaseResponse response) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.BENEFITS);

        if (response != null) {

            BenefitsBaseResponse benefitsBaseResponse = response;
            if (benefitsBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                ServicesResponse<BenefitsBaseResponse> servicesResponse = new ServicesResponse<>();
                servicesResponse.setResponse(benefitsBaseResponse);
                servicesResponse.setType(ServicesRequestType.BENEFITS);
                iServiceListener.onResponse(servicesResponse);
            } else {
                servicesError.setMessage(CoppelApp.getContext().getString(R.string.error_generic_service));
                iServiceListener.onError(servicesError);
            }

        } else {
            servicesError.setMessage(context.getString(R.string.error_generic_service));
            iServiceListener.onError(servicesError);
        }
    }

    /**
     * Constructs the model to be sent for the Loans/SavingFund request
     *
     * @param benefitsRequestData {BenefitsRequestData} request
     * @return General Request model
     */
    public CoppelServicesBenefitsBaseRequest buildBenefitsRequest(BenefitsRequestData benefitsRequestData) {
        CoppelServicesBenefitsBaseRequest coppelServicesBenefitsRequest = null;

        int solicitud = benefitsRequestData.getSolicitud();

        switch (benefitsRequestData.getBenefits_type()) {

            case BENEFITS_STATES:
                coppelServicesBenefitsRequest = new CoppelServicesBenefitsStatesRequest(solicitud);
                break;
            case BENEFITS_CITY:
                coppelServicesBenefitsRequest = new CoppelServicesBenefitsCityRequest(solicitud, benefitsRequestData.getNum_estado());
                break;
            case BENEFITS_CATEGORIES:
                if (benefitsRequestData.getSolicitud() == 8) {
                    coppelServicesBenefitsRequest = new CoppelServicesBenefitsCategoriesLocationRequest(solicitud,
                            benefitsRequestData.getLatitud(),
                            benefitsRequestData.getLongitud());
                } else {
                    coppelServicesBenefitsRequest = new CoppelServicesBenefitsCategoriesRequest(solicitud,
                            benefitsRequestData.getNum_estado(),
                            benefitsRequestData.getNum_ciudad());
                }

                break;
            case BENEFITS_DISCOUNTS:
                coppelServicesBenefitsRequest = new CoppelServicesBenefitsDiscountsRequest(solicitud,
                        benefitsRequestData.getNum_estado(),
                        benefitsRequestData.getNum_ciudad(),
                        benefitsRequestData.getClave_servicio());
                break;
            case BENEFITS_COMPANY:
                coppelServicesBenefitsRequest = new CoppelServicesBenefitsCompanyRequest(solicitud,
                        benefitsRequestData.getNum_estado(),
                        benefitsRequestData.getNum_ciudad(),
                        benefitsRequestData.getClave_servicio(),
                        String.valueOf(benefitsRequestData.getIdempresa()));
                break;
            case BENEFITS_ADVERTISING:
                coppelServicesBenefitsRequest = new CoppelServicesBenefitsAdvertisingRequest(solicitud,
                        benefitsRequestData.getIdempresa());
                break;

            case BENEFITS_SEARCH:
                coppelServicesBenefitsRequest = new CoppelServicesBenefitsSearchRequest(solicitud,
                        benefitsRequestData.getNum_estado(),
                        benefitsRequestData.getNum_ciudad(),
                        benefitsRequestData.getDes_busqueda());
                break;
        }

        return coppelServicesBenefitsRequest;
    }

    public Class getBenefitsResponse(BenefitsType benefitsType) {
        BenefitsBaseResponse benefitsBaseResponse = null;

        Class clazz = null;
        switch (benefitsType) {

            case BENEFITS_STATES:
                benefitsBaseResponse = new BenefitsStatesResponse();
                clazz = BenefitsStatesResponse.class;
                break;
            case BENEFITS_CITY:
                benefitsBaseResponse = new BenefitsCitiesResponse();
                clazz = BenefitsCitiesResponse.class;

                break;
            case BENEFITS_CATEGORIES:
                benefitsBaseResponse = new BenefitsCategoriesResponse();
                clazz = BenefitsCategoriesResponse.class;

                break;
            case BENEFITS_DISCOUNTS:
                benefitsBaseResponse = new BenefitsDiscountsResponse();
                clazz = BenefitsDiscountsResponse.class;

                break;
            case BENEFITS_COMPANY:
                benefitsBaseResponse = new BenefitsCompaniesResponse();
                clazz = BenefitsCompaniesResponse.class;

                break;
            case BENEFITS_ADVERTISING:
                benefitsBaseResponse = new BenefitsAdvertisingResponse();
                clazz = BenefitsAdvertisingResponse.class;

                break;

            case BENEFITS_SEARCH:
                benefitsBaseResponse = new BenefitsSearchResultsResponse();
                clazz = BenefitsSearchResultsResponse.class;
                break;
        }

        return clazz;
    }


    /******************************************************/
    /* *******************************************************************************************************************************************************
     ***************************************************        Fondo Ahorro          *****************************************************************
     *********************************************************************************************************************************************************/
    public void getFondoAhorro(WithDrawSavingRequestData fondoAhorroData, String token) {
        this.token = token;

        switch (fondoAhorroData.getWithDrawSavingType()) {
            case CONSULTA_RETIRO:
                getConsultaRetiro(fondoAhorroData, token);
                break;
            case GUARDAR_RETIRO:
                getGuardarRetiro(fondoAhorroData, token);
                break;
            case CONSULTA_ABONO:
                getConsultaAbono(fondoAhorroData, token);
                break;
            case GUARDAR_ABONO:
                getGuardarAbono(fondoAhorroData, token);
                break;
            case CONSULTA_AHORRO:
                getConsultaAhorroAdicional(fondoAhorroData, token);
                break;
            case GUARDAR_AHORRO:
                getGuardarAhorro(fondoAhorroData, token);
                break;

            case CONSULTA_METODOS_PAGO:
                getConsultaMetodosPago(fondoAhorroData, token);
                break;
        }
    }


    private void getConsultaRetiro(WithDrawSavingRequestData fondoAhorroData, String token) {
        iServicesRetrofitMethods.getConsultaRetiro(ServicesConstants.GET_WITHDRAWSAVINGS, token, "2024-03-25T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55", (CoppelServicesConsultaRetiroRequest) buildWithDrawRequest(fondoAhorroData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {
                    WithDrawSavingBaseResponse withDrawSavingBaseResponse = (WithDrawSavingBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getWithDrawSavingResponse(fondoAhorroData.getWithDrawSavingType()));
                    if (withDrawSavingBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getSavingResponse(withDrawSavingBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.WITHDRAWSAVING));
            }
        });
    }


    private void getGuardarRetiro(WithDrawSavingRequestData fondoAhorroData, String token) {
        iServicesRetrofitMethods.getGuardarRetiro(ServicesConstants.GET_WITHDRAWSAVINGS, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55", (CoppelServicesGuardarRetiroRequest) buildWithDrawRequest(fondoAhorroData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {
                    WithDrawSavingBaseResponse withDrawSavingBaseResponse = (WithDrawSavingBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getWithDrawSavingResponse(fondoAhorroData.getWithDrawSavingType()));
                    if (withDrawSavingBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getSavingResponse(withDrawSavingBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);

                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.WITHDRAWSAVING));
            }
        });
    }


    private void getConsultaAhorroAdicional(WithDrawSavingRequestData fondoAhorroData, String token) {
        iServicesRetrofitMethods.getConsultarAhorroAdicional(ServicesConstants.GET_WITHDRAWSAVINGS, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55", (CoppelServicesConsultaAhorroAdicionalRequest) buildWithDrawRequest(fondoAhorroData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {
                    WithDrawSavingBaseResponse withDrawSavingBaseResponse = (WithDrawSavingBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getWithDrawSavingResponse(fondoAhorroData.getWithDrawSavingType()));
                    if (withDrawSavingBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getSavingResponse(withDrawSavingBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.WITHDRAWSAVING));
            }
        });
    }

    private void getGuardarAhorro(WithDrawSavingRequestData fondoAhorroData, String token) {
        iServicesRetrofitMethods.getGuardarAhorro(ServicesConstants.GET_WITHDRAWSAVINGS, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55", (CoppelServicesGuardarAhorroRequest) buildWithDrawRequest(fondoAhorroData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {
                    WithDrawSavingBaseResponse withDrawSavingBaseResponse = (WithDrawSavingBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getWithDrawSavingResponse(fondoAhorroData.getWithDrawSavingType()));
                    if (withDrawSavingBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getSavingResponse(withDrawSavingBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.WITHDRAWSAVING));
            }
        });
    }


    private void getConsultaAbono(WithDrawSavingRequestData fondoAhorroData, String token) {
        iServicesRetrofitMethods.getConsultarAbono(ServicesConstants.GET_WITHDRAWSAVINGS, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55", (CoppelServicesConsultaAbonoRequest) buildWithDrawRequest(fondoAhorroData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {
                    WithDrawSavingBaseResponse withDrawSavingBaseResponse = (WithDrawSavingBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getWithDrawSavingResponse(fondoAhorroData.getWithDrawSavingType()));
                    if (withDrawSavingBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getSavingResponse(withDrawSavingBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.WITHDRAWSAVING));
            }
        });
    }


    private void getGuardarAbono(WithDrawSavingRequestData fondoAhorroData, String token) {
        iServicesRetrofitMethods.getGuardarAbono(ServicesConstants.GET_WITHDRAWSAVINGS, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55", (CoppelServicesGuardarAbonoRequest) buildWithDrawRequest(fondoAhorroData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {
                    WithDrawSavingBaseResponse withDrawSavingBaseResponse = (WithDrawSavingBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getWithDrawSavingResponse(fondoAhorroData.getWithDrawSavingType()));
                    if (withDrawSavingBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getSavingResponse(withDrawSavingBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.WITHDRAWSAVING));
            }
        });
    }

    private void getConsultaMetodosPago(WithDrawSavingRequestData fondoAhorroData, String token) {
        iServicesRetrofitMethods.getConsultarMetodo(ServicesConstants.GET_WITHDRAWSAVINGS, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55", (CoppelServicesConsultaMetodoPagoRequest) buildWithDrawRequest(fondoAhorroData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                try {
                    WithDrawSavingBaseResponse withDrawSavingBaseResponse = (WithDrawSavingBaseResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), getWithDrawSavingResponse(fondoAhorroData.getWithDrawSavingType()));
                    if (withDrawSavingBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getSavingResponse(withDrawSavingBaseResponse, response.code());
                    } else {
                        sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);
                        crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.WITHDRAWSAVING, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_WITHDRAWSAVINGS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.WITHDRAWSAVING));
            }
        });
    }


    public void getSavingResponse(WithDrawSavingBaseResponse response, int code) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.WITHDRAWSAVING);
        if (servicesGeneralValidations.verifySuccessCode(code)) {
            getSavingSuccess(response);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_profile), servicesError));
        }
    }

    public void getSavingSuccess(WithDrawSavingBaseResponse response) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.WITHDRAWSAVING);

        if (response != null) {

            WithDrawSavingBaseResponse withDrawSavingBaseResponse = response;
            if (withDrawSavingBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                ServicesResponse<WithDrawSavingBaseResponse> servicesResponse = new ServicesResponse<>();
                servicesResponse.setResponse(withDrawSavingBaseResponse);
                servicesResponse.setType(ServicesRequestType.WITHDRAWSAVING);
                iServiceListener.onResponse(servicesResponse);
            } else {
                servicesError.setMessage(CoppelApp.getContext().getString(R.string.error_generic_service));
                iServiceListener.onError(servicesError);
            }

        } else {
            servicesError.setMessage(context.getString(R.string.error_voucher));
            iServiceListener.onError(servicesError);
        }
    }


    public CoppelServicesBaseFondoAhorroRequest buildWithDrawRequest(WithDrawSavingRequestData withDrawSavingRequestData) {
        CoppelServicesBaseFondoAhorroRequest coppelServicesBaseFondoAhorroRequest = null;

        int solicitud = withDrawSavingRequestData.getOpcion();
        //int solicitud = 1;

        switch (withDrawSavingRequestData.getWithDrawSavingType()) {

            case CONSULTA_RETIRO:
                coppelServicesBaseFondoAhorroRequest = new CoppelServicesConsultaRetiroRequest(withDrawSavingRequestData.getNum_empleado(), solicitud);
                break;
            case GUARDAR_RETIRO:
                coppelServicesBaseFondoAhorroRequest = new CoppelServicesGuardarRetiroRequest(
                        withDrawSavingRequestData.getNum_empleado(),
                        solicitud, withDrawSavingRequestData.getImp_margencredito(),
                        withDrawSavingRequestData.getImp_ahorroadicional());
                break;
            case CONSULTA_ABONO:
                coppelServicesBaseFondoAhorroRequest = new CoppelServicesConsultaAbonoRequest(withDrawSavingRequestData.getNum_empleado(), solicitud);
                break;
            case GUARDAR_ABONO:
                coppelServicesBaseFondoAhorroRequest = new CoppelServicesGuardarAbonoRequest(withDrawSavingRequestData.getNum_empleado(), solicitud,
                        withDrawSavingRequestData.getImp_cuentacorriente(), withDrawSavingRequestData.getImp_ahorroadicional()
                        , withDrawSavingRequestData.getImp_fondoempleado(), withDrawSavingRequestData.getClv_retiro(), withDrawSavingRequestData.getIdu_traspaso());
                break;
            case CONSULTA_AHORRO:
                coppelServicesBaseFondoAhorroRequest = new CoppelServicesConsultaAhorroAdicionalRequest(withDrawSavingRequestData.getNum_empleado(), solicitud);
                break;
            case GUARDAR_AHORRO:
                coppelServicesBaseFondoAhorroRequest = new CoppelServicesGuardarAhorroRequest(withDrawSavingRequestData.getNum_empleado(), solicitud, withDrawSavingRequestData.getImp_cuotaahorro());
                break;

            case CONSULTA_METODOS_PAGO:
                coppelServicesBaseFondoAhorroRequest = new CoppelServicesConsultaMetodoPagoRequest(withDrawSavingRequestData.getNum_empleado(), solicitud, withDrawSavingRequestData.getClv_abonar());
                break;

        }

        return coppelServicesBaseFondoAhorroRequest;
    }

    public Class getWithDrawSavingResponse(WithDrawSavingType withDrawSavingType) {
        Class clazz = null;
        switch (withDrawSavingType) {
            case CONSULTA_RETIRO:
                clazz = RetiroResponse.class;
                break;
            case GUARDAR_RETIRO:
                clazz = GuardarRetiroResponse.class;
                break;
            case CONSULTA_ABONO:
                clazz = ConsultaAbonoResponse.class;
                break;
            case GUARDAR_ABONO:
                clazz = GuardarAbonoResponse.class;
                break;
            case CONSULTA_AHORRO:
                clazz = ConsultaAhorroAdicionalResponse.class;
                break;
            case GUARDAR_AHORRO:
                clazz = GuardarAhorroResponse.class;
                break;

            case CONSULTA_METODOS_PAGO:
                clazz = ConsultaMetodosPagoResponse.class;
                break;
        }

        return clazz;
    }


    /******************************************************/
    /* *******************************************************************************************************************************************************
     ***********************************************          ExpensesTravel          ************************************************************************
     *********************************************************************************************************************************************************/
    public void getExpensesTravel(ExpensesTravelRequestData requestData, String token) {
        this.token = token;
        String urlColaborator = (ServicesConstants.GET_EXPENSES_TRAVEL_COLABORATOR == null || ServicesConstants.GET_EXPENSES_TRAVEL_COLABORATOR.isEmpty()) ? ServicesConstants.GET_TRAVEL_EXPENSES_COLABORATOR_LOCAL : ServicesConstants.GET_EXPENSES_TRAVEL_COLABORATOR;
        String urlGte = (ServicesConstants.GET_EXPENSES_TRAVEL_GTE == null || ServicesConstants.GET_EXPENSES_TRAVEL_GTE.isEmpty()) ? ServicesConstants.GET_TRAVEL_EXPENSES_GTE_LOCAL : ServicesConstants.GET_EXPENSES_TRAVEL_GTE;
        switch (requestData.getExpensesTravelType()) {
            //opcion 2
            case CONSULTA_PERMISO_ROL:
                getRol(requestData, token, urlColaborator);
                break;
            //opcion 1
            case CONSULTA_COLABORADOR_SOLICITUD:
                getRequestColaborator(requestData, token, urlColaborator);
                break;
            //opcion 3
            case CONSULTA_SOLICITUDES_MESES:
                getRequestMonths(requestData, token, urlColaborator);
                break;
            //opcion 4
            case CONSULTA_DETALLE_SOLICITUD:
                getDetailRequestExpense(requestData, token, urlColaborator);
                break;
            //opcion 5
            case CONSULTA_DETALLE_CONTROL:
                getDetailControlExpense(requestData, token, urlColaborator);
                break;
            //opcion 6 gerente
            case CONSULTA_CENTROS:
                getCentersExpense(requestData, token, urlGte);
                break;
            //opcion 7
            case CONSULTA_SOLICITUDES_AUTORIZAR:
                getRequestExpenseToAuthorize(requestData, token, urlGte);
                break;
            //opcion 6
            case CONSULTAR_FILTROS_CONTROLES:
                getFilterControlsExpense(requestData, token, urlGte);
                break;

            //opcion 10
            case CONSULTAR_CONTROLES_GTE:
                getControlsGteExpenses(requestData, token, urlGte);
                break;
            //opcion 10
            case CONSULTAR_MESES_GTE:
                getMonthsGteExpenses(requestData, token, urlGte);
                break;
            //opcion 8
            case AUTORIZAR_SOLICITUD:
                geAuthorizedExpenses(requestData, token,urlGte);
                break;
            //opcion 9
            case RECHAZAR_SOLICITUD:
                refuseExpenses(requestData, token,urlGte);
                break;

        }
    }


    private void getRol(ExpensesTravelRequestData requestData, String token, String urlColaborator) {
        iServicesRetrofitMethods.getRolExpensesTravel(urlColaborator, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55", (
                CoppelServicesGetRolExpensesRequest) builExpensesTravelRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                handleExpensesTravelResponse(response, requestData);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }

    private void getRequestColaborator(ExpensesTravelRequestData requestData, String token, String urlColaborator) {
        iServicesRetrofitMethods.getRequestColaboratorExpensesTravel(urlColaborator, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                (CoppelServicesGetColaboratorRequestExpensesRequest) builExpensesTravelRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                handleExpensesTravelResponse(response, requestData);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }

    private void getRequestMonths(ExpensesTravelRequestData requestData, String token, String urlColaborator) {
        iServicesRetrofitMethods.getMonthsExpensesTravel(urlColaborator, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                (CoppelServicesGetMonthsExpensesRequest) builExpensesTravelRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                handleExpensesTravelResponse(response, requestData);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }

    private void getDetailRequestExpense(ExpensesTravelRequestData requestData, String token, String urlColaborator) {
        iServicesRetrofitMethods.getDetailRequestExpensesTravel(urlColaborator, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                (CoppelServicesDetailRequestExpensesRequest) builExpensesTravelRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                handleExpensesTravelResponse(response, requestData);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }


    private void getDetailControlExpense(ExpensesTravelRequestData requestData, String token, String urlColaborator) {
        iServicesRetrofitMethods.getDetailControlExpensesTravel(urlColaborator, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                (CoppelServicesDetailControlExpensesRequest) builExpensesTravelRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                handleExpensesTravelResponse(response, requestData);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }

    private void getCentersExpense(ExpensesTravelRequestData requestData, String token, String urlGte) {
        iServicesRetrofitMethods.getCentersExpensesTravel(urlGte, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                (CoppelServicesGetCentersRequest) builExpensesTravelRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                handleExpensesTravelResponse(response, requestData);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }


    private void getRequestExpenseToAuthorize(ExpensesTravelRequestData requestData, String token, String urlGte) {
        iServicesRetrofitMethods.getRequestExpensesToAuthorize(urlGte, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                (CoppelServicesGetRequestToAuthorizeRequest) builExpensesTravelRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                handleExpensesTravelResponse(response, requestData);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }


    private void getFilterControlsExpense(ExpensesTravelRequestData requestData, String token, String urlGte) {
        iServicesRetrofitMethods.getFilterControlsExpenses(urlGte, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                (CoppelServicesGetFiltersControlRequest) builExpensesTravelRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                handleExpensesTravelResponse(response, requestData);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }


    private void getControlsGteExpenses(ExpensesTravelRequestData requestData, String token, String urlGte) {
        iServicesRetrofitMethods.getControlsGteExpenses(urlGte, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                (CoppelServicesGetControlsGteRequest) builExpensesTravelRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                handleExpensesTravelResponse(response, requestData);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }

    private void getMonthsGteExpenses(ExpensesTravelRequestData requestData, String token, String urlGte) {
        iServicesRetrofitMethods.getMonthsGteExpenses(urlGte, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                (CoppelServicesGetControlsGteRequest) builExpensesTravelRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                handleExpensesTravelResponse(response, requestData);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }


    private void geAuthorizedExpenses(ExpensesTravelRequestData requestData, String token, String urlGte) {
        iServicesRetrofitMethods.getAutorizedExpenses(urlGte, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                (CoppelServicesAuthorizedV2Request) builExpensesTravelRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                handleExpensesTravelResponse(response, requestData);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }

    private void refuseExpenses(ExpensesTravelRequestData requestData, String token, String urlGte) {
        iServicesRetrofitMethods.getRefuseExpenses(urlGte, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                (CoppelServicesRefuseRequest) builExpensesTravelRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                handleExpensesTravelResponse(response, requestData);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_EXPENSES_TRAVEL);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }


    public Class getExpensesTravelTypeResponse(ExpensesTravelType expensesTravelType) {
        Class clazz = null;
        switch (expensesTravelType) {
            case CONSULTA_PERMISO_ROL:
                clazz = RolExpensesResponse.class;
                break;
            case CONSULTA_COLABORADOR_SOLICITUD:
                clazz = ColaboratorRequestsListExpensesResponse.class;
                break;
            case CONSULTA_SOLICITUDES_MESES:
                clazz = ColaboratorControlsMonthResponse.class;
                break;

            case CONSULTA_DETALLE_SOLICITUD:
                clazz = DetailRequestColaboratorResponse.class;
                break;

            case CONSULTA_DETALLE_CONTROL:
                clazz = DetailControlColaboratorResponse.class;
                break;

            case CONSULTA_CENTROS:
                clazz = CentersResponse.class;
                break;

            case CONSULTA_SOLICITUDES_AUTORIZAR:
                clazz = ColaboratorRequestsListExpensesResponse.class;
                break;

            case CONSULTAR_FILTROS_CONTROLES:
                clazz = FiltersControlsResponse.class;
                break;

            case CONSULTAR_CONTROLES_GTE:
                clazz = ColaboratorRequestsListExpensesResponse.class;
                break;

            case CONSULTAR_MESES_GTE:
                clazz = RequestsLiquiGteListExpensesResponse.class;
                break;

            case AUTORIZAR_SOLICITUD:
                clazz = AuthorizedResponse.class;
                break;
            case RECHAZAR_SOLICITUD:
                clazz = AuthorizedResponse.class;
                break;

        }

        return clazz;
    }

    public void getExpensesTravelResponse(ExpensesTravelBaseResponse response, int code) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.WITHDRAWSAVING);
        if (servicesGeneralValidations.verifySuccessCode(code)) {
            getExpensesTravelSuccess(response);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_profile), servicesError));
        }
    }


    public void getExpensesTravelSuccess(ExpensesTravelBaseResponse response) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.EXPENSESTRAVEL);

        if (response != null) {

            ExpensesTravelBaseResponse expensesTravelBaseResponse = response;
            if (expensesTravelBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                ServicesResponse<ExpensesTravelBaseResponse> servicesResponse = new ServicesResponse<>();
                servicesResponse.setResponse(expensesTravelBaseResponse);
                servicesResponse.setType(ServicesRequestType.EXPENSESTRAVEL);
                iServiceListener.onResponse(servicesResponse);
            } else {
                ;//TODO Definir mensaje de error
                servicesError.setMessage(CoppelApp.getContext().getString(R.string.error_generic_service));
                iServiceListener.onError(servicesError);
            }

        } else {
            servicesError.setMessage(CoppelApp.getContext().getString(R.string.error_generic_service));//TODO Definir mensaje de error
            iServiceListener.onError(servicesError);
        }
    }


    public CoppelServicesBaseExpensesTravelRequest builExpensesTravelRequest(ExpensesTravelRequestData expensesTravelRequestData) {
        CoppelServicesBaseExpensesTravelRequest coppelServicesBaseExpensesTravelRequest = null;

        int requestOption = expensesTravelRequestData.getOpcion();

        switch (expensesTravelRequestData.getExpensesTravelType()) {

            case CONSULTA_PERMISO_ROL:
                coppelServicesBaseExpensesTravelRequest = new CoppelServicesGetRolExpensesRequest(expensesTravelRequestData.getNum_empleado(), requestOption);
                break;
            case CONSULTA_COLABORADOR_SOLICITUD:
                coppelServicesBaseExpensesTravelRequest = new CoppelServicesGetColaboratorRequestExpensesRequest(expensesTravelRequestData.getNum_empleado(), requestOption);
                break;

            case CONSULTA_SOLICITUDES_MESES:
                coppelServicesBaseExpensesTravelRequest = new CoppelServicesGetMonthsExpensesRequest(expensesTravelRequestData.getNum_empleado(), requestOption, expensesTravelRequestData.getClv_mes());

                break;

            case CONSULTA_DETALLE_SOLICITUD:
                coppelServicesBaseExpensesTravelRequest = new CoppelServicesDetailRequestExpensesRequest(
                        //Integer.parseInt(expensesTravelRequestData.getNum_empleado()),
                        expensesTravelRequestData.getNum_empleado(),
                        requestOption, expensesTravelRequestData.getClv_solicitud());

                break;

            case CONSULTA_DETALLE_CONTROL:
                coppelServicesBaseExpensesTravelRequest = new CoppelServicesDetailControlExpensesRequest(expensesTravelRequestData.getNum_empleado(), requestOption, expensesTravelRequestData.getClv_control());

                break;

            case CONSULTA_CENTROS:
                coppelServicesBaseExpensesTravelRequest = new CoppelServicesGetCentersRequest(expensesTravelRequestData.getNum_empleado(), requestOption);

                break;

            case CONSULTA_SOLICITUDES_AUTORIZAR:
                coppelServicesBaseExpensesTravelRequest = new CoppelServicesGetRequestToAuthorizeRequest(expensesTravelRequestData.getNum_empleado(), requestOption, expensesTravelRequestData.getClv_estatus(), expensesTravelRequestData.getNom_empleado(), expensesTravelRequestData.getNum_centro());
                break;

            case CONSULTAR_FILTROS_CONTROLES:
                coppelServicesBaseExpensesTravelRequest = new CoppelServicesGetFiltersControlRequest(expensesTravelRequestData.getNum_empleado(), requestOption);
                break;

            case CONSULTAR_CONTROLES_GTE:
            case CONSULTAR_MESES_GTE:
                coppelServicesBaseExpensesTravelRequest = new CoppelServicesGetControlsGteRequest(expensesTravelRequestData.getNum_empleado(), requestOption, expensesTravelRequestData.getClv_estatus(), expensesTravelRequestData.getNom_empleado(), expensesTravelRequestData.getNum_centro());
                break;

            case AUTORIZAR_SOLICITUD:

                CoppelServicesAuthorizedRequest request = new CoppelServicesAuthorizedRequest(expensesTravelRequestData.getNum_empleado(), requestOption, expensesTravelRequestData.getNum_gerente()
                        , expensesTravelRequestData.getClv_solicitud(), expensesTravelRequestData.getNum_control(), expensesTravelRequestData.getClv_estatus(),
                        expensesTravelRequestData.getDes_observaciones(), expensesTravelRequestData.getDes_motivoRechazo(), expensesTravelRequestData.getClv_tipo(), expensesTravelRequestData.getCapturaGerente());


                coppelServicesBaseExpensesTravelRequest = new CoppelServicesAuthorizedV2Request(request, expensesTravelRequestData.getCapturaGerenteFormat());
                break;

            case RECHAZAR_SOLICITUD:
                coppelServicesBaseExpensesTravelRequest = new CoppelServicesRefuseRequest(expensesTravelRequestData.getNum_empleado(), requestOption, expensesTravelRequestData.getNum_gerente(),
                        expensesTravelRequestData.getClv_solicitud(), expensesTravelRequestData.getNum_control(), expensesTravelRequestData.getClv_estatus(),
                        expensesTravelRequestData.getDes_observaciones(), expensesTravelRequestData.getDes_motivoRechazo(), expensesTravelRequestData.getClv_tipo());

                break;
        }

        String re = JsonManager.madeJsonFromObject(coppelServicesBaseExpensesTravelRequest).toString();
        return coppelServicesBaseExpensesTravelRequest;
    }


    /* *******************************************************************************************************************************************************
     ***********************************************          Holidays          ************************************************************************
     *********************************************************************************************************************************************************/
    public void getHolidays(HolidayRequestData holidayRequestData, String token) {
        try {
            getHolidaysRequest(holidayRequestData, token);
        } catch (HolidaysEndpoints.NotConfiguredException e) {
            // Falta ENDPOINT_HOLIDAYS_MULESOFT en Firebase: error controlado en lugar de cerrar la app.
            ServicesError servicesError = new ServicesError();
            servicesError.setType(ServicesRequestType.HOLIDAYS);
            servicesError.setMessage(context.getString(R.string.error_holidays_not_configured));
            iServiceListener.onError(servicesError);
        }
    }

    private void getHolidaysRequest(HolidayRequestData holidayRequestData, String token) {
        this.token = token;
        String urlHolidays = (ServicesConstants.GET_ENDPOINT_HOLIDAYS == null || ServicesConstants.GET_ENDPOINT_HOLIDAYS.isEmpty()) ? ServicesConstants.GET_HOLIDAYS_LOCAL : ServicesConstants.GET_ENDPOINT_HOLIDAYS;
        switch (holidayRequestData.getHolidaysType()) {
            case CONSULTA_ROL:
                getRolHolidays(holidayRequestData, token, urlHolidays);
                break;

            case CONSULTA_VACACIONES:
                getHolidaysPeriods(holidayRequestData, token, urlHolidays);
                break;

            case GET_HOLIDAY_TYPES:
                getHolidayVacationTypes(holidayRequestData, token, urlHolidays);
                break;

            case SEND_HOLIDAY_REQUEST:
                sendHolidaysPeriods(holidayRequestData, token, urlHolidays);
                break;

            case GET_PERIOD_DETAIL:
                getDetailHolidayPeriods(holidayRequestData, token, urlHolidays);
                break;

            case CANCEL_HOLIDAYS:
                cancelHolidayPeriods(holidayRequestData, token, urlHolidays);
                break;

            case GET_CENTERS:
                getCenterHoliday(holidayRequestData, token, urlHolidays);
                break;

            case GET_COLABORATORS:
                getColaboratorsHoliday(holidayRequestData, token, urlHolidays);
                break;

            case GET_COLABORATOR_PHOTO:
                getColaboratorHolidayPhoto(holidayRequestData, token);
                break;

            case GET_COLABORATOR_IDENTITY:
                getColaboratorHolidayIdentity(holidayRequestData, token);
                break;

            case SEARCH_COLABORATORS:
                searchColaboratorsHoliday(holidayRequestData, token, urlHolidays);
                break;

            case GET_PERIODS_COLABORATORS:
                getColaboratorsPeriodsHoliday(holidayRequestData, token);
                break;

            case VALIDATION_ADITIONAL_DAYS:
                getValidationAditionaDays(holidayRequestData, token, urlHolidays);
                break;

            case GET_REASON_ADITIONAL_DAYS:
                getReasonsAditionaDays(holidayRequestData, token, urlHolidays);
                break;

            case SEND_ADITIONAL_DAYS:
                sendAditionalDays(holidayRequestData, token, urlHolidays);
                break;

            case GET_CALENDAR_DAYS_PROPOSED:
                getPeriodsOtherColaboratorsDays(holidayRequestData, token, urlHolidays);
                break;

            case SCHEDULE_GTE_HOLIDAY_REQUEST:
                scheduleHolidaysPeriods(holidayRequestData, token);
                break;

            case GET_CALENDAR_HOLIDAY:
                getCalendarHolidays(holidayRequestData, token, urlHolidays);
                break;

            case CANCEL_GTE_HOLIDAY:
                cancelHolidays(holidayRequestData, token, urlHolidays);
                break;

            case AUTHORIZE_HOLIDAY:
                authorizeHolidays(holidayRequestData, token, urlHolidays);
                break;
            case EDIT_PERIOD_HOLIDAY:
                editHolidays(holidayRequestData, token, urlHolidays);
                break;
            case HOLIDAY_BONUS:
            case HOLIDAY_BONUS_PERIOD:
            case HOLIDAY_BONUS_EDITH_PERIOD:
                getHolidayBonus(holidayRequestData, token);
                break;

        }
    }


    private void getRolHolidays(HolidayRequestData requestData, String token, String url) {
        // Numero de empleado del usuario en sesion (HomeActivity lo toma de SHARED_PREFERENCES_NUM_COLABORADOR).
        String employeeUrl = HolidaysEndpoints.get(HolidaysEndpoints.EMPLOYEE) + "/" + requestData.getNum_empleado();
        // Pruebas: para entrar directamente como otro colaborador, comentar la linea anterior y descomentar esta.
        //String employeeUrl = HolidaysEndpoints.get(HolidaysEndpoints.EMPLOYEE) + "/" + "97507075";//"95742735";//"91871506";
        // Fail-closed: mientras no llegue la respuesta, la opcion de Dias adicionales queda oculta.
        HolidayRoleUtils.setAdditionalDaysEnabled(false);
        iServicesRetrofitMethods.getRolHolidays(employeeUrl, token,
                getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_FIREBASE_TOKEN),
                "ANDROID", false).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    HolidaysBaseResponse expensesTravelBaseResponse = (HolidaysBaseResponse) servicesUtilities.parseToObjectClass(response.body().toString(), getHolidaysTypeResponse(requestData.getHolidaysType()));
                    if (expensesTravelBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        saveHolidayRoleData(expensesTravelBaseResponse);
                        getHolidayResponse(expensesTravelBaseResponse, response.code());
                    } else {
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                        crashlytics.log(employeeUrl);
                        crashlytics.recordException(invalidHolidayResponse(response));
                    }

                } catch (Exception e) {
                    crashlytics.log(employeeUrl);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(employeeUrl);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private void getHolidaysPeriods(HolidayRequestData requestData, String token, String url) {
        iServicesRetrofitMethods.getHolidaysSummary(getHolidaysSummaryUrl(), token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    HolidaysBaseResponse expensesTravelBaseResponse = (HolidaysBaseResponse) servicesUtilities.parseToObjectClass(response.body().toString(), getHolidaysTypeResponse(requestData.getHolidaysType()));
                    if (expensesTravelBaseResponse == null || expensesTravelBaseResponse.getMeta() == null) {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                        return;
                    }
                    if (expensesTravelBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getHolidayResponse(expensesTravelBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private void saveHolidayRoleData(HolidaysBaseResponse holidaysBaseResponse) {
        try {
            if (!(holidaysBaseResponse instanceof HolidayRolCheckResponse)) {
                return;
            }

            HolidayRolCheckResponse holidayRolCheckResponse = (HolidayRolCheckResponse) holidaysBaseResponse;
            if (holidayRolCheckResponse.getData() == null || holidayRolCheckResponse.getData().getResponse() == null) {
                return;
            }

            HolidayRolCheckResponse.Response roleData = holidayRolCheckResponse.getData().getResponse();
            saveHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_PERSON_ID, roleData.getPersonId());
            saveHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_PERSON_NUMBER, roleData.getPersonNumber());
            saveHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_EMPLOYEE_NAME, roleData.getName());
            saveHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_MANAGER_NAME, roleData.getManagerName());
            saveHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_ASSIGNMENT_ID, roleData.getAssignmentId());
            saveHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_ASSIGNMENT_NUMBER, roleData.getAssignmentNumber());
            saveHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_LEGAL_ENTITY_ID, roleData.getLegalEntityId());
            saveHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_EXECUTIVE,String.valueOf(roleData.isDirectivo()));
            saveHolidayRolePreference(roleData);
            saveHolidayManagerContext(roleData);
        } catch (Exception e) {
            crashlytics.recordException(e);
        }
    }

    private void saveHolidayRolePreference(HolidayRolCheckResponse.Response roleData) {
        if (roleData == null) {
            clearHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_ROLE);
            HolidayRoleUtils.saveRoleFlags(context, false, false);
            HolidayRoleUtils.setAdditionalDaysEnabled(false);
            return;
        }

        // Bandera global de Dias adicionales: solo en memoria (no se persiste), apagada si no viene.
        HolidayRoleUtils.setAdditionalDaysEnabled(roleData.isDiasAdicionalesEnabled());

        // Se guardan ambos roles por separado: un gerente puede ser ademas suplente de otro gerente.
        // El rol activo por defecto es MANAGER (conserva todos sus permisos); el usuario cambia a
        // SUBSTITUTE desde la opcion "Suplencia" del menu de Vacaciones (HolidaysRolMenuFragment).
        // Los roles los calcula la API (roles[] de GET /employee/{num}); aqui solo se guardan.
        HolidayRoleUtils.saveRoleFlags(context, roleData.isLider(), roleData.isSuplente());
        saveHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_ROLE,
                HolidayRoleUtils.resolveDefaultRole(roleData.isLider(), roleData.isSuplente()));
    }

    private void saveHolidayManagerContext(HolidayRolCheckResponse.Response roleData) {
        if (roleData == null) {
            clearHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_MANAGER_PERSON_ID);
            clearHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_MANAGER_ASSIGNMENT_ID);
            return;
        }

        if (roleData.isSuplente()) {
            saveHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_MANAGER_PERSON_ID, roleData.getPersonIdGerente());
            saveHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_MANAGER_ASSIGNMENT_ID, roleData.getAssignmentIdGerente());
            return;
        }

        clearHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_MANAGER_PERSON_ID);
        clearHolidayStringPreference(AppConstants.SHARED_PREFERENCES_HOLIDAYS_MANAGER_ASSIGNMENT_ID);
    }

    private void saveHolidayStringPreference(String key, String value) {
        AppUtilities.saveStringInSharedPreferences(context, key, value == null ? "" : value.trim());
    }

    private void clearHolidayStringPreference(String key) {
        AppUtilities.saveStringInSharedPreferences(context, key, "");
    }

    private String getHolidaysSummaryUrl() {
        Uri.Builder builder = Uri.parse(HolidaysEndpoints.get(HolidaysEndpoints.SUMMARY)).buildUpon();
        appendHolidayQueryParameter(builder, "assignmentId",
                getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_HOLIDAYS_ASSIGNMENT_ID));
        appendHolidayQueryParameter(builder, "personId",
                getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_HOLIDAYS_PERSON_ID));
        appendHolidayQueryParameter(builder, "legalEntityId",
                getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_HOLIDAYS_LEGAL_ENTITY_ID));
        return builder.build().toString();
    }

    private String getHolidayTypesUrl(HolidayRequestData requestData) {
        String assignmentId = AppUtilities.getStringFromSharedPreferences(context, AppConstants.SHARED_PREFERENCES_HOLIDAYS_ASSIGNMENT_ID);
        String personId = AppUtilities.getStringFromSharedPreferences(context, AppConstants.SHARED_PREFERENCES_HOLIDAYS_PERSON_ID);
        String legalEntityId = AppUtilities.getStringFromSharedPreferences(context, AppConstants.SHARED_PREFERENCES_HOLIDAYS_LEGAL_ENTITY_ID);
        // Gerente o suplente consultando los tipos (y fechas límite) de un colaborador.
        if (requestData != null && !isNullOrEmpty(requestData.getPersonId())
                && !isNullOrEmpty(requestData.getAssignmentId()) && !isNullOrEmpty(requestData.getLegalEntityId())) {
            personId = requestData.getPersonId();
            assignmentId = requestData.getAssignmentId();
            legalEntityId = requestData.getLegalEntityId();
        }

        if (isNullOrEmpty(assignmentId) || isNullOrEmpty(personId) || isNullOrEmpty(legalEntityId)) {
            return HolidaysEndpoints.get(HolidaysEndpoints.TYPES);
        }

        return Uri.parse(HolidaysEndpoints.get(HolidaysEndpoints.TYPES))
                .buildUpon()
                .appendQueryParameter("personId", personId)
                .appendQueryParameter("assignmentId", assignmentId)
                .appendQueryParameter("legalEntityId", legalEntityId)
                .build()
                .toString();
    }

    private String getHolidayManagerPersonId() {
        return getHolidayPreferenceValue(HOLIDAYS_ROLE_SUBSTITUTE.equals(getHolidayRoleValue())
                ? AppConstants.SHARED_PREFERENCES_HOLIDAYS_MANAGER_PERSON_ID
                : AppConstants.SHARED_PREFERENCES_HOLIDAYS_PERSON_ID);
    }

    private String getHolidayManagerAssignmentId() {
        return getHolidayPreferenceValue(HOLIDAYS_ROLE_SUBSTITUTE.equals(getHolidayRoleValue())
                ? AppConstants.SHARED_PREFERENCES_HOLIDAYS_MANAGER_ASSIGNMENT_ID
                : AppConstants.SHARED_PREFERENCES_HOLIDAYS_ASSIGNMENT_ID);
    }

    private String getHolidayRoleValue() {
        String holidayRole = getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_HOLIDAYS_ROLE);
        if (!isNullOrEmpty(holidayRole)) {
            return holidayRole;
        }

        if (AppUtilities.getBooleanFromSharedPreferences(context, AppConstants.SHARED_PREFERENCES_IS_SUPLENTE)) {
            return HOLIDAYS_ROLE_SUBSTITUTE;
        }

        if (AppUtilities.getBooleanFromSharedPreferences(context, AppConstants.SHARED_PREFERENCES_IS_GTE)) {
            return HOLIDAYS_ROLE_MANAGER;
        }

        return "";
    }

    private String getHolidaySessionUserName() {
        String sessionUserName = getFirstNonEmpty(
                getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_HOLIDAYS_EMPLOYEE_NAME),
                getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_NOMBRE_COLABORADOR));
        if (!isNullOrEmpty(sessionUserName) && !"null".equalsIgnoreCase(sessionUserName)) {
            return sessionUserName;
        }

        if (HOLIDAYS_ROLE_MANAGER.equals(getHolidayRoleValue())) {
            return getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_HOLIDAYS_MANAGER_NAME);
        }

        return "";
    }

    private String getHolidaysColaboratorPeriodsUrl(HolidayRequestData requestData) {
        String assignmentId = requestData.getAssignmentId();
        String personId = requestData.getPersonId();
        String legalEntityId = requestData.getLegalEntityId();
        String role = requestData.getOpcion() == 18
                ? HOLIDAYS_ROLE_MANAGER
                : getHolidayRoleValue();
        String managerId = getHolidayManagerPersonId();
        Uri.Builder builder = Uri.parse(HolidaysEndpoints.get(HolidaysEndpoints.SUMMARY)).buildUpon();
        appendHolidayQueryParameter(builder, "assignmentId", assignmentId);
        appendHolidayQueryParameter(builder, "personId", personId);
        appendHolidayQueryParameter(builder, "legalEntityId", legalEntityId);
        appendHolidayQueryParameter(builder, "managerId", managerId);
        appendHolidayQueryParameter(builder, "role", role);

        if (requestData.getNum_mes() > 0) {
            builder.appendQueryParameter("month", String.format(Locale.getDefault(), "%02d", requestData.getNum_mes()));
        }

        if (requestData.getNum_anio() > 0) {
            builder.appendQueryParameter("year", String.valueOf(requestData.getNum_anio()));
        }

        return builder.build().toString();
    }

    private void appendHolidayQueryParameter(Uri.Builder builder, String name, String value) {
        if (!isNullOrEmpty(value)) {
            builder.appendQueryParameter(name, value.trim());
        }
    }

    private boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }


    private void sendHolidaysPeriods(HolidayRequestData requestData, String token, String url) {
        List<List<HolidayVacationDateData>> groupedVacationDates = splitVacationDatesByConsecutiveDays(requestData.getVacationDates());
        if (groupedVacationDates.isEmpty()) {
            groupedVacationDates.add(new ArrayList<HolidayVacationDateData>());
        }
        sendHolidayPeriodsGroupedRequest(groupedVacationDates, 0, token, requestData, false, new ArrayList<>(), new boolean[]{false});
    }

    private void sendHolidayPeriodsGroupedRequest(final List<List<HolidayVacationDateData>> groupedVacationDates,
                                                  final int currentIndex,
                                                  final String token,
                                                  final HolidayRequestData requestData,
                                                  final boolean managerSchedule,
                                                  final List<String> approvalJobIds,
                                                  final boolean[] approvalNotStarted) {
        iServicesRetrofitMethods.sendHolidaysPeriods(HolidaysEndpoints.get(HolidaysEndpoints.CREATE), token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                buildCreateVacationRequest(groupedVacationDates.get(currentIndex), requestData, managerSchedule)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    HolidaySendPeriodsResponse sendPeriodsResponse = getHolidaySendPeriodsResponse(response);
                    if (sendPeriodsResponse != null) {
                        boolean successfulRequest = isHolidaySendPeriodsSuccess(sendPeriodsResponse);
                        if (managerSchedule && successfulRequest) {
                            collectAutoApprovalJob(response.body(), approvalJobIds, approvalNotStarted);
                        }
                        if (successfulRequest && currentIndex < groupedVacationDates.size() - 1) {
                            sendHolidayPeriodsGroupedRequest(groupedVacationDates, currentIndex + 1, token, requestData, managerSchedule,
                                    approvalJobIds, approvalNotStarted);
                            return;
                        }

                        if (managerSchedule) {
                            if (successfulRequest) {
                                finishManagerSchedule(sendPeriodsResponse, approvalJobIds, approvalNotStarted[0], token, response.code());
                            } else {
                                sendGenericError(ServicesRequestType.HOLIDAYS, response);
                            }
                            return;
                        }

                        getHolidayResponse(sendPeriodsResponse, response.code());
                        return;
                    }
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(invalidHolidayResponse(response));
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    /** Lee approvalStatus / approvalJobId de la respuesta de POST /vacations (solo vienen cuando createdBy = MANAGER). */
    private void collectAutoApprovalJob(JsonObject body, List<String> approvalJobIds, boolean[] approvalNotStarted) {
        try {
            JsonElement responseElement = body.getAsJsonObject("data").get("response");
            JsonObject result = responseElement.isJsonArray()
                    ? responseElement.getAsJsonArray().get(0).getAsJsonObject()
                    : responseElement.getAsJsonObject();
            JsonElement jobId = result.get("approvalJobId");
            JsonElement status = result.get("approvalStatus");
            if (jobId != null && !jobId.isJsonNull() && !jobId.getAsString().trim().isEmpty()) {
                approvalJobIds.add(jobId.getAsString().trim());
            } else if (status != null && !status.isJsonNull() && "FAILED_TO_START".equalsIgnoreCase(status.getAsString())) {
                approvalNotStarted[0] = true;
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * La vacacion ya se creo; la autorizacion automatica corre en segundo plano en Oracle.
     * Se espera a que termine para que al refrescar ya aparezca autorizada y no "pendiente".
     */
    private void finishManagerSchedule(HolidaySendPeriodsResponse sendPeriodsResponse, List<String> approvalJobIds,
                                       boolean approvalNotStarted, String token, int responseCode) {
        if (approvalJobIds.isEmpty()) {
            String message = approvalNotStarted
                    ? context.getString(R.string.holiday_schedule_manual_approval)
                    : getHolidaySendPeriodsMessage(sendPeriodsResponse);
            getHolidayResponse(createHolidaySchedulePeriodsResponse(message), responseCode);
            return;
        }

        final long startedAt = SystemClock.elapsedRealtime();
        waitForVacationActionJobs(approvalJobIds, 0, token, startedAt, new ArrayList<>(),
                (failedMessages, timedOut) -> {
                    if (timedOut && !approvalNotStarted && failedMessages.isEmpty()) {
                        continueVacationJobsInBackground(approvalJobIds, token, startedAt);
                    }
                    String message;
                    if (approvalNotStarted || !failedMessages.isEmpty()) {
                        message = context.getString(R.string.holiday_schedule_manual_approval);
                    } else if (timedOut) {
                        message = context.getString(R.string.holiday_action_still_processing);
                    } else {
                        message = context.getString(R.string.holiday_schedule_approved);
                    }
                    // Siempre como exito: la vacacion si se creo y la pantalla debe refrescarse.
                    getHolidayResponse(createHolidaySchedulePeriodsResponse(message), responseCode);
                });
    }

    private CoppelServicesCreateVacationRequest buildCreateVacationRequest(List<HolidayVacationDateData> vacationDates,
                                                                          HolidayRequestData requestData,
                                                                          boolean managerSchedule) {
        CoppelServicesCreateVacationRequest vacationRequest = new CoppelServicesCreateVacationRequest(
                managerSchedule ? requestData.getPersonId() : getFirstNonEmpty(requestData.getPersonId(), getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_HOLIDAYS_PERSON_ID)),
                managerSchedule ? requestData.getAssignmentId() : getFirstNonEmpty(requestData.getAssignmentId(), getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_HOLIDAYS_ASSIGNMENT_ID)),
                isNullOrEmpty(requestData.getAbsenceTypeId()) ? HOLIDAYS_ABSENCE_TYPE_ID : requestData.getAbsenceTypeId(),
                managerSchedule ? requestData.getLegalEntityId() : getFirstNonEmpty(requestData.getLegalEntityId(), getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_HOLIDAYS_LEGAL_ENTITY_ID)),
                vacationDates
        );

        if (managerSchedule) {
            vacationRequest.setManagerId(getHolidayManagerPersonId());
            // Gerente o suplente agendando a un colaborador: se marca como MANAGER para que la API la autoapruebe.
            // En suplencia managerId es el gerente suplido (aprueba en Oracle) y managerName es el suplente (quien autorizo).
            String holidayRole = getHolidayRoleValue();
            if (HOLIDAYS_ROLE_MANAGER.equals(holidayRole) || HOLIDAYS_ROLE_SUBSTITUTE.equals(holidayRole)) {
                vacationRequest.setManagerName(getHolidaySessionUserName());
                vacationRequest.setCreatedBy(HOLIDAYS_CREATED_BY_MANAGER);
            }
        }

        return vacationRequest;
    }

    private HolidayEditVacationRequest buildEditVacationRequest(HolidayRequestData requestData) {
        String personId = !isNullOrEmpty(requestData.getPersonId())
                ? requestData.getPersonId()
                : getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_HOLIDAYS_PERSON_ID);

        String comments = !isNullOrEmpty(requestData.getDes_comentario())
                ? requestData.getDes_comentario()
                : requestData.getDes_observaciones();

        return new HolidayEditVacationRequest(
                String.valueOf(requestData.getIdu_folio()),
                personId,
                comments,
                requestData.getVacationDates()
        );
    }

    private void getHolidayVacationTypes(HolidayRequestData requestData, String token, String url) {
        iServicesRetrofitMethods.getHolidayTypes(getHolidayTypesUrl(requestData), token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    if (response.body() == null) {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(new Exception("empty_body"));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                        return;
                    }
                    HolidaysBaseResponse holidaysBaseResponse = (HolidaysBaseResponse) servicesUtilities.parseToObjectClass(response.body().toString(), getHolidaysTypeResponse(requestData.getHolidaysType()));
                    if (holidaysBaseResponse != null && holidaysBaseResponse.getMeta() != null
                            && holidaysBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getHolidayResponse(holidaysBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private List<List<HolidayVacationDateData>> splitVacationDatesByConsecutiveDays(List<HolidayVacationDateData> vacationDates) {
        List<List<HolidayVacationDateData>> groupedVacationDates = new ArrayList<>();
        if (vacationDates == null || vacationDates.isEmpty()) {
            return groupedVacationDates;
        }

        List<HolidayVacationDateData> orderedVacationDates = new ArrayList<>(vacationDates);
        Collections.sort(orderedVacationDates, new Comparator<HolidayVacationDateData>() {
            @Override
            public int compare(HolidayVacationDateData first, HolidayVacationDateData second) {
                return first.getDate().compareTo(second.getDate());
            }
        });

        List<HolidayVacationDateData> currentGroup = new ArrayList<>();
        HolidayVacationDateData previousDate = null;
        for (HolidayVacationDateData vacationDate : orderedVacationDates) {
            if (previousDate == null
                    || areSameOrConsecutiveDates(previousDate.getDate(), vacationDate.getDate())) {
                currentGroup.add(vacationDate);
            } else {
                groupedVacationDates.add(currentGroup);
                currentGroup = new ArrayList<>();
                currentGroup.add(vacationDate);
            }
            previousDate = vacationDate;
        }

        if (!currentGroup.isEmpty()) {
            groupedVacationDates.add(currentGroup);
        }

        return groupedVacationDates;
    }

    private boolean areSameOrConsecutiveDates(String previousDate, String currentDate) {
        if (previousDate == null || currentDate == null) {
            return false;
        }
        if (previousDate.equals(currentDate)) {
            return true;
        }

        Calendar previousCalendar = getHolidayCalendar(previousDate);
        Calendar currentCalendar = getHolidayCalendar(currentDate);
        if (previousCalendar == null || currentCalendar == null) {
            return false;
        }

        previousCalendar.add(Calendar.DAY_OF_MONTH, 1);
        return previousCalendar.get(Calendar.YEAR) == currentCalendar.get(Calendar.YEAR)
                && previousCalendar.get(Calendar.DAY_OF_YEAR) == currentCalendar.get(Calendar.DAY_OF_YEAR);
    }

    private Calendar getHolidayCalendar(String date) {
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            simpleDateFormat.setLenient(false);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(simpleDateFormat.parse(date));
            return calendar;
        } catch (Exception e) {
            crashlytics.recordException(e);
            return null;
        }
    }

    private HolidaySendPeriodsResponse getHolidaySendPeriodsResponse(Response<JsonObject> response) {
        if (response.body() == null) {
            return null;
        }

        try {
            HolidaySendPeriodsResponse sendPeriodsResponse = (HolidaySendPeriodsResponse) servicesUtilities.parseToObjectClass(
                    response.body().toString(), HolidaySendPeriodsResponse.class);
            if (sendPeriodsResponse != null && sendPeriodsResponse.getMeta() != null) {
                return sendPeriodsResponse;
            }
        } catch (Exception ignored) {
        }

        if (response.isSuccessful()) {
            return createHolidaySendPeriodsResponse(1, "Solicitud enviada correctamente", "");
        }

        return createHolidaySendPeriodsResponse(0, getHolidaySendErrorMessage(response.body()), "");
    }

    private boolean isHolidaySendPeriodsSuccess(HolidaySendPeriodsResponse response) {
        return response != null
                && response.getData() != null
                && response.getData().getResponse() != null
                && !response.getData().getResponse().isEmpty()
                && response.getData().getResponse().get(0).getClv_estado() == 1;
    }

    private String getHolidaySendPeriodsMessage(HolidaySendPeriodsResponse response) {
        if (!isHolidaySendPeriodsSuccess(response)
                || isNullOrEmpty(response.getData().getResponse().get(0).getDes_mensaje())) {
            return "Solicitud enviada correctamente";
        }
        return response.getData().getResponse().get(0).getDes_mensaje();
    }

    private HolidaySchedulePeriodsResponse createHolidaySchedulePeriodsResponse(String message) {
        HolidaySchedulePeriodsResponse response = new HolidaySchedulePeriodsResponse();
        HolidaySchedulePeriodsResponse.Data data = response.new Data();
        HolidayResponse scheduleResponse = new HolidayResponse();
        HolidaysBaseResponse.Meta meta = new CoppelGeneralParameterResponse.Meta();

        scheduleResponse.setClv_estado(1);
        scheduleResponse.setDes_mensaje(message);
        data.setResponse(scheduleResponse);
        response.setData(data);
        meta.setStatus(ServicesConstants.SUCCESS);
        response.setMeta(meta);
        return response;
    }

    private HolidaySendPeriodsResponse createHolidaySendPeriodsResponse(int status, String message, String otherMessage) {
        HolidaySendPeriodsResponse response = new HolidaySendPeriodsResponse();
        CoppelGeneralParameterResponse.Meta meta = new CoppelGeneralParameterResponse.Meta();
        meta.setStatus(status == 1 ? ServicesConstants.SUCCESS : "ERROR");
        response.setMeta(meta);

        HolidaySendPeriodsResponse.Data data = response.new Data();
        HolidayResponse responseItem = new HolidayResponse();
        responseItem.setClv_estado(status);
        responseItem.setDes_mensaje(message);
        responseItem.setDes_otromensaje(otherMessage);

        List<HolidayResponse> responseList = new ArrayList<>();
        responseList.add(responseItem);
        data.setResponse(responseList);
        response.setData(data);
        return response;
    }

    private String getHolidaySendErrorMessage(JsonObject responseBody) {
        if (responseBody == null || !responseBody.has("error") || !responseBody.get("error").isJsonObject()) {
            return "Ocurrio un error al enviar la solicitud";
        }

        JsonObject error = responseBody.getAsJsonObject("error");
        if (error.has("description") && !error.get("description").isJsonNull()) {
            return error.get("description").getAsString();
        }
        if (error.has("message") && !error.get("message").isJsonNull()) {
            return error.get("message").getAsString();
        }
        return "Ocurrio un error al enviar la solicitud";
    }

    private String getHolidayPreferenceValue(String key) {
        String value = AppUtilities.getStringFromSharedPreferences(context, key);
        return value != null ? value.trim() : "";
    }

    private void getDetailHolidayPeriods(HolidayRequestData requestData, String token, String url) {
        iServicesRetrofitMethods.getHolidayDetails(getHolidayDetailsUrl(requestData.getIdu_folio()), token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    HolidaysBaseResponse expensesTravelBaseResponse = (HolidaysBaseResponse) servicesUtilities.parseToObjectClass(response.body().toString(), getHolidaysTypeResponse(requestData.getHolidaysType()));
                    if (expensesTravelBaseResponse == null || expensesTravelBaseResponse.getMeta() == null) {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                        return;
                    }
                    if (expensesTravelBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getHolidayResponse(expensesTravelBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private String getHolidayDetailsUrl(long absenceId) {
        return Uri.parse(HolidaysEndpoints.get(HolidaysEndpoints.DETAILS))
                .buildUpon()
                .appendQueryParameter("absenceId", String.valueOf(absenceId))
                .appendQueryParameter("personId", getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_HOLIDAYS_PERSON_ID))
                .build()
                .toString();
    }

    private void cancelHolidayPeriods(HolidayRequestData requestData, String token, String url) {
        List<HolidayPeriodFolio> periods = requestData.getPeriodsChangeStatus();
        if (periods == null || periods.isEmpty()) {
            iServiceListener.onError(servicesUtilities.getOnFailureResponse(
                    context,
                    new Throwable("Missing absenceId for holiday cancel request"),
                    ServicesRequestType.HOLIDAYS
            ));
            return;
        }

        sendHolidayCancelRequest(periods, 0, requestData, token);
    }

    private void sendHolidayCancelRequest(List<HolidayPeriodFolio> periods, int index, HolidayRequestData requestData, String token) {
        if (index >= periods.size()) {
            getHolidayResponse(createHolidayCancelResponse("Vacaciones canceladas correctamente"), 200);
            return;
        }

        HolidayPeriodFolio period = periods.get(index);
        HolidayVacationCancelRequest cancelRequest = new HolidayVacationCancelRequest(
                String.valueOf(period.getIdu_folio()),
                requestData.getDes_comentario() != null ? requestData.getDes_comentario() : "",
                getFirstNonEmpty(
                        requestData.getPersonId(),
                        getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_HOLIDAYS_PERSON_ID)
                )
        );

        iServicesRetrofitMethods.cancelHolidayPeriod(HolidaysEndpoints.get(HolidaysEndpoints.CANCEL), token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                cancelRequest).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    if (servicesGeneralValidations.verifySuccessCode(response.code())) {
                        sendHolidayCancelRequest(periods, index + 1, requestData, token);
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private HolidaysCancelResponse createHolidayCancelResponse(String message) {
        HolidaysCancelResponse response = new HolidaysCancelResponse();
        HolidaysCancelResponse.Data data = new HolidaysCancelResponse.Data();
        HolidaysCancelResponse.Response holidayResponse = new HolidaysCancelResponse.Response();
        HolidaysBaseResponse.Meta meta = new CoppelGeneralParameterResponse.Meta();

        holidayResponse.setClv_estado(1);
        holidayResponse.setDes_mensaje(message);

        List<HolidaysCancelResponse.Response> responses = new ArrayList<>();
        responses.add(holidayResponse);
        data.setResponse(new ArrayList<>(responses));

        meta.setStatus(ServicesConstants.SUCCESS);
        response.setData(data);
        response.setMeta(meta);
        return response;
    }

    private void getCenterHoliday(HolidayRequestData requestData, String token, String url) {
        String assignmentId = getHolidayManagerAssignmentId();
        String personId = getHolidayManagerPersonId();

        if (isNullOrEmpty(assignmentId) || isNullOrEmpty(personId)) {
            iServiceListener.onError(servicesUtilities.getOnFailureResponse(
                    context,
                    new Throwable("Missing assignmentId or personId for holiday departments request"),
                    ServicesRequestType.HOLIDAYS
            ));
            return;
        }

        String departmentsUrl = Uri.parse(HolidaysEndpoints.get(HolidaysEndpoints.DEPARTMENTS))
                .buildUpon()
                .appendQueryParameter("assignmentId", assignmentId)
                .appendQueryParameter("personId", personId)
                .build()
                .toString();

        iServicesRetrofitMethods.getCentersHoliday(departmentsUrl, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    if (response.body() == null) {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(new Exception("empty_body"));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                        return;
                    }
                    HolidaysBaseResponse expensesTravelBaseResponse = (HolidaysBaseResponse) servicesUtilities.parseToObjectClass(response.body().toString(), getHolidaysTypeResponse(requestData.getHolidaysType()));
                    if (expensesTravelBaseResponse != null && expensesTravelBaseResponse.getMeta() != null
                            && expensesTravelBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getHolidayResponse(expensesTravelBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private void getColaboratorsHoliday(HolidayRequestData requestData, String token, String url) {
        // GET /team/data: departmentId (o managerId) y, opcionales, month/year y query (nombre o número).
        // Con managerId va su assignmentId para que el bapi incluya las solicitudes escaladas al N+2 (RF27).
        Uri.Builder teamDataUrlBuilder = Uri.parse(HolidaysEndpoints.get(HolidaysEndpoints.TEAM_DATA))
                .buildUpon()
                .appendQueryParameter("offset", "0")
                .appendQueryParameter("limit", "500");
        if (requestData.getNum_centro() == -1) {
            teamDataUrlBuilder.appendQueryParameter("managerId", getHolidayManagerPersonId());
            if (requestData.isIncludeEscalated() && !isNullOrEmpty(getHolidayManagerAssignmentId())) {
                teamDataUrlBuilder.appendQueryParameter("assignmentId", getHolidayManagerAssignmentId());
            }
        } else {
            teamDataUrlBuilder.appendQueryParameter("departmentId", String.valueOf(requestData.getNum_centro()));
        }
        if (requestData.getNum_mes() > 0 && requestData.getNum_anio() > 0) {
            teamDataUrlBuilder.appendQueryParameter("month", String.format(Locale.US, "%02d", requestData.getNum_mes()))
                    .appendQueryParameter("year", String.valueOf(requestData.getNum_anio()));
        }
        if (!isNullOrEmpty(requestData.getNom_empleado())) {
            teamDataUrlBuilder.appendQueryParameter("query", requestData.getNom_empleado().trim());
        }
        String teamDataUrl = teamDataUrlBuilder.build().toString();

        iServicesRetrofitMethods.getColaboratosHoliday(teamDataUrl, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    HolidaysBaseResponse expensesTravelBaseResponse = (HolidaysBaseResponse) servicesUtilities.parseToObjectClass(withoutSessionUser(response.body()).toString(), getHolidaysTypeResponse(requestData.getHolidaysType()));
                    if (expensesTravelBaseResponse != null && expensesTravelBaseResponse.getMeta() != null
                            && expensesTravelBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getHolidayResponse(expensesTravelBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private void searchColaboratorsHoliday(HolidayRequestData requestData, String token, String url) {
        Uri.Builder teamDataSearchUrlBuilder = Uri.parse(HolidaysEndpoints.get(HolidaysEndpoints.WORKERS_SEARCH))
                .buildUpon()
                .appendQueryParameter("personId", getHolidayManagerPersonId())
                .appendQueryParameter("assignmentId", getHolidayManagerAssignmentId())
                .appendQueryParameter("displayName", requestData.getNom_empleado() != null ? requestData.getNom_empleado() : "");

        if (requestData.getNum_centro() != -1) {
            teamDataSearchUrlBuilder.appendQueryParameter("departmentId", String.valueOf(requestData.getNum_centro()));
        }

        String teamDataSearchUrl = teamDataSearchUrlBuilder.build().toString();

        iServicesRetrofitMethods.searchColaboratosHoliday(teamDataSearchUrl, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    HolidaysBaseResponse expensesTravelBaseResponse = (HolidaysBaseResponse) servicesUtilities.parseToObjectClass(withoutSessionUser(response.body()).toString(), getHolidaysTypeResponse(requestData.getHolidaysType()));
                    if (expensesTravelBaseResponse != null && expensesTravelBaseResponse.getMeta() != null
                            && expensesTravelBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getHolidayResponse(expensesTravelBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private void getColaboratorHolidayPhoto(HolidayRequestData requestData, String token) {
        String personId = requestData.getPersonId();
        String photoUrl = Uri.parse(HolidaysEndpoints.get(HolidaysEndpoints.EMPLOYEE_PHOTO))
                .buildUpon()
                .appendQueryParameter("personId", personId)
                .build()
                .toString();

        iServicesRetrofitMethods.getHolidayEmployeePhoto(photoUrl, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    if (response.body() != null) {
                        HolidaysBaseResponse holidaysBaseResponse = (HolidaysBaseResponse) servicesUtilities.parseToObjectClass(response.body().toString(), getHolidaysTypeResponse(requestData.getHolidaysType()));
                        if (holidaysBaseResponse != null
                                && holidaysBaseResponse.getMeta() != null
                                && ServicesConstants.SUCCESS.equals(holidaysBaseResponse.getMeta().getStatus())) {
                            getHolidayResponse(holidaysBaseResponse, response.code());
                            return;
                        }
                    }
                } catch (Exception ignored) {
                }

                dispatchHolidayEmployeePhotoResponse(personId, "");
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                dispatchHolidayEmployeePhotoResponse(personId, "");
            }
        });
    }

    private void getColaboratorHolidayIdentity(HolidayRequestData requestData, String token) {
        // Identidad del COLABORADOR consultado (no del usuario en sesion): se usa su numero de empleado.
        String employeeUrl = HolidaysEndpoints.get(HolidaysEndpoints.EMPLOYEE) + "/" + requestData.getNum_empleado();
        iServicesRetrofitMethods.getRolHolidays(employeeUrl, token,
                getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_FIREBASE_TOKEN),
                "ANDROID", false).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    HolidaysBaseResponse identityResponse = (HolidaysBaseResponse) servicesUtilities.parseToObjectClass(
                            response.body().toString(), HolidayRolCheckResponse.class);
                    if (identityResponse != null && identityResponse.getMeta() != null
                            && ServicesConstants.SUCCESS.equals(identityResponse.getMeta().getStatus())) {
                        getHolidayResponse(identityResponse, response.code());
                    } else {
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(employeeUrl);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(employeeUrl);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(
                        context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private void getColaboratorsPeriodsHoliday(HolidayRequestData requestData, String token) {
        if (isNullOrEmpty(requestData.getPersonId())
                || isNullOrEmpty(requestData.getAssignmentId())
                || isNullOrEmpty(requestData.getLegalEntityId())) {
            sendMissingCollaboratorIdentityError();
            return;
        }

        iServicesRetrofitMethods.getColaboratosPeriodsHoliday(getHolidaysColaboratorPeriodsUrl(requestData), token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    HolidaysBaseResponse expensesTravelBaseResponse = (HolidaysBaseResponse) servicesUtilities.parseToObjectClass(response.body().toString(), getHolidaysTypeResponse(requestData.getHolidaysType()));
                    if (expensesTravelBaseResponse != null && expensesTravelBaseResponse.getMeta() != null
                            && expensesTravelBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getHolidayResponse(expensesTravelBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private void sendMissingCollaboratorIdentityError() {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.HOLIDAYS);
        servicesError.setMessage(context.getString(R.string.error_generic_service));
        iServiceListener.onError(servicesError);
    }

    private void getValidationAditionaDays(HolidayRequestData requestData, String token, String url) {
        iServicesRetrofitMethods.validateAditionalDays(url, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                (CoppelServicesValidateAditionalDaysHolidaysRequest) builHolidayRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    HolidaysBaseResponse expensesTravelBaseResponse = (HolidaysBaseResponse) servicesUtilities.parseToObjectClass(response.body().toString(), getHolidaysTypeResponse(requestData.getHolidaysType()));
                    if (expensesTravelBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getHolidayResponse(expensesTravelBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private void getReasonsAditionaDays(HolidayRequestData requestData, String token, String url) {
        iServicesRetrofitMethods.getReasonsAditionalDays(HolidaysEndpoints.get(HolidaysEndpoints.REASONS), token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    HolidaysBaseResponse expensesTravelBaseResponse = (HolidaysBaseResponse) servicesUtilities.parseToObjectClass(response.body().toString(), getHolidaysTypeResponse(requestData.getHolidaysType()));
                    if (expensesTravelBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getHolidayResponse(expensesTravelBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }


    private void sendAditionalDays(HolidayRequestData requestData, String token, String url) {
        iServicesRetrofitMethods.addHolidayBalance(HolidaysEndpoints.get(HolidaysEndpoints.BALANCE_ADD), token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                buildHolidayBalanceAddRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    if (response.code() == 200) {
                        getHolidayResponse(createHolidaySendAditionalDaysResponse("Días adicionales agregados correctamente"), response.code());
                    } else {
                        if (response.code() == 409) {
                            // 409 en balance/add = funcionalidad apagada (4016): se oculta la opcion en memoria.
                            HolidayRoleUtils.setAdditionalDaysEnabled(false);
                        }
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private HolidayBalanceAddRequest buildHolidayBalanceAddRequest(HolidayRequestData requestData) {
        String personId = requestData.getPersonId();
        String personNumber = requestData.getPersonNumber();
        if (isNullOrEmpty(personNumber) && requestData.getNum_empleado() > 0) {
            personNumber = String.valueOf(requestData.getNum_empleado());
        }

        String assignmentNumber = requestData.getAssignmentNumber();
        if (isNullOrEmpty(assignmentNumber) && !isNullOrEmpty(personNumber)) {
            assignmentNumber = "E" + personNumber;
        }

        String otherReason = requestData.getIdu_motivo() == 4
                ? requestData.getDes_otromotivo()
                : null;

        return new HolidayBalanceAddRequest(
                personId,
                personNumber,
                assignmentNumber,
                HOLIDAYS_ADDITIONAL_DAYS_PLAN_NAME,
                String.valueOf(requestData.getNum_adicionales()),
                getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR),
                requestData.getIdu_motivo(),
                requestData.getDes_motivo(),
                otherReason
        );
    }

    private HolidaySendAditionalDaysResponse createHolidaySendAditionalDaysResponse(String message) {
        HolidaySendAditionalDaysResponse response = new HolidaySendAditionalDaysResponse();
        HolidaySendAditionalDaysResponse.Data data = response.new Data();
        HolidaySendAditionalDaysResponse.Response holidayResponse = response.new Response();
        HolidaysBaseResponse.Meta meta = new CoppelGeneralParameterResponse.Meta();

        holidayResponse.setClv_estado(1);
        holidayResponse.setDes_mensaje(message);
        data.setResponse(holidayResponse);
        response.setData(data);

        meta.setStatus(ServicesConstants.SUCCESS);
        response.setMeta(meta);
        return response;
    }


    private void getPeriodsOtherColaboratorsDays(HolidayRequestData requestData, String token, String url) {
        if (requestData.getIdu_folio() > 0) {
            getPeriodsOtherColaboratorsDaysDetail(requestData, token);
            return;
        }

        getColaboratorsPeriodsHoliday(requestData, token);
    }

    private void getPeriodsOtherColaboratorsDaysDetail(HolidayRequestData requestData, String token) {
        if (isNullOrEmpty(requestData.getPersonId()) || isNullOrEmpty(requestData.getAssignmentId())
                || isNullOrEmpty(requestData.getLegalEntityId())) {
            sendMissingCollaboratorIdentityError();
            return;
        }
        iServicesRetrofitMethods.getHolidayDetails(getManagerHolidayDetailsUrl(requestData), token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    HolidaysPeriodsResponse calendarResponse = createCalendarDaysProposedResponse(response.body(), requestData);
                    if (calendarResponse != null && calendarResponse.getMeta() != null
                            && ServicesConstants.SUCCESS.equals(calendarResponse.getMeta().getStatus())) {
                        getHolidayResponse(calendarResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private String getManagerHolidayDetailsUrl(HolidayRequestData requestData) {
        String personId = requestData.getPersonId();
        String assignmentId = requestData.getAssignmentId();
        String legalEntityId = requestData.getLegalEntityId();

        return Uri.parse(HolidaysEndpoints.get(HolidaysEndpoints.DETAILS))
                .buildUpon()
                .appendQueryParameter("absenceId", String.valueOf(requestData.getIdu_folio()))
                .appendQueryParameter("personId", personId)
                .appendQueryParameter("assignmentId", assignmentId)
                .appendQueryParameter("role", HOLIDAYS_ROLE_MANAGER)
                .appendQueryParameter("managerId", getHolidayManagerPersonId())
                .appendQueryParameter("legalEntityId", legalEntityId)
                .build()
                .toString();
    }

    private HolidaysPeriodsResponse createCalendarDaysProposedResponse(JsonObject responseBody, HolidayRequestData requestData) {
        if (responseBody == null || !responseBody.has("meta")) {
            return null;
        }

        HolidaysPeriodsResponse normalizedResponse = new HolidaysPeriodsResponse();
        HolidaysPeriodsResponse.Data data = new HolidaysPeriodsResponse.Data();
        HolidaysPeriodsResponse.Response holidaysResponse = new HolidaysPeriodsResponse.Response();
        HolidaysBaseResponse.Meta meta = new CoppelGeneralParameterResponse.Meta();

        JsonObject metaObject = responseBody.getAsJsonObject("meta");
        meta.setStatus(getJsonString(metaObject, "status"));

        if (!ServicesConstants.SUCCESS.equals(meta.getStatus())) {
            normalizedResponse.setMeta(meta);
            return normalizedResponse;
        }

        JsonObject dataObject = responseBody.has("data") && responseBody.get("data").isJsonObject()
                ? responseBody.getAsJsonObject("data") : null;
        JsonElement responseElement = dataObject != null ? dataObject.get("response") : null;
        holidaysResponse.setClv_mensaje(0);
        holidaysResponse.setDes_mensaje("");

        if (responseElement != null && responseElement.isJsonObject()) {
            JsonObject responseObject = responseElement.getAsJsonObject();
            holidaysResponse.setClv_mensaje(getJsonInt(responseObject, "clv_mensaje", 0));
            holidaysResponse.setNum_diasporautorizar(getJsonDouble(responseObject, "num_diasporautorizar", 0.0));
            holidaysResponse.setNum_diasvacaciones(getJsonDouble(responseObject, "num_diasvacaciones", 0.0));
            holidaysResponse.setNum_adicionales(getJsonDouble(responseObject, "num_adicionales", 0.0));
            holidaysResponse.setNum_diasautorizados(getJsonDouble(responseObject, "num_diasautorizados", 0.0));
            holidaysResponse.setNum_decision(getJsonDouble(responseObject, "num_decision", 0.0));
            holidaysResponse.setNum_adicionalesagregadas(getJsonDouble(responseObject, "num_adicionalesagregadas", 0.0));

            String desMensaje = getJsonStringOrNull(responseObject, "des_mensaje");
            if (desMensaje != null) {
                holidaysResponse.setDes_mensaje(desMensaje);
            }
            String desMarca = getJsonStringOrNull(responseObject, "des_marca");
            if (desMarca != null) {
                holidaysResponse.setDes_marca(desMarca);
            }
            String desConfig = getJsonStringOrNull(responseObject, "des_config");
            if (desConfig != null) {
                holidaysResponse.setDes_config(desConfig);
            }
            String desNota = getJsonStringOrNull(responseObject, "des_nota");
            if (desNota != null) {
                holidaysResponse.setDes_nota(desNota);
            }

            List<HolidayPeriod> detalle = extractHolidayPeriodsFromArray(getJsonElement(responseObject, "detalle"), requestData);
            List<HolidayPeriod> empalmes = extractHolidayPeriodsFromArray(getJsonElement(responseObject, "empalmes"), requestData);
            List<HolidayPeriod> periods = new ArrayList<>(detalle);
            if (periods.isEmpty()) {
                periods.addAll(empalmes);
            }

            holidaysResponse.setDetalle(new ArrayList<>(detalle));
            holidaysResponse.setEmpalmes(new ArrayList<>(empalmes));
            holidaysResponse.setPeriodos(new ArrayList<>(periods));
        } else {
            List<HolidayPeriod> periods = extractHolidayPeriodsFromDetailResponse(responseElement, requestData);
            holidaysResponse.setPeriodos(new ArrayList<>(periods));
        }

        data.setResponse(holidaysResponse);
        normalizedResponse.setData(data);
        normalizedResponse.setMeta(meta);
        return normalizedResponse;
    }

    private List<HolidayPeriod> extractHolidayPeriodsFromArray(JsonElement periodsElement, HolidayRequestData requestData) {
        List<HolidayPeriod> periods = new ArrayList<>();
        if (periodsElement == null || periodsElement.isJsonNull() || !periodsElement.isJsonArray()) {
            return periods;
        }

        JsonArray periodsArray = periodsElement.getAsJsonArray();
        for (JsonElement element : periodsArray) {
            if (element != null && element.isJsonObject()) {
                HolidayPeriod holidayPeriod = mapHolidayPeriodFromDetail(element.getAsJsonObject(), requestData);
                if (holidayPeriod != null) {
                    periods.add(holidayPeriod);
                }
            }
        }

        return periods;
    }

    private List<HolidayPeriod> extractHolidayPeriodsFromDetailResponse(JsonElement responseElement, HolidayRequestData requestData) {
        List<HolidayPeriod> periods = new ArrayList<>();
        if (responseElement == null || responseElement.isJsonNull()) {
            return periods;
        }

        if (responseElement.isJsonArray()) {
            JsonArray responseArray = responseElement.getAsJsonArray();
            for (JsonElement element : responseArray) {
                if (element != null && element.isJsonObject()) {
                    HolidayPeriod holidayPeriod = mapHolidayPeriodFromDetail(element.getAsJsonObject(), requestData);
                    if (holidayPeriod != null) {
                        periods.add(holidayPeriod);
                    }
                }
            }
            return periods;
        }

        if (!responseElement.isJsonObject()) {
            return periods;
        }

        JsonObject responseObject = responseElement.getAsJsonObject();
        if (responseObject.has("periodos") && responseObject.get("periodos").isJsonArray()) {
            JsonArray responseArray = responseObject.getAsJsonArray("periodos");
            for (JsonElement element : responseArray) {
                if (element != null && element.isJsonObject()) {
                    HolidayPeriod holidayPeriod = mapHolidayPeriodFromDetail(element.getAsJsonObject(), requestData);
                    if (holidayPeriod != null) {
                        periods.add(holidayPeriod);
                    }
                }
            }
            return periods;
        }

        if (responseObject.has("dates") && responseObject.get("dates").isJsonArray()) {
            JsonArray datesArray = responseObject.getAsJsonArray("dates");
            for (JsonElement dateElement : datesArray) {
                if (dateElement != null && dateElement.isJsonObject()) {
                    HolidayPeriod holidayPeriod = mapHolidayDateDetail(dateElement.getAsJsonObject(), responseObject, requestData);
                    if (holidayPeriod != null) {
                        periods.add(holidayPeriod);
                    }
                }
            }
            return periods;
        }

        HolidayPeriod singlePeriod = mapHolidayPeriodFromDetail(responseObject, requestData);
        if (singlePeriod != null) {
            periods.add(singlePeriod);
        }
        return periods;
    }

    private HolidayPeriod mapHolidayPeriodFromDetail(JsonObject periodObject, HolidayRequestData requestData) {
        if (periodObject == null) {
            return null;
        }

        HolidayPeriod holidayPeriod = new HolidayPeriod();
        holidayPeriod.setFec_ini(getJsonString(periodObject, "fec_ini"));
        holidayPeriod.setFec_fin(getJsonString(periodObject, "fec_fin"));
        holidayPeriod.setNum_dias(resolveHolidayDaysValue(periodObject));
        holidayPeriod.setIdu_estatus(getJsonInt(periodObject, "idu_estatus", 0));
        holidayPeriod.setNom_estatus(getFirstNonEmpty(getJsonString(periodObject, "nom_estatus"), getJsonString(periodObject, "des_estatus")));
        holidayPeriod.setColor(getJsonString(periodObject, "color"));
        holidayPeriod.setColorletra(getFirstNonEmpty(getJsonString(periodObject, "colorletra"), getJsonString(periodObject, "colorLetra")));
        holidayPeriod.setIdu_marca(getJsonInt(periodObject, "idu_marca", 0));
        holidayPeriod.setColor_marca(getJsonString(periodObject, "color_marca"));
        holidayPeriod.setDes_comentario(getJsonString(periodObject, "des_comentario"));
        holidayPeriod.setIdu_folio(getJsonLong(periodObject, "idu_folio", requestData.getIdu_folio()));
        String profileValue = getJsonString(periodObject, "fotoperfil");
        String periodPersonId = getJsonString(periodObject, "personId");
        if (isHolidayPersonIdValue(profileValue) && isNullOrEmpty(periodPersonId)) {
            periodPersonId = profileValue;
        }
        holidayPeriod.setPersonId(getFirstNonEmpty(periodPersonId, requestData.getPersonId()));
        holidayPeriod.setFotoperfil(isHolidayPersonIdValue(profileValue) ? "" : profileValue);
        holidayPeriod.setAssignmentId(getFirstNonEmpty(getJsonString(periodObject, "assignmentId"), requestData.getAssignmentId()));
        holidayPeriod.setLegalEntityId(getFirstNonEmpty(getJsonString(periodObject, "legalEntityId"), requestData.getLegalEntityId()));
        holidayPeriod.setNum_empleado(getFirstNonEmpty(getJsonString(periodObject, "num_empleado"), getJsonString(periodObject, "workerNumber")));
        holidayPeriod.setNom_empleado(getFirstNonEmpty(getJsonString(periodObject, "nom_empleado"), getJsonString(periodObject, "displayName")));
        holidayPeriod.setHalfDayDates(getHalfDayDatesFromDetail(periodObject));
        holidayPeriod.setAbsenceDates(getAbsenceDatesFromDetail(periodObject));
        return holidayPeriod;
    }

    /** Lee el arreglo "days" del detalle y regresa todas las fechas reales del periodo. */
    private List<String> getAbsenceDatesFromDetail(JsonObject periodObject) {
        List<String> absenceDates = new ArrayList<>();
        if (periodObject == null || !periodObject.has("days") || !periodObject.get("days").isJsonArray()) {
            return absenceDates;
        }
        for (JsonElement dayElement : periodObject.getAsJsonArray("days")) {
            if (dayElement == null || !dayElement.isJsonObject()) {
                continue;
            }
            String date = getJsonString(dayElement.getAsJsonObject(), "AbsenceDate");
            if (!isNullOrEmpty(date) && !absenceDates.contains(date.trim())) {
                absenceDates.add(date.trim());
            }
        }
        return absenceDates;
    }

    /** Lee el arreglo "days" del detalle y regresa las fechas con duracion menor a un dia. */
    private List<String> getHalfDayDatesFromDetail(JsonObject periodObject) {
        List<String> halfDayDates = new ArrayList<>();
        if (periodObject == null || !periodObject.has("days") || !periodObject.get("days").isJsonArray()) {
            return halfDayDates;
        }
        for (JsonElement dayElement : periodObject.getAsJsonArray("days")) {
            if (dayElement == null || !dayElement.isJsonObject()) {
                continue;
            }
            JsonObject dayObject = dayElement.getAsJsonObject();
            String date = getJsonString(dayObject, "AbsenceDate");
            if (isNullOrEmpty(date) || !dayObject.has("Duration") || dayObject.get("Duration").isJsonNull()) {
                continue;
            }
            try {
                if (dayObject.get("Duration").getAsDouble() < 1) {
                    halfDayDates.add(date.trim());
                }
            } catch (Exception ignored) {
                // Duracion no numerica: se trata como dia completo.
            }
        }
        return halfDayDates;
    }

    private HolidayPeriod mapHolidayDateDetail(JsonObject dateObject, JsonObject responseObject, HolidayRequestData requestData) {
        if (dateObject == null) {
            return null;
        }

        String date = getJsonString(dateObject, "date");
        if (date.isEmpty()) {
            return null;
        }

        HolidayPeriod holidayPeriod = new HolidayPeriod();
        holidayPeriod.setFec_ini(date);
        holidayPeriod.setFec_fin(date);
        holidayPeriod.setNum_dias(resolveHolidayDaysValue(dateObject));
        holidayPeriod.setIdu_estatus(getJsonInt(responseObject, "idu_estatus", 0));
        holidayPeriod.setNom_estatus(getFirstNonEmpty(getJsonString(responseObject, "nom_estatus"), getJsonString(responseObject, "des_estatus")));
        holidayPeriod.setColor(getJsonString(responseObject, "color"));
        holidayPeriod.setColorletra(getFirstNonEmpty(getJsonString(responseObject, "colorletra"), getJsonString(responseObject, "colorLetra")));
        holidayPeriod.setIdu_marca(getJsonInt(responseObject, "idu_marca", 0));
        holidayPeriod.setColor_marca(getJsonString(responseObject, "color_marca"));
        holidayPeriod.setDes_comentario(getJsonString(responseObject, "des_comentario"));
        holidayPeriod.setIdu_folio(getJsonLong(responseObject, "idu_folio", requestData.getIdu_folio()));
        holidayPeriod.setPersonId(requestData.getPersonId());
        holidayPeriod.setAssignmentId(requestData.getAssignmentId());
        holidayPeriod.setLegalEntityId(requestData.getLegalEntityId());
        return holidayPeriod;
    }

    private String resolveHolidayDaysValue(JsonObject periodObject) {
        String numDias = getJsonString(periodObject, "num_dias");
        if (!numDias.isEmpty()) {
            return numDias;
        }

        if (periodObject.has("duration") && !periodObject.get("duration").isJsonNull()) {
            try {
                double duration = periodObject.get("duration").getAsDouble();
                return duration % 1 == 0 ? String.valueOf((int) duration) : String.valueOf(duration);
            } catch (Exception ignored) {
            }
        }

        return "";
    }

    private String getJsonString(JsonObject jsonObject, String key) {
        if (jsonObject == null || key == null || !jsonObject.has(key) || jsonObject.get(key).isJsonNull()) {
            return "";
        }

        try {
            return jsonObject.get(key).getAsString();
        } catch (Exception ignored) {
            return "";
        }
    }

    /** Valor del campo como texto, o null si no viene o viene en null (mismo criterio que antes: no se asigna). */
    private String getJsonStringOrNull(JsonObject jsonObject, String key) {
        if (jsonObject == null || key == null || !jsonObject.has(key) || jsonObject.get(key).isJsonNull()) {
            return null;
        }
        return jsonObject.get(key).getAsString();
    }

    /** Elemento del campo, o null si el objeto o el campo no existen (equivale a jsonObject.get(key)). */
    private JsonElement getJsonElement(JsonObject jsonObject, String key) {
        if (jsonObject == null || key == null) {
            return null;
        }
        return jsonObject.get(key);
    }

    private int getJsonInt(JsonObject jsonObject, String key, int defaultValue) {
        if (jsonObject == null || key == null || !jsonObject.has(key) || jsonObject.get(key).isJsonNull()) {
            return defaultValue;
        }

        try {
            return jsonObject.get(key).getAsInt();
        } catch (Exception ignored) {
            return defaultValue;
        }
    }

    private long getJsonLong(JsonObject jsonObject, String key, long defaultValue) {
        if (jsonObject == null || key == null || !jsonObject.has(key) || jsonObject.get(key).isJsonNull()) {
            return defaultValue;
        }

        try {
            return jsonObject.get(key).getAsLong();
        } catch (Exception ignored) {
            return defaultValue;
        }
    }

    private double getJsonDouble(JsonObject jsonObject, String key, double defaultValue) {
        if (jsonObject == null || key == null || !jsonObject.has(key) || jsonObject.get(key).isJsonNull()) {
            return defaultValue;
        }

        try {
            return jsonObject.get(key).getAsDouble();
        } catch (Exception ignored) {
            return defaultValue;
        }
    }

    private String getFirstNonEmpty(String firstValue, String secondValue) {
        if (firstValue != null && !firstValue.trim().isEmpty()) {
            return firstValue;
        }
        return secondValue != null ? secondValue : "";
    }

    private boolean isHolidayPersonIdValue(String value) {
        if (isNullOrEmpty(value)) {
            return false;
        }

        for (int index = 0; index < value.length(); index++) {
            if (!Character.isDigit(value.charAt(index))) {
                return false;
            }
        }
        return true;
    }


    private void scheduleHolidaysPeriods(HolidayRequestData requestData, String token) {
        if (isNullOrEmpty(requestData.getPersonId()) || isNullOrEmpty(requestData.getAssignmentId())
                || isNullOrEmpty(requestData.getLegalEntityId())) {
            sendMissingCollaboratorIdentityError();
            return;
        }
        List<HolidayVacationDateData> vacationDates = requestData.getVacationDates();
        if (vacationDates == null || vacationDates.isEmpty()) {
            vacationDates = buildVacationDatesFromPeriods(requestData.getPeriodos());
        }

        List<List<HolidayVacationDateData>> groupedVacationDates = splitVacationDatesByConsecutiveDays(vacationDates);
        if (groupedVacationDates.isEmpty()) {
            ServicesError servicesError = new ServicesError();
            servicesError.setType(ServicesRequestType.HOLIDAYS);
            servicesError.setMessage(context.getString(R.string.error_generic_service));
            iServiceListener.onError(servicesError);
            return;
        }

        sendHolidayPeriodsGroupedRequest(groupedVacationDates, 0, token, requestData, true, new ArrayList<>(), new boolean[]{false});
    }

    private List<HolidayVacationDateData> buildVacationDatesFromPeriods(List<HolidayPeriodData> periods) {
        List<HolidayVacationDateData> vacationDates = new ArrayList<>();
        if (periods == null) {
            return vacationDates;
        }

        for (HolidayPeriodData period : periods) {
            Calendar startDate = getHolidayPeriodCalendar(period.getFec_ini());
            Calendar endDate = getHolidayPeriodCalendar(period.getFec_fin());
            if (startDate == null || endDate == null || startDate.after(endDate)) {
                continue;
            }

            boolean halfDay = period.getNum_dias() == 0.5 && isSameHolidayDate(startDate, endDate);
            Calendar currentDate = (Calendar) startDate.clone();
            while (!currentDate.after(endDate)) {
                vacationDates.add(new HolidayVacationDateData(
                        String.format(Locale.US, "%04d-%02d-%02d",
                                currentDate.get(Calendar.YEAR),
                                currentDate.get(Calendar.MONTH) + 1,
                                currentDate.get(Calendar.DAY_OF_MONTH)),
                        halfDay ? 0.5 : 1.0,
                        halfDay ? "v" : "c",
                        halfDay ? "Vespertino" : "Completo"
                ));
                currentDate.add(Calendar.DAY_OF_MONTH, 1);
            }
        }

        return vacationDates;
    }

    private Calendar getHolidayPeriodCalendar(String date) {
        if (isNullOrEmpty(date)) {
            return null;
        }

        String datePattern = date.contains("-") ? "yyyy-MM-dd" : "yyyyMMdd";
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(datePattern, Locale.US);
            simpleDateFormat.setLenient(false);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(simpleDateFormat.parse(date.trim()));
            return calendar;
        } catch (Exception e) {
            crashlytics.recordException(e);
            return null;
        }
    }

    private boolean isSameHolidayDate(Calendar firstDate, Calendar secondDate) {
        return firstDate.get(Calendar.YEAR) == secondDate.get(Calendar.YEAR)
                && firstDate.get(Calendar.DAY_OF_YEAR) == secondDate.get(Calendar.DAY_OF_YEAR);
    }


    private void getCalendarHolidays(HolidayRequestData requestData, String token, String url) {
        String calendarUrl = buildHolidayCalendarUrl(requestData);
        iServicesRetrofitMethods.getCalendarHolidays(calendarUrl, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55").enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    HolidaysBaseResponse expensesTravelBaseResponse = createNormalizedHolidayCalendarResponse(withoutSessionUser(response.body()));
                    if (expensesTravelBaseResponse != null
                            && expensesTravelBaseResponse.getMeta() != null
                            && ServicesConstants.SUCCESS.equals(expensesTravelBaseResponse.getMeta().getStatus())) {
                        getHolidayResponse(expensesTravelBaseResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    /**
     * RF27: nadie ve ni aprueba sus propias vacaciones desde las pantallas de gerente/suplente
     * (igual que en la Web). Quita del equipo (data.response[]) al usuario en sesión.
     */
    private JsonObject withoutSessionUser(JsonObject responseBody) {
        if (responseBody == null) {
            return null;
        }
        // Se trabaja sobre una copia: el body de Retrofit no se modifica ni se reutiliza.
        JsonObject result = responseBody.deepCopy();
        String ownPersonId = getHolidayPreferenceValue(AppConstants.SHARED_PREFERENCES_HOLIDAYS_PERSON_ID);
        if (isNullOrEmpty(ownPersonId) || !result.has("data") || !result.get("data").isJsonObject()) {
            return result;
        }
        JsonObject dataObject = result.getAsJsonObject("data");
        if (!dataObject.has("response") || !dataObject.get("response").isJsonArray()) {
            return result;
        }
        JsonArray team = new JsonArray();
        for (JsonElement member : dataObject.getAsJsonArray("response")) {
            boolean isSessionUser = member != null && member.isJsonObject()
                    && member.getAsJsonObject().has("personId")
                    && !member.getAsJsonObject().get("personId").isJsonNull()
                    && ownPersonId.trim().equals(member.getAsJsonObject().get("personId").getAsString().trim());
            if (!isSessionUser) {
                team.add(member);
            }
        }
        dataObject.add("response", team);
        return result;
    }

    /**
     * Excepcion para Crashlytics sin el body de la respuesta: el body trae datos personales del
     * equipo (nombres, personId, fotos) y no debe salir del dispositivo (CWE-359).
     */
    private static Exception invalidHolidayResponse(Response<?> response) {
        // Sin path: algunas rutas llevan el numero de empleado. El endpoint ya va en crashlytics.log.
        return new Exception("holidays_invalid_response code=" + response.code());
    }

    private HolidaysBaseResponse createNormalizedHolidayCalendarResponse(JsonObject responseBody) {
        if (responseBody == null) {
            return null;
        }

        JsonObject dataObject = responseBody.has("data") && responseBody.get("data").isJsonObject()
                ? responseBody.getAsJsonObject("data") : null;
        JsonElement responseElement = dataObject != null ? dataObject.get("response") : null;

        if (responseElement != null && responseElement.isJsonArray()) {
            return createHolidayCalendarEmployeesResponse(responseBody, responseElement.getAsJsonArray());
        }

        return (HolidaysBaseResponse) servicesUtilities.parseToObjectClass(responseBody.toString(), getHolidaysTypeResponse(HolidaysType.GET_CALENDAR_HOLIDAY));
    }

    private HolidaysCalendarPeriodsResponse createHolidayCalendarEmployeesResponse(JsonObject responseBody, JsonArray employeesArray) {
        HolidaysCalendarPeriodsResponse normalizedResponse = new HolidaysCalendarPeriodsResponse();
        HolidaysCalendarPeriodsResponse.Data data = new HolidaysCalendarPeriodsResponse.Data();
        HolidaysCalendarPeriodsResponse.Response calendarResponse = new HolidaysCalendarPeriodsResponse.Response();
        HolidaysBaseResponse.Meta meta = new CoppelGeneralParameterResponse.Meta();

        JsonObject metaObject = responseBody.has("meta") && responseBody.get("meta").isJsonObject()
                ? responseBody.getAsJsonObject("meta") : null;
        meta.setStatus(getJsonString(metaObject, "status"));

        calendarResponse.setClv_mensaje(0);
        calendarResponse.setDes_mensaje("");
        calendarResponse.setPeriodos(new ArrayList<>());
        calendarResponse.setEmpleados(new ArrayList<>(parseHolidayCalendarEmployees(employeesArray)));

        data.setResponse(calendarResponse);
        normalizedResponse.setData(data);
        normalizedResponse.setMeta(meta);
        return normalizedResponse;
    }

    private List<ColaboratorHoliday> parseHolidayCalendarEmployees(JsonArray employeesArray) {
        List<ColaboratorHoliday> employees = new ArrayList<>();
        if (employeesArray == null) {
            return employees;
        }

        Gson gson = new Gson();
        for (JsonElement employeeElement : employeesArray) {
            if (employeeElement == null || !employeeElement.isJsonObject()) {
                continue;
            }

            JsonObject employeeJson = employeeElement.getAsJsonObject();
            ColaboratorHoliday employee = gson.fromJson(employeeJson, ColaboratorHoliday.class);
            if (employee == null) {
                continue;
            }

            if ((employee.getNom_estatus() == null || employee.getNom_estatus().isEmpty())
                    && employeeJson.has("nomEstatus")
                    && !employeeJson.get("nomEstatus").isJsonNull()) {
                employee.setNom_estatus(employeeJson.get("nomEstatus").getAsString());
            }

            if ((employee.getColorletra() == null || employee.getColorletra().isEmpty())
                    && employeeJson.has("colorLetra")
                    && !employeeJson.get("colorLetra").isJsonNull()) {
                employee.setColorletra(employeeJson.get("colorLetra").getAsString());
            }

            employee.setHasSplice(employeeJson.has("colorEmpalmado")
                    && !employeeJson.get("colorEmpalmado").isJsonNull()
                    && !employeeJson.get("colorEmpalmado").getAsString().trim().isEmpty());

            employees.add(employee);
        }

        return employees;
    }

    private String buildHolidayCalendarUrl(HolidayRequestData requestData) {
        Uri.Builder builder = Uri.parse(HolidaysEndpoints.get(HolidaysEndpoints.TEAM_DATA))
                .buildUpon()
                .appendQueryParameter("month", String.format(Locale.US, "%02d", requestData.getNum_mes()))
                .appendQueryParameter("year", String.valueOf(requestData.getNum_anio()));

        if (requestData.isInitialCalendarLoad() || requestData.getNum_centro() == -1) {
            builder.appendQueryParameter("managerId", getHolidayManagerPersonId());
        } else {
            builder.appendQueryParameter("departmentId", String.valueOf(requestData.getNum_centro()));
        }

        if (requestData.getNom_empleado() != null && !requestData.getNom_empleado().trim().isEmpty()) {
            builder.appendQueryParameter("query", requestData.getNom_empleado().trim());
        }

        return builder.build().toString();
    }

    private void cancelHolidays(HolidayRequestData requestData, String token, String url) {
        updateHolidayAction(requestData, token, HOLIDAYS_ACTION_REJECT);
    }

    private void authorizeHolidays(HolidayRequestData requestData, String token, String url) {
        updateHolidayAction(requestData, token, HOLIDAYS_ACTION_APPROVE);
    }

    private void updateHolidayAction(HolidayRequestData requestData, String token, String action) {
        if (isNullOrEmpty(requestData.getPersonId()) || isNullOrEmpty(getHolidayManagerPersonId())) {
            sendMissingCollaboratorIdentityError();
            return;
        }
        List<HolidayPeriodFolio> periods = requestData.getPeriodsChangeStatus();
        if (periods == null || periods.isEmpty()) {
            ServicesError servicesError = new ServicesError();
            servicesError.setType(ServicesRequestType.HOLIDAYS);
            servicesError.setMessage(context.getString(R.string.error_generic_service));
            iServiceListener.onError(servicesError);
            return;
        }

        sendHolidayActionRequest(periods, 0, token, action, requestData, new ArrayList<>());
    }

    private void sendHolidayActionRequest(final List<HolidayPeriodFolio> periods, final int currentIndex, final String token, final String action, final HolidayRequestData requestData, final List<String> jobIds) {
        // Comentario capturado por el jefe/suplente (justificación del rechazo), igual que en la Web
        String comments = !isNullOrEmpty(requestData.getDes_comentario())
                ? requestData.getDes_comentario().trim()
                : (requestData.getDes_observaciones() != null ? requestData.getDes_observaciones().trim() : "");
        HolidayVacationActionRequest actionRequest = new HolidayVacationActionRequest(
                String.valueOf(periods.get(currentIndex).getIdu_folio()),
                getHolidayManagerPersonId(),
                action,
                requestData.getPersonId(),
                comments
        );
        // Usuario en sesion (gerente o suplente): queda registrado quien autorizo/rechazo realmente.
        String sessionUserName = getHolidaySessionUserName();
        if (!isNullOrEmpty(sessionUserName)) {
            actionRequest.setAutorizo(sessionUserName);
        }

        iServicesRetrofitMethods.updateVacationAction(HolidaysEndpoints.get(HolidaysEndpoints.ACTION), token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                actionRequest).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    if (response.code() == 200) {
                        String jobId = getVacationActionJobId(response.body());
                        if (jobId != null) {
                            jobIds.add(jobId);
                        }
                        if (currentIndex < periods.size() - 1) {
                            sendHolidayActionRequest(periods, currentIndex + 1, token, action, requestData, jobIds);
                            return;
                        }

                        // La API responde de inmediato (fire & forget) y Oracle aplica el cambio en segundo plano.
                        // Se espera a que cada job termine para que al refrescar ya se vea el estatus final.
                        final long startedAt = SystemClock.elapsedRealtime();
                        waitForVacationActionJobs(jobIds, 0, token, startedAt, new ArrayList<>(),
                                (failedMessages, timedOut) -> {
                                    finishVacationAction(action, failedMessages, timedOut);
                                    if (timedOut && failedMessages.isEmpty()) {
                                        continueVacationJobsInBackground(jobIds, token, startedAt);
                                    }
                                });
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                        crashlytics.recordException(invalidHolidayResponse(response));
                        sendGenericError(ServicesRequestType.HOLIDAYS, response);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private static final long HOLIDAY_ACTION_POLL_INTERVAL_MS = 3000;
    // Espera visible (loader): despues de 15 s se libera la pantalla con el aviso "en proceso".
    private static final long HOLIDAY_ACTION_POLL_TIMEOUT_MS = 15000;
    // El SAPI reintenta performAction hasta 8 veces cada 6s (+5s de propagacion del token): ~55s en el peor caso.
    // Se sigue revisando en segundo plano hasta 3 min para refrescar la pantalla cuando Oracle termine.
    private static final long HOLIDAY_ACTION_BACKGROUND_TIMEOUT_MS = 180000;
    private static final String HOLIDAY_JOB_PROCESSING = "PROCESSING";
    private static final String HOLIDAY_JOB_FAILED = "FAILED";

    private String getVacationActionJobId(JsonObject body) {
        try {
            JsonObject data = body.getAsJsonObject("data");
            JsonObject actionResponse = data.has("response") ? data.getAsJsonObject("response") : data;
            JsonElement jobId = actionResponse.get("jobId");
            return jobId != null && !jobId.isJsonNull() && !jobId.getAsString().trim().isEmpty() ? jobId.getAsString().trim() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Consulta GET /vacations/action/status/{jobId} de cada job hasta que deja de estar en PROCESSING
     * (SUCCESS = el estatus ya se reflejo en Oracle; FAILED = Oracle rechazo la accion) o se agota el tiempo.
     */
    private interface OnVacationJobsFinished {
        void onFinished(List<String> failedMessages, boolean timedOut);
    }

    private void waitForVacationActionJobs(final List<String> jobIds, final int index, final String token,
                                           final long startedAt, final List<String> failedMessages,
                                           final OnVacationJobsFinished onFinished) {
        waitForVacationActionJobs(jobIds, index, token, startedAt, HOLIDAY_ACTION_POLL_TIMEOUT_MS, failedMessages, onFinished);
    }

    private void waitForVacationActionJobs(final List<String> jobIds, final int index, final String token,
                                           final long startedAt, final long timeoutMs, final List<String> failedMessages,
                                           final OnVacationJobsFinished onFinished) {
        if (index >= jobIds.size()) {
            onFinished.onFinished(failedMessages, false);
            return;
        }
        if (SystemClock.elapsedRealtime() - startedAt > timeoutMs) {
            onFinished.onFinished(failedMessages, true);
            return;
        }

        String url = HolidaysEndpoints.get(HolidaysEndpoints.ACTION) + "/status/" + jobIds.get(index);
        iServicesRetrofitMethods.getVacationActionStatus(url, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55")
                .enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        String status = HOLIDAY_JOB_PROCESSING;
                        String message = null;
                        try {
                            if (response.code() == 200 && response.body() != null) {
                                JsonObject data = response.body().getAsJsonObject("data");
                                status = data.get("status").getAsString();
                                message = data.has("message") && !data.get("message").isJsonNull() ? data.get("message").getAsString() : null;
                            } else if (response.code() == 404) {
                                status = "NOT_FOUND"; // job expirado o no registrado: no hay nada que esperar
                            }
                        } catch (Exception ignored) {
                            status = HOLIDAY_JOB_PROCESSING;
                        }

                        if (HOLIDAY_JOB_PROCESSING.equalsIgnoreCase(status)) {
                            new Handler(Looper.getMainLooper()).postDelayed(() ->
                                    waitForVacationActionJobs(jobIds, index, token, startedAt, timeoutMs, failedMessages, onFinished), HOLIDAY_ACTION_POLL_INTERVAL_MS);
                            return;
                        }
                        if (HOLIDAY_JOB_FAILED.equalsIgnoreCase(status)) {
                            failedMessages.add(isNullOrEmpty(message) ? context.getString(R.string.error_generic_service) : message);
                        }
                        waitForVacationActionJobs(jobIds, index + 1, token, startedAt, timeoutMs, failedMessages, onFinished);
                    }

                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        // Error de red puntual: se reintenta hasta agotar el tiempo maximo.
                        new Handler(Looper.getMainLooper()).postDelayed(() ->
                                waitForVacationActionJobs(jobIds, index, token, startedAt, timeoutMs, failedMessages, onFinished), HOLIDAY_ACTION_POLL_INTERVAL_MS);
                    }
                });
    }

    /**
     * La espera visible se agoto pero Oracle sigue procesando: se continua revisando sin loader y,
     * cuando termina (o se agota el tiempo en segundo plano), se avisa a las pantallas abiertas
     * para que se recarguen solas (HolidayActionEvents).
     */
    private void continueVacationJobsInBackground(List<String> jobIds, String token, long startedAt) {
        waitForVacationActionJobs(jobIds, 0, token, startedAt, HOLIDAY_ACTION_BACKGROUND_TIMEOUT_MS, new ArrayList<>(),
                (failedMessages, timedOut) -> HolidayActionEvents.notifyCompleted());
    }

    private void finishVacationAction(String action, List<String> failedMessages, boolean timedOut) {
        if (!failedMessages.isEmpty()) {
            ServicesError servicesError = new ServicesError();
            servicesError.setType(ServicesRequestType.HOLIDAYS);
            servicesError.setMessage(failedMessages.get(0));
            iServiceListener.onError(servicesError);
            return;
        }
        String message = timedOut
                ? context.getString(R.string.holiday_action_still_processing)
                : getHolidayActionSuccessMessage(action);
        getHolidayResponse(createHolidayChangeStatusResponse(message), 200);
    }

    private HolidayChangeStatusResponse createHolidayChangeStatusResponse(String message) {
        HolidayChangeStatusResponse response = new HolidayChangeStatusResponse();
        HolidayChangeStatusResponse.Data data = response.new Data();
        HolidayChangeStatusResponse.Response holidayResponse = response.new Response();
        HolidaysBaseResponse.Meta meta = new CoppelGeneralParameterResponse.Meta();

        holidayResponse.setClv_estado(1);
        holidayResponse.setDes_mensaje(message);
        data.setResponse(holidayResponse);
        response.setData(data);

        meta.setStatus(ServicesConstants.SUCCESS);
        response.setMeta(meta);
        return response;
    }

    private String getHolidayActionSuccessMessage(String action) {
        if (HOLIDAYS_ACTION_REJECT.equals(action)) {
            return "Vacaciones rechazadas correctamente";
        }
        return "Vacaciones autorizadas correctamente";
    }

    private String getHolidayEditSuccessMessage() {
        return "Vacaciones actualizadas correctamente";
    }

    private void dispatchHolidayEmployeePhotoResponse(String personId, String photo) {
        HolidayEmployeePhotoResponse photoResponse = createHolidayEmployeePhotoResponse(personId, photo);
        ServicesResponse<HolidaysBaseResponse> servicesResponse = new ServicesResponse<>();
        servicesResponse.setResponse(photoResponse);
        servicesResponse.setType(ServicesRequestType.HOLIDAYS);
        iServiceListener.onResponse(servicesResponse);
    }

    private HolidayEmployeePhotoResponse createHolidayEmployeePhotoResponse(String personId, String photo) {
        HolidayEmployeePhotoResponse response = new HolidayEmployeePhotoResponse();
        HolidayEmployeePhotoResponse.Data data = response.new Data();
        HolidayEmployeePhotoResponse.Response holidayResponse = response.new Response();
        HolidaysBaseResponse.Meta meta = new CoppelGeneralParameterResponse.Meta();

        holidayResponse.setPersonId(personId);
        holidayResponse.setPhoto(photo);
        data.setResponse(holidayResponse);
        response.setData(data);

        meta.setStatus(ServicesConstants.SUCCESS);
        response.setMeta(meta);
        return response;
    }

    private void editHolidays(HolidayRequestData requestData, String token, String url) {
        iServicesRetrofitMethods.editHolidays(HolidaysEndpoints.get(HolidaysEndpoints.CREATE), token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                buildEditVacationRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    if (response.code() == 200) {
                        getHolidayResponse(createHolidayChangeStatusResponse(getHolidayEditSuccessMessage()), response.code());
                        return;
                    }
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(invalidHolidayResponse(response));
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.HOLIDAYS, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }

    private void getHolidayBonus(HolidayRequestData requestData, String token) {
        String urlHolidayBonus = (ServicesConstants.GET_ENDPOINT_HOLIDAY_BONUS == null || ServicesConstants.GET_ENDPOINT_HOLIDAY_BONUS.isEmpty()) ? ServicesConstants.GET_HOLIDAY_BONUS_LOCAL : ServicesConstants.GET_ENDPOINT_HOLIDAY_BONUS;
        iServicesRetrofitMethods.getHolidayBonus(urlHolidayBonus, token, "2024-09-30T17:38:35.244Z", "-99.985171", "20.270460", "fs9999c7q86c33cdfd5f55",
                (HolidayBonusRequestData) builHolidayRequest(requestData)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                handleHolidayResponse(response, requestData);
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_HOLIDAYS);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.HOLIDAYS));
            }
        });
    }


    public void getHolidayResponse(HolidaysBaseResponse response, int code) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.HOLIDAYS);
        if (servicesGeneralValidations.verifySuccessCode(code)) {
            getHolidaysSuccess(response);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_profile), servicesError));
        }
    }


    public void getHolidaysSuccess(HolidaysBaseResponse response) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.HOLIDAYS);

        if (response != null) {

            HolidaysBaseResponse holidaysBaseResponse = response;
            if (holidaysBaseResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                ServicesResponse<HolidaysBaseResponse> servicesResponse = new ServicesResponse<>();
                servicesResponse.setResponse(holidaysBaseResponse);
                servicesResponse.setType(ServicesRequestType.HOLIDAYS);
                iServiceListener.onResponse(servicesResponse);
            } else {
                ;//TODO Definir mensaje de error
                servicesError.setMessage(CoppelApp.getContext().getString(R.string.error_generic_service));
                iServiceListener.onError(servicesError);
            }

        } else {
            servicesError.setMessage(CoppelApp.getContext().getString(R.string.error_generic_service));//TODO Definir mensaje de error
            iServiceListener.onError(servicesError);
        }
    }


    public Class getHolidaysTypeResponse(HolidaysType holidaysType) {
        Class clazz = null;
        switch (holidaysType) {
            case CONSULTA_ROL:
                clazz = HolidayRolCheckResponse.class;
                break;

            case CONSULTA_VACACIONES:
                clazz = HolidaysPeriodsResponse.class;
                break;

            case GET_HOLIDAY_TYPES:
                clazz = HolidayVacationTypesResponse.class;
                break;

            case SEND_HOLIDAY_REQUEST:
                clazz = HolidaySendPeriodsResponse.class;
                break;

            case GET_PERIOD_DETAIL:
                clazz = HolidayGetDetailPeriodResponse.class;
                break;

            case CANCEL_HOLIDAYS:
                clazz = HolidaysCancelResponse.class;
                break;

            case GET_CENTERS:
                clazz = CentersHolidayResponse.class;
                break;

            case GET_COLABORATOR_PHOTO:
                clazz = HolidayEmployeePhotoResponse.class;
                break;

            case GET_COLABORATOR_IDENTITY:
                clazz = HolidayRolCheckResponse.class;
                break;

            case GET_COLABORATORS:
            case SEARCH_COLABORATORS:
                clazz = HolidaysColaboratorsResponse.class;
                break;

            case GET_PERIODS_COLABORATORS:
                clazz = HolidaysPeriodsResponse.class;
                break;

            case VALIDATION_ADITIONAL_DAYS:
                clazz = HolidaysValidationAditionalDaysResponse.class;
                break;

            case GET_REASON_ADITIONAL_DAYS:
                clazz = HolidaysReasonsAditionalDaysResponse.class;
                break;

            case SEND_ADITIONAL_DAYS:
                clazz = HolidaySendAditionalDaysResponse.class;
                break;

            case GET_CALENDAR_DAYS_PROPOSED:
                clazz = HolidaysPeriodsResponse.class;
                break;


            case SCHEDULE_GTE_HOLIDAY_REQUEST:
                clazz = HolidaySchedulePeriodsResponse.class;
                break;

            case GET_CALENDAR_HOLIDAY:
                clazz = HolidaysCalendarPeriodsResponse.class;
                break;

            case CANCEL_GTE_HOLIDAY:
                clazz = HolidayChangeStatusResponse.class;
                break;

            case AUTHORIZE_HOLIDAY:
                clazz = HolidayChangeStatusResponse.class;
                break;

            case EDIT_PERIOD_HOLIDAY:
                clazz = HolidayChangeStatusResponse.class;
                break;
            case HOLIDAY_BONUS:
                clazz = HolidayBonusResponse.class;
                break;
            case HOLIDAY_BONUS_PERIOD:
                clazz = HolidayBonusPeriodResponse.class;
                break;
            case HOLIDAY_BONUS_EDITH_PERIOD:
                clazz = HolidayBonusEditPeriodResponse.class;
                break;
        }

        return clazz;
    }

    public CoppelServicesBaseHolidaysRequest builHolidayRequest(HolidayRequestData holidaysRequestData) {
        CoppelServicesBaseHolidaysRequest coppelServicesBaseHolidaysRequest = null;

        int requestOption = holidaysRequestData.getOpcion();

        switch (holidaysRequestData.getHolidaysType()) {

            case CONSULTA_ROL:
                coppelServicesBaseHolidaysRequest = new CoppelServicesGetRolHolidaysRequest(holidaysRequestData.getNum_empleado(), requestOption);
                break;

            case CONSULTA_VACACIONES:
                coppelServicesBaseHolidaysRequest = new CoppelServicesGetHolidaysRequest(holidaysRequestData.getNum_empleado(), requestOption);
                break;

            case SEND_HOLIDAY_REQUEST:
                coppelServicesBaseHolidaysRequest = new CoppelServicesSendPeriodsHolidaysRequest(holidaysRequestData.getNum_empleado(), holidaysRequestData.getOpcion(),
                        holidaysRequestData.getNum_gerente(), holidaysRequestData.getNum_suplente(), holidaysRequestData.getPeriodos());
                break;

            case GET_PERIOD_DETAIL:
                coppelServicesBaseHolidaysRequest = new CoppelServicesGetDetailPeriodHolidaysRequest(holidaysRequestData.getNum_empleado(),
                        holidaysRequestData.getOpcion(), holidaysRequestData.getIdu_folio());
                break;


            case CANCEL_HOLIDAYS:
                coppelServicesBaseHolidaysRequest = new CoppelServicesCancelPeriodsHolidaysRequest(holidaysRequestData.getNum_empleado(), holidaysRequestData.getOpcion(),
                        holidaysRequestData.getNum_gerente(), holidaysRequestData.getNum_suplente(), holidaysRequestData.getPeriodsChangeStatus());
                break;

            case GET_CENTERS:
                coppelServicesBaseHolidaysRequest = new CoppelServicesGetCentersHolidaysRequest(holidaysRequestData.getOpcion(), holidaysRequestData.getNum_gerente());
                break;

            case GET_COLABORATORS:
                coppelServicesBaseHolidaysRequest = new CoppelServicesGetColaboratorsHolidaysRequest(holidaysRequestData.getOpcion(), holidaysRequestData.getNum_gerente());
                ((CoppelServicesGetColaboratorsHolidaysRequest) coppelServicesBaseHolidaysRequest).setNum_centro(holidaysRequestData.getNum_centro());
                ((CoppelServicesGetColaboratorsHolidaysRequest) coppelServicesBaseHolidaysRequest).setNom_empleado(holidaysRequestData.getNom_empleado());
                ((CoppelServicesGetColaboratorsHolidaysRequest) coppelServicesBaseHolidaysRequest).setClv_estatus(holidaysRequestData.getClv_estatus());
                break;

            case GET_PERIODS_COLABORATORS:

                coppelServicesBaseHolidaysRequest = new CoppelServicesGetColaboratorsPeriodsHolidaysRequest(holidaysRequestData.getNum_empleado(), holidaysRequestData.getOpcion(), holidaysRequestData.getNum_gerente());
                break;


            case VALIDATION_ADITIONAL_DAYS:
                coppelServicesBaseHolidaysRequest = new CoppelServicesValidateAditionalDaysHolidaysRequest(holidaysRequestData.getNum_empleado(), requestOption);
                break;

            case GET_REASON_ADITIONAL_DAYS:
                coppelServicesBaseHolidaysRequest = new CoppelServicesReasonAditionalDaysHolidaysRequest(requestOption);
                break;

            case SEND_ADITIONAL_DAYS:
                coppelServicesBaseHolidaysRequest = new CoppelServicesSendAditionalDaysHolidaysRequest(holidaysRequestData.getNum_empleado(), holidaysRequestData.getOpcion(),
                        holidaysRequestData.getNum_gerente(), holidaysRequestData.getNum_adicionales(), holidaysRequestData.getIdu_motivo(), holidaysRequestData.getDes_otromotivo());
                break;
            case GET_CALENDAR_DAYS_PROPOSED:
                coppelServicesBaseHolidaysRequest = new CoppelServicesGetPeriodsHolidaysColaboratorsRequest(holidaysRequestData.getOpcion(), holidaysRequestData.getNum_gerente(),
                        holidaysRequestData.getNum_empconsulta(), holidaysRequestData.getFec_ini(), holidaysRequestData.getFec_fin());

                if (holidaysRequestData.getOpcion() == 18) {
                    ((CoppelServicesGetPeriodsHolidaysColaboratorsRequest) coppelServicesBaseHolidaysRequest).setTipo_consulta(holidaysRequestData.getTipo_consulta());
                    ((CoppelServicesGetPeriodsHolidaysColaboratorsRequest) coppelServicesBaseHolidaysRequest).setNum_mes(holidaysRequestData.getNum_mes());
                    ((CoppelServicesGetPeriodsHolidaysColaboratorsRequest) coppelServicesBaseHolidaysRequest).setNum_anio(holidaysRequestData.getNum_anio());
                }

                break;
            case GET_CALENDAR_HOLIDAY:
                coppelServicesBaseHolidaysRequest = new CoppelServicesCalendarHolidaysRequest(holidaysRequestData.getNum_empleado(), holidaysRequestData.getOpcion(),
                        holidaysRequestData.getNum_gerente(), holidaysRequestData.getNum_mes(), holidaysRequestData.getNum_anio(), holidaysRequestData.getNum_centro());

                ((CoppelServicesCalendarHolidaysRequest) coppelServicesBaseHolidaysRequest).setNom_empleado(holidaysRequestData.getNom_empleado());
                break;

            case CANCEL_GTE_HOLIDAY:

                coppelServicesBaseHolidaysRequest = new CoppelServicesChangeStatusHolidaysRequest(holidaysRequestData.getNum_empleado(), holidaysRequestData.getOpcion(),
                        holidaysRequestData.getNum_gerente(), holidaysRequestData.getDes_comentario(), holidaysRequestData.getPeriodsChangeStatus());
                break;

            case AUTHORIZE_HOLIDAY:

                coppelServicesBaseHolidaysRequest = new CoppelServicesChangeStatusHolidaysRequest(holidaysRequestData.getNum_empleado(), holidaysRequestData.getOpcion(),
                        holidaysRequestData.getIdu_autorizo(), holidaysRequestData.getNum_gerente(), holidaysRequestData.getDes_comentario(), holidaysRequestData.getPeriodsChangeStatus());
                break;


            case HOLIDAY_BONUS:
            case HOLIDAY_BONUS_PERIOD:
                coppelServicesBaseHolidaysRequest = new HolidayBonusRequestData(holidaysRequestData.getNum_empleado(), holidaysRequestData.getOpcion());
                break;
            case HOLIDAY_BONUS_EDITH_PERIOD:
                //coppelServicesBaseHolidaysRequest = new HolidayBonusRequestData(holidaysRequestData.getNum_empleado(), holidaysRequestData.getOpcion(), String.valueOf(holidaysRequestData.getNum_empconsulta()));
                coppelServicesBaseHolidaysRequest = new HolidayBonusRequestData(holidaysRequestData.getNum_empleado(), holidaysRequestData.getOpcion(), holidaysRequestData.getFec_ini());
                break;

        }

        String re = JsonManager.madeJsonFromObject(coppelServicesBaseHolidaysRequest).toString();
        return coppelServicesBaseHolidaysRequest;
    }


    /* *******************************************************************************************************************************************************
     ***********************************************          Collage          ************************************************************************
     *********************************************************************************************************************************************************/
    public void getCollage(String num_empleado, int option, String token) {
        this.token = token;

        getCollageUrl(num_empleado, option, token);

    }


    private void getCollageUrl(String num_empleado, int option, String token) {
        iServicesRetrofitMethods.getCollageURL(ServicesConstants.GET_ENDPOINT_COLLAGES, token,
                (CoppelServicesCollageUrlRequest) builCollageRequest(num_empleado, option)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    CollageResponse collageResponse = (CollageResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), CollageResponse.class);
                    if (collageResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getCollageResponse(collageResponse, response.code());
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_COLLAGES);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(ServicesRequestType.COLLAGE, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_COLLAGES);
                    crashlytics.recordException(e);
                    sendGenericError(ServicesRequestType.COLLAGE, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_COLLAGES);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }

    public void getCollageResponse(CollageResponse response, int code) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.COLLAGE);
        if (servicesGeneralValidations.verifySuccessCode(code)) {
            getCollageSuccess(response);
        } else {
            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, code, context.getString(R.string.error_profile), servicesError));
        }
    }


    public void getCollageSuccess(CollageResponse response) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.COLLAGE);

        if (response != null) {

            if (response.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                ServicesResponse<CollageResponse> servicesResponse = new ServicesResponse<>();
                servicesResponse.setResponse(response);
                servicesResponse.setType(ServicesRequestType.COLLAGE);
                iServiceListener.onResponse(servicesResponse);
            } else {
                //TODO Definir mensaje de error
                servicesError.setMessage(CoppelApp.getContext().getString(R.string.error_generic_service));
                iServiceListener.onError(servicesError);
            }

        } else {
            servicesError.setMessage(CoppelApp.getContext().getString(R.string.error_generic_service));//TODO Definir mensaje de error
            iServiceListener.onError(servicesError);
        }
    }


    public CoppelServicesBaseCollageRequest builCollageRequest(String num_empleado, int option) {
        CoppelServicesBaseCollageRequest coppelServicesBaseCollageRequest = null;
        coppelServicesBaseCollageRequest = new CoppelServicesCollageUrlRequest(num_empleado, option);
        String re = JsonManager.madeJsonFromObject(coppelServicesBaseCollageRequest).toString();
        return coppelServicesBaseCollageRequest;
    }




    /* *******************************************************************************************************************************************************
     ***********************************************          General Methods          ************************************************************************
     *********************************************************************************************************************************************************/

    /* ServiceListener */
    public void setOnServiceListener(IServiceListener iServiceListener) {
        this.iServiceListener = iServiceListener;
    }

    /* Generic Error Service */
    public void sendGenericError(int type, @NonNull Response<JsonObject> response, boolean... params) {
        boolean executeInBackground = false;
        if (params != null && params.length > 0) {
            executeInBackground = params[0];
        }

        ServicesError servicesError = new ServicesError();
        servicesError.setExecuteInBackground(executeInBackground);
        servicesError.setType(type);

        String holidayMessage = type == ServicesRequestType.HOLIDAYS ? getHolidayApiErrorMessage(response) : "";

        try {
            GeneralErrorResponse generalErrorResponse = (GeneralErrorResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), GeneralErrorResponse.class);
            int errorCode = generalErrorResponse.getData().getResponse().getErrorCode();
            servicesError.setMessage(errorCode != -6 && !holidayMessage.isEmpty() ? holidayMessage :
                    sendMessageFromCode(errorCode, generalErrorResponse.getData().getResponse().getUserMessage()));
            servicesError.setType(sendTypeTokenResponse(generalErrorResponse.getData().getResponse().getErrorCode(), type));
            iServiceListener.onError(servicesError);
        } catch (Exception e) {
            crashlytics.log("public void sendGenericError");
            crashlytics.recordException(e);
            servicesError.setMessage(!holidayMessage.isEmpty() ? holidayMessage : context.getString(R.string.error_generic_service));
            iServiceListener.onError(servicesError);
        }
    }

    private String getHolidayApiErrorMessage(Response<JsonObject> response) {
        try {
            JsonElement responseElement = response.body();
            if (responseElement == null && response.errorBody() != null) {
                String errorBody = response.errorBody().string();
                if (!isNullOrEmpty(errorBody)) {
                    responseElement = new JsonParser().parse(errorBody);
                }
            }
            return HolidayApiErrorParser.extractMessage(responseElement);
        } catch (Exception e) {
            crashlytics.recordException(e);
            return "";
        }
    }

    /* Parse code response service to message*/
    public String sendMessageFromCode(int errorCode, String userMessage) {
        String message = "";
        if (errorCode == -10 || errorCode == -11 || errorCode == -33 || errorCode == -99) {
            message = userMessage;
        } else {
            message = context.getString(R.string.error_generic_service);
        }

        if (errorCode == -6) {
            message = context.getString(R.string.error_invalid_token);
        }

        return message;
    }

    /* Parse code response service to validate token*/
    public int sendTypeTokenResponse(int errorCode, int type) {
        if (errorCode == -6) {
            return type = ServicesRequestType.INVALID_TOKEN;
        } else {
            return type;
        }
    }

    public void validateCode(ValidateCodeRequest validateCodeRequest) {
        //String url = "https://qa-apisp.coppel.com:9000/rhconecta/api/v2/qrcode";
        String url = ServicesConstants.GET_ENDPOINT_QR;
        iServicesRetrofitMethods.validateCode(url, validateCodeRequest).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    QrCodeResponse validateCodeResponse = (QrCodeResponse) servicesUtilities.parseToObjectClass(
                            response.body().getAsJsonObject("data").getAsJsonObject("response").toString(),
                            QrCodeResponse.class
                    );

                    if (validateCodeResponse.getEstado() != 0) {
                        if (validateCodeResponse.getEstado() == 1) {
                            authCode(validateCodeRequest, validateCodeResponse);
                        } else {
                            qrCodeResponseHandler(validateCodeResponse, 1, 1);
                        }
                    } else {
                        qrCodeResponseHandler(null, 2, 1);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_QR);
                    crashlytics.recordException(e);
                    qrCodeResponseHandler(null, 2, 1);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_QR);
                crashlytics.recordException(new Exception(t.getMessage()));
                qrCodeResponseHandler(null, 2, 1);
            }
        });
    }

    public void authCode(ValidateCodeRequest validateCodeRequest, QrCodeResponse validateCodeResponse) {
        //String url = "https://qa-apisp.coppel.com:9000/rhconecta/api/v2/qrcode";
        String url = ServicesConstants.GET_ENDPOINT_QR;
        AuthCodeRequest authCodeRequest = new AuthCodeRequest();
        authCodeRequest.setOpcion(2);
        authCodeRequest.setQrcode(validateCodeRequest.getQrcode());
        authCodeRequest.setStatus(validateCodeResponse.getEstado());
        authCodeRequest.setEmailemp(validateCodeRequest.getEmailemp());
        authCodeRequest.setDeviceid(validateCodeRequest.getDeviceid());

        iServicesRetrofitMethods.authCode(url, authCodeRequest).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {

                    QrCodeResponse authCodeResponse = (QrCodeResponse) servicesUtilities.parseToObjectClass(
                            response.body().getAsJsonObject("data").getAsJsonObject("response").toString(),
                            QrCodeResponse.class
                    );

                    if (authCodeResponse.getEstado() != 0) {
                        qrCodeResponseHandler(authCodeResponse, 1, 1);
                    } else {
                        qrCodeResponseHandler(null, 2, 1);
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_QR);
                    crashlytics.recordException(e);
                    qrCodeResponseHandler(null, 2, 1);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_QR);
                crashlytics.recordException(new Exception(t.getMessage()));
                qrCodeResponseHandler(null, 2, 1);
            }
        });
    }

    public void qrCodeResponseHandler(QrCodeResponse res, int option, int type) {
        switch (option) {
            case 1:
                ServicesResponse<QrCodeResponse> servicesResponse = new ServicesResponse<>();
                servicesResponse.setResponse(res);
                servicesResponse.setType(type);
                iServiceListener.onResponse(servicesResponse);
                break;
            case 2:
                ServicesError servicesError = new ServicesError();
                servicesError.setType(type);
                iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, 1, "Ocurrió un error con la conexión", servicesError));
                break;
        }
    }

    public void validateDeviceId(ValidateDeviceIdRequest validateDeviceIdRequest) {
        //String url = "https://qa-apisp.coppel.com:9000/rhconecta/api/v2/qrcode";
        String url = ServicesConstants.GET_ENDPOINT_QR;

        iServicesRetrofitMethods.validateDeviceId(url, validateDeviceIdRequest).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {

                    QrCodeResponse validateDeviceIdResponse = (QrCodeResponse) servicesUtilities.parseToObjectClass(
                            response.body().getAsJsonObject("data").getAsJsonObject("response").toString(),
                            QrCodeResponse.class
                    );

                    if (validateDeviceIdResponse.getEstado() != 0) {
                        qrCodeResponseHandler(validateDeviceIdResponse, 1, 2);
                    } else {
                        if (!validateDeviceIdResponse.getMensaje().equals("")) {
                            qrCodeResponseHandler(validateDeviceIdResponse, 1, 2);
                        } else {
                            qrCodeResponseHandler(null, 2, 2);
                        }
                    }
                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_QR);
                    crashlytics.recordException(e);
                    qrCodeResponseHandler(null, 2, 2);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_QR);
                crashlytics.recordException(new Exception(t.getMessage()));
                qrCodeResponseHandler(null, 2, 2);
            }
        });
    }


    /**
     * @param endPointCoppel RemoteFirebase url to get any external url
     * @param num_empleado
     * @param option         Key used in the service to classify the request,
     *                       is also used in front to classify the response
     * @param token
     */
    public void getExternalUrl(String endPointCoppel, String num_empleado, int option, String token) {
        this.token = token;
        iServicesRetrofitMethods.getExternalURL(
                endPointCoppel,
                token,
                new ExternalUrlRequest(num_empleado, option)
        ).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    ExternalUrlResponse externalUrlResponse = (ExternalUrlResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), ExternalUrlResponse.class);
                    if (externalUrlResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        getExternalUrlResponse(externalUrlResponse, response.code(), option);
                    } else {
                        sendGenericError(option, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(endPointCoppel);
                    crashlytics.recordException(e);
                    sendGenericError(option, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(endPointCoppel);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, option));
            }
        });
    }

    public void getExternalUrlResponse(ExternalUrlResponse response, int code, int option) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(ServicesRequestType.COLLAGE);
        if (servicesGeneralValidations.verifySuccessCode(code)) {
            getExternalUrlSuccess(response, option);
        } else {
            iServiceListener.onError(
                    servicesUtilities.getErrorByStatusCode(
                            context, code, context.getString(R.string.error_generic_service), servicesError
                    )
            );
        }
    }


    public void getExternalUrlSuccess(ExternalUrlResponse response, int option) {
        ServicesError servicesError = new ServicesError();
        servicesError.setType(option);

        if (response != null) {

            if (response.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                ServicesResponse<ExternalUrlResponse> servicesResponse = new ServicesResponse<>();
                servicesResponse.setResponse(response);
                servicesResponse.setType(option);
                iServiceListener.onResponse(servicesResponse);
            } else {


                servicesError.setMessage(CoppelApp.getContext().getString(R.string.error_generic_service));
                iServiceListener.onError(servicesError);
            }

        } else {
            servicesError.setMessage(CoppelApp.getContext().getString(R.string.error_generic_service));
            iServiceListener.onError(servicesError);
        }
    }

    public void getBenefitCode(BenefitCodeRequest benefitCodeRequest, String token) {
        this.token = token;
        int type = ServicesRequestType.BENEFIT_CODE;
        Callback<JsonObject> callback = new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    BenefitCodeResponse benefitCodeResponse = (BenefitCodeResponse) servicesUtilities.parseToObjectClass(
                            response.body().getAsJsonObject("data").getAsJsonObject("response").getAsJsonArray("res").get(0).toString(),
                            BenefitCodeResponse.class
                    );

                    if (benefitCodeResponse.getDes_codigo() != null) {
                        ServicesResponse<BenefitCodeResponse> servicesResponse = new ServicesResponse<>();
                        servicesResponse.setResponse(benefitCodeResponse);
                        servicesResponse.setType(type);
                        iServiceListener.onResponse(servicesResponse);
                    } else {
                        crashlytics.log(ServicesConstants.GET_BENEFITS_DISCOUNT_CODE);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(type, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_BENEFITS_DISCOUNT_CODE);
                    crashlytics.recordException(e);
                    sendGenericError(type, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_BENEFITS_DISCOUNT_CODE);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, type));
            }
        };

        if (ServicesConstants.GET_BENEFITS_DISCOUNT_CODE != null && !ServicesConstants.GET_BENEFITS_DISCOUNT_CODE.isEmpty()) {
            // v2: GET /business/discount-code?employeeId=&companyId=
            String urlV2 = ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_BENEFITS_DISCOUNT_CODE
                    + "?employeeId=" + (benefitCodeRequest.getNumEmpleado() != null ? benefitCodeRequest.getNumEmpleado() : "")
                    + "&companyId=" + (benefitCodeRequest.getIdempresa() != null ? benefitCodeRequest.getIdempresa() : "");
            iServicesRetrofitMethods.getBenefitsDiscountCode(urlV2, token, ServicesConstants.getVersionBenefitsLive(), "2024-11-21T17:38:35.244Z", "-107.3878548565145", "24.71091049381455", "fs9999c7q86c33cdfd5f55").enqueue(callback);
        } else {
            // v1 legacy: POST /beneficios/consulta
            iServicesRetrofitMethods.getBenefitCode(ServicesConstants.GET_BENEFITS_LOCAL, token, "2024-11-21T17:38:35.244Z", "-107.3878548565145", "24.71091049381455", "fs9999c7q86c33cdfd5f55", benefitCodeRequest).enqueue(callback);
        }
    }

    public void getInfoCompany(BenefitCodeRequest infoCompanyRequest, String token) {
        this.token = token;
        int type = ServicesRequestType.BENEFIT_COMPANY;
        boolean hasV2 = ServicesConstants.GET_BENEFITS_COMPANY_DETAIL != null && !ServicesConstants.GET_BENEFITS_COMPANY_DETAIL.isEmpty();
        String responseArrayKey = hasV2 ? "CompanyDetail" : "res";
        Callback<JsonObject> callback = new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    InfoCompanyResponse infoCompanyResponse = (InfoCompanyResponse) servicesUtilities.parseToObjectClass(
                            response.body().getAsJsonObject("data").getAsJsonObject("response").getAsJsonArray(responseArrayKey).get(0).toString(),
                            InfoCompanyResponse.class
                    );

                    if (infoCompanyResponse.getEmpresa() != null) {
                        ServicesResponse<InfoCompanyResponse> servicesResponse = new ServicesResponse<>();
                        servicesResponse.setResponse(infoCompanyResponse);
                        servicesResponse.setType(type);
                        iServiceListener.onResponse(servicesResponse);
                    } else {
                        crashlytics.log(ServicesConstants.GET_BENEFITS_COMPANY_DETAIL);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(type, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_BENEFITS_COMPANY_DETAIL);
                    crashlytics.recordException(e);
                    sendGenericError(type, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_BENEFITS_COMPANY_DETAIL);
                crashlytics.recordException(new Exception(t.getMessage()));
                //t.printStackTrace();
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, type));
            }
        };

        if (hasV2) {
            // v2: GET /business/company-detail/{companyId}
            String urlV2 = (ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_BENEFITS_COMPANY_DETAIL)
                    .replace("{companyId}", infoCompanyRequest.getIdempresa() != null ? infoCompanyRequest.getIdempresa() : "");
            iServicesRetrofitMethods.getBenefitsCompanyDetail(urlV2, token, ServicesConstants.getVersionBenefitsLive(), "2024-11-21T17:38:35.244Z", "-107.3878548565145", "24.71091049381455", "fs9999c7q86c33cdfd5f55").enqueue(callback);
        } else {
            // v1 legacy: POST /beneficios/consulta
            iServicesRetrofitMethods.getInfoCompany(ServicesConstants.GET_BENEFITS_LOCAL, token, "2024-11-21T17:38:35.244Z", "-107.3878548565145", "24.71091049381455", "fs9999c7q86c33cdfd5f55", infoCompanyRequest).enqueue(callback);
        }
    }

    public void getTokenSSO(TokenSSORequest tokenSSORequest, String token) {
        this.token = token;
        int type = ServicesRequestType.LOGIN_APPS;

        iServicesRetrofitMethods.getTokenSSO(
                ServicesConstants.GET_ENDPOINT_LOGIN_APPS,
                token,
                tokenSSORequest
        ).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    TokenSSOResponse tokenSSOResponse = (TokenSSOResponse) servicesUtilities.parseToObjectClass(
                            response.body().getAsJsonObject("data").getAsJsonObject("response").toString(),
                            TokenSSOResponse.class
                    );

                    if (tokenSSOResponse.getToken_user() != null) {
                        ServicesResponse<TokenSSOResponse> servicesResponse = new ServicesResponse<>();
                        servicesResponse.setResponse(tokenSSOResponse);
                        servicesResponse.setType(type);
                        iServiceListener.onResponse(servicesResponse);
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_LOGIN_APPS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(type, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_LOGIN_APPS);
                    crashlytics.recordException(e);
                    sendGenericError(type, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_BENEFIT_CODE);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, type));
            }
        });
    }

    public void getTokenBass(TokenSSORequest tokenSSORequest, String token) {
        this.token = token;
        int type = ServicesRequestType.LOGIN_APPS_BASS;

        iServicesRetrofitMethods.getTokenBASS(
                ServicesConstants.GET_ENDPOINT_LOGIN_APPS,
                token,
                tokenSSORequest
        ).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    TokenSSOResponse tokenSSOResponse = (TokenSSOResponse) servicesUtilities.parseToObjectClass(
                            response.body().getAsJsonObject("data").getAsJsonObject("response").toString(),
                            TokenSSOResponse.class
                    );

                    if (tokenSSOResponse.getToken_user() != null) {
                        ServicesResponse<TokenSSOResponse> servicesResponse = new ServicesResponse<>();
                        servicesResponse.setResponse(tokenSSOResponse);
                        servicesResponse.setType(type);
                        iServiceListener.onResponse(servicesResponse);
                    } else {
                        crashlytics.log(ServicesConstants.GET_ENDPOINT_LOGIN_APPS);
                        crashlytics.recordException(new Exception(getSafeResponseBody(response)));
                        sendGenericError(type, response);
                    }

                } catch (Exception e) {
                    crashlytics.log(ServicesConstants.GET_ENDPOINT_LOGIN_APPS);
                    crashlytics.recordException(e);
                    sendGenericError(type, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                crashlytics.log(ServicesConstants.GET_ENDPOINT_BENEFIT_CODE);
                crashlytics.recordException(new Exception(t.getMessage()));
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, type));
            }
        });
    }

    public void getTokenSSO(CoCreaRequest coCreaRequest, String token) {
        this.token = token;
        int type = ServicesRequestType.LOGIN_APPS;

        iServicesRetrofitMethods.getCoCre(
                ServicesConstants.GET_ENDPOINT_LOGIN_APPS,
                token,
                coCreaRequest
        ).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    CoCreaResponse coCreaResponse = (CoCreaResponse) servicesUtilities.parseToObjectClass(
                            getSafeResponseBody(response),
                            CoCreaResponse.class
                    );

                    if (coCreaResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        ServicesResponse<CoCreaResponse> servicesResponse = new ServicesResponse<>();
                        servicesResponse.setResponse(coCreaResponse);
                        servicesResponse.setType(type);
                        iServiceListener.onResponse(servicesResponse);
                    } else {
                        sendGenericError(type, response);
                    }

                } catch (Exception e) {
                    sendGenericError(type, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, type));
            }
        });
    }

    public void getGooglePlayUrl(String num_empleado, int option, String token) {
        iServicesRetrofitMethods.getCollageURL(ServicesConstants.GET_ENDPOINT_COLLAGES, token,
                (CoppelServicesCollageUrlRequest) builCollageRequest(num_empleado, option)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    ExternalUrlResponse externalUrlResponse = (ExternalUrlResponse) servicesUtilities.parseToObjectClass(getSafeResponseBody(response), ExternalUrlResponse.class);
                    if (externalUrlResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                        ServicesError servicesError = new ServicesError();
                        servicesError.setType(ServicesRequestType.GOOGLE_PLAY_URL);
                        if (servicesGeneralValidations.verifySuccessCode(response.code())) {
                            if (externalUrlResponse.getMeta().getStatus().equals(ServicesConstants.SUCCESS)) {
                                ServicesResponse<ExternalUrlResponse> servicesResponse = new ServicesResponse<>();
                                servicesResponse.setResponse(externalUrlResponse);
                                servicesResponse.setType(ServicesRequestType.GOOGLE_PLAY_URL);
                                iServiceListener.onResponse(servicesResponse);
                            } else {
                                servicesError.setMessage(CoppelApp.getContext().getString(R.string.error_generic_service));
                                iServiceListener.onError(servicesError);
                            }
                        } else {
                            iServiceListener.onError(servicesUtilities.getErrorByStatusCode(context, response.code(), context.getString(R.string.error_google_play), servicesError));
                        }
                    } else {
                        sendGenericError(ServicesRequestType.COLLAGE, response);
                    }

                } catch (Exception e) {
                    sendGenericError(ServicesRequestType.COLLAGE, response);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                iServiceListener.onError(servicesUtilities.getOnFailureResponse(context, t, ServicesRequestType.EXPENSESTRAVEL));
            }
        });
    }
}
