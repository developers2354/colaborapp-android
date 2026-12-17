package com.coppel.rhconecta.dev.framework.home

import android.content.Context
import android.util.Log
import com.coppel.rhconecta.dev.CoppelApp
import com.coppel.rhconecta.dev.business.Configuration.AppConfig
import com.coppel.rhconecta.dev.business.utils.ServicesConstants
import com.coppel.rhconecta.dev.business.utils.ServicesRetrofitManager
import com.coppel.rhconecta.dev.data.common.getOnFailureResponse
import com.coppel.rhconecta.dev.data.home.HomeRepository
import com.coppel.rhconecta.dev.data.home.model.get_main_information.GetMainInformationRequest
import com.coppel.rhconecta.dev.data.home.model.get_main_information.GetMainInformationResponse
import com.coppel.rhconecta.dev.domain.common.Either
import com.coppel.rhconecta.dev.domain.common.UseCase.OnResultFunction
import com.coppel.rhconecta.dev.domain.common.failure.Failure
import com.coppel.rhconecta.dev.domain.common.failure.ServerFailure
import com.coppel.rhconecta.dev.domain.home.entity.Badge
import com.coppel.rhconecta.dev.domain.home.entity.Banner
import com.coppel.rhconecta.dev.domain.home.entity.Convencion
import com.coppel.rhconecta.dev.domain.home.entity.HelpDeskAvailability
import com.coppel.rhconecta.dev.domain.home.entity.HomeInformation
import com.coppel.rhconecta.dev.domain.movements.GetMovementsFailure
import com.coppel.rhconecta.dev.framework.retrofitApiCall
import com.coppel.rhconecta.dev.framework.toHelpDeskAvailabilityDomain
import com.coppel.rhconecta.dev.views.utils.AppConstants
import com.coppel.rhconecta.dev.views.utils.AppUtilities
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

class HomeRepositoryImpl @Inject constructor() : HomeRepository {
    /* */
    private val apiService: HomeApiService

    /* */
    private val context: Context

    /**
     *
     */
    init {
        val retrofit = ServicesRetrofitManager.getInstance().retrofitAPI
        apiService = retrofit.create(HomeApiService::class.java)
        context = CoppelApp.getContext()
    }

