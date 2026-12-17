package com.coppel.rhconecta.dev.views.fragments.holidays.gte;


import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.interfaces.IServicesContract;
import com.coppel.rhconecta.dev.business.presenters.CoppelServicesPresenter;
import com.coppel.rhconecta.dev.business.utils.ServicesError;
import com.coppel.rhconecta.dev.business.utils.ServicesResponse;
import com.coppel.rhconecta.dev.databinding.MenuHolidaysGteFragmentBinding;
import com.coppel.rhconecta.dev.resources.db.models.HomeMenuItem;
import com.coppel.rhconecta.dev.views.activities.VacacionesActivity;
import com.coppel.rhconecta.dev.views.adapters.IconsMenuRecyclerAdapter;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentLoader;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.aditionaldays.HolidayAditionalDayListFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.calendar.HolidayCalendarListFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.holidaysrequest.HolidayRequestListFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.substitutions.HolidaySubstitutionsFragment;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.coppel.rhconecta.dev.views.utils.HolidayRoleUtils;
import com.coppel.rhconecta.dev.views.utils.MenuUtilities;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

//import butterknife.BindView;
//import butterknife.ButterKnife;

import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_HOLIDAYS_MANAGER_REQUEST;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_HOLIDAYS_MANAGER_REQUEST_MESSAGE;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_HOLIDAYS_MANAGER_CALENDAR;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_HOLIDAYS_MANAGER_CALENDAR_MESSAGE;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_HOLIDAYS_MANAGER_ADDITIONAL;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_HOLIDAYS_MANAGER_ADDITIONAL_MESSAGE;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.YES;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_ADITIONAL_DAYS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_CALENDAR_GRAL;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_HOLIDAY_REQUESTS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_SUBSTITUTIONS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_HOLIDAYS_ROLE;

/**
 * A simple {@link Fragment} subclass.
 */
public class HolidaysMenuGteFragment extends Fragment implements  View.OnClickListener, IServicesContract.View, IconsMenuRecyclerAdapter.OnItemClick {

    public static final String TAG = HolidaysMenuGteFragment.class.getSimpleName();
    private static final String HOLIDAYS_ROLE_SUBSTITUTE = "SUBSTITUTE";
    private VacacionesActivity parent;
    //@BindView(R.id.btnRequest)
    Button btnRequest;
    //@BindView(R.id.btnAditionals)
    Button btnAditionals;
    //@BindView(R.id.btnCalendar)
    Button btnCalendar;
    //@BindView(R.id.rcvOptions)
    RecyclerView rcvOptions;
    private List<HomeMenuItem> menuItems;
    private IconsMenuRecyclerAdapter iconsMenuRecyclerAdapter;
    private DialogFragmentLoader dialogFragmentLoader;
    private CoppelServicesPresenter coppelServicesPresenter;

    private long mLastClickTime = 0;

    private MenuHolidaysGteFragmentBinding binding;
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        //View view = inflater.inflate(R.layout.menu_holidays_gte_fragment, container, false);
        //ButterKnife.bind(this, view);
        binding = MenuHolidaysGteFragmentBinding.inflate(inflater, container, false);
        View view = binding.getRoot();
        btnRequest = binding.btnRequest;
        btnAditionals = binding.btnAditionals;
        btnCalendar = binding.btnCalendar;
        rcvOptions = binding.rcvOptions;

        setHasOptionsMenu(true);
        parent = (VacacionesActivity) getActivity();
        // En modo suplencia (solo suplente o rol dual) se indica en el titulo con que contexto se esta trabajando.
        parent.setToolbarTitle(getString(
                HolidayRoleUtils.isSubstituteRoleActive(requireContext())
                        ? R.string.title_substitute_holidays
                        : R.string.title_admin_holidays));

        coppelServicesPresenter = new CoppelServicesPresenter(this, parent);
        btnRequest.setOnClickListener(this);
        btnAditionals.setOnClickListener(this);
        btnCalendar.setOnClickListener(this);

