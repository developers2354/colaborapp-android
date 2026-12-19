package com.coppel.rhconecta.dev.views.activities;

import java.io.Serializable;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_COLABORATOR_SCHEDULE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_DATA_HOLIDAYS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAYREQUESTS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAYREQUESTS_DETAIL;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAYS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAY_ADITIONAL_COLABORATOR_REQUESTS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAY_CALENDAR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAY_CALENDAR_COLABORATOR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAY_CALENDAR_PERIODS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAY_CALENDAR_PROPOSED;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAY_COLABORATOR_REQUESTS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAY_MENU_GTE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAY_REQUESTS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAY_SPLICE_CALENDAR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_AUTHORIZE_REQUEST;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.analytics.time.AnalyticsTimeAppCompatActivity;
import com.coppel.rhconecta.dev.business.interfaces.IScheduleOptions;
import com.coppel.rhconecta.dev.business.models.CalendarProposedData;
import com.coppel.rhconecta.dev.business.models.ColaboratorHoliday;
import com.coppel.rhconecta.dev.business.models.ConfigurationHolidaysData;
import com.coppel.rhconecta.dev.business.models.HolidayPeriod;
import com.coppel.rhconecta.dev.business.models.SpliceSelectedVO;
import com.coppel.rhconecta.dev.business.utils.Command;
import com.coppel.rhconecta.dev.business.utils.OnEventListener;
import com.coppel.rhconecta.dev.databinding.ActivityVacacionesBinding;
import com.coppel.rhconecta.dev.presentation.common.extension.IntentExtension;
import com.coppel.rhconecta.dev.views.customviews.ZendeskInboxView;
import com.coppel.rhconecta.dev.views.fragments.holidays.colaborator.ColaboratorHolidaysFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.colaborator.ColaboratorHolidaysScheduleFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.colaborator.DetailPeriodFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.HolidaysMenuGteFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.aditionaldays.ColaboratorAditionalDaysHolidaysFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.calendar.ColaboratorCalendarGralHolidaysFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.calendar.ColaboratorCalendarGralPeriodsHolidaysFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.calendar.HolidayCalendarListFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.calendar.HolidaySpliceCalendarListFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.holidaysrequest.ColaboratorCalendarHolidaysFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.holidaysrequest.ColaboratorRequestHolidaysFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.holidaysrequest.HolidayRequestListFragment;
import com.coppel.rhconecta.dev.views.utils.ZendeskStatusCallBack;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class VacacionesActivity extends AnalyticsTimeAppCompatActivity implements OnEventListener, IScheduleOptions, ZendeskStatusCallBack {

    //@BindView(R.id.toolbar)
    Toolbar toolbar;
    //@BindView(R.id.titleToolbar)
    AppCompatTextView tvTitleToolbar;
    //@BindView(R.id.zendeskInbox)
    ZendeskInboxView zendeskInbox;
    private FragmentManager childFragmentManager;
    private FragmentTransaction fragmentTransaction;
    private String TAG_FRAGMENT;
    private Object data;
    private String titleActivity;
    private boolean isOpenMenuToolbar;
    private Fragment currentFragment;
    private ActivityVacacionesBinding binding;

    //@BindView(R.id.eliminateOption)
    TextView eliminateOption;
    //@BindView(R.id.authorizeOption)
    TextView authorizeOption;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (com.coppel.rhconecta.dev.BuildConfig.ENABLE_SECURE_FLAG) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        }
        binding = ActivityVacacionesBinding.inflate(LayoutInflater.from(this));
        setContentView(binding.getRoot());
        applyKeyboardInsets();

        toolbar = binding.appBarMain.toolbar;
        tvTitleToolbar = binding.appBarMain.titleToolbar;
        zendeskInbox = binding.appBarMain.zendeskInbox;
        eliminateOption = binding.appBarMain.eliminateOption;
        authorizeOption = binding.appBarMain.authorizeOption;


        //setContentView(R.layout.activity_vacaciones);
        //ButterKnife.bind(this);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null){
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
        }

        TAG_FRAGMENT = IntentExtension.getStringExtra(getIntent(), BUNDLE_OPTION_HOLIDAYS);
        data = IntentExtension.<Serializable>getSerializableExtra(getIntent(), BUNDLE_OPTION_DATA_HOLIDAYS,
                ConfigurationHolidaysData.class, HolidayPeriod.class, ColaboratorHoliday.class,
                CalendarProposedData.class, SpliceSelectedVO.class);

        childFragmentManager = getSupportFragmentManager();
        fragmentTransaction = childFragmentManager.beginTransaction();
        if (savedInstanceState == null) {
            onEvent(TAG_FRAGMENT, data);
        } else {
            // Android recreo la actividad (ej. cambio de modo claro/oscuro): el FragmentManager ya
            // restauro la pila de pantallas. Antes se volvia a abrir la pantalla inicial encima,
            // lo que regresaba al usuario al inicio y duplicaba pantallas en la pila.
            currentFragment = childFragmentManager.findFragmentById(R.id.contentFragment);
            dismissRestoredDialogs(childFragmentManager);
        }
        zendeskInbox.setOnClickListener(view -> clickZendesk());
        this.getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (childFragmentManager.getBackStackEntryCount() == 1) {
                    finish(); // Cierra la actividad si no hay más fragments en la pila
                } else if (childFragmentManager.getBackStackEntryCount() > 1)  {
                    childFragmentManager.popBackStack();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        setCallBackAndRefreshStatus(this);
    }

    public void setToolbarTitle(String title) {
        titleActivity = title;
        tvTitleToolbar.setText(title);
    }

    @Override
    public void onEvent(String tag,Object data) {

        currentFragment = null;
        switch (tag) {
            case BUNDLE_OPTION_COLABORATOR_SCHEDULE:
                currentFragment = ColaboratorHolidaysScheduleFragment.getInstance((ConfigurationHolidaysData)data);
                replaceFragment(currentFragment, ColaboratorHolidaysScheduleFragment.TAG);
                break;
            case BUNDLE_OPTION_HOLIDAYREQUESTS:
                replaceFragment(new ColaboratorHolidaysFragment(), ColaboratorHolidaysScheduleFragment.TAG);
                break;

            case BUNDLE_OPTION_HOLIDAYREQUESTS_DETAIL:
                replaceFragment(DetailPeriodFragment.getInstance((HolidayPeriod) data), DetailPeriodFragment.TAG);
                break;

            case BUNDLE_OPTION_HOLIDAY_MENU_GTE:
                replaceFragment(new HolidaysMenuGteFragment(), HolidaysMenuGteFragment.TAG);
                break;

            case BUNDLE_OPTION_HOLIDAY_REQUESTS:
                replaceFragment(new HolidayRequestListFragment(), HolidayRequestListFragment.TAG);
                break;


            case BUNDLE_OPTION_HOLIDAY_COLABORATOR_REQUESTS:
                replaceFragment(ColaboratorRequestHolidaysFragment.getInstance((ColaboratorHoliday)data), ColaboratorRequestHolidaysFragment.TAG);
                break;

            case BUNDLE_OPTION_HOLIDAY_ADITIONAL_COLABORATOR_REQUESTS:
                replaceFragment(ColaboratorAditionalDaysHolidaysFragment.getInstance((ColaboratorHoliday)data), ColaboratorAditionalDaysHolidaysFragment.TAG);
                break;

            case BUNDLE_OPTION_HOLIDAY_CALENDAR_PROPOSED:
                replaceFragment(ColaboratorCalendarHolidaysFragment.getInstance((CalendarProposedData)data), ColaboratorCalendarHolidaysFragment.TAG);
                break;


            case BUNDLE_OPTION_HOLIDAY_CALENDAR:

                currentFragment = HolidayCalendarListFragment.getInstance();
                replaceFragment(currentFragment, HolidayCalendarListFragment.TAG);
                break;

            case BUNDLE_OPTION_HOLIDAY_SPLICE_CALENDAR:
                replaceFragment(HolidaySpliceCalendarListFragment.getInstance((SpliceSelectedVO)data), HolidaySpliceCalendarListFragment.TAG);
                break;


            case BUNDLE_OPTION_HOLIDAY_CALENDAR_COLABORATOR:

                currentFragment = ColaboratorCalendarGralHolidaysFragment.getInstance((CalendarProposedData) data);
                replaceFragment(currentFragment, ColaboratorCalendarGralHolidaysFragment.TAG);
                break;

            case BUNDLE_OPTION_HOLIDAY_CALENDAR_PERIODS:
                replaceFragment(ColaboratorCalendarGralPeriodsHolidaysFragment.getInstance((CalendarProposedData) data), ColaboratorCalendarGralPeriodsHolidaysFragment.TAG);
                break;


        }
    }

    /**
     * GlobalUIManger solo reserva el espacio de las barras del sistema, por lo que el teclado tapaba
     * los campos (ej. comentarios al reagendar). Solo en vacaciones se reserva tambien el espacio
     * del teclado mientras esta abierto; el contenido con scroll se desplaza al campo con foco.
     */
    private void applyKeyboardInsets() {
        View decorView = getWindow().getDecorView();
        ViewCompat.setOnApplyWindowInsetsListener(decorView, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = windowInsets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, ime.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(decorView);
    }

    /**
     * Cierra los dialogos (loader, avisos, calendario) que Android restaura al recrear la actividad:
     * vuelven sin sus listeners, por lo que el loader se quedaria girando y los botones no harian nada.
     */
    private void dismissRestoredDialogs(FragmentManager fragmentManager) {
        for (Fragment fragment : fragmentManager.getFragments()) {
            if (fragment instanceof DialogFragment) {
                ((DialogFragment) fragment).dismissAllowingStateLoss();
            } else if (fragment != null && fragment.isAdded()) {
                dismissRestoredDialogs(fragment.getChildFragmentManager());
            }
        }
    }

    public void replaceFragment(Fragment fragment, String tag) {
        fragmentTransaction = childFragmentManager.beginTransaction();
        fragmentTransaction.addToBackStack(tag);
        fragmentTransaction.replace(R.id.contentFragment, fragment, tag).commit();
    }




    @Override
    public void onBackPressed() {

        if(currentFragment != null && currentFragment instanceof ColaboratorHolidaysScheduleFragment){
            ((ColaboratorHolidaysScheduleFragment)currentFragment).cleanSelection();
        }

        if(isOpenMenuToolbar){
            isOpenMenuToolbar = false;
            showTitle(true);
            showEliminatedOption(false,"");
            showAuthorizeOption(false);

        }else {
            showEliminatedOption(false,"");
            int backStackEntryCount = childFragmentManager.getBackStackEntryCount();
            if (backStackEntryCount == 1) {
                if(currentFragment instanceof ColaboratorCalendarGralHolidaysFragment){
                    childFragmentManager.popBackStack();
                   onEvent(BUNDLE_OPTION_HOLIDAY_CALENDAR,null);
                }else{
                    finish();
                }
            } else if (backStackEntryCount > 1) {
                super.onBackPressed();
            }
        }

    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(requestCode == 888 && resultCode == RESULT_OK){
            onEvent(OPTION_AUTHORIZE_REQUEST,null);
        }

    }

    @Override
    public void showEliminatedOption(boolean show, String name) {
        this.eliminateOption.setVisibility(show ? View.VISIBLE : View.GONE);
        this.zendeskInbox.setVisibility(show ? View.GONE : View.VISIBLE);
        this.eliminateOption.setText(name);
    }

    @Override
    public void showAuthorizeOption(boolean show) {
        this.authorizeOption.setVisibility(show ? View.VISIBLE : View.GONE);
        this.zendeskInbox.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    public void setActionEliminatedOption(Command action) {
            this.eliminateOption.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    action.execute();
                }
            });
    }


    @Override
    public void setActionAuthorizeOption(Command action) {
        this.authorizeOption.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                action.execute();
            }
        });
    }

    @Override
    public void showTitle(boolean show) {
        tvTitleToolbar.setText(show ? titleActivity : "");
        changeIconToolbar(show ? R.drawable.ic_left_arrow_black : R.drawable.ic_close_black );
        if(!show){
            isOpenMenuToolbar = true;
        }
    }

    @Override
    public void changeIconToolbar(int icon) {
        toolbar.setNavigationIcon(icon);
    }

    /**
     * Callbacks zendesk
     */
    @Override
    public void enableZendeskFeature() {
        if (eliminateOption.getVisibility() == View.GONE && authorizeOption.getVisibility() == View.GONE)
            zendeskInbox.setVisibility(View.VISIBLE);
    }

    @Override
    public void disableZendeskFeature() {
        zendeskInbox.setVisibility(View.GONE);
    }

    @Override
    public void zendeskChatOnLine() {
        zendeskInbox.setActive();
    }

    @Override
    public void zendeskChatOutLine() {
        zendeskInbox.setDisable();
    }

    @Override
    public void zendeskSetNotification() {
        zendeskInbox.setNotification();
    }

    @Override
    public void zendeskRemoveNotification() {
        zendeskInbox.removeNotification();
    }

    @Override
    public void zendeskErrorMessage(@NonNull String message) {
        showWarningDialog(message);
    }

    /*@Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return super.onSupportNavigateUp();
    }*/
}
