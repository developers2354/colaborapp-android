package com.coppel.rhconecta.dev.views.activities;

import static android.content.Intent.ACTION_VIEW;

import android.Manifest;
import android.app.Activity;
import com.coppel.rhconecta.dev.databinding.ActivityHomeBinding;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.analytics.AnalyticsFlow;
import com.coppel.rhconecta.dev.analytics.time.AnalyticsTimeAppCompatActivity;
import com.coppel.rhconecta.dev.analytics.time.AnalyticsTimeManager;
import com.coppel.rhconecta.dev.business.Configuration.AppConfig;
import com.coppel.rhconecta.dev.business.Enums.AccessOption;
import com.coppel.rhconecta.dev.business.Enums.ExpensesTravelType;
import com.coppel.rhconecta.dev.business.Enums.HolidaysType;
import com.coppel.rhconecta.dev.business.interfaces.IScheduleOptions;
import com.coppel.rhconecta.dev.business.interfaces.IServicesContract;
import com.coppel.rhconecta.dev.business.interfaces.ISurveyNotification;
import com.coppel.rhconecta.dev.business.models.CoCreaResponse;
import com.coppel.rhconecta.dev.business.models.ExpensesTravelRequestData;
import com.coppel.rhconecta.dev.business.models.ExternalUrlResponse;
import com.coppel.rhconecta.dev.business.models.HolidayRequestData;
import com.coppel.rhconecta.dev.business.models.HolidayRolCheckResponse;
import com.coppel.rhconecta.dev.business.models.LoginResponse;
import com.coppel.rhconecta.dev.business.models.ProfileResponse;
import com.coppel.rhconecta.dev.business.models.RolExpensesResponse;
import com.coppel.rhconecta.dev.business.models.TokenSSOResponse;
import com.coppel.rhconecta.dev.business.presenters.CoppelServicesPresenter;
import com.coppel.rhconecta.dev.business.utils.Command;
import com.coppel.rhconecta.dev.business.utils.DeviceManager;
import com.coppel.rhconecta.dev.business.utils.NavigationUtil;
import com.coppel.rhconecta.dev.business.utils.ServicesConstants;
import com.coppel.rhconecta.dev.business.utils.ServicesError;
import com.coppel.rhconecta.dev.business.utils.ServicesRequestType;
import com.coppel.rhconecta.dev.business.utils.ServicesResponse;
import com.coppel.rhconecta.dev.data.analytics.AnalyticsRepositoryImpl;
import com.coppel.rhconecta.dev.di.analytics.DaggerAnalyticsComponent;
import com.coppel.rhconecta.dev.domain.common.failure.ServerFailure;
import com.coppel.rhconecta.dev.presentation.calculator.CalculatorActivity;
import com.coppel.rhconecta.dev.presentation.common.builder.IntentBuilder;
import com.coppel.rhconecta.dev.presentation.common.extension.IntentExtension;
import com.coppel.rhconecta.dev.presentation.common.view_model.ProcessStatus;
import com.coppel.rhconecta.dev.presentation.home.HomeMainFragment;
import com.coppel.rhconecta.dev.presentation.poll.PollActivity;
import com.coppel.rhconecta.dev.presentation.profile_actions.ProfileActionsActivity;
import com.coppel.rhconecta.dev.presentation.releases.ReleasesActivity;
import com.coppel.rhconecta.dev.presentation.visionaries.VisionariesActivity;
import com.coppel.rhconecta.dev.presentation.visionaries.VisionaryType;
import com.coppel.rhconecta.dev.resources.db.RealmHelper;
import com.coppel.rhconecta.dev.resources.db.models.HomeMenuItem;
import com.coppel.rhconecta.dev.resources.db.models.MainSection;
import com.coppel.rhconecta.dev.system.notification.NotificationDestination;
import com.coppel.rhconecta.dev.views.adapters.HomeSlideMenuArrayAdapter;
import com.coppel.rhconecta.dev.views.customviews.SurveyInboxView;
import com.coppel.rhconecta.dev.views.customviews.ZendeskInboxView;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentLoader;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentWarning;
import com.coppel.rhconecta.dev.views.fragments.EmploymentLettersMenuFragment;
import com.coppel.rhconecta.dev.views.fragments.LoanSavingFundFragment;
import com.coppel.rhconecta.dev.views.fragments.PayrollVoucherMenuFragment;
import com.coppel.rhconecta.dev.views.fragments.ProfileFragment;
import com.coppel.rhconecta.dev.views.fragments.badge.BadgeFragment;
import com.coppel.rhconecta.dev.views.fragments.badge.BadgeUtils;
import com.coppel.rhconecta.dev.views.fragments.benefits.BenefitsFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.HolidaysRolMenuFragment;
import com.coppel.rhconecta.dev.views.fragments.holidays.colaborator.ColaboratorHolidaysFragment;
import com.coppel.rhconecta.dev.views.fragments.travelExpenses.MyRequestAndControlsFragment;
import com.coppel.rhconecta.dev.views.fragments.travelExpenses.TravelExpensesRolMenuFragment;
import com.coppel.rhconecta.dev.views.modelview.HelpDeskDataRequired;
import com.coppel.rhconecta.dev.views.utils.AppConstants;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.coppel.rhconecta.dev.views.utils.MenuUtilities;
import com.coppel.rhconecta.dev.views.utils.ZendeskManager;
import com.coppel.rhconecta.dev.views.utils.ZendeskStatusCallBack;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.microsoft.identity.client.IPublicClientApplication;
import com.microsoft.identity.client.ISingleAccountPublicClientApplication;
import com.microsoft.identity.client.PublicClientApplication;
import com.microsoft.identity.client.exception.MsalException;

import java.text.Normalizer;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import javax.inject.Inject;

//import butterknife.BindView;
//import butterknife.ButterKnife;
import cn.pedant.SweetAlert.SweetAlertDialog;
import io.realm.Realm;


import static com.coppel.rhconecta.dev.CoppelApp.getContext;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_COLLAGE;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_COVID_SURVEY;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_ENCUESTAS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_MESSAGE_COLLAGE;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_MESSAGE_COVID_SURVEY;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_MESSAGE_ENCUESTAS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_MESSAGE_PAYSHEET;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_MESSAGE_PROFILE;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_MESSAGE_QR;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_PAYSHEET;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_PROFILE;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_QR;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_LINEA_DE_DENUNCIA;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_LINKS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.YES;
import static com.coppel.rhconecta.dev.business.utils.ServicesRequestType.COLLAGE;
import static com.coppel.rhconecta.dev.business.utils.ServicesRequestType.COVID_SURVEY;
import static com.coppel.rhconecta.dev.business.utils.ServicesRequestType.EXPENSESTRAVEL;
import static com.coppel.rhconecta.dev.business.utils.ServicesRequestType.HOLIDAYS;
import static com.coppel.rhconecta.dev.business.utils.ServicesRequestType.LOGIN_APPS;
import static com.coppel.rhconecta.dev.business.utils.ServicesRequestType.LOGIN_APPS_BASS;
import static com.coppel.rhconecta.dev.business.utils.ServicesRequestType.VACANCIES;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_TRAVEL_EXPENSES;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_APP_BIENESTAR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_BADGE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_BENEFITS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_CALCULATOR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_CELULA;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_COCREA;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_COLLABORATOR_AT_HOME;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_COLLAGE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_COVID_SURVEY;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_EXPENSES;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_HOLIDAYS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_HOME;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_LETTERS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_LINEA_DE_DENUNCIA;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_MANAGER;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_NOTICE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_NOTIFICATION_EXPENSES_AUTHORIZE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_PAYROLL_VOUCHER;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_POLL;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_QR_CODE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_SAVING_FUND;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_VACANTES;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_VISIONARIES;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_WHEATHER;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_CENTRO;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_CITY_COLABORADOR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_REGION;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_SECTION;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_TITLE_CONVENCION;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_TOKEN;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.URL_DEFAULT_COCREA;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.URL_DEFAULT_LINEA_DE_DENUNCIA;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.URL_DEFAULT_WHEATHER;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.ZENDESK_FEATURE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.ZENDESK_FEATURE_ACTIVE_VALUE;
import static com.coppel.rhconecta.dev.views.utils.AppUtilities.getStringFromSharedPreferences;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_CONVENCION;