    /**
     *
     */
    override fun getMainInformation(
        callback: OnResultFunction<Either<Failure, HomeInformation>>,
    ) {
        val employeeNum = AppUtilities.getStringFromSharedPreferences(
            context,
            AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR
        )
        val clvOption = 1
        val authHeader = AppUtilities.getStringFromSharedPreferences(
            context,
            AppConstants.SHARED_PREFERENCES_TOKEN
        )
        FirebaseCrashlytics.getInstance().setUserId(
            AppUtilities.getStringFromSharedPreferences(
                context,
                AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR
            )
        )
        FirebaseAnalytics.getInstance(context).setUserId(
            AppUtilities.getStringFromSharedPreferences(
                context,
                AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR
            )
        )
        val request = GetMainInformationRequest(employeeNum, clvOption)
        ServicesConstants.updateConstants()
        val url = ServicesConstants.URL_MAIN_V2 + ServicesConstants.GET_HOME
        val version = ServicesConstants.getVersionHomeLive()
        Log.d("HOME_URL", "URL: $url | Version: $version")
        apiService.getMainInformation(
            authHeader,
            "2024-03-25T17:38:35.244Z",
            "-99.985171",
            "20.270460",
            "fs9999c7q86c33cdfd5f55",
            version,
            url,
            request
        ).enqueue(object : Callback<GetMainInformationResponse?> {
            override fun onResponse(
                call: Call<GetMainInformationResponse?>,
                response: Response<GetMainInformationResponse?>,
            ) {
                try {
                    if (!response.isSuccessful) {
                        val errorBody = response.errorBody()?.string()
                        if (errorBody != null) {
                            try {
                                val jsonObject = org.json.JSONObject(errorBody)
                                val data = jsonObject.optJSONObject("data")
                                val responseObj = data?.optJSONObject("response")
                                val errorCode = responseObj?.optInt("errorCode")
                                val userMessage = responseObj?.optString("userMessage")
                                
                                if (errorCode == -6) {
                                    val failure: Failure = ServerFailure(userMessage, true)
                                    val result: Either<Failure, HomeInformation> =
                                        Either<Failure, HomeInformation>().Left(failure)
                                    callback.onResult(result)
                                    return
                                }
                            } catch (e: Exception) {
                                // Ignore JSON parsing error
                            }
                        }
                        val failure: Failure = ServerFailure()
                        val result: Either<Failure, HomeInformation> =
                            Either<Failure, HomeInformation>().Left(failure)
                        callback.onResult(result)
                        return
                    }

                    val body = response.body()!!
                    
                    if (body.data?.response?.errorCode == -6) {
                        val failure: Failure = ServerFailure(body.data?.response?.userMessage, true)
                        val result: Either<Failure, HomeInformation> =
                            Either<Failure, HomeInformation>().Left(failure)
                        callback.onResult(result)
                        return
                    }

                    // Banners
                    val carrusel = body.data.response.Carrusel
                    val banners = ArrayList<Banner>()
                    for (bannerServer in carrusel) banners.add(bannerServer.toBanner())
                    
                    // Badges
                    AppUtilities.saveStringInSharedPreferences(
                        context,
                        AppConstants.ZENDESK_FEATURE,
                        body.data.response.clv_chatActivo
                    )
                    val badges = HashMap<Badge.Type, Badge>()
                    badges[Badge.Type.RELEASE] = body.data.response.Badges.releaseBadge
                    badges[Badge.Type.VISIONARY] = body.data.response.Badges.visionaryBadge
                    badges[Badge.Type.COLLABORATOR_AT_HOME] =
                        body.data.response.Badges.collaboratorAtHomeBadge
                    badges[Badge.Type.POLL] = body.data.response.Badges.pollBadge
                    
                    // Convenciones
                    val domainList = ArrayList<Convencion>()
                    if (body.data.response.convencion?.isNotEmpty() == true) {
                        val convencionesList = body.data.response.convencion
                        domainList.addAll(convencionesList.map { it.toDomainConvencion() })
                        
                        val convencion = domainList[0]
                        AppUtilities.saveStringInSharedPreferences(context, AppConstants.SHARED_PREFERENCES_ID_CONVENCION, convencion.convencion_id.toString() ?: "X")
                        AppUtilities.saveStringInSharedPreferences(context, AppConstants.SHARED_PREFERENCES_TITLE_CONVENCION, convencion.nom_convencion ?: "X")
                        AppUtilities.saveStringInSharedPreferences(context, AppConstants.SHARED_PREFERENCES_PAREJA_CONVENCION, convencion.nombre_acompanante_completo ?: "X")
                        AppUtilities.saveStringInSharedPreferences(context, AppConstants.SHARED_PREFERENCES_VUELOIDA_CONVENCION, convencion.vuelo_ida ?: "X")
                        AppUtilities.saveStringInSharedPreferences(context, AppConstants.SHARED_PREFERENCES_HOTEL_CONVENCION, convencion.hotel_asignado ?: "X")
                        AppUtilities.saveStringInSharedPreferences(context, AppConstants.SHARED_PREFERENCES_CHECKIN_CONVENCION, convencion.hora_reservacion_entrada ?: "X")
                        AppUtilities.saveStringInSharedPreferences(context, AppConstants.SHARED_PREFERENCES_CHECKOUT_CONVENCION, convencion.hora_reservacion_salida ?: "X")
                        AppUtilities.saveStringInSharedPreferences(context, AppConstants.SHARED_PREFERENCES_VUELOREGRESO_CONVENCION, convencion.vuelo_regreso ?: "X")
                        AppUtilities.saveStringInSharedPreferences(context, AppConstants.SHARED_PREFERENCES_NOMBRE_COMPLETO, convencion.nombre_completo ?: "X")
                        AppUtilities.saveStringInSharedPreferences(context, AppConstants.SHARED_PREFERENCES_URL_BANNER, convencion.url_banner ?: "X")
                    }
                    
                    val homeInformation = HomeInformation(banners, badges, domainList)
                    val result: Either<Failure, HomeInformation> =
                        Either<Failure, HomeInformation>().Right(homeInformation)
                    callback.onResult(result)
                } catch (e: Exception) {
                    val failure: Failure = ServerFailure(e.message)
                    val result: Either<Failure, HomeInformation> =
                        Either<Failure, HomeInformation>().Left(failure)
                    callback.onResult(result)
                }
            }

            override fun onFailure(call: Call<GetMainInformationResponse?>, t: Throwable) {
                val failure: Failure = ServerFailure()
                val result: Either<Failure, HomeInformation> =
                    Either<Failure, HomeInformation>().Left(failure)
                callback.onResult(result)
            }
        })
    }

    override suspend fun getHelpDeskServiceAvailability(): Either<Failure, HelpDeskAvailability> {
        val employeeNumStr = AppUtilities.getStringFromSharedPreferences(
            context,
            AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR
        )
        val authHeader = AppUtilities.getStringFromSharedPreferences(
            context,
            AppConstants.SHARED_PREFERENCES_TOKEN
        )
        val clvOption = 58
        val request = HomeRequest(employeeNumStr, "", authHeader, clvOption, AppConfig.ANDROID_OS)

        return withContext(Dispatchers.IO) {
            try {
                retrofitApiCall {
                    apiService.getHelpDeskServiceAvailability(
                        authHeader,
                        ServicesConstants.GET_HELP_DESK_SERVICE_AVAILABILITY,
                        request
                    )
                }.let {
                    try {
                        val response =
                            it?.data?.response?.toHelpDeskAvailabilityDomain()
                        Either<Failure, HelpDeskAvailability>().Right(response)
                    } catch (e: Exception) {
                        Either<Failure, HelpDeskAvailability>().Left(ServerFailure())
                    }
                }
            } catch (e: Exception) {
                val error = e.getOnFailureResponse()
                val failure: Failure = GetMovementsFailure(error.name)
                Either<Failure, HelpDeskAvailability>().Left(failure)
            }
        }
    }

}
