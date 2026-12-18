package com.coppel.rhconecta.dev.views.fragments;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.coppel.rhconecta.dev.business.models.CoppelServicesPayrollVoucherDetailRequest;
import com.coppel.rhconecta.dev.business.models.VoucherResponse;
import com.coppel.rhconecta.dev.business.presenters.CoppelServicesPresenter;
import com.coppel.rhconecta.dev.business.utils.ServicesConstants;
import com.coppel.rhconecta.dev.views.activities.HomeActivity;
import com.coppel.rhconecta.dev.views.utils.AppConstants;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.coppel.rhconecta.dev.views.utils.TextUtilities;

import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_PAYROLL_OPTION;

public abstract class PayrollVoucherDetailFragment extends Fragment {

    protected HomeActivity parent;
    protected CoppelServicesPresenter coppelServicesPresenter;
    protected int option;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        Bundle bundle = getArguments();
        if (bundle != null && bundle.getString(AppConstants.BUNDLE_PAYROLL_OPTION) != null) {
            option = bundle.getInt(BUNDLE_PAYROLL_OPTION);
        }

        return super.onCreateView(inflater, container, savedInstanceState);
    }

    protected void requestPayrollVoucherDetail(VoucherResponse.FechasAguinaldo bonusDate, String email, int shippingType) {
        coppelServicesPresenter.requestPayrollVoucherDetail(parent.getProfileResponse().getColaborador(),
                email,
                ServicesConstants.CONSTANCE_TYPE_BONUS,
                2,
                shippingType,
                TextUtilities.dateFormatter(bonusDate.sfechanomina,
                        AppConstants.DATE_FORMAT_DD_MM_YYYY_MIDDLE,
                        AppConstants.DATE_FORMAT_YYYY_MM_DD_MIDDLE),
                new CoppelServicesPayrollVoucherDetailRequest.Datos(), AppUtilities.getAuthHeader(requireContext()));
    }

    // Remediacion Checkmarx 2026-12-17 (Privacy_Violation): pantalla con datos de nomina/ahorro.
    // FLAG_SECURE impide capturas de pantalla, grabacion y la vista previa en "Recientes".
    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() != null) {
            getActivity().getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    @Override
    public void onPause() {
        if (getActivity() != null) {
            getActivity().getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
        }
        super.onPause();
    }
}