        /**Se inicia menu con iconos**/
        rcvOptions.setHasFixedSize(true);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getContext(), 2);
        rcvOptions.setLayoutManager(gridLayoutManager);
        menuItems = new ArrayList<>();
        menuItems.addAll(MenuUtilities.getHolidaysManagerMenu(parent));
        removeManagerOnlyOptionsForSubstitute();
        removeAdditionalDaysWhenDisabled();
        iconsMenuRecyclerAdapter = new IconsMenuRecyclerAdapter(250,parent, menuItems,true);
        iconsMenuRecyclerAdapter.setOnItemClick(this);
        rcvOptions.setAdapter(iconsMenuRecyclerAdapter);
        requireActivity().getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Verifica la pila de fragments
                if (getChildFragmentManager().getBackStackEntryCount() == 0) {
                    // Si no hay fragments en la pila, cierra la Activity
                    requireActivity().finish();
                } else {
                    // Si hay fragments en la pila, regresa al fragment anterior
                    getChildFragmentManager().popBackStack();
                }
            }
        });

        return view;
    }

    private void removeManagerOnlyOptionsForSubstitute() {
        String holidayRole = AppUtilities.getStringFromSharedPreferences(requireContext(), SHARED_PREFERENCES_HOLIDAYS_ROLE);
        if (!HOLIDAYS_ROLE_SUBSTITUTE.equalsIgnoreCase(holidayRole)) {
            return;
        }

        Iterator<HomeMenuItem> iterator = menuItems.iterator();
        while (iterator.hasNext()) {
            String option = iterator.next().getTAG();
            // El suplente ve Solicitudes de vacaciones y Calendario (con el equipo del gerente suplido);
            // Dias adicionales y Suplencias siguen siendo solo del gerente.
            if (OPTION_ADITIONAL_DAYS.equals(option)
                    || OPTION_SUBSTITUTIONS.equals(option)) {
                iterator.remove();
            }
        }
    }

    /** Igual que en la web: si la bandera global "Dias adicionales" esta apagada no se muestra la opcion. */
    private void removeAdditionalDaysWhenDisabled() {
        if (HolidayRoleUtils.isAdditionalDaysEnabled()) {
            return;
        }
        Iterator<HomeMenuItem> iterator = menuItems.iterator();
        while (iterator.hasNext()) {
            if (OPTION_ADITIONAL_DAYS.equals(iterator.next().getTAG())) {
                iterator.remove();
            }
        }
        btnAditionals.setVisibility(View.GONE);
    }


    @Override
    public void onItemClick(String tag) {

        if (SystemClock.elapsedRealtime() - mLastClickTime < 1000){
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();

        switch (tag) {

            case OPTION_HOLIDAY_REQUESTS:
                if (AppUtilities.getStringFromSharedPreferences(requireContext(), BLOCK_HOLIDAYS_MANAGER_REQUEST).equals(YES)) {
                    AppUtilities.showBlockDialog(AppUtilities.getStringFromSharedPreferences(requireContext(), BLOCK_HOLIDAYS_MANAGER_REQUEST_MESSAGE), getString(R.string.attention), getString(R.string.accept), getChildFragmentManager());
                } else {
                    parent.replaceFragment(new HolidayRequestListFragment(), HolidayRequestListFragment.TAG);
                }
                break;
            case OPTION_CALENDAR_GRAL:
                if (AppUtilities.getStringFromSharedPreferences(requireContext(), BLOCK_HOLIDAYS_MANAGER_CALENDAR).equals(YES)) {
                    AppUtilities.showBlockDialog(AppUtilities.getStringFromSharedPreferences(requireContext(), BLOCK_HOLIDAYS_MANAGER_CALENDAR_MESSAGE), getString(R.string.attention), getString(R.string.accept), getChildFragmentManager());
                } else {
                    parent.replaceFragment(new HolidayCalendarListFragment(), HolidayCalendarListFragment.TAG);
                }
                break;

            case OPTION_ADITIONAL_DAYS:
                if (!HolidayRoleUtils.isAdditionalDaysEnabled()) {
                    break;
                }
                if (AppUtilities.getStringFromSharedPreferences(requireContext(), BLOCK_HOLIDAYS_MANAGER_ADDITIONAL).equals(YES)) {
                    AppUtilities.showBlockDialog(AppUtilities.getStringFromSharedPreferences(requireContext(), BLOCK_HOLIDAYS_MANAGER_ADDITIONAL_MESSAGE), getString(R.string.attention), getString(R.string.accept), getChildFragmentManager());
                } else {
                    parent.replaceFragment(new HolidayAditionalDayListFragment(), HolidayRequestListFragment.TAG);
                }
                break;
            case OPTION_SUBSTITUTIONS:
                parent.replaceFragment(new HolidaySubstitutionsFragment(), HolidaySubstitutionsFragment.TAG);
                break;
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }




    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                parent.onBackPressed();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onClick(View view) {

        if (SystemClock.elapsedRealtime() - mLastClickTime < 1200){
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();

        if(view == btnRequest){
            parent.replaceFragment(new HolidayRequestListFragment(), HolidayRequestListFragment.TAG);
        } else if (view == btnAditionals && HolidayRoleUtils.isAdditionalDaysEnabled()) {
            parent.replaceFragment(new HolidayAditionalDayListFragment(), HolidayRequestListFragment.TAG);
        } else if (view == btnCalendar) {
            parent.replaceFragment(new HolidayCalendarListFragment(), HolidayCalendarListFragment.TAG);
        }

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);


    }


    @Override
    public void showResponse(ServicesResponse response) {

    }

    @Override
    public void showError(ServicesError coppelServicesError) {

    }

    @Override
    public void showProgress() {
        dialogFragmentLoader = new DialogFragmentLoader();
        dialogFragmentLoader.show(parent.getSupportFragmentManager(), DialogFragmentLoader.TAG);
    }

    @Override
    public void hideProgress() {
        if(dialogFragmentLoader != null) dialogFragmentLoader.close();
    }
}
