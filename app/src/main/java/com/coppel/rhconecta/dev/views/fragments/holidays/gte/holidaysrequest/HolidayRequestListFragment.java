package com.coppel.rhconecta.dev.views.fragments.holidays.gte.holidaysrequest;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.ColaboratorHoliday;
import com.coppel.rhconecta.dev.databinding.FragmentSolicitudesVacacionesBinding;
import com.coppel.rhconecta.dev.views.activities.VacacionesActivity;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.BaseColaboratorListFragment;

import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAY_COLABORATOR_REQUESTS;

/**
 * Fragment that lists collaborators for the "Holiday Requests" flow.
 * All shared collaborator-list logic lives in {@link BaseColaboratorListFragment}.
 */
public class HolidayRequestListFragment extends BaseColaboratorListFragment {

    public static final String TAG = HolidayRequestListFragment.class.getSimpleName();

    public static HolidayRequestListFragment getInstance() {
        HolidayRequestListFragment fragment = new HolidayRequestListFragment();
        fragment.setArguments(new Bundle());
        return fragment;
    }

    // ── BaseColaboratorListFragment hooks ────────────────────────────────────

    @Override
    protected View inflateContentView(@NonNull LayoutInflater inflater, ViewGroup container) {
        FragmentSolicitudesVacacionesBinding binding =
                FragmentSolicitudesVacacionesBinding.inflate(inflater, container, false);
        edtSearch = binding.edtSearch;
        seleccionCentroLayout = binding.seleccionCentroLayout;
        centro = binding.centro;
        rcvSolicitudes = binding.rcvSolicitudes;
        return binding.getRoot();
    }

    @Override
    protected boolean usesTeamDataSearch() {
        return true;
    }

    @Override
    protected int getToolbarTitleResId() {
        return R.string.btn_request_holidays;
    }

    @Override
    protected void onColaboratorSelected(ColaboratorHoliday colaboratorHoliday) {
        ((VacacionesActivity) getActivity())
                .onEvent(BUNDLE_OPTION_HOLIDAY_COLABORATOR_REQUESTS, colaboratorHoliday);
    }
}
