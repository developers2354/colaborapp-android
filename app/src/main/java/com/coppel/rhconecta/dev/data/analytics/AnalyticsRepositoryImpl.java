package com.coppel.rhconecta.dev.data.analytics;

import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_SECTION_TIME;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_VACANCIES;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.NO;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.YES;

import androidx.annotation.NonNull;

import com.coppel.rhconecta.dev.CoppelApp;
import com.coppel.rhconecta.dev.analytics.AnalyticsFlow;
import com.coppel.rhconecta.dev.business.Configuration.AppConfig;
import com.coppel.rhconecta.dev.business.utils.ServicesConstants;
import com.coppel.rhconecta.dev.business.utils.ServicesRetrofitManager;
import com.coppel.rhconecta.dev.data.analytics.model.send_time_by_analytics_flow.SendTimeByAnalyticsFlowRequest;
import com.coppel.rhconecta.dev.data.analytics.model.send_time_by_analytics_flow.SendTimeByAnalyticsFlowResponse;
import com.coppel.rhconecta.dev.data.analytics.model.send_visit_section.SendVisitSectionRequest;
import com.coppel.rhconecta.dev.data.analytics.model.send_visit_section.SendVisitSectionResponse;
import com.coppel.rhconecta.dev.data.common.BasicUserInformationFacade;
import com.coppel.rhconecta.dev.domain.analytics.AnalyticsRepository;
import com.coppel.rhconecta.dev.domain.common.Either;
import com.coppel.rhconecta.dev.domain.common.UseCase;
import com.coppel.rhconecta.dev.domain.common.failure.Failure;
import com.coppel.rhconecta.dev.domain.common.failure.ServerFailure;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.coppel.rhconecta.dev.views.utils.MenuUtilities;
import com.google.firebase.crashlytics.FirebaseCrashlytics;

import java.util.Objects;

import javax.inject.Inject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/* */
public class AnalyticsRepositoryImpl implements AnalyticsRepository {

    /* */
    private final BasicUserInformationFacade basicUserInformationFacade;

    /**
     *
     */
    @Inject
    public AnalyticsRepositoryImpl() {
        basicUserInformationFacade = new BasicUserInformationFacade(CoppelApp.getContext());
    }

    /**
     *
     */
    private AnalyticsApiService getAnalyticsApiService() {
        try {
            Retrofit retrofit = ServicesRetrofitManager.getInstance().getRetrofitAPI();
            return retrofit.create(AnalyticsApiService.class);
        } catch (Exception ignore) {
            return null;
        }
    }

    /**
     *
     */
    @Override
    public void sendTimeByAnalyticsFlow(
            AnalyticsFlow analyticsFlow,
            long timeInSecondsByFlow,
            UseCase.OnResultFunction<Either<Failure, UseCase.None>> callback
    ) {
        long employeeNum = 00000000;
        try {
            employeeNum = basicUserInformationFacade.getEmployeeNum();
        } catch (Exception e) {
            saveToCrashLitics("sendTimeByAnalyticsFlow", e);
        }


        SendTimeByAnalyticsFlowRequest request = new SendTimeByAnalyticsFlowRequest(
                employeeNum,
                analyticsFlow,
                timeInSecondsByFlow
        );

        String authHeader = basicUserInformationFacade.getAuthHeader();
        boolean userAccess = MenuUtilities.userAccess(String.valueOf(employeeNum), CoppelApp.getContext());
        if (Objects.equals(AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), BLOCK_SECTION_TIME), NO) || userAccess) {
            //if (AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), BLOCK_SECTION_TIME).equals(NO)) {
            String url = ServicesConstants.GET_ENDPOINT_SECTION_TIME;
            AnalyticsApiService apiService = getAnalyticsApiService();
            if (apiService != null) {
                apiService
                        .sendTimeByAnalyticsFlow(authHeader, "2025-01-27T17:38:35.244Z",
                                "-99.985171",
                                "20.270460",
                                "fs9999c7q86c33cdfd5f55", url, request)
                        .enqueue(createSendTimeByAnalyticsFlowCallback(callback));
            }
        }

    }

    private void saveToCrashLitics(String someInfo, Exception e) {
        /*
            try {

        }catch (Exception exception){
            saveToCrashLitics("***",exception);
        }

        */
        FirebaseCrashlytics.getInstance().log(someInfo);
        FirebaseCrashlytics.getInstance().recordException(e);
    }

    /**
     *
     */
    private Callback<SendTimeByAnalyticsFlowResponse> createSendTimeByAnalyticsFlowCallback(
            UseCase.OnResultFunction<Either<Failure, UseCase.None>> callback
    ) {
        return new Callback<SendTimeByAnalyticsFlowResponse>() {

            /**
             *
             */
            @Override
            public void onResponse(
                    @NonNull Call<SendTimeByAnalyticsFlowResponse> call,
                    @NonNull Response<SendTimeByAnalyticsFlowResponse> response
            ) {
                try {
                    SendTimeByAnalyticsFlowResponse body = response.body();
                    assert body != null;
                    SendTimeByAnalyticsFlowResponse.Response responseInstance = body.data.response;
                    if (responseInstance.wasFailed())
                        callback.onResult(getSendTimeByAnalyticsFlowResponse(new ServerFailure(responseInstance.userMessage, responseInstance.errorCode == -6)));
                    else {
                        Either<Failure, UseCase.None> result =
                                new Either<Failure, UseCase.None>().new Right(UseCase.None.getInstance());
                        callback.onResult(result);
                    }
                } catch (Error e){
                    callback.onResult(getSendTimeByAnalyticsFlowResponse(new ServerFailure(e.getMessage())));
                } catch (Exception exception) {
                    callback.onResult(getSendTimeByAnalyticsFlowResponse(new ServerFailure(exception.getMessage())));
                }
            }

            /**
             *
             */
            @Override
            public void onFailure(
                    @NonNull Call<SendTimeByAnalyticsFlowResponse> call,
                    @NonNull Throwable t
            ) {
                callback.onResult(getSendTimeByAnalyticsFlowResponse(new ServerFailure(t.getMessage())));
            }

            /**
             *
             */
            private Either<Failure, UseCase.None> getSendTimeByAnalyticsFlowResponse(ServerFailure failure) {
                return new Either<Failure, UseCase.None>().new Left(failure);
            }

        };
    }

    /**
     *
     */
    public void sendVisitFlow(
            int clvSistema,
            int clvAcceso,
            int numCentro
    ) {
        long employeeNum = basicUserInformationFacade.getEmployeeNum();
        SendVisitSectionRequest request =
                new SendVisitSectionRequest(employeeNum, clvSistema, clvAcceso, numCentro);
        String authHeader = basicUserInformationFacade.getAuthHeader();
        String url = ServicesConstants.GET_ENDPOINT_SECTION_TIME;
        boolean userAccess = MenuUtilities.userAccess(String.valueOf(employeeNum), CoppelApp.getContext());
        if (Objects.equals(AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), BLOCK_SECTION_TIME), NO) || userAccess) {
            //if (AppUtilities.getStringFromSharedPreferences(CoppelApp.getContext(), BLOCK_SECTION_TIME).equals(NO)) {
            AnalyticsApiService apiService = getAnalyticsApiService();
            if (apiService != null) {
                try {
                    apiService.sendVisitSection(authHeader, "2025-01-27T17:38:35.244Z",
                                    "-99.985171",
                                    "20.270460",
                                    "fs9999c7q86c33cdfd5f55", url, request)
                            .enqueue(new Callback<SendVisitSectionResponse>() {
                                @Override
                                public void onResponse(Call<SendVisitSectionResponse> call, Response<SendVisitSectionResponse> response) {
                                }

                                @Override
                                public void onFailure(Call<SendVisitSectionResponse> call, Throwable t) {
                                }
                            });
                } catch (Exception ignore) {
                }
            }
        }
    }

}
