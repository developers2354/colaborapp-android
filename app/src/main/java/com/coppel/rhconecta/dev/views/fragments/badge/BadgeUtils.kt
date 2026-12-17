package com.coppel.rhconecta.dev.views.fragments.badge

import android.content.Context
import android.net.Uri
import android.util.Log
import coil.ImageLoader
import coil.request.ImageRequest
import com.coppel.rhconecta.dev.business.Configuration.AppConfig
import com.coppel.rhconecta.dev.business.utils.AppImageLoader
import com.coppel.rhconecta.dev.views.utils.AppConstants
import com.coppel.rhconecta.dev.views.utils.AppUtilities
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import com.google.gson.JsonArray
import io.realm.Realm.getApplicationContext



typealias BadgeLoadCallback = () -> Unit


data class BadgeData(
    val number: String,
    val name: String,
    val lastName: String,
    val nss: String,
    val company: String
)


object BadgeUtils{

    var badgeFrontUri: Uri? = null
    var badgeReverseUri: Uri? = null
    var colaboratorData: BadgeData? = null
    var isPreloadComplete: Boolean = false

    private var badgeCompanyURL: String = ""
    private var badgeCompanyReverseURL: String = ""

    var qrValidation: String = ""

    var textColor: String = ""

    public fun clearState() {
        Log.d("prueba", "Reiniciando estado del Singleton tras cierre de sesión.")

        // Reiniciar todas las propiedades de sesión y estado
        badgeFrontUri = null
        badgeReverseUri = null
        colaboratorData = null
        isPreloadComplete = false

        // Las URLs internas (privadas) también deben ser reseteadas
        badgeCompanyURL = ""
        badgeCompanyReverseURL = ""
    }

    fun startBadgePreload(context: Context, callback: BadgeLoadCallback) {

        if (isPreloadComplete) {
            Log.e("prueba", "segunda entrada por menu ya cargado")
            callback()
            return
        }

        val data = extractCollaboratorData(context)
        colaboratorData = data

        val generalConfiguration = AppUtilities.getJsonObjectFromSharedPreferences(
            context,
            AppConfig.ENDPOINT_GENERAL_CONFIGURATION
        )
        val empresasString : String  = generalConfiguration.get("Empresas_Gafete")?.asString ?: ""
        val listaEmpresas = empresasString.split(",").map { it.trim() }
        val block = data.company !in listaEmpresas

        if (block) {
            isPreloadComplete = true
            Log.e("prueba", "Bloqueo del icono de gafete")
            callback()
            return
        }

        if (data.company.isNotEmpty()) {
            extractBadgeUrls(context, data.company)
            if (badgeCompanyURL.isEmpty()) {
                Log.e("prueba", "ERROR: No se encontró configuración de imagen para la empresa ${data.company}")
                isPreloadComplete = true
                callback()
                return
            }
            fetchUrisAndNotify(context, callback)
        } else {
            isPreloadComplete = true
            callback()
        }
    }

    private fun extractCollaboratorData(context: Context): BadgeData {

        val number = AppUtilities.getStringFromSharedPreferences(context, AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR)
        val name = AppUtilities.getStringFromSharedPreferences(context, AppConstants.SHARED_PREFERENCES_NOMBRE_COLABORADOR)
        val lastName = AppUtilities.getStringFromSharedPreferences(context, AppConstants.SHARED_PREFERENCES_APELLIDOP)
        val nss = AppUtilities.getStringFromSharedPreferences(context, AppConstants.SHARED_PREFERENCES_NSS)
        val company = AppUtilities.getStringFromSharedPreferences(context, AppConstants.SHARED_PREFERENCES_NUM_EMPRESA)

        return BadgeData(number, name, lastName, nss, company)
    }

    private fun extractBadgeUrls(context: Context, colaboratorCompany: String) {
        val generalConfiguration = AppUtilities.getJsonObjectFromSharedPreferences(
            context,
            AppConfig.ENDPOINT_GENERAL_CONFIGURATION
        )
        val badgeArray: JsonArray = generalConfiguration.get("Gafetes").asJsonArray

        badgeArray.forEach { badge ->
            val badgeObject = badge.asJsonObject
            val companies = badgeObject.get("empresas").asJsonArray
            companies.forEach { company ->
                if (company.asString == colaboratorCompany) {
                    badgeCompanyURL = badgeObject.get("url").asString
                    badgeCompanyReverseURL = badgeObject.get("url_reverso").asString
                    textColor = badgeObject.get("color").asString
                    qrValidation = badgeObject.get("validacion_qr").asString
                    return
                }
            }
        }
    }

    private fun fetchUrisAndNotify(context: Context, callback: BadgeLoadCallback){
        try {
            val storage = FirebaseStorage.getInstance()
            val imageFront = storage.reference.child(badgeCompanyURL)
            val imageBack = storage.reference.child(badgeCompanyReverseURL)
            val mAuth = FirebaseAuth.getInstance()

            var urisReadyCount = 0

            val imageLoader = AppImageLoader.get(context.applicationContext)

            // Función auxiliar para verificar si ambas URLs terminaron de obtenerse
            val checkCompletion: () -> Unit = {
                urisReadyCount++
                if (urisReadyCount == 2) {

                    isPreloadComplete = true
                    callback()
                }
            }

            mAuth.signInAnonymously().addOnCompleteListener { task: Task<AuthResult?> ->
                if (task.isSuccessful) {

                    // Obtener URL Frontal
                    imageFront.getDownloadUrl()
                        .addOnSuccessListener { uri ->
                            badgeFrontUri = uri
                            preloadBadgeImage(context, uri, imageLoader)
                            checkCompletion()
                        }
                        .addOnFailureListener { exception ->
                            Log.e("prueba", "Error descarga frontal", exception)
                            checkCompletion()
                        }

                    // Obtener URL Reversa
                    imageBack.getDownloadUrl()
                        .addOnSuccessListener { uri ->
                            badgeReverseUri = uri
                            preloadBadgeImage(context, uri, imageLoader)
                            checkCompletion()
                        }
                        .addOnFailureListener { exception ->
                            Log.e("prueba", "Error descarga reversa", exception)
                            checkCompletion()
                        }
                } else {
                    Log.e("prueba", "Error al crear usuario anónimo", task.exception)
                    isPreloadComplete = true
                    callback()
                }
            }
        } catch (e : Exception){
            Log.e("prueba", "Excepción en fetchUrisAndNotify", e)
            isPreloadComplete = true
            callback()
        }
    }

    private fun preloadBadgeImage(context: Context, uri: Uri, imageLoader: ImageLoader) {
        val request = ImageRequest.Builder(context)
            .data(uri)
            .build()
        //Carga en un hilo la imagen
        imageLoader.enqueue(request)

    }
}