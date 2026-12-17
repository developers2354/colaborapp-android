package com.coppel.rhconecta.dev.views.fragments.badge

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import coil.ImageLoader
import coil.load
import com.coppel.rhconecta.dev.business.utils.AppImageLoader
import com.coppel.rhconecta.dev.databinding.FragmentBadgeBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment


class BadgeFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentBadgeBinding? = null
    private val binding get() = _binding!!
    val TAG: String = this::class.java.simpleName
    private lateinit var gestureDetector: GestureDetector
    private var isFlipped: Boolean = false
    private lateinit var imageLoader: ImageLoader
    private lateinit var frontAnimator: ObjectAnimator
    private lateinit var backAnimator: ObjectAnimator
    private var isAnimating: Boolean = false
    private lateinit var bottomSheetBehavior:BottomSheetBehavior<View>

    companion object {

        @kotlin.jvm.JvmField
        var TAG: String = this::class.java.simpleName

        @JvmStatic
        fun newInstance(option: Int) =
            BadgeFragment().apply {
                arguments = Bundle().apply {

                }
            }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentBadgeBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return BottomSheetDialog(requireContext())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        imageLoader = AppImageLoader.create(binding.badgeImage.context)
        getUserData()
        flipBadge()
        configFragment()
        addAnimation()
    }

    private fun getUserData() {
        //logica para obtener datos del empleado como nombre, puesto, etc
        try {
            val data = BadgeUtils.colaboratorData //carga los datos del singleton

            var colaboratorName = data!!.name.toNameTitleCase()

            binding.textBadgeName.text = colaboratorName
            binding.textBadgeNss.text = data.nss
            binding.textBadgeNumber.text = data.number
            binding.textBadgeFullName.text =
                "$colaboratorName ${data.lastName.toNameTitleCase()}"


        } catch (e: Exception) {
            Log.i("prueba", "probando valor del gafete exepcion getuserdata: $e")
        }

    }

    private fun flipBadge() {

        if (!isFlipped) {

            binding.badgeImage.load(BadgeUtils.badgeFrontUri, AppImageLoader.get(binding.badgeImage.context))

            binding.textBadgeName.visibility = View.VISIBLE
            binding.textBadgeNss.visibility = View.GONE
            binding.textBadgeNumber.visibility = View.GONE
            binding.textBadgeFullName.visibility = View.GONE
        } else {

            binding.badgeImage.load(BadgeUtils.badgeReverseUri, AppImageLoader.get(binding.badgeImage.context))

            binding.textBadgeName.visibility = View.GONE
            binding.textBadgeNss.visibility = View.VISIBLE
            binding.textBadgeNumber.visibility = View.VISIBLE
            binding.textBadgeFullName.visibility = View.VISIBLE
        }

        isFlipped = !isFlipped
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
        val scale = requireContext().resources.displayMetrics.density

        binding.badgeCardImage.cameraDistance = 8000 * scale

        binding.badgeCardImage.elevation = 31f
        binding.badgeShadowWrapper.elevation = 30f
        binding.badgeShadowWrapper.alpha = 0.45f

        binding.textBadgeName.setTextColor(Color.parseColor("#" + BadgeUtils.textColor))


        if(BadgeUtils.qrValidation.equals("NO")){
            val displayMetrics = requireActivity().resources.displayMetrics
            val screenHeight = displayMetrics.heightPixels
            binding.textBadgeFullName.setTranslationY(-screenHeight * 0.06f)
        }


    }

    private fun addAnimation(){
        // Voltear de frente a reverso
        frontAnimator = ObjectAnimator.ofFloat(binding.badgeCardImage, "rotationY", 0f, 90f).apply {
            duration = 500
            interpolator = AccelerateInterpolator()
        }

        backAnimator = ObjectAnimator.ofFloat(binding.badgeCardImage, "rotationY", -90f, 0f).apply {
            duration = 500
            interpolator = DecelerateInterpolator()
        }

        frontAnimator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                _binding?.apply {
                    // Ejecuta la lógica del cambio de imagen en el punto medio
                    flipBadge()
                    // Inicia la segunda mitad de la animación
                    backAnimator.start()
                }
            }

        })

        backAnimator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                // Vuelve a permitir nuevos gestos
                _binding?.let {
                    isAnimating = false
                    hideShadow()
                }
            }
        })

        // Inicializa el detector de gestos con una clase anónima
        gestureDetector =
            GestureDetector(requireContext(), object : GestureDetector.SimpleOnGestureListener() {
                private val SWIPE_THRESHOLD = 100
                private val SWIPE_VELOCITY_THRESHOLD = 100

                override fun onDown(e: MotionEvent): Boolean {
                    return true
                }

                override fun onFling(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    velocityX: Float,
                    velocityY: Float
                ): Boolean {
                    val diffX = e2.x - (e1?.x ?: 0f)
                    val diffY = e2.y - (e1?.y ?: 0f)


                    if (Math.abs(diffX) > Math.abs(diffY) && Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(
                            velocityX
                        ) > SWIPE_VELOCITY_THRESHOLD
                    ) {
                        if (diffX > 0) {
                            // Lógica para el deslizamiento a la derecha
                            frontAnimator.setFloatValues(0f, 90f)
                            backAnimator.setFloatValues(-90f, 0f)
                            flipCard()
                            return true
                        } else {
                            // Lógica para el deslizamiento a la izquierda
                            frontAnimator.setFloatValues(0f, -90f) // Gira a la izquierda
                            backAnimator.setFloatValues(90f, 0f)  // Regresa desde la derecha
                            flipCard()
                            return true
                        }
                    }
                    return false
                }
            })

        // Adjunta el detector de gestos a la raiz del fragmento y desactiva el draggable
        binding.root.setOnTouchListener { _, event ->
            //Calcular la posicion del toque
            val touchX = event.rawX
            val touchY = event.rawY

            val badgeLocation = IntArray(2)
            binding.badgeCardImage.getLocationOnScreen(badgeLocation)

            val badgeX = badgeLocation[0]
            val badgeY = badgeLocation[1]
            val badgeWidth = binding.badgeCardImage.width
            val badgeHeight = binding.badgeCardImage.height

            // Comprobar si el toque está dentro del badgeCardImage
            val isTouchInsideBadge = touchX >= badgeX && touchX <= badgeX + badgeWidth &&
                    touchY >= badgeY && touchY <= badgeY + badgeHeight

            when(event.action){
                MotionEvent.ACTION_DOWN -> {
                    if (isTouchInsideBadge){
                        bottomSheetBehavior.isDraggable = false
                        gestureDetector.onTouchEvent(event)
                        return@setOnTouchListener true
                    }
                }
                MotionEvent.ACTION_UP , MotionEvent.ACTION_CANCEL -> {
                    bottomSheetBehavior.isDraggable = true
                    if (isTouchInsideBadge){
                        gestureDetector.onTouchEvent(event)
                        return@setOnTouchListener true
                    }
                }
                MotionEvent.ACTION_MOVE -> {
                    if(!bottomSheetBehavior.isDraggable){
                        gestureDetector.onTouchEvent(event)
                        return@setOnTouchListener true
                    }
                }
            }
            return@setOnTouchListener false
        }

    }

    private fun hideShadow() {
        _binding?.apply {
            if (isAnimating) {
                badgeShadowWrapper.animate().alpha(0f).setDuration(100).withEndAction {
                    _binding?.badgeShadowWrapper?.visibility = View.GONE
                }
                badgeShadowWrapper.elevation = 0f
                badgeCardImage.elevation = 0f
            } else {
                badgeShadowWrapper.visibility = View.VISIBLE
                badgeShadowWrapper.animate().alpha(0.45f).setDuration(300)
                badgeShadowWrapper.elevation = 30f
                badgeCardImage.elevation = 31f
            }
        }
    }

    private fun flipCard() {
        if (isAnimating) return
        isAnimating = true
        hideShadow()
        frontAnimator.start()
    }

    fun String.toNameTitleCase(): String {

        if (this.isNullOrEmpty()) {
            return this
        }

        val lowerCaseString = this.lowercase()

        //    filterNot { it.isBlank() } elimina cualquier espacio extra que pueda haber.
        val words = lowerCaseString.split(' ').filterNot { it.isBlank() }

        val titleCaseWords = words.map { word ->
            if (word.isNotEmpty()) {
                val firstChar = word.substring(0, 1).uppercase()
                val restOfWord = word.substring(1)
                firstChar + restOfWord
            } else {
                word
            }
        }
        return titleCaseWords.joinToString(" ")
    }

    override fun onDestroyView() {

        if (::frontAnimator.isInitialized) frontAnimator.cancel()
        if (::backAnimator.isInitialized) backAnimator.cancel()
        _binding?.badgeCardImage?.clearAnimation()
        _binding?.badgeShadowWrapper?.clearAnimation()

        super.onDestroyView()
        // Clean up the binding
        _binding = null
    }
}