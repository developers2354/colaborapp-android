package com.coppel.rhconecta.dev.business.interfaces;

import com.coppel.rhconecta.dev.business.models.BenefitCodeRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesAuthorizedRequest;
import com.coppel.rhconecta.dev.business.models.AuthCodeRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesAuthorizedV2Request;
import com.coppel.rhconecta.dev.business.models.CoppelServicesBenefitsAdvertisingRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesBenefitsCategoriesLocationRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesBenefitsCategoriesRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesBenefitsCityRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesBenefitsCompanyRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesBenefitsDiscountsRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesBenefitsSearchRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesBenefitsStatesRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesCalendarHolidaysRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesCancelPeriodsHolidaysRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesChangeStatusHolidaysRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesCollageUrlRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesConsultaAbonoRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesConsultaAhorroAdicionalRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesConsultaMetodoPagoRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesConsultaRetiroRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesCreateVacationRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesDetailControlExpensesRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesDetailRequestExpensesRequest;
import com.coppel.rhconecta.dev.business.models.HolidayEditVacationRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetCentersHolidaysRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetCentersRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetColaboratorRequestExpensesRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetColaboratorsHolidaysRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetColaboratorsPeriodsHolidaysRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetControlsGteRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetDetailPeriodHolidaysRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetFiltersControlRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetHolidaysRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetMonthsExpensesRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetPeriodsHolidaysColaboratorsRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetRequestToAuthorizeRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetRolExpensesRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGetRolHolidaysRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGuardarAbonoRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGuardarAhorroRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesGuardarRetiroRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesLettersConfigRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesLettersGenerateRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesLettersPreviewRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesLettersSignatureRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesLoanSavingFundRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesLoginRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesPayrollVoucherDetailRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesPayrollVoucherRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesPayrollVoucherSelectedRequest;
import com.coppel.rhconecta.dev.business.models.PayrollReceiptsAvailableRequest;
import com.coppel.rhconecta.dev.business.models.PayrollReceiptsDatesRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesProfileRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesReasonAditionalDaysHolidaysRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesRecoveryPasswordRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesRefuseRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesSendAditionalDaysHolidaysRequest;
import com.coppel.rhconecta.dev.business.models.CoppelServicesValidateAditionalDaysHolidaysRequest;
import com.coppel.rhconecta.dev.business.models.ExternalUrlRequest;
import com.coppel.rhconecta.dev.business.models.HolidayBalanceAddRequest;
import com.coppel.rhconecta.dev.business.models.HolidayVacationCancelRequest;
import com.coppel.rhconecta.dev.business.models.HolidayVacationActionRequest;
import com.coppel.rhconecta.dev.business.models.LetterConfigResponse;
import com.coppel.rhconecta.dev.business.models.LetterGenerateResponse;
import com.coppel.rhconecta.dev.business.models.LetterPreviewResponse;
import com.coppel.rhconecta.dev.business.models.LetterSignatureResponse;
import com.coppel.rhconecta.dev.business.models.TokenSSORequest;
import com.coppel.rhconecta.dev.business.models.ValidateCodeRequest;
import com.coppel.rhconecta.dev.business.models.ValidateDeviceIdRequest;
import com.coppel.rhconecta.dev.business.models.HolidayBonusRequestData;
import com.coppel.rhconecta.dev.business.models.CoCreaRequest;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Query;
import retrofit2.http.Url;

public interface IServicesRetrofitMethods<T> {

    //************************** getLogin **************************
    @Headers("Content-Type: application/json")
    @POST
    Call<JsonObject> getLogin(@Url String url, @Body CoppelServicesLoginRequest servicesRequest);

    //************************** getProfile **************************

    @Headers({"Content-Type: application/json"})
    @POST
        //Call<JsonObject> getProfile(@Url String url,@Header("Authorization") String toke, @Body CoppelServicesProfileRequest servicesRequest);
    Call<JsonObject> getProfile(@Url String url, @Header("Authorization") String toke, @Header("X-Coppel-Version") String apiVersion, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesProfileRequest servicesRequest);

    //************************** getVoucher **************************
    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getPayrollVoucher(@Url String url, @Header("Authorization") String toke, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesPayrollVoucherRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getPayrollVoucher(@Url String url, @Header("Authorization") String toke, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesPayrollVoucherSelectedRequest servicesRequest);

    //************************** getPayrollReceiptsAvailable (nuevo API Apigee) **************************
    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getPayrollReceiptsAvailable(@Url String url, @Body PayrollReceiptsAvailableRequest servicesRequest);

    //************************** getPayrollReceiptsDates (nuevo API Apigee - sin campo opcion) **************************
    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getPayrollReceiptsDates(@Url String url, @Body PayrollReceiptsDatesRequest servicesRequest);

    //************************** getVoucherDetail **************************
    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getPayrollVoucherDetail(@Url String url, @Header("Authorization") String toke, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesPayrollVoucherDetailRequest servicesRequest);

    //************************** getLoans/SavingFund **************************
    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getLoansSavingFund(@Url String url, @Header("Authorization") String tok, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesLoanSavingFundRequest servicesRequest);

    //************************** getRecoveryPassword **************************
    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getRecoveryPassword(@Url String url, @Body CoppelServicesRecoveryPasswordRequest servicesRequest);

    //************************** getLettersValidateSignature **************************
    @Headers({"Content-Type: application/json"})
    @POST
    Call<LetterSignatureResponse> getLettersValidationSignature(@Url String url, @Header("X-Coppel-Version") String version, @Body CoppelServicesLettersSignatureRequest servicesRequest);

    //************************** getLettersConfig **************************
    @Headers({"Content-Type: application/json"})
    @POST
    Call<LetterConfigResponse> getLettersConfig(@Url String url, @Header("X-Coppel-Version") String version, @Body CoppelServicesLettersConfigRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<LetterPreviewResponse> getLettersPreview(@Url String url, @Header("X-Coppel-Version") String version, @Body CoppelServicesLettersPreviewRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<LetterGenerateResponse> getLettersGenerate(@Url String url, @Header("X-Coppel-Version") String version, @Body CoppelServicesLettersGenerateRequest servicesRequest);

    //************************** Benefits **************************
    @Headers({"Content-Type: application/json"})
    @GET
    Call<JsonObject> getBenefitsStates(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Version") String apiVersion, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @GET
    Call<JsonObject> getBenefitsCity(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Version") String apiVersion, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @GET
    Call<JsonObject> getBenefitsCategories(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Version") String apiVersion, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @GET
    Call<JsonObject> getBenefitsCategoriesLocation(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Version") String apiVersion, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @GET
    Call<JsonObject> getBenefitsDiscounts(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Version") String apiVersion, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @GET
    Call<JsonObject> getBenefitsCompany(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Version") String apiVersion, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @GET
    Call<JsonObject> getBenefitsAdvertising(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Version") String apiVersion, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @GET
    Call<JsonObject> getBenefitsSearch(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Version") String apiVersion, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @GET
    Call<JsonObject> getBenefitsMini(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Version") String apiVersion, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);


    //************************** Fondo ahorro **************************
    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getConsultaRetiro(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesConsultaRetiroRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getGuardarRetiro(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGuardarRetiroRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getConsultarAhorroAdicional(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesConsultaAhorroAdicionalRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getGuardarAhorro(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGuardarAhorroRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getConsultarAbono(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesConsultaAbonoRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getGuardarAbono(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGuardarAbonoRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getConsultarMetodo(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesConsultaMetodoPagoRequest servicesRequest);

    //************************** logout **************************
    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> logout(@Url String url, @Header("Authorization") String toke, @Header("X-Coppel-Version") String apiVersion, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesProfileRequest servicesRequest);


    //************************** Gastos de Viaje **************************
    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getRolExpensesTravel(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGetRolExpensesRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getRequestColaboratorExpensesTravel(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGetColaboratorRequestExpensesRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getMonthsExpensesTravel(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGetMonthsExpensesRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getDetailRequestExpensesTravel(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesDetailRequestExpensesRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getDetailControlExpensesTravel(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesDetailControlExpensesRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getCentersExpensesTravel(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGetCentersRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getRequestExpensesToAuthorize(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGetRequestToAuthorizeRequest servicesRequest);


    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getFilterControlsExpenses(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGetFiltersControlRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getControlsGteExpenses(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGetControlsGteRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getMonthsGteExpenses(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGetControlsGteRequest servicesRequest);


    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getAutorizedExpenses(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesAuthorizedV2Request servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getRefuseExpenses(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesRefuseRequest servicesRequest);


    //**************************Vacaciones *************************

    @GET
    Call<JsonObject> getRolHolidays(@Url String url, @Header("Authorization") String token, @Header("x-firebase-token") String firebaseToken, @Header("x-platform") String plattform, @Query("includePhoto") boolean includePhoto);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getHolidaysPeriods(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGetHolidaysRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @GET
    Call<JsonObject> getHolidaysSummary(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> sendHolidaysPeriods(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesCreateVacationRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getDetailHolidayPeriod(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGetDetailPeriodHolidaysRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @GET
    Call<JsonObject> getHolidayDetails(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @GET
    Call<JsonObject> getHolidayTypes(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> cancelHolidayPeriod(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body HolidayVacationCancelRequest servicesRequest);

    @GET
    Call<JsonObject> getCentersHoliday(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @GET
    Call<JsonObject> getColaboratosHoliday(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @GET
    Call<JsonObject> searchColaboratosHoliday(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @GET
    Call<JsonObject> getColaboratosPeriodsHoliday(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @GET
    Call<JsonObject> getHolidayEmployeePhoto(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> validateAditionalDays(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesValidateAditionalDaysHolidaysRequest servicesRequest);

    @GET
    Call<JsonObject> getReasonsAditionalDays(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> sendAditionalDays(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesSendAditionalDaysHolidaysRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> addHolidayBalance(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body HolidayBalanceAddRequest servicesRequest);


    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getPeriodsOtherColaborators(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesGetPeriodsHolidaysColaboratorsRequest servicesRequest);

    @GET
    Call<JsonObject> getCalendarHolidays(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);


    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> changeStatus(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body CoppelServicesChangeStatusHolidaysRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @retrofit2.http.PATCH
    Call<JsonObject> updateVacationAction(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body HolidayVacationActionRequest servicesRequest);

    @GET
    Call<JsonObject> getVacationActionStatus(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @retrofit2.http.PATCH
    Call<JsonObject> editHolidays(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body HolidayEditVacationRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getCollageURL(@Url String url, @Header("Authorization") String token, @Body CoppelServicesCollageUrlRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> validateCode(@Url String url, @Body ValidateCodeRequest validateCodeRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> authCode(@Url String url, @Body AuthCodeRequest authCodeRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> validateDeviceId(@Url String url, @Body ValidateDeviceIdRequest validateDeviceIdRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getExternalURL(@Url String url, @Header("Authorization") String token, @Body ExternalUrlRequest servicesRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getBenefitCode(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body BenefitCodeRequest benefitCodeRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getInfoCompany(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body BenefitCodeRequest infoCompanyRequest);

    @Headers({"Content-Type: application/json"})
    @GET
    Call<JsonObject> getBenefitsDiscountCode(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Version") String apiVersion, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @GET
    Call<JsonObject> getBenefitsCompanyDetail(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Version") String apiVersion, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getHolidayBonus(@Url String url, @Header("Authorization") String token, @Header("X-Coppel-Date-Request") String dateRequest, @Header("X-Coppel-Latitude") String latitude, @Header("X-Coppel-Longitude") String longitude, @Header("X-Coppel-TransactionId") String transactionId, @Body HolidayBonusRequestData holidayBonusRequestData);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getTokenSSO(@Url String url, @Header("Authorization") String token, @Body TokenSSORequest tokenSSORequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getCoCre(@Url String url, @Header("Authorization") String token, @Body CoCreaRequest coCreaRequest);

    @Headers({"Content-Type: application/json"})
    @POST
    Call<JsonObject> getTokenBASS(@Url String url, @Header("Authorization") String token, @Body TokenSSORequest tokenSSORequest);

    //************************** Holidays **************************

}
