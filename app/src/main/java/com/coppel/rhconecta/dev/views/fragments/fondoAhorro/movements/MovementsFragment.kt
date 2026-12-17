package com.coppel.rhconecta.dev.views.fragments.fondoAhorro.movements

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.DividerItemDecoration
import com.coppel.rhconecta.dev.R
import com.coppel.rhconecta.dev.data.analytics.AnalyticsRepositoryImpl
import com.coppel.rhconecta.dev.databinding.FragmentMovementsBinding
import com.coppel.rhconecta.dev.presentation.common.dialog.SingleActionDialog
import com.coppel.rhconecta.dev.presentation.fondoahorro.movements.MovementsViewModel
import com.coppel.rhconecta.dev.presentation.fondoahorro.movements.utils.Event
import com.coppel.rhconecta.dev.views.activities.FondoAhorroActivity
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentGetDocument
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentLoader
import com.coppel.rhconecta.dev.views.fragments.fondoAhorro.movements.adapter.MovementsAdapter
import com.coppel.rhconecta.dev.views.fragments.fondoAhorro.movements.model.Movement
import com.coppel.rhconecta.dev.views.utils.AppConstants
import com.coppel.rhconecta.dev.views.utils.AppUtilities
import org.koin.android.viewmodel.ext.android.viewModel

class MovementsFragment : Fragment(), DialogFragmentGetDocument.OnButtonClickListener {

    private var parent: FondoAhorroActivity? = null
    private var dialogFragmentLoader: DialogFragmentLoader? = null
    private var dialogFragmentGetDocument: DialogFragmentGetDocument? = null
    private var singleActionDialog: SingleActionDialog? = null
    private val movementsViewModel: MovementsViewModel by viewModel()
    private lateinit var movementsAdapter: MovementsAdapter
    private lateinit var binding: FragmentMovementsBinding
    private lateinit var listener: OnMovementsFragmentListener
    private var analyticsRepositoryImpl: AnalyticsRepositoryImpl = AnalyticsRepositoryImpl()


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentMovementsBinding.inflate(inflater, container, false)

        binding.lifecycleOwner = viewLifecycleOwner

        @Suppress("DEPRECATION")
        setHasOptionsMenu(true)

        parent = activity as? FondoAhorroActivity
        parent?.setToolbarTitle(getString(R.string.movements))

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        movementsAdapter = MovementsAdapter { movement ->
            listener.openMovementDetail(movement)
        }.also {
            @Suppress("DEPRECATION")
            setHasOptionsMenu(true)
        }

        binding.rvMovements.run {
            addItemDecoration(DividerItemDecoration(this.context, DividerItemDecoration.VERTICAL))
            adapter = movementsAdapter
            isMotionEventSplittingEnabled = false

        }

        movementsViewModel.events.observe(viewLifecycleOwner, Observer(this::validateEvents))
        movementsViewModel.onGetAllMovements()
        analyticsRepositoryImpl.sendVisitFlow(9, 32,
            AppUtilities.getStringFromSharedPreferences(
                requireContext(),
                AppConstants.SHARED_PREFERENCES_CENTRO
            ).toInt())
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        try {
            listener = context as OnMovementsFragmentListener
        } catch (e: ClassCastException) {
            throw ClassCastException("$context must implement OnMovementsFragmentListener")
        }
    }

    override fun onDestroyView() {
        singleActionDialog?.dismiss()
        dialogFragmentLoader?.dismiss()
        dialogFragmentGetDocument?.dismiss()
        super.onDestroyView()
    }

    /**
     * Private methods
     */
    private fun validateEvents(event: Event<MovementsViewModel.MovementsListNavigation>?) {
        if (!isAdded) return
        event?.getContentIfNotHandled()?.let { navigation ->
            when (navigation) {
                is MovementsViewModel.MovementsListNavigation.ShowMovementsError -> navigation.run {
                    showWarningDialog(message)
                }
                is MovementsViewModel.MovementsListNavigation.ShowMovementsList -> navigation.run {
                    showList(movementList)
                }
                MovementsViewModel.MovementsListNavigation.HideLoading -> {
                    hideLoaderDialog()
                }
                MovementsViewModel.MovementsListNavigation.ShowLoading -> {
                    showLoaderDialog()
                }
                is MovementsViewModel.MovementsListNavigation.ShowListWithAlertEndMonth -> navigation.run {
                    showSimpleDialog(message) { showList(list) }
                }
                is MovementsViewModel.MovementsListNavigation.ShowAlertNotContinue -> navigation.run {
                    showSimpleDialog(message) { activity?.finish() }
                }
            }
        }
    }

    private fun showSimpleDialog(message: String, function: () -> Unit) {
        val hostActivity = activity
        if (!isAdded || hostActivity == null || hostActivity.isFinishing || hostActivity.isDestroyed) return

        singleActionDialog?.dismiss()
        singleActionDialog = SingleActionDialog(
            hostActivity,
            getString(R.string.alert),
            message,
            getString(R.string.accept)
        ) {
            singleActionDialog = null
            function()
        }.apply {
            setCancelable(false)
            show()
        }
    }

    private fun showLoaderDialog() {
        val hostActivity = activity
        if (!isAdded || hostActivity == null || hostActivity.isFinishing || hostActivity.isDestroyed) return

        dialogFragmentLoader = DialogFragmentLoader()
        parent?.supportFragmentManager?.let {
            dialogFragmentLoader?.show(
                it,
                DialogFragmentLoader.TAG
            )
        }
    }

    private fun hideLoaderDialog() {
        dialogFragmentLoader?.close()
        dialogFragmentLoader = null
    }

    private fun showList(movementList: List<Movement>) {
        binding.tvInformation.visibility = View.VISIBLE
        movementsAdapter.addData(movementList)
    }

    private fun showWarningDialog(message: String) {
        val hostActivity = activity
        if (!isAdded || hostActivity == null || hostActivity.isFinishing || hostActivity.isDestroyed) return

        dialogFragmentGetDocument = DialogFragmentGetDocument()
        dialogFragmentGetDocument?.apply {
            setType(DialogFragmentGetDocument.NO_REFUSE_REMOVE, parent)
            setContentText(message)
            setOnButtonClickListener(this@MovementsFragment)
            parent?.supportFragmentManager?.let {
                show(
                    it,
                    DialogFragmentGetDocument.TAG
                )
            }
        }
    }

    /**
     * View callback
     */
    @Deprecated("Deprecated in Java")
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                parent?.onBackPressedDispatcher?.onBackPressed()
                return true
            }
        }
        @Suppress("DEPRECATION")
        return super.onOptionsItemSelected(item)
    }

    /**
     * DialogFragmentGetDocument callback, used to showWarningDialog
     */
    override fun onSend(email: String?) {
    }

    override fun onAccept() {
        activity?.finish()
        dialogFragmentGetDocument?.close()
    }

    companion object {
        val TAG = MovementsFragment::class.java.simpleName
        fun newInstance(): MovementsFragment {
            return MovementsFragment()
        }
    }

    /**
     * Local Callback
     */
    interface OnMovementsFragmentListener {
        fun openMovementDetail(itemMovement: Movement)
    }
}
