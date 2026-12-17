package com.coppel.rhconecta.dev.views.fragments.holidays.gte.aditionaldays;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.ColaboratorHoliday;
import com.coppel.rhconecta.dev.databinding.FragmentAditionaldaysListBinding;
import com.coppel.rhconecta.dev.views.activities.VacacionesActivity;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.BaseColaboratorListFragment;

import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAY_ADITIONAL_COLABORATOR_REQUESTS;

/**
 * Fragment that lists collaborators for the "Additional Days" holiday flow.
 * All shared collaborator-list logic lives in {@link BaseColaboratorListFragment}.
 */
public class HolidayAditionalDayListFragment extends BaseColaboratorListFragment {

    public static final String TAG = HolidayAditionalDayListFragment.class.getSimpleName();

    public static HolidayAditionalDayListFragment getInstance() {
        HolidayAditionalDayListFragment fragment = new HolidayAditionalDayListFragment();
        fragment.setArguments(new Bundle());
        return fragment;
    }

    // ── BaseColaboratorListFragment hooks ────────────────────────────────────

    @Override
    protected View inflateContentView(@NonNull LayoutInflater inflater, ViewGroup container) {
        FragmentAditionaldaysListBinding binding =
                FragmentAditionaldaysListBinding.inflate(inflater, container, false);
        edtSearch = binding.edtSearch;
        seleccionCentroLayout = binding.seleccionCentroLayout;
        centro = binding.centro;
        rcvSolicitudes = binding.rcvSolicitudes;
        return binding.getRoot();
    }

    @Override
    protected int getToolbarTitleResId() {
        return R.string.title_add_aditional_days_toolbar;
    }

    @Override
    protected void onColaboratorSelected(ColaboratorHoliday colaboratorHoliday) {
        ((VacacionesActivity) getActivity())
                .onEvent(BUNDLE_OPTION_HOLIDAY_ADITIONAL_COLABORATOR_REQUESTS, colaboratorHoliday);
    }
}