/* */
public class HomeActivity
        extends AnalyticsTimeAppCompatActivity
        implements IServicesContract.View, View.OnClickListener, ListView.OnItemClickListener,
        ProfileFragment.OnPictureChangedListener, DialogFragmentWarning.OnOptionClick,
        ISurveyNotification, IScheduleOptions, ZendeskStatusCallBack {

    private ActionBarDrawerToggle actionBarDrawerToggle;
    private FragmentManager fragmentManager;
    private FragmentTransaction fragmentTransaction;
    private LoginResponse.Response loginResponse;
    private ProfileResponse.Response profileResponse;
    private Realm realm;
    private DialogFragmentWarning dialogFragmentWarning;
    private int[] notifications;
    private ActivityHomeBinding binding;
    //@BindView(R.id.dlHomeContainer)
    DrawerLayout dlHomeContainer;
    //@BindView(R.id.toolbar)
    Toolbar toolbar;
    //@BindView(R.id.ctlProfile)
    ConstraintLayout ctlProfile;
    //@BindView(R.id.clContent)
    CoordinatorLayout clContent;
    //@BindView(R.id.lvOptions)
    ListView lvOptions;
    //@BindView(R.id.imgvProfile)
    ImageView imgvProfile;
    //@BindView(R.id.txvProfileName)
    TextView txvProfileName;
    //@BindView(R.id.txvCollaboratorNumber)
    TextView txvCollaboratorNumber;
    //@BindView(R.id.ctlLogout)
    ConstraintLayout ctlLogout;
    //@BindView(R.id.surveyInbox)
    SurveyInboxView surveyInboxView;
    //@BindView(R.id.zendeskInbox)
    ZendeskInboxView zendeskInbox;

    private boolean requestLogout = false;
    private boolean hideLoader = false;
    private boolean holidayRoleRequestInProgress = false;
    private String titleActivity = "";
    private DialogFragmentLoader dialogFragmentLoader;

    private Fragment currentHomeFragment;

    private long mLastClickTime = 0;

    //@BindView(R.id.titleToolbar)
    TextView titleToolbar;

    //@BindView(R.id.eliminateOption)
    TextView eliminateOption;
    private boolean isOpenMenuToolbar;

    private boolean EXPIRED_SESSION;
    private String goTosection = "";
    private CoppelServicesPresenter coppelServicesPresenter;
    private int externalOption;



    /* */
    @Inject
    public HomeActivityViewModel homeActivityViewModel;


    @Inject
    public ZendeskViewModel baseViewModel;

    @Inject
    public ZendeskManager zendeskUtil;

    AnalyticsRepositoryImpl analyticsRepositoryImpl = new AnalyticsRepositoryImpl();

    private ActivityResultLauncher<Intent> register = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                String go = data.getStringExtra("goto");
                if (go != null) {
                    navigationMenu(go, null);
                }
            }
        }
    });
    //azure
    private ISingleAccountPublicClientApplication mSingleAccountApp;

    JsonObject links;
    JsonObject zendeskConfiguration;
    String numCentro = "0";

    /**
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (com.coppel.rhconecta.dev.BuildConfig.ENABLE_SECURE_FLAG) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        }
        notifications = new int[]{0, 0, 0};
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        titleToolbar = binding.appBarMain.titleToolbar;
        eliminateOption = binding.appBarMain.eliminateOption;
        dlHomeContainer = binding.dlHomeContainer;
        toolbar = binding.appBarMain.toolbar;
        ctlProfile = binding.ctlProfile;
        clContent = binding.clContent;
        lvOptions = binding.lvOptions;
        imgvProfile = binding.imgvProfile;
        txvProfileName = binding.txvProfileName;
        txvCollaboratorNumber = binding.txvCollaboratorNumber;
        ctlLogout = binding.ctlLogout;
        surveyInboxView = binding.appBarMain.surveyInbox;
        zendeskInbox = binding.appBarMain.zendeskInbox;

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (hideLoader)
                    forceHideProgress();
                if (isOpenMenuToolbar) {
                    isOpenMenuToolbar = false;
                    showTitle(true);
                    showEliminatedOption(false, "");
                }
                int backStackEntryCount = fragmentManager.getBackStackEntryCount();
                if (backStackEntryCount == 1) {

                    finish();
                } else if (backStackEntryCount == 2) {
                    setToolbarTitle(getString(R.string.title_home));
                    actionBarDrawerToggle.setDrawerIndicatorEnabled(true);
                    fragmentManager.popBackStack();
                } else if (backStackEntryCount > 2) {
                    fragmentManager.popBackStack();
                }
            }
        });


        //setContentView(R.layout.activity_home);
        DaggerAnalyticsComponent.create().inject(this);
        //ButterKnife.bind(this);
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
        getWindow().setBackgroundDrawable(null);
        initFirebase();
        coppelServicesPresenter = new CoppelServicesPresenter(this, this);
        numCentro = getStringFromSharedPreferences(this, SHARED_PREFERENCES_CENTRO);


        Bundle bundle = getIntent().getExtras();
        ProfileResponse bundleProfileResponse = IntentExtension
                .getSerializableExtra(getIntent(), AppConstants.BUNLDE_PROFILE_RESPONSE, ProfileResponse.class);
        String bundleGotoSection = IntentExtension
                .getStringExtra(getIntent(), AppConstants.BUNDLE_GOTO_SECTION);

        if (bundle != null && /*bundleLoginResponse!= null &&*/  bundleProfileResponse != null) {
            realm = Realm.getDefaultInstance();
            //loginResponse = bundleLoginResponse.getData().getResponse();
            profileResponse = bundleProfileResponse.getData().getResponse()[0];

            initNavigationComponents();
            initMenu();
            getData();
            ctlLogout.setOnClickListener(this);

            if (bundle.containsKey(AppConstants.BUNDLE_GOTO_SECTION)) {
                goTosection = bundleGotoSection;
                navigationMenu(goTosection, null);
                hideLoader = true;
            }

        } else finish();

        if (bundle != null && bundle.containsKey(NotificationDestination.NOTIFICATION_DESTINATION)) {
            NotificationDestination destination = IntentExtension
                    .getSerializableExtra(getIntent(), NotificationDestination.NOTIFICATION_DESTINATION, NotificationDestination.class);
            navigateToDestination(destination);
        }

        observeViewModel();
        PublicClientApplication.createSingleAccountPublicClientApplication(getContext(),
                R.raw.auth_config_single_account,
                new IPublicClientApplication.ISingleAccountApplicationCreatedListener() {
                    @Override
                    public void onCreated(ISingleAccountPublicClientApplication application) {
                        mSingleAccountApp = application;
                    }

                    @Override
                    public void onError(MsalException exception) {
                        Log.i("exception", "exception:  " + exception);
                    }
                });

        links = AppUtilities.getJsonObjectFromSharedPreferences(this, ENDPOINT_LINKS);

        Log.i("prueba", "links: " + links);
        zendeskInbox.setOnClickListener(view -> zendeskUtil.clickFeature(AppUtilities.getZendeskConfiguration(this)));
    }

    /**
     * Request at service for the availability of the help desk (Zendesk)
     */
    @Deprecated
    private void requestDataForZendesk() {
        homeActivityViewModel.getPersonalDataForHelpDesk();
    }

    /**
     *
     */
    @Override
    protected void onStart() {
        super.onStart();
        checkoutAnalyticsTime();
    }

    /**
     *
     */
    public void checkoutAnalyticsTime() {
        AnalyticsTimeManager atm = getAnalyticsTimeManager();
        if (atm.existsFlow()) {
            AnalyticsFlow analyticsFlow = atm.getAnalyticsFlow();
            long totalTimeInSeconds = atm.end();
            homeActivityViewModel.sendTimeByAnalyticsFlow(analyticsFlow, totalTimeInSeconds);
        }
    }

    /**
     *
     */
    private void observeViewModel() {
        homeActivityViewModel.getSendTimeByAnalyticsFlowStatus()
                .observe(this, this::sendTimeByAnalyticsFlowStatusObserver);

        homeActivityViewModel.getLoadPersonalDataSuccess()
                .observe(this, this::getLoadPersonalDataSuccess);
    }

    /**
     *
     */
    private void sendTimeByAnalyticsFlowStatusObserver(ProcessStatus processStatus) {
        switch (processStatus) {
            case LOADING:
                break;
            case FAILURE:
                getAnalyticsTimeManager().clear();
                if (homeActivityViewModel.getFailure() instanceof ServerFailure) {
                    ServerFailure result = (ServerFailure) homeActivityViewModel.getFailure();
                    if (result.getSessionInvalid()) {
                        EXPIRED_SESSION = true;
                        showWarningDialog(getString(R.string.expired_session));
                    }
                }
                break;
            case COMPLETED:
                getAnalyticsTimeManager().clear();
                break;
        }
    }

    /**
     * Requests user information, necessary to start zendesk
     *
     * @param data
     */
    private void getLoadPersonalDataSuccess(HelpDeskDataRequired data) {
        zendeskUtil.setData(data);
        zendeskUtil.setCallBackAndRefreshStatus(this);
    }

    /**
     *
     */
    private void navigateToDestination(NotificationDestination notificationDestination) {
        checkoutAnalyticsTime();

        AccessOption accessOption = AccessOption.MENU;
        switch (notificationDestination) {
            case HOLIDAYS:
                new Handler().postDelayed(this::executeOptionHolidays, 0);
                break;
            case VIDEOS:
                navigateToCollaboratorAtHome(accessOption);
                break;
            case VISIONARIES:
                navigateToVisionaries(accessOption);
                break;
            case RELEASES:
                navigateToReleases(accessOption);
                break;
            case POLL:
                navigateToPoll();
                break;
            case MAIN:
                /* Stay here */
                break;
            case SAVING_FOUND:
            case EXPENSES:
            case EXPENSES_AUTHORIZE:
                /* Managed by goto variable */
                break;
        }
    }

    /**
     *
     */
    @Override
    protected void onResume() {
        super.onResume();
        AppUtilities.setProfileImage(this, profileResponse.getCorreo(), profileResponse.getFotoPerfil(), imgvProfile);
    }

    @Override
    protected void onPause() {
        super.onPause();
        zendeskUtil.stopMonitorChatStatus();
    }

    /**
     *
     */
    @Override
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        actionBarDrawerToggle.syncState();
    }

    /**
     *
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        actionBarDrawerToggle.onConfigurationChanged(newConfig);
    }

    /**
     *
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (actionBarDrawerToggle.onOptionsItemSelected(item))
            return true;
        return super.onOptionsItemSelected(item);
    }

    /**
     *
     */
    public void hideOptionToolbar() {
        if (isOpenMenuToolbar) {
            isOpenMenuToolbar = false;
            showTitle(true);
            showEliminatedOption(false, "");
        } else
            onBackPressed();
    }

    /**
     * DEPRECADO PARA SDK 36
     */
    /*
    @Override
    public void onBackPressed() {
        if (hideLoader)
            forceHideProgress();
        if (isOpenMenuToolbar) {
            isOpenMenuToolbar = false;
            showTitle(true);
            showEliminatedOption(false, "");
        }
        int backStackEntryCount = fragmentManager.getBackStackEntryCount();
        if (backStackEntryCount == 1) {

            finish();
        } else if (backStackEntryCount == 2) {
            setToolbarTitle(getString(R.string.title_home));
            actionBarDrawerToggle.setDrawerIndicatorEnabled(true);
            super.onBackPressed();
        } else if (backStackEntryCount > 2) {
            super.onBackPressed();
        }
    }*/

    /**
     *
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        realm.close();
    }

    /**
     *
     */
    private void initNavigationComponents() {
        ctlProfile.setOnClickListener(this);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
        }
        actionBarDrawerToggle = new ActionBarDrawerToggle(this, dlHomeContainer, R.string.drawer_open, R.string.drawer_close) {
            @Override
            public void onDrawerSlide(View drawerView, float slideOffset) {
                super.onDrawerSlide(drawerView, slideOffset);
                clContent.setTranslationX(slideOffset * drawerView.getWidth());
                dlHomeContainer.bringChildToFront(drawerView);
                dlHomeContainer.requestLayout();
                dlHomeContainer.setScrimColor(Color.parseColor("#08000000"));
            }
        };
        // Cambiar el color del ícono hamburguesa
        actionBarDrawerToggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this, R.color.iconInvertBubble));
        dlHomeContainer.addDrawerListener(actionBarDrawerToggle);
    }

    /**
     *
     */
    private void initMenu() {
        Boolean fail = false;
        try {
            String name = profileResponse.getNombreColaborador().split(" ")[0];
            name = name.substring(0, 1).toUpperCase(Locale.getDefault()) + name.substring(1).toLowerCase(Locale.getDefault());
            txvProfileName.setText(getString(R.string.hello) + ", " + name);
            txvCollaboratorNumber.setText(profileResponse.getColaborador());
            HomeSlideMenuArrayAdapter homeSlideMenuArrayAdapter = new HomeSlideMenuArrayAdapter(this, MenuUtilities.getHomeMenuItems(this, profileResponse.getCorreo(), true, notifications, true));
            lvOptions.setAdapter(homeSlideMenuArrayAdapter);
            lvOptions.setOnItemClickListener(this);
        } catch (Exception e) {
            fail = true;
            saveToCrashLitics("initMenu", e);

        } finally {
            if (fail) {
                AppUtilities.closeApp(this);
            }
        }

    }

    /**
     *
     */
    @Override
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
        if (SystemClock.elapsedRealtime() - mLastClickTime < 1000)
            return;
        mLastClickTime = SystemClock.elapsedRealtime();
        HomeMenuItem option = (HomeMenuItem) adapterView.getItemAtPosition(i);
        AccessOption accessOption = AccessOption.MENU;
        navigationMenu(option.getTAG(), accessOption);
    }

    /**
     *
     */
    @Override
    public void onClick(View view) {

            if(view == binding.ctlProfile) {
                List<MainSection> sections = MenuUtilities.getMainSection();
                if (MenuUtilities.isFilial(this) && !MenuUtilities.findItem(sections, 8)) {
                    return;
                }
                if (getStringFromSharedPreferences(getApplicationContext(), BLOCK_PROFILE).equals(YES)) {
                    showBlockDialog(BLOCK_MESSAGE_PROFILE);
                } else {
                    Intent intent = new IntentBuilder(new Intent(this, ProfileActionsActivity.class))
                            .putSerializableExtra(AppConstants.BUNLDE_PROFILE_RESPONSE, profileResponse)
                            .build();
                    startActivity(intent);
                }
            } else if (view == binding.ctlLogout) {
                dlHomeContainer.closeDrawers();
                dialogFragmentWarning = new DialogFragmentWarning();

                if (zendeskUtil.getLocalOnLineChatFlag()) {
                    dialogFragmentWarning.setSinlgeOptionData(getString(R.string.alert), getString(R.string.logout_with_chat_active), getString(R.string.accept));
                    requestLogout = false;
                } else {
                    dialogFragmentWarning.setTwoOptionsData(getString(R.string.logout), getString(R.string.logout_sure), getString(R.string.back), getString(R.string.get_out));
                    requestLogout = true;
                }

                dialogFragmentWarning.setOnOptionClick(this);
                dialogFragmentWarning.show(getSupportFragmentManager(), DialogFragmentWarning.TAG);
            }

    }

    /**
     *
     */
    @Override
    public void pictureChanged() {
        AppUtilities.setProfileImage(this, profileResponse.getCorreo(), profileResponse.getFotoPerfil(), imgvProfile);
    }

    /**
     *
     */
    public void replaceFragment(Fragment fragment, String tag) {
        actionBarDrawerToggle.setDrawerIndicatorEnabled(false);
        fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.addToBackStack(tag);
        //fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.flFragmentContainer, fragment, tag).commit();
        dlHomeContainer.closeDrawers();
    }

    /**
     *
     */
    public void navigationMenu(String tag, AccessOption accessOption) {
        checkoutAnalyticsTime();

        if (DeviceManager.isOnline(this)) {
            switch (tag) {
                case OPTION_HOME:
                    fragmentManager.popBackStack(HomeMainFragment.TAG, 0);
                    dlHomeContainer.closeDrawers();
                    getAnalyticsTimeManager().clear();
                    setToolbarTitle(getString(R.string.title_home));
                    actionBarDrawerToggle.setDrawerIndicatorEnabled(true);
                    break;
                case OPTION_NOTICE:
                    //if (AppUtilities.getStringFromSharedPreferences(getApplicationContext(), BLOCK_COMUNICADOS).equals(YES)) {
                    //    showBlockDialog(BLOCK_MESSAGE_COMUNICADOS);
                    //} else
                    navigateToReleases(accessOption);
                    break;
                case OPTION_PAYROLL_VOUCHER:
                    if (getStringFromSharedPreferences(getApplicationContext(), BLOCK_PAYSHEET).equals(YES)) {
                        showBlockDialog(BLOCK_MESSAGE_PAYSHEET);
                    } else {
                        initAnalyticsTimeManagerByAnalyticsFlow(AnalyticsFlow.PAYROLL_VOUCHER);
                        replaceFragment(new PayrollVoucherMenuFragment(), PayrollVoucherMenuFragment.TAG);
                    }
                    break;
                case OPTION_BENEFITS:
                    //if (AppUtilities.getStringFromSharedPreferences(getApplicationContext(), BLOCK_BENEFICIOS).equals(YES)) {
                    //    showBlockDialog(BLOCK_MESSAGE_BENEFICIOS);
                    //} else {
                    initAnalyticsTimeManagerByAnalyticsFlow(AnalyticsFlow.BENEFITS);
                    replaceFragment(new BenefitsFragment(), BenefitsFragment.TAG);
                    // }
                    break;
                case OPTION_SAVING_FUND:
                    initAnalyticsTimeManagerByAnalyticsFlow(AnalyticsFlow.SAVING_FUND);
                    replaceFragment(new LoanSavingFundFragment(), LoanSavingFundFragment.TAG);
                    RealmHelper.deleteNotifications(
                            getStringFromSharedPreferences(
                                    this,
                                    SHARED_PREFERENCES_NUM_COLABORADOR
                            ),
                            9
                    );
                    break;
                case OPTION_VISIONARIES:
                    navigateToVisionaries(accessOption);
                    break;
                case OPTION_COLLABORATOR_AT_HOME:
                    navigateToCollaboratorAtHome(accessOption);
                    break;
                case OPTION_LETTERS:
                    initAnalyticsTimeManagerByAnalyticsFlow(AnalyticsFlow.LETTERS);
                    replaceFragment(new EmploymentLettersMenuFragment(), EmploymentLettersMenuFragment.TAG);
                    //}
                    break;
                case OPTION_EXPENSES:
                   /* if (AppUtilities.getStringFromSharedPreferences(getApplicationContext(), BLOCK_TRAVEL_EXPENSES).equals(YES) ) {
                        showBlockDialog(BLOCK_MESSAGE_TRAVEL_EXPENSES);
                    } else {*/
                    initAnalyticsTimeManagerByAnalyticsFlow(AnalyticsFlow.TRAVEL_EXPENSES);
                    if (AppUtilities.getBooleanFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_IS_GTE)) {
                        replaceFragment(new TravelExpensesRolMenuFragment(), TravelExpensesRolMenuFragment.TAG);
                    } else if (AppUtilities.getBooleanFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_IS_SUPLENTE)) {
                        getRolType(EXPENSESTRAVEL);
                    } else {
                        replaceFragment(new MyRequestAndControlsFragment(), MyRequestAndControlsFragment.TAG);
                    }
                    RealmHelper.deleteNotifications(getStringFromSharedPreferences(this, SHARED_PREFERENCES_NUM_COLABORADOR), 11);
                    //}
                    break;
                case OPTION_HOLIDAYS:
                    executeOptionHolidays();
                    break;
                case OPTION_NOTIFICATION_EXPENSES_AUTHORIZE:
                    initAnalyticsTimeManagerByAnalyticsFlow(AnalyticsFlow.TRAVEL_EXPENSES);
                    replaceFragment(new TravelExpensesRolMenuFragment(), TravelExpensesRolMenuFragment.TAG);
                    NavigationUtil.openActivityToAuthorize(
                            this,
                            GastosViajeActivity.class,
                            BUNDLE_OPTION_TRAVEL_EXPENSES, OPTION_MANAGER
                    );
                    RealmHelper.deleteNotifications(getStringFromSharedPreferences(this, SHARED_PREFERENCES_NUM_COLABORADOR), 10);
                    break;
                case OPTION_QR_CODE:
                    if (getStringFromSharedPreferences(getApplicationContext(), BLOCK_QR).equals(YES)) {
                        showBlockDialog(BLOCK_MESSAGE_QR);
                    } else {
                        Intent intentQr = new IntentBuilder(new Intent(this, QrCodeActivity.class))
                                .putStringExtra("numEmp", profileResponse.getColaborador())
                                .putStringExtra("emailEmp", profileResponse.getCorreo())
                                .build();
                        startActivity(intentQr);
                    }
                    break;
                case OPTION_COVID_SURVEY:
                    if (getStringFromSharedPreferences(getApplicationContext(), BLOCK_COVID_SURVEY).equals(YES)) {
                        showBlockDialog(BLOCK_MESSAGE_COVID_SURVEY);
                    } else {
                        analyticsRepositoryImpl.sendVisitFlow(25, 0, Integer.parseInt(numCentro));
                        String url = links.get("url_cuestionario_covid").getAsString();
                        Intent intentNew = new Intent(ACTION_VIEW, Uri.parse(url));
                        startActivity(intentNew);
                    }
                    break;
                case OPTION_COLLAGE:
                    if (getStringFromSharedPreferences(getApplicationContext(), BLOCK_COLLAGE).equals(YES)) {
                        showBlockDialog(BLOCK_MESSAGE_COLLAGE);
                    } else {
                        initAnalyticsTimeManagerByAnalyticsFlow(AnalyticsFlow.COLLAGE);
                        analyticsRepositoryImpl.sendVisitFlow(24, 0, Integer.parseInt(numCentro));
                        String url = links.get("url_universidad").getAsString();
                        Intent intentNew = new Intent(ACTION_VIEW, Uri.parse(url));
                        startActivity(intentNew);
                    }
                    break;
                case OPTION_COCREA:
                    String urlCoCrea = links.get("url_cocrea_app").getAsString();
                    if (urlCoCrea.isEmpty())
                        urlCoCrea = URL_DEFAULT_COCREA;

                    Intent intentCoCrea = new Intent(ACTION_VIEW, Uri.parse(urlCoCrea));
                    startActivity(intentCoCrea);
                    break;
                case OPTION_POLL:
                    break;
                case OPTION_WHEATHER:
                    String url = links.get("url_cima_organizacional").getAsString();
                    if (url.isEmpty())
                        url = URL_DEFAULT_WHEATHER;

                    Intent intent = new Intent(ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                    break;
                case OPTION_VACANTES:
                    analyticsRepositoryImpl.sendVisitFlow(26, 0, Integer.parseInt(numCentro));
                    String urlVacantes = links.get("url_vacantes_internas").getAsString();
                    externalOption = VACANCIES;
                    Intent vacantes = new Intent(ACTION_VIEW, Uri.parse(urlVacantes));
                    startActivity(vacantes);
                    break;
                case OPTION_LINEA_DE_DENUNCIA:
                    String urlNew = getStringFromSharedPreferences(getApplicationContext(), ENDPOINT_LINEA_DE_DENUNCIA);
                    if (urlNew.isEmpty()) {
                        urlNew = URL_DEFAULT_LINEA_DE_DENUNCIA;
                    }
                    Intent intentNew = new Intent(ACTION_VIEW, Uri.parse(urlNew));
                    startActivity(intentNew);
                    break;
                case OPTION_CALCULATOR:
                    Intent intentCalculator = new Intent(this, CalculatorActivity.class);
                    IntentExtension.putSerializableExtra(intentCalculator, AppConstants.BUNLDE_PROFILE_RESPONSE, profileResponse);
                    register.launch(intentCalculator);
                    break;
                case OPTION_CELULA:
                    analyticsRepositoryImpl.sendVisitFlow(27, 0, Integer.parseInt(numCentro));
                    String urlCelula = links.get("url_celula").getAsString();
                    Intent celula = new Intent(ACTION_VIEW, Uri.parse(urlCelula));
                    startActivity(celula);
                    break;
                case OPTION_BADGE:

                    BadgeFragment badgeBottomSheet = BadgeFragment.newInstance(0);
                    badgeBottomSheet.show(getSupportFragmentManager(), BadgeFragment.TAG);

                    //replaceFragment(new BadgeFragment(), BadgeFragment.TAG);

                    break;
                case OPTION_CONVENCION:
                   // Convenciones convencionesBottomSheet = Convenciones.newInstance(0);
                    //convencionesBottomSheet.show(getSupportFragmentManager(), Convenciones.TAG);
                    break;
                case OPTION_APP_BIENESTAR:
                    openAppOrPlayStore("bienestarcoppel://home");
                    break;

            }
        } else
            showError(new ServicesError(getString(R.string.network_error)));
        if (!holidayRoleRequestInProgress) {
            forceHideProgress();
        }
    }

    private void openAppOrPlayStore(String packageName) {
        PackageManager pm = getPackageManager();
        Intent intent = new Intent(ACTION_VIEW, Uri.parse(packageName));
        if (intent.resolveActivity(pm) != null) {
            startActivity(intent);
        } else {
            startActivity(new Intent(ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.pme.elk")));
        }
    }

    /**
     *
     */
    private void executeOptionHolidays() {
        //if (AppUtilities.getStringFromSharedPreferences(getApplicationContext(), BLOCK_HOLIDAYS).equals(YES)) {
        //    showBlockDialog(BLOCK_MESSAGE_HOLIDAYS);
        //} else {
        initAnalyticsTimeManagerByAnalyticsFlow(AnalyticsFlow.HOLIDAYS);
        holidayRoleRequestInProgress = true;
        hideLoader = true;
        getRolType(HOLIDAYS);
        RealmHelper.deleteNotifications(getStringFromSharedPreferences(this, SHARED_PREFERENCES_NUM_COLABORADOR), 10);
        //}
    }

    /* */
    private void navigateToReleases(AccessOption accessOption) {
        Intent intentReleases = new IntentBuilder(new Intent(this, ReleasesActivity.class))
                .putSerializableExtra(ReleasesActivity.ACCESS_OPTION, accessOption)
                .build();
        initAnalyticsTimeManagerByAnalyticsFlow(AnalyticsFlow.RELEASES);
        startActivity(intentReleases);
    }

    /* */
    private void navigateToVisionaries(AccessOption accessOption) {
        Intent intentVisionaries = new IntentBuilder(new Intent(this, VisionariesActivity.class))
                .putSerializableExtra(VisionariesActivity.TYPE, VisionaryType.VISIONARIES)
                .putSerializableExtra(VisionariesActivity.ACCESS_OPTION, accessOption)
                .build();
        initAnalyticsTimeManagerByAnalyticsFlow(AnalyticsFlow.VISIONARIES);
        startActivity(intentVisionaries);
    }

    /* */
    private void navigateToCollaboratorAtHome(AccessOption accessOption) {
        Intent collaboratorAtHome = new IntentBuilder(new Intent(this, VisionariesActivity.class))
                .putSerializableExtra(VisionariesActivity.TYPE, VisionaryType.COLLABORATOR_AT_HOME)
                .putSerializableExtra(VisionariesActivity.ACCESS_OPTION, accessOption)
                .build();
        initAnalyticsTimeManagerByAnalyticsFlow(AnalyticsFlow.VIDEOS);
        startActivity(collaboratorAtHome);
    }

    /**
     *
     */
    private void navigateToPoll() {
        Intent intent = new Intent(this, PollActivity.class);
        startActivity(intent);
    }

    /**
     *
     */
    private void initAnalyticsTimeManagerByAnalyticsFlow(AnalyticsFlow analyticsFlow) {
        AnalyticsTimeManager atm = getAnalyticsTimeManager();
        atm.start(analyticsFlow);
    }

    /**
     *
     */

    private void showMessageUser(String msg) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    FragmentManager fragmentActivityManager = getSupportFragmentManager();
                    if (fragmentActivityManager == null) {
                        dialogFragmentWarning = new DialogFragmentWarning();
                        dialogFragmentWarning.setSinlgeOptionData(getString(R.string.attention), msg, getString(R.string.accept));
                        dialogFragmentWarning.setOnOptionClick(HomeActivity.this);
                        dialogFragmentWarning.show(fragmentActivityManager, DialogFragmentWarning.TAG);
                        dialogFragmentLoader.close();
                    } else {
                        showDialogAlt(msg);
                    }
                } catch (Exception exception) {
                    saveToCrashLitics("showMessageUser", exception);
                }

            }
        }, 1500);
    }

    private void showDialogAlt(String message) {
        new SweetAlertDialog(getApplicationContext(), SweetAlertDialog.WARNING_TYPE)
                .setTitleText(getString(R.string.attention))
                .setContentText(message)
                .setConfirmText(getString(R.string.accept))
                .show();
    }

    private void saveToCrashLitics(String someInfo, Exception e) {
        /*
            try {

        }catch (Exception exception){
            saveToCrashLitics("***",exception);
        }

        */
        FirebaseCrashlytics.getInstance().log(someInfo);
        FirebaseCrashlytics.getInstance().recordException(e);
    }

    private boolean validateLoginBASS() {
        try {
            String strLastLogin = getStringFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_LAST_BASS_LOGIN);
            String token = getStringFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN_BASS);
            if (strLastLogin == null || token == null) {
                return false;
            } else {
                Date lastLogin = new Gson().fromJson(strLastLogin, Date.class);
                Date currentTime = Calendar.getInstance().getTime();
                long timeLapse = currentTime.getTime() - lastLogin.getTime();
                long totalHours = TimeUnit.MILLISECONDS.toHours(timeLapse);
                // Se valida si pasaron mas de 1 hrs desde el anterior loggeo de SSO.
                if (totalHours <= 1) {
                    return true;
                } else {
                    return false;
                }
            }
        } catch (Exception e) {
            FirebaseCrashlytics.getInstance().recordException(e);
        }
        return false;
    }

    private boolean validateLoginSSO() {
        String strLastLogin = getStringFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_LAST_SSO_LOGIN);
        Date lastLogin = new Gson().fromJson(strLastLogin, Date.class);
        Date currentTime = Calendar.getInstance().getTime();
        long timeLapse = currentTime.getTime() - lastLogin.getTime();
        long totalHours = TimeUnit.MILLISECONDS.toHours(timeLapse);

        // Se valida si pasaron mas de 6 hrs desde el anterior loggeo de SSO.
        if (totalHours <= 6) {
            return true;
        } else {
            return false;
        }
    }

    private void getExternalUrl(String endPointCoppel) {
        String endPoint = ServicesConstants.GET_ENDPOINT_COLLAGES;
        if (endPointCoppel != null && endPointCoppel.length() > 0) {
            endPoint = ServicesConstants.GET_ENDPOINT_VACANCIES;
        }

        String token = getStringFromSharedPreferences(getApplicationContext(), SHARED_PREFERENCES_TOKEN);
        coppelServicesPresenter.getExternalUrl(endPoint, profileResponse.getColaborador(), externalOption, token);
    }

    private void getExternalUrl() {
        String token = getStringFromSharedPreferences(getApplicationContext(), SHARED_PREFERENCES_TOKEN);
        coppelServicesPresenter.getExternalUrl(ServicesConstants.GET_ENDPOINT_COLLAGES, profileResponse.getColaborador(), externalOption, token);
    }

    /**
     * Devuelve la URL solo si es https y tiene host; en otro caso {@code null}.
     * Evita abrir esquemas arbitrarios (javascript:, file:, intent:, http:) recibidos del servicio.
     */
    private static Uri safeHttpsUri(String url) {
        if (url == null || url.trim().isEmpty()) return null;
        Uri uri = Uri.parse(url.trim());
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getHost().isEmpty()) {
            return null;
        }
        return uri;
    }

    /**
     *
     */
    private void openExternalUrl(String url) {
        // Remediacion Checkmarx (Privacy_Violation): solo se abren URLs https y no se registra
        // la URL completa (puede llevar tokens o datos del colaborador) en Crashlytics.
        Uri uri = safeHttpsUri(url);
        if (uri == null) return;
        Intent intentExternalUrl = new Intent(ACTION_VIEW, uri);
        intentExternalUrl.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intentExternalUrl.setPackage("com.android.chrome");
        try {
            startActivity(intentExternalUrl);
        } catch (ActivityNotFoundException ex) {
            FirebaseCrashlytics.getInstance().log("openExternalUrl sin Chrome, host=" + uri.getHost());
            FirebaseCrashlytics.getInstance().recordException(ex);
            intentExternalUrl.setPackage(null);
            startActivity(intentExternalUrl);
        }
    }

    /**
     *
     */
    public void setToolbarTitle(String title) {
        titleToolbar.setText(title);
    }

    /**
     *
     */
    public LoginResponse.Response getLoginResponse() {
        return loginResponse;
    }

    /**
     *
     */
    public ProfileResponse.Response getProfileResponse() {
        return profileResponse;
    }

    /**
     *
     */
    @Override
    public void onLeftOptionClick() {
        dialogFragmentWarning.close();
        if (requestLogout)
            requestLogout = false;
    }

    /**
     *
     */
    @Override
    public void onRightOptionClick() {

        if (EXPIRED_SESSION) {
            logOutMicrosoft();
            AppUtilities.closeApp(this);
        } else {
            if (requestLogout) {
                logOutMicrosoft();
                requestLogout = false;
                String token = getStringFromSharedPreferences(
                                getApplicationContext(),
                                SHARED_PREFERENCES_TOKEN
                        );
                coppelServicesPresenter.requestLogOut(
                        profileResponse.getColaborador(),
                        profileResponse.getCorreo(),
                        token
                );
            }
            dialogFragmentWarning.close();
        }
    }

    private void logOutMicrosoft() {
        mSingleAccountApp.signOut(new ISingleAccountPublicClientApplication.SignOutCallback() {
            @Override
            public void onSignOut() {
                Toast.makeText(getContext(), "Sesión cerrada.", Toast.LENGTH_SHORT)
                        .show();
                BadgeUtils.INSTANCE.clearState();
            }

            @Override
            public void onError(@NonNull MsalException exception) {
                //Toast.makeText(getContext(), exception.toString(), Toast.LENGTH_SHORT)
                //        .show();
            }
        });
    }

    /**
     *
     */
    private void initFirebase() {
        subscribeToTopic("general");
        subscribeToTopic("android");
        subscribeToTopic("centro-" + getStringFromSharedPreferences(this, SHARED_PREFERENCES_CENTRO));
        subscribeToTopic("ciudad-" + getStringFromSharedPreferences(this, SHARED_PREFERENCES_CITY_COLABORADOR));
        subscribeToTopic("region-" + getStringFromSharedPreferences(this, SHARED_PREFERENCES_REGION));
        subscribeToTopic("seccion-" + getStringFromSharedPreferences(this, SHARED_PREFERENCES_SECTION));
        convencion();

    }

    private void convencion(){
        String title = getStringFromSharedPreferences(this, SHARED_PREFERENCES_TITLE_CONVENCION);
        Log.d("prueba", "title convencion is " + title);
        if (title != null && !title.isEmpty()) {
            String normalizedTitle = Normalizer.normalize(title, Normalizer.Form.NFD);
            String text = normalizedTitle.replaceAll("\\p{InCombiningDiacriticalMarks}", "");
            text = text.replaceAll(" ","_");
            subscribeToTopic(text);
        } else {
            Log.i("prueba", "title convencion is null failed suscription");
        }

    }

    private void subscribeToTopic(String topic) {
        FirebaseMessaging.getInstance().subscribeToTopic(topic)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        AppUtilities.closeApp(this);
                    }
                });
    }

    /**
     *
     */
    private void getData() {
        fragmentManager = getSupportFragmentManager();
        if (isHolidaysScreenRestored()) {
            // Vacaciones: Android recreo la actividad (ej. cambio de modo claro/oscuro) estando en el menu
            // de vacaciones. Ya se restauro la pila; antes se agregaba el inicio encima y al salir de
            // vacaciones el usuario caia en la pantalla principal en lugar del menu de vacaciones.
            currentHomeFragment = fragmentManager.findFragmentByTag(HomeMainFragment.TAG);
            actionBarDrawerToggle.setDrawerIndicatorEnabled(false);
            return;
        }
        fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.addToBackStack(HomeMainFragment.TAG);
        currentHomeFragment = new HomeMainFragment();
        fragmentTransaction.add(R.id.flFragmentContainer, currentHomeFragment, HomeMainFragment.TAG).commit();
    }

    /** Solo vacaciones: la pantalla visible restaurada es el menu de vacaciones (roles o colaborador). */
    private boolean isHolidaysScreenRestored() {
        if (fragmentManager.findFragmentByTag(HomeMainFragment.TAG) == null) {
            return false; // Inicio normal: no hay pantallas restauradas
        }
        Fragment visibleFragment = fragmentManager.findFragmentById(R.id.flFragmentContainer);
        return visibleFragment instanceof HolidaysRolMenuFragment
                || visibleFragment instanceof ColaboratorHolidaysFragment;
    }

    /**
     *
     */
    @Override
    public SurveyInboxView getSurveyIcon() {
        return surveyInboxView;
    }

    /**
     *
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Fragment myFragment = getSupportFragmentManager().findFragmentById(R.id.flFragmentContainer);
        if (myFragment instanceof ColaboratorHolidaysFragment)
            myFragment.onActivityResult(requestCode, resultCode, data);
    }

    /**
     *
     */
    @Override
    public void showResponse(ServicesResponse response) {
        switch (response.getType()) {
            case ServicesRequestType.LOGOUT:
                hideProgress();
                AppUtilities.closeApp(this);
                break;
            case ServicesRequestType.GOOGLE_PLAY_URL:
                if (response.getResponse() instanceof ExternalUrlResponse) {
                    ExternalUrlResponse externalUrlResponse = (ExternalUrlResponse) response.getResponse();

                    Intent play = new Intent();
                    play.setAction(ACTION_VIEW);
                    String playUrl = externalUrlResponse.getData().getResponse().get(0).getClv_urlservicio();
                    Uri playUri = (playUrl != null && playUrl.trim().toLowerCase().startsWith("market://"))
                            ? Uri.parse(playUrl.trim())
                            : safeHttpsUri(playUrl);
                    if (playUri != null) {
                        play.setData(playUri);
                        play.setPackage("com.android.vending");
                        startActivity(play);
                    }
                }
                break;
            case EXPENSESTRAVEL:
                if (response.getResponse() instanceof RolExpensesResponse) {
                    if (((RolExpensesResponse) response.getResponse()).getData().getResponse().getClv_estatus() == 1) {
                        replaceFragment(new TravelExpensesRolMenuFragment(), TravelExpensesRolMenuFragment.TAG);
                    } else
                        replaceFragment(new MyRequestAndControlsFragment(), MyRequestAndControlsFragment.TAG);
                }
                break;
            case HOLIDAYS:
                finishHolidayRoleRequest();
                if (response.getResponse() instanceof HolidayRolCheckResponse) {
                    HolidayRolCheckResponse.Response holidayRoles = ((HolidayRolCheckResponse) response.getResponse()).getData().getResponse();
                    if (holidayRoles.isLider() || holidayRoles.isSuplente()) {
                        replaceFragment(new HolidaysRolMenuFragment(), HolidaysRolMenuFragment.TAG);
                    } else {
                        hideProgress();
                        replaceFragment(new ColaboratorHolidaysFragment(), ColaboratorHolidaysFragment.TAG);
                    }
                }
                break;
            case COLLAGE:
                if (response.getResponse() instanceof ExternalUrlResponse) {
                    ExternalUrlResponse externalUrlResponse = (ExternalUrlResponse) response.getResponse();
                    String token = getStringFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN_BASS);
                    String url = String.format("%s%s", externalUrlResponse.getData().getResponse().get(0).getClv_urlservicio(), token);
                    openExternalUrl(url);
                }
                break;
            case COVID_SURVEY:
                if (response.getResponse() instanceof ExternalUrlResponse) {
                    ExternalUrlResponse externalUrlResponse = (ExternalUrlResponse) response.getResponse();
                    String token = getStringFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN_USER);
                    String url = String.format("%s%s", externalUrlResponse.getData().getResponse().get(0).getClv_urlservicio(), token);
                    openExternalUrl(url);
                }
                break;
            case LOGIN_APPS:
                if (response.getResponse() instanceof TokenSSOResponse) {
                    TokenSSOResponse tokenSSOResponse = (TokenSSOResponse) response.getResponse();
                    /* Almacenamos el nuevo token */
                    String newToken = tokenSSOResponse.getToken_user();
                    AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN_USER, newToken);
                    /* Almacenamos la fecha en la que se obtuvo */
                    Date currentTime = Calendar.getInstance().getTime();
                    AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_LAST_SSO_LOGIN, new Gson().toJson(currentTime));

                    getExternalUrl();
                }

                if (response.getResponse() instanceof CoCreaResponse) {
                    CoCreaResponse coCreaResponse = (CoCreaResponse) response.getResponse();
                    String data = coCreaResponse.getData().getResponse().getAuthCode();
                    if (data != null && !data.isEmpty()) {
                        try {
                            Intent sendIntent = new Intent();
                            sendIntent.setAction("com.coppel.cocrea.action.COCREA");
                            sendIntent.putExtra(Intent.EXTRA_TEXT, data);
                            sendIntent.setType("text/plain");
                            startActivity(sendIntent);
                        } catch (Exception e) {
                            String msg = getStringFromSharedPreferences(getApplicationContext(), AppConfig.ENDPOINT_COCREA_STORE);
                            showWarningDialog(msg);
                        }
                    }
                }
                break;
            case LOGIN_APPS_BASS:
                if (response.getResponse() instanceof TokenSSOResponse) {
                    TokenSSOResponse tokenSSOResponse = (TokenSSOResponse) response.getResponse();
                    /* Almacenamos el nuevo token */
                    String newToken = tokenSSOResponse.getToken_user();
                    AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN_BASS, newToken);
                    /* Almacenamos la fecha en la que se obtuvo */
                    Date currentTime = Calendar.getInstance().getTime();
                    AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_LAST_BASS_LOGIN, new Gson().toJson(currentTime));

                    getExternalUrl();
                }
                break;
            case VACANCIES:
                ExternalUrlResponse externalUrlResponse = (ExternalUrlResponse) response.getResponse();
                if (!externalUrlResponse.getData().getResponse().isEmpty()) {
                    String externalURL = externalUrlResponse.getData().getResponse().get(0).getClv_urlservicio();

                    Uri vacanciesUri = safeHttpsUri(externalURL);
                    if (vacanciesUri != null) {
                        Intent webIntent = new Intent(ACTION_VIEW, vacanciesUri);
                        startActivity(webIntent);
                    }
                }
                break;
        }
    }

    /**
     *
     */
    private void openCollage(String urlString) {
        Intent intent = new Intent(ACTION_VIEW, Uri.parse(urlString));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setPackage("com.android.chrome");
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            FirebaseCrashlytics.getInstance().recordException(ex);
            intent.setPackage(null);
            startActivity(intent);
        }
    }

    /**
     *
     */
    @Override
    public void showError(ServicesError coppelServicesError) {
        if (holidayRoleRequestInProgress) {
            finishHolidayRoleRequest();
        }
        if (coppelServicesError.getMessage() != null) {
            switch (coppelServicesError.getType()) {
                case ServicesRequestType.INVALID_TOKEN:
                    EXPIRED_SESSION = true;
                    showWarningDialog(getString(R.string.expired_session));
                    break;
                default:
                    new Handler().postDelayed(() -> {
                        dialogFragmentWarning = new DialogFragmentWarning();
                        dialogFragmentWarning.setSinlgeOptionData(getString(R.string.attention), coppelServicesError.getMessage(), getString(R.string.accept));
                        dialogFragmentWarning.setOnOptionClick(HomeActivity.this);
                        dialogFragmentWarning.show(getSupportFragmentManager(), DialogFragmentWarning.TAG);
                        hideProgress();
                    }, 300);
                    break;
            }
        }
    }

    /**
     *
     */
    private void showBlockDialog(String key) {
        String message = getStringFromSharedPreferences(getApplicationContext(), key);
        showWarningDialog(message);
    }

    /**
     *
     */
    public void showWarningDialog(String message) {
        dialogFragmentWarning = new DialogFragmentWarning();
        dialogFragmentWarning.setSinlgeOptionData(getString(R.string.attention), message, getString(R.string.accept));
        dialogFragmentWarning.setOnOptionClick(this);
        dialogFragmentWarning.show(getSupportFragmentManager(), DialogFragmentWarning.TAG);
    }

    public void handleExpiredSession() {
        EXPIRED_SESSION = true;
        showWarningDialog(getString(R.string.expired_session));
    }

    /**
     *
     */
    @Override
    public void showProgress() {
        if (hideLoader) {
            if (dialogFragmentLoader != null && dialogFragmentLoader.isVisible()) {
                dialogFragmentLoader.close();
            }
            dialogFragmentLoader = new DialogFragmentLoader();
            dialogFragmentLoader.show(getSupportFragmentManager(), DialogFragmentLoader.TAG);
            hideLoader = true;
        }

    }

    /**
     *
     */
    @Override
    public void hideProgress() {
        if (dialogFragmentLoader != null && dialogFragmentLoader.isVisible()) {
            dialogFragmentLoader.dismissAllowingStateLoss();
            dialogFragmentLoader.close();
            hideLoader = false;
        }
    }

    /**
     *
     */
    public void forceHideProgress() {
        if (dialogFragmentLoader != null && dialogFragmentLoader.isVisible()) {
            dialogFragmentLoader.dismissAllowingStateLoss();
            dialogFragmentLoader.close();
            hideLoader = false;
        }
    }

    private void finishHolidayRoleRequest() {
        holidayRoleRequestInProgress = false;
        hideLoader = false;
        if (dialogFragmentLoader != null) {
            dialogFragmentLoader.close();
            dialogFragmentLoader = null;
        }
    }

    /**
     *
     */
    private void getRolType(int type) {
        String numEmployer = getStringFromSharedPreferences(this, SHARED_PREFERENCES_NUM_COLABORADOR);
        String token = getStringFromSharedPreferences(this, SHARED_PREFERENCES_TOKEN);
        switch (type) {
            case EXPENSESTRAVEL:
                ExpensesTravelRequestData expensesTravelRequestData = new ExpensesTravelRequestData(ExpensesTravelType.CONSULTA_PERMISO_ROL, 2, numEmployer);
                coppelServicesPresenter.getExpensesTravel(expensesTravelRequestData, token);
                break;
            case HOLIDAYS:
                HolidayRequestData holidayRequestData = new HolidayRequestData(HolidaysType.CONSULTA_ROL, 1, Integer.parseInt(numEmployer));
                coppelServicesPresenter.getHolidays(holidayRequestData, token);
                break;
        }
    }

    /**
     *
     */
    @Override
    public boolean validateSurveyAccess() {
        if (getStringFromSharedPreferences(getApplicationContext(), BLOCK_ENCUESTAS).equals(YES)) {
            showBlockDialog(BLOCK_MESSAGE_ENCUESTAS);
            return false;
        }
        return true;
    }

    /**
     *
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        Fragment f = getSupportFragmentManager().findFragmentById(R.id.flFragmentContainer);
        if (f instanceof BenefitsFragment)
            f.onRequestPermissionsResult(requestCode, permissions, grantResults);

    }

    /**
     *
     */
    private void getCollageURL() {
        String token = getStringFromSharedPreferences(
                        getApplicationContext(),
                        SHARED_PREFERENCES_TOKEN
                );
        coppelServicesPresenter.getCollege(profileResponse.getColaborador(), 19, token);
    }

    /**
     *
     */
    @Override
    public void showTitle(boolean show) {
        toolbar.setTitle(show ? titleActivity : "");
        changeIconToolbar(show ? R.drawable.ic_left_arrow_black : R.drawable.ic_close_black);
        if (!show) {
            isOpenMenuToolbar = true;
        }
    }

    /**
     *
     */
    @Override
    public void changeIconToolbar(int icon) {
        toolbar.setNavigationIcon(icon);
    }

    /**
     *
     */
    @Override
    public void showEliminatedOption(boolean show, String name) {
        eliminateOption.setVisibility(show ? View.VISIBLE : View.GONE);
        eliminateOption.setText(name);
        surveyInboxView.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    /**
     *
     */
    @Override
    public void showAuthorizeOption(boolean show) { /* USELESS IMPLEMENTATION */ }

    /**
     *
     */
    @Override
    public void setActionEliminatedOption(Command action) {
        eliminateOption.setOnClickListener(action::execute);
    }

    /**
     *
     */
    @Override
    public void setActionAuthorizeOption(Command action) { /* USELESS IMPLEMENTATION */ }

    /**
     * Check zendesk feature availability
     */
    public void checkZendeskFeature() {
        String zendeskFeature = getStringFromSharedPreferences(this, ZENDESK_FEATURE);
        if (zendeskFeature != null && zendeskFeature.equals(ZENDESK_FEATURE_ACTIVE_VALUE)) {
            initializeZendesk();
        }
    }

    /**
     * Initialize zendesk instance
     */
    private void initializeZendesk() {
        zendeskUtil.initialize(this, baseViewModel);
        zendeskUtil.setCallBack(this);
        zendeskUtil.setFeatureIsEnable(true);
        zendeskUtil.startMonitorChatStatus(0.30F);
        requestDataForZendesk();
    }

    private void requestNotificationPermission() {
        // Verifica si el permiso ha sido otorgado
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Log.d("Permisos", "Versión es Android 13 o superior");
            //TODO Permisos", "Versión es Android 13 o superior
            /*if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Log.d("Permisos", "Permiso NO concedido");
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.POST_NOTIFICATIONS)) {
                    if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.POST_NOTIFICATIONS)) {
                        //TODO Permisos Mostrar racional para el permiso
                        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
                    } else {
                        //TODO Mostrar un Toast si el permiso fue denegado anteriormente
                        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
                        Toast.makeText(this, getString(R.string.default_permission_notification), Toast.LENGTH_LONG).show();
                    }
                }
            } else {
                Log.d("Permisos", "Permiso concedido");
            }*/
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.POST_NOTIFICATIONS)) {
                    // Solicitar el permiso nuevamente
                    ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
                } else {
                    // El usuario seleccionó "No volver a preguntar", dirigirlo a la configuración
                    Toast.makeText(this, getString(R.string.default_permission_notification), Toast.LENGTH_LONG).show();
                }
            }

        }
    }

    /**
     * Callbacks zendesk
     */
    @Override
    public void enableZendeskFeature() {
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
}
