package com.coppel.rhconecta.dev.views.fragments.Convenciones

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import coil.ImageLoader
import coil.load
import com.coppel.rhconecta.dev.business.Configuration.AppConfig
import com.coppel.rhconecta.dev.business.utils.AppImageLoader
import com.coppel.rhconecta.dev.databinding.FragmentConvencionesBinding
import com.coppel.rhconecta.dev.views.fragments.badge.BadgeUtils.isPreloadComplete
import com.coppel.rhconecta.dev.views.utils.AppConstants
import com.coppel.rhconecta.dev.views.utils.AppUtilities
import com.google.android.gms.tasks.Task
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage


class Convenciones : BottomSheetDialogFragment(){
    private var _binding: FragmentConvencionesBinding? = null
    private val binding get() = _binding!!

    val TAG: String = this::class.java.simpleName

    private lateinit var imageLoader: ImageLoader

    private lateinit var bottomSheetBehavior:BottomSheetBehavior<View>

    private lateinit var urlBanner: Uri

    companion object {

        @kotlin.jvm.JvmField
        var TAG: String = this::class.java.simpleName

        @JvmStatic
        fun newInstance(option: Int) =
            Convenciones().apply {
                arguments = Bundle().apply {

                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConvencionesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        imageLoader = AppImageLoader.create(binding.convencionImage.context)
        configFragment()
        displayConvencionData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun configFragment(){
        if (dialog is BottomSheetDialog) {
            val dialog = dialog as BottomSheetDialog
            val bottomSheet =
                dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            if (bottomSheet != null) {

                bottomSheet.background = null

                val displayMetrics = requireActivity().resources.displayMetrics
                val screenHeight = displayMetrics.heightPixels

                // Convertir el margen deseado (100dp) a píxeles (px)
                val marginInPx = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    50f, // Los 100dp que quieres restar
                    displayMetrics
                ).toInt()

                // Calcular la altura final para el Bottom Sheet (Pantalla - Margen)
                val finalHeight = screenHeight - marginInPx

                // Aplicar la altura calculada
                bottomSheet.layoutParams.height = finalHeight

                // Forzar el estado EXPANDED para que ocupe esa altura
                val behavior = BottomSheetBehavior.from(bottomSheet)
                bottomSheetBehavior = behavior
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true

            }
        }

    }


    private fun displayConvencionData() {
        try {

            val titulo: String? = AppUtilities.getStringFromSharedPreferences(
                requireContext(),
                AppConstants.SHARED_PREFERENCES_TITLE_CONVENCION
            )
            val pareja: String? = AppUtilities.getStringFromSharedPreferences(
                requireContext(),
                AppConstants.SHARED_PREFERENCES_PAREJA_CONVENCION
            )
            val vueloIda: String? = AppUtilities.getStringFromSharedPreferences(
                requireContext(),
                AppConstants.SHARED_PREFERENCES_VUELOIDA_CONVENCION
            )
            val vueloRegreso: String? = AppUtilities.getStringFromSharedPreferences(
                requireContext(),
                AppConstants.SHARED_PREFERENCES_VUELOREGRESO_CONVENCION
            )
            val hotel: String? = AppUtilities.getStringFromSharedPreferences(
                requireContext(),
                AppConstants.SHARED_PREFERENCES_HOTEL_CONVENCION
            )
            val checkIn: String? = AppUtilities.getStringFromSharedPreferences(
                requireContext(),
                AppConstants.SHARED_PREFERENCES_CHECKIN_CONVENCION
            )
            val checkOut: String? = AppUtilities.getStringFromSharedPreferences(
                requireContext(),
                AppConstants.SHARED_PREFERENCES_CHECKOUT_CONVENCION
            )
            val nombre: String? = AppUtilities.getStringFromSharedPreferences(
                requireContext(),
                AppConstants.SHARED_PREFERENCES_NOMBRE_COMPLETO
            )

            val url: String = AppUtilities.getStringFromSharedPreferences(
                requireContext(),
                AppConstants.SHARED_PREFERENCES_URL_BANNER
            )


            loadImage(url)
            binding.lblTitulo.text = titulo
            binding.lblTxtNombre.text = nombre
            binding.lblTxtPareja.text = pareja
            binding.lblTxtVueloIda.text = vueloIda
            binding.lblTxtVueloRegreso.text = vueloRegreso
            binding.lblTxtHotel.text = hotel
            binding.lblTxtCheckIn.text = checkIn
            binding.lblTxtCheckOut.text = checkOut

            binding.btnIrMicrositio.setOnClickListener {
                var links = AppUtilities.getJsonObjectFromSharedPreferences(
                    context,
                    AppConfig.ENDPOINT_LINKS
                )
                Log.i("prueba", "link: " + links)
                val micrositio = links.get("url_convencion_micrositio").asString
                val intentNew = Intent(Intent.ACTION_VIEW, Uri.parse(micrositio))
                startActivity(intentNew)
            }

        } catch (e: Exception) {
            //Log.e(TAG, "Error al mostrar datos de la convención en la UI: $e")
            Log.i("prueba", "Error al mostrar datos de la convención en la UI: $e")
        }
    }

    private fun loadImage(url: String){
        val storage = FirebaseStorage.getInstance()
        val mAuth = FirebaseAuth.getInstance()
        val url_banner = storage.reference.child(url)

        mAuth.signInAnonymously().addOnCompleteListener { task: Task<AuthResult?> ->
            if (task.isSuccessful) {
                // Obtener URL Frontal
                url_banner.getDownloadUrl()
                    .addOnSuccessListener { uri ->
                        urlBanner = uri
                        Log.i("prueba", "link: " + urlBanner)
                        binding.convencionImage.load( urlBanner, AppImageLoader.get(binding.convencionImage.context))
                    }
                    .addOnFailureListener { exception ->
                        Log.e("prueba", "Error descarga", exception)
                    }

            } else {
                Log.e("prueba", "Error al crear usuario anónimo", task.exception)
                isPreloadComplete = true
            }
        }
    }
}

