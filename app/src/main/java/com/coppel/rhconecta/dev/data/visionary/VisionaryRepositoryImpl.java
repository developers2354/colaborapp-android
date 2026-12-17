package com.coppel.rhconecta.dev.data.visionary;

import android.util.Log;

import com.coppel.rhconecta.dev.CoppelApp;
import com.coppel.rhconecta.dev.business.Enums.AccessOption;
import com.coppel.rhconecta.dev.business.utils.ServicesConstants;
import com.coppel.rhconecta.dev.business.utils.ServicesRetrofitManager;
import com.coppel.rhconecta.dev.data.common.BasicUserInformationFacade;
import com.coppel.rhconecta.dev.data.visionary.model.get_visionaries_previews.GetVisionariesPreviewsRequest;
import com.coppel.rhconecta.dev.data.visionary.model.get_visionaries_previews.GetVisionariesPreviewsResponse;
import com.coppel.rhconecta.dev.data.visionary.model.get_visionary_by_id.GetVisionaryByIdRequest;
import com.coppel.rhconecta.dev.data.visionary.model.get_visionary_by_id.GetVisionaryByIdResponse;
import com.coppel.rhconecta.dev.data.visionary.model.update_visionary_status_by_id.UpdateVisionaryStatusByIdRequest;
import com.coppel.rhconecta.dev.data.visionary.model.update_visionary_status_by_id.UpdateVisionaryStatusByIdResponse;
import com.coppel.rhconecta.dev.domain.common.Either;
import com.coppel.rhconecta.dev.domain.common.UseCase;
import com.coppel.rhconecta.dev.domain.common.failure.Failure;
import com.coppel.rhconecta.dev.domain.common.failure.ServerFailure;
import com.coppel.rhconecta.dev.domain.visionary.VisionaryRepository;
import com.coppel.rhconecta.dev.domain.visionary.entity.Visionary;
import com.coppel.rhconecta.dev.domain.visionary.entity.VisionaryPreview;
import com.coppel.rhconecta.dev.presentation.visionaries.VisionaryType;
import com.google.firebase.crashlytics.FirebaseCrashlytics;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import kotlin.Unit;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

/* */
public class VisionaryRepositoryImpl implements VisionaryRepository {

    /* */
    private final VisionaryApiService apiService;

    /* */
    private final BasicUserInformationFacade basicUserInformationFacade;

    static final String LATITUDE = "-107.3878978613683";
    static final String LONGITUDE = "24.711020326878174";
    static final String TRANSACTION_ID = "fs9999c7q86c33cdfd5f55";
    static final String DATE_REQUEST = "2024-03-25T17:38:35.244Z";
    static final String VISIONARY_STATUS_BY_ID = "getCallbackUpdateVisionaryStatusByIdResponse";


    /**
     *
     */
    @Inject
    public VisionaryRepositoryImpl() {
        Retrofit retrofit = ServicesRetrofitManager.getInstance().getRetrofitAPI();
        //Retrofit retrofit = ServicesRetrofitManager.getInstance().getRetrofitAPILocal();
        apiService = retrofit.create(VisionaryApiService.class);
        basicUserInformationFacade = new BasicUserInformationFacade(CoppelApp.getContext());
    }

    private void saveToCrashLitics(String Url, String eMessage) {
        FirebaseCrashlytics.getInstance().log(Url);
        Exception e = new Exception(eMessage);
        FirebaseCrashlytics.getInstance().recordException(e);
    }

    /**
     * Resuelve la URL absoluta v2 a usar para Visionarios/StayHome: path en vivo de Remote
     * Config primero, snapshot cacheado (con fallback al path v2 correcto) después -- combinado
     * siempre con ServicesConstants.URL_MAIN_V2 (el host+"/colaborapp" de la capa v2), igual que
     * HomeRepositoryImpl arma "URL_MAIN_V2 + GET_HOME". El path relativo legacy
     * "v1/visionarios/..." quedó descartado: se confirmó contra el proxy Apigee real
     * (clb-visionarios) que ese backend legacy ya no es el camino correcto -- el BasePath vigente
     * es "/colaborapp/visionarios/api" y requiere el header X-Coppel-Version: v2 (ver
     * ServicesConstants.getVersionVisionariosLive()) para que el proxy enrute al backend nuevo en
     * vez del legacy.
     */
    private String resolveVisionaryUrl(VisionaryType type) {
        String liveVisionarios = com.coppel.rhconecta.dev.business.Configuration.AppConfig.getVisionariosEndpointLive();
        String liveStayHome = com.coppel.rhconecta.dev.business.Configuration.AppConfig.getStayHomeEndpointLive();
        String pathVisionarios = ServicesConstants.getVisionariosEndpointLive();
        if (pathVisionarios == null || pathVisionarios.isEmpty()) pathVisionarios = ServicesConstants.FALLBACK_ENDPOINT_VISIONARIOS_VIDEOS;
        String pathStayHome = ServicesConstants.getStayHomeEndpointLive();
        if (pathStayHome == null || pathStayHome.isEmpty()) pathStayHome = ServicesConstants.FALLBACK_ENDPOINT_VISIONARIOS_STAYHOME;
        String path = type == VisionaryType.VISIONARIES ? pathVisionarios : pathStayHome;
        String url = ServicesConstants.URL_MAIN_V2 + path;
        Log.d("VisionaryRepositoryImpl", "resolveVisionaryUrl type=" + type
                + " live[visionarios=" + liveVisionarios + ", stayHome=" + liveStayHome + "]"
                + " cached[visionarios=" + ServicesConstants.GET_VISIONARIOS + ", stayHome=" + ServicesConstants.GET_VISIONARIOS_STAY_HOME + "]"
                + " -> url=" + url);
        return url;
    }

    /**
     *
     */
    @Override
    public void getVisionariesPreviews(
            VisionaryType type,
            AccessOption accessOption,
            UseCase.OnResultFunction<Either<Failure, List<VisionaryPreview>>> callback
    ) {
        long employeeNum = basicUserInformationFacade.getEmployeeNum();
        int clvOption = 1;
        Integer accessOptionValue = null;
        if (accessOption != null)
            accessOptionValue = accessOption.toInteger();
        String authHeader = basicUserInformationFacade.getAuthHeader();
        GetVisionariesPreviewsRequest request =
                new GetVisionariesPreviewsRequest(String.valueOf(employeeNum), clvOption, accessOptionValue);
        String url = resolveVisionaryUrl(type);
        apiService.getVisionariesPreviews(authHeader, DATE_REQUEST,
                        LATITUDE,
                        LONGITUDE,
                        TRANSACTION_ID, ServicesConstants.getVersionVisionariosLive(), url, request)
                .enqueue(getCallbackGetVisionariesPreviewsResponse(callback));
    }

    /**
     *
     */
    private Callback<GetVisionariesPreviewsResponse> getCallbackGetVisionariesPreviewsResponse(UseCase.OnResultFunction<Either<Failure, List<VisionaryPreview>>> callback) {
        return new Callback<GetVisionariesPreviewsResponse>() {
            @Override
            public void onResponse(Call<GetVisionariesPreviewsResponse> call, Response<GetVisionariesPreviewsResponse> response) {
                try {
                    GetVisionariesPreviewsResponse body = response.body();
                    if (body == null) {
                        callback.onResult(getServerFailure());
                        return;
                    }
                    List<GetVisionariesPreviewsResponse.VisionaryPreviewServer> visionariesPreviewsServer = body.data.response;
                    ArrayList<VisionaryPreview> visionariesPreviews = new ArrayList<>();
                    for (GetVisionariesPreviewsResponse.VisionaryPreviewServer visionaryPreviewServer : visionariesPreviewsServer)
                        visionariesPreviews.add(visionaryPreviewServer.toVisionaryPreview());
                    Either<Failure, List<VisionaryPreview>> result =
                            new Either<Failure, List<VisionaryPreview>>().new Right(visionariesPreviews);
                    callback.onResult(result);
                } catch (Exception exception) {
                    saveToCrashLitics("getCallbackGetVisionariesPreviewsResponse", exception.getMessage());
                    callback.onResult(getServerFailure());
                }

            }

            @Override
            public void onFailure(Call<GetVisionariesPreviewsResponse> call, Throwable t) {
                saveToCrashLitics("getCallbackGetVisionariesPreviewsResponse", t.getMessage());
                callback.onResult(getServerFailure());
            }

            private Either<Failure, List<VisionaryPreview>> getServerFailure() {
                Failure failure = new ServerFailure();
                return new Either<Failure, List<VisionaryPreview>>().new Left(failure);
            }
        };
    }

    /**
     *
     */
    @Override
    public void getVisionaryPreview(
            VisionaryType type,
            String visionaryId,
            AccessOption accessOption,
            UseCase.OnResultFunction<Either<Failure, VisionaryPreview>> callback
    ) {
        long employeeNum = basicUserInformationFacade.getEmployeeNum();
        int clvOption = 1;
        Integer accessOptionValue = null;
        if (accessOption != null)
            accessOptionValue = accessOption.toInteger();
        String authHeader = basicUserInformationFacade.getAuthHeader();
        GetVisionariesPreviewsRequest request =
                new GetVisionariesPreviewsRequest(String.valueOf(employeeNum), clvOption, accessOptionValue);
        String url = resolveVisionaryUrl(type);
        apiService.getVisionariesPreviews(authHeader, DATE_REQUEST,
                        LATITUDE,
                        LONGITUDE,
                        TRANSACTION_ID, ServicesConstants.getVersionVisionariosLive(), url, request)
                .enqueue(getCallbackGetVisionaryPreviewResponse(visionaryId, callback));
    }

