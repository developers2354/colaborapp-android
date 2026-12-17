package com.coppel.rhconecta.dev.data.substitutions

import com.coppel.rhconecta.dev.data.substitutions.model.GetSubstitutionDepartmentsResponse
import com.coppel.rhconecta.dev.data.substitutions.model.GetCurrentSubstitutionResponse
import com.coppel.rhconecta.dev.data.substitutions.model.ModifySubstitutionResponse
import com.coppel.rhconecta.dev.data.substitutions.model.SaveSubstitutionRequest
import com.coppel.rhconecta.dev.data.substitutions.model.SearchSubstitutionWorkersResponse
import com.coppel.rhconecta.dev.data.substitutions.model.UpdateSubstitutionRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Url

interface SubstitutionsApiService {

    @GET
    suspend fun getDepartments(
        @Url url: String,
        @Header("Authorization") token: String,
        @Header("X-Coppel-Date-Request") dateRequest: String,
        @Header("X-Coppel-Latitude") latitude: String,
        @Header("X-Coppel-Longitude") longitude: String,
        @Header("X-Coppel-TransactionId") transactionId: String
    ): Response<GetSubstitutionDepartmentsResponse>

    @GET
    suspend fun searchWorkers(
        @Url url: String,
        @Header("Authorization") token: String,
        @Header("X-Coppel-Date-Request") dateRequest: String,
        @Header("X-Coppel-Latitude") latitude: String,
        @Header("X-Coppel-Longitude") longitude: String,
        @Header("X-Coppel-TransactionId") transactionId: String
    ): Response<SearchSubstitutionWorkersResponse>

    @GET
    suspend fun getCurrentSubstitution(
        @Url url: String,
        @Header("Authorization") token: String,
        @Header("X-Coppel-Date-Request") dateRequest: String,
        @Header("X-Coppel-Latitude") latitude: String,
        @Header("X-Coppel-Longitude") longitude: String,
        @Header("X-Coppel-TransactionId") transactionId: String
    ): Response<GetCurrentSubstitutionResponse>

    @DELETE
    suspend fun deleteSubstitution(
        @Url url: String,
        @Header("Authorization") token: String,
        @Header("X-Coppel-Date-Request") dateRequest: String,
        @Header("X-Coppel-Latitude") latitude: String,
        @Header("X-Coppel-Longitude") longitude: String,
        @Header("X-Coppel-TransactionId") transactionId: String
    ): Response<ModifySubstitutionResponse>

    @PATCH
    @Headers("Content-Type: application/json")
    suspend fun updateSubstitutionExpiration(
        @Url url: String,
        @Header("Authorization") token: String,
        @Body request: UpdateSubstitutionRequest
    ): Response<ModifySubstitutionResponse>

    @POST
    @Headers("Content-Type: application/json")
    suspend fun saveSubstitution(
        @Url url: String,
        @Header("Authorization") token: String,
        @Body request: SaveSubstitutionRequest
    ): Response<Unit>
}