    /**
     *
     */
    private Callback<GetVisionariesPreviewsResponse> getCallbackGetVisionaryPreviewResponse(
            String visionaryId,
            UseCase.OnResultFunction<Either<Failure, VisionaryPreview>> callback
    ) {
        return new Callback<GetVisionariesPreviewsResponse>() {
            @Override
            public void onResponse(Call<GetVisionariesPreviewsResponse> call, Response<GetVisionariesPreviewsResponse> response) {
                try {
                    GetVisionariesPreviewsResponse body = response.body();
                    if (body == null) {
                        callback.onResult(getServerFailure());
                        return;
                    }
                    List<GetVisionariesPreviewsResponse.VisionaryPreviewServer> visionariesPreviewsServer = body.data.response;
                    VisionaryPreview visionaryPreview = null;
                    for (GetVisionariesPreviewsResponse.VisionaryPreviewServer visionaryPreviewServer : visionariesPreviewsServer)
                        if (visionaryPreviewServer.idu_videos.equals(visionaryId))
                            visionaryPreview = visionaryPreviewServer.toVisionaryPreview();

                    Either<Failure, VisionaryPreview> result = new Either<Failure, VisionaryPreview>().new Right(visionaryPreview);
                    callback.onResult(result);
                } catch (Exception exception) {
                    saveToCrashLitics("getCallbackGetVisionaryPreviewResponse", exception.getMessage());
                    callback.onResult(getServerFailure());
                }

            }

            @Override
            public void onFailure(Call<GetVisionariesPreviewsResponse> call, Throwable t) {
                saveToCrashLitics("getCallbackGetVisionaryPreviewResponse", t.getMessage());
                callback.onResult(getServerFailure());
            }

            private Either<Failure, VisionaryPreview> getServerFailure() {
                Failure failure = new ServerFailure();
                return new Either<Failure, VisionaryPreview>().new Left(failure);
            }
        };
    }

    /**
     *
     */
    @Override
    public void getVisionaryById(
            VisionaryType type,
            String visionaryId,
            AccessOption accessOption,
            UseCase.OnResultFunction<Either<Failure, Visionary>> callback
    ) {
        long employeeNum = basicUserInformationFacade.getEmployeeNum();
        int clvOption = 2;
        long visionaryIdInt = Long.parseLong(visionaryId);

        String authHeader = basicUserInformationFacade.getAuthHeader();
        GetVisionaryByIdRequest request =
                new GetVisionaryByIdRequest(String.valueOf(employeeNum), clvOption, String.valueOf(visionaryIdInt));
        String url = resolveVisionaryUrl(type);
        apiService.getVisionaryById(
                authHeader,
                DATE_REQUEST,
                LATITUDE,
                LONGITUDE,
                TRANSACTION_ID,
                ServicesConstants.getVersionVisionariosLive(),
                url,
                request
        ).enqueue(getCallbackGetVisionaryByIdResponse(callback));
    }

    /**
     *
     */
    private Callback<GetVisionaryByIdResponse> getCallbackGetVisionaryByIdResponse(
            UseCase.OnResultFunction<Either<Failure, Visionary>> callback
    ) {
        return new Callback<GetVisionaryByIdResponse>() {

            @Override
            public void onResponse(Call<GetVisionaryByIdResponse> call, Response<GetVisionaryByIdResponse> response) {
                try {
                    GetVisionaryByIdResponse body = response.body();
                    if (body == null) {
                        callback.onResult(getServerFailure());
                        return;
                    }
                    GetVisionaryByIdResponse.VisionaryServer visionaryServer = body.data.response;
                    Visionary visionary = visionaryServer.toVisionary();
                    Either<Failure, Visionary> result = new Either<Failure, Visionary>().new Right(visionary);
                    callback.onResult(result);
                } catch (Exception exception) {
                    saveToCrashLitics("getCallbackGetVisionaryByIdResponse", exception.getMessage());
                    callback.onResult(getServerFailure());
                }
            }

            @Override
            public void onFailure(Call<GetVisionaryByIdResponse> call, Throwable t) {
                saveToCrashLitics("getCallbackGetVisionaryByIdResponse", t.getMessage());
                callback.onResult(getServerFailure());

            }

            private Either<Failure, Visionary> getServerFailure() {
                Failure failure = new ServerFailure();
                return new Either<Failure, Visionary>().new Left(failure);
            }
        };
    }

    /**
     *
     */
    @Override
    public void updateVisionaryStatusById(
            VisionaryType type,
            String visionaryId,
            Visionary.RateStatus status,
            String rateOptionId,
            UseCase.OnResultFunction<Either<Failure, Visionary.RateStatus>> callback
    ) {
        String employeeNum = String.valueOf(basicUserInformationFacade.getEmployeeNum());
        int clvOption = 3;
        int clvType = status == Visionary.RateStatus.LIKED ? 5 : 6;
        long visionaryIdInt = Long.parseLong(visionaryId);
        Integer rateOptionIdAsInteger = null;
        if (rateOptionId != null)
            rateOptionIdAsInteger = Integer.parseInt(rateOptionId);
        String authHeader = basicUserInformationFacade.getAuthHeader();

        UpdateVisionaryStatusByIdRequest request = new UpdateVisionaryStatusByIdRequest(
                String.valueOf(visionaryIdInt),
                employeeNum,
                clvOption,
                String.valueOf(clvType),
                rateOptionIdAsInteger
        );

        String url = resolveVisionaryUrl(type);

        apiService.updateVisionaryStatusById(authHeader, DATE_REQUEST,
                        LATITUDE,
                        LONGITUDE,
                        TRANSACTION_ID, ServicesConstants.getVersionVisionariosLive(), url, request)
                .enqueue(getCallbackUpdateVisionaryStatusByIdResponse(status, callback));
    }

    /**
     *
     */
    private Callback<UpdateVisionaryStatusByIdResponse> getCallbackUpdateVisionaryStatusByIdResponse(
            Visionary.RateStatus status,
            UseCase.OnResultFunction<Either<Failure, Visionary.RateStatus>> callback
    ) {
        return new Callback<UpdateVisionaryStatusByIdResponse>() {

            @Override
            public void onResponse(Call<UpdateVisionaryStatusByIdResponse> call, Response<UpdateVisionaryStatusByIdResponse> response) {
                try {
                    Either<Failure, Visionary.RateStatus> result =
                            new Either<Failure, Visionary.RateStatus>().new Right(status);
                    callback.onResult(result);
                } catch (Exception exception) {
                    saveToCrashLitics(VISIONARY_STATUS_BY_ID, exception.getMessage());
                    callback.onResult(getServerFailure());
                }
            }

            @Override
            public void onFailure(Call<UpdateVisionaryStatusByIdResponse> call, Throwable t) {
                saveToCrashLitics(VISIONARY_STATUS_BY_ID, t.getMessage());
                callback.onResult(getServerFailure());
            }

            private Either<Failure, Visionary.RateStatus> getServerFailure() {
                Failure failure = new ServerFailure();
                return new Either<Failure, Visionary.RateStatus>().new Left(failure);
            }
        };
    }

    /**
     *
     */
    @Override
    public void sendVisionaryAction(
            VisionaryType type,
            long visionaryId,
            int clvType,
            UseCase.OnResultFunction<Either<Failure, Unit>> callback
    ) {
        String employeeNum = String.valueOf(basicUserInformationFacade.getEmployeeNum());
        int clvOption = 3;
        String authHeader = basicUserInformationFacade.getAuthHeader();
        String url = resolveVisionaryUrl(type);

        UpdateVisionaryStatusByIdRequest request = new UpdateVisionaryStatusByIdRequest(
                String.valueOf(visionaryId),
                employeeNum,
                clvOption,
                String.valueOf(clvType),
                null
        );

        apiService.updateVisionaryStatusById(authHeader, DATE_REQUEST,
                        LATITUDE,
                        LONGITUDE,
                        TRANSACTION_ID, ServicesConstants.getVersionVisionariosLive(), url, request)
                .enqueue(getCallbackUpdateVisionaryStatusByIdResponse(callback));
    }

    /**
     *
     */
    private Callback<UpdateVisionaryStatusByIdResponse> getCallbackUpdateVisionaryStatusByIdResponse(
            UseCase.OnResultFunction<Either<Failure, Unit>> callback
    ) {
        return new Callback<UpdateVisionaryStatusByIdResponse>() {

            @Override
            public void onResponse(Call<UpdateVisionaryStatusByIdResponse> call, Response<UpdateVisionaryStatusByIdResponse> response) {
                try {
                    Either<Failure, Unit> result = new Either<Failure, Unit>().new Right(Unit.INSTANCE);
                    callback.onResult(result);
                } catch (Exception exception) {
                    saveToCrashLitics(VISIONARY_STATUS_BY_ID, exception.getMessage());
                    callback.onResult(getServerFailure());
                }
            }

            @Override
            public void onFailure(Call<UpdateVisionaryStatusByIdResponse> call, Throwable t) {
                saveToCrashLitics(VISIONARY_STATUS_BY_ID, t.getMessage());
                callback.onResult(getServerFailure());
            }

            private Either<Failure, Unit> getServerFailure() {
                Failure failure = new ServerFailure();
                return new Either<Failure, Unit>().new Left(failure);
            }
        };
    }

}
