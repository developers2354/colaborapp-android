package com.coppel.rhconecta.dev.presentation.splash;

import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_GENERAL_CONFIGURATION;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.getVersionApp;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.setEndpointConfig;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.updateEndpoints;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_GOTO_SECTION;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_EXPENSES;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_HOLIDAYS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_NOTIFICATION_EXPENSES_AUTHORIZE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_SAVING_FUND;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.airbnb.lottie.LottieAnimationView;
import com.bumptech.glide.Glide;
import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.analytics.AnalyticsFlow;
import com.coppel.rhconecta.dev.analytics.time.AnalyticsTimeAppCompatActivity;
import com.coppel.rhconecta.dev.analytics.time.AnalyticsTimeManager;
import com.coppel.rhconecta.dev.business.interfaces.IServicesContract;
import com.coppel.rhconecta.dev.business.models.LoginResponse;
import com.coppel.rhconecta.dev.business.models.ProfileResponse;
import com.coppel.rhconecta.dev.business.presenters.CoppelServicesPresenter;
import com.coppel.rhconecta.dev.business.utils.CustomCallBack;
import com.coppel.rhconecta.dev.business.utils.ServicesError;
import com.coppel.rhconecta.dev.business.utils.ServicesRequestType;
import com.coppel.rhconecta.dev.business.utils.ServicesResponse;
import com.coppel.rhconecta.dev.business.utils.ShareUtil;
import com.coppel.rhconecta.dev.di.analytics.DaggerAnalyticsComponent;
import com.coppel.rhconecta.dev.presentation.common.builder.IntentBuilder;
import com.coppel.rhconecta.dev.presentation.common.extension.IntentExtension;
import com.coppel.rhconecta.dev.presentation.common.view_model.ProcessStatus;
import com.coppel.rhconecta.dev.system.notification.CoppelNotificationManager;
import com.coppel.rhconecta.dev.system.notification.NotificationDestination;
import com.coppel.rhconecta.dev.system.notification.NotificationType;
import com.coppel.rhconecta.dev.views.activities.HomeActivity;
import com.coppel.rhconecta.dev.views.activities.LoginMicrosoftActivity;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentWarning;
import com.coppel.rhconecta.dev.views.utils.AppConstants;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.remoteconfig.ConfigUpdate;
import com.google.firebase.remoteconfig.ConfigUpdateListener;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.File;
import java.util.concurrent.TimeUnit;

import javax.inject.Inject;

import cn.pedant.SweetAlert.SweetAlertDialog;

/**
 *
 */
public class SplashScreenActivity
        extends AnalyticsTimeAppCompatActivity
        implements IServicesContract.View, DialogFragmentWarning.OnOptionClick {

    /* */
    @Inject
    public SplashViewModel splashViewModel;

    /* */
    private CoppelServicesPresenter coppelServicesPresenter;
    /* */
    private LoginResponse loginResponse;
    /* */
    private ProfileResponse profileResponse;
    /* */
    private DialogFragmentWarning dialogFragmentWarning;
    /* */
    private FirebaseRemoteConfig mFirebaseRemoteConfig;
    /* */
    private NotificationDestination notificationDestination;
    /* */
    private String goTosection = "";
    /* */
    private boolean EXPIRED_SESSION = false;

    private JsonObject generalConfiguration;
    Integer validateVersionCode;
    private LottieAnimationView loaderView;
    private ImageView imgvLogo;
    private ProgressBar progressBar;
    private TextView tvVersion;

    /**
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (com.coppel.rhconecta.dev.BuildConfig.ENABLE_SECURE_FLAG) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        }
        setContentView(R.layout.activity_splash_screen);
        DaggerAnalyticsComponent.create().injectSplash(this);
        loaderView = findViewById(R.id.loaderView);
        //imgvLogo = findViewById(R.id.imgvLogo);
        progressBar = findViewById(R.id.progressBar);
        tvVersion = findViewById(R.id.tvVersion);

        setupFirebaseInstanceId();
        setupViews();
        //validateVersionMessage();
        //init();
        validateRoot();
        observeViewModel();
        checkAndSendAnalyticsIfExists();

    }

    /**
     *
     */
    private void setupFirebaseInstanceId() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String newToken = task.getResult();
                if (newToken != null && !newToken.isEmpty())
                    AppUtilities.saveStringInSharedPreferences(
                            getApplicationContext(),
                            AppConstants.SHARED_PREFERENCES_FIREBASE_TOKEN,
                            newToken
                    );
            }
        });
    }

    /**
     *
     */
    private void initValues() {
        NotificationType notificationType = IntentExtension
                .getSerializableExtra(getIntent(), NotificationType.NOTIFICATION_TYPE, NotificationType.class);

        if (notificationType == null) {
            Bundle bundle = getIntent().getExtras();
            if (bundle != null) {
                CoppelNotificationManager cnm = new CoppelNotificationManager(this);
                notificationType = cnm.fromBundle(bundle);
            }
        }

        if (notificationType != null) {
            notificationDestination = notificationType.getNotificationDestination();
            setupGoto();
        }
        startApp();

    }

    /**
     *
     */
    private void checkAndSendAnalyticsIfExists() {
        AnalyticsTimeManager atm = getAnalyticsTimeManager();
        if (atm.existsFlow()) {
            AnalyticsFlow analyticsFlow = atm.getAnalyticsFlow();
            long totalTimeInSeconds = atm.end();
            splashViewModel.sendTimeByAnalyticsFlow(analyticsFlow, totalTimeInSeconds);
        }
    }

    /**
     *
     */
    private void observeViewModel() {
        splashViewModel.getSendTimeByAnalyticsFlowStatus()
                .observe(this, this::sendTimeByAnalyticsFlowStatusObserver);
    }

    /**
     *
     */
    private void sendTimeByAnalyticsFlowStatusObserver(ProcessStatus processStatus) {
        switch (processStatus) {
            case LOADING:
                break;
            case FAILURE:
                Toast.makeText(this, R.string.default_server_error, Toast.LENGTH_SHORT).show();
                getAnalyticsTimeManager().clear();
                break;
            case COMPLETED:
                getAnalyticsTimeManager().clear();
                break;
        }
    }

    /* */
    private void setupGoto() {
        if (notificationDestination == NotificationDestination.SAVING_FOUND)
            goTosection = OPTION_SAVING_FUND;
        if (notificationDestination == NotificationDestination.HOLIDAYS)
            goTosection = OPTION_HOLIDAYS;
        if (notificationDestination == NotificationDestination.EXPENSES)
            goTosection = OPTION_EXPENSES;
        if (notificationDestination == NotificationDestination.EXPENSES_AUTHORIZE)
            goTosection = OPTION_NOTIFICATION_EXPENSES_AUTHORIZE;
    }

    /**
     *
     */
    private void setupViews() {
        String environmentLabel = com.coppel.rhconecta.dev.business.Configuration.AppConfig.getEnvironmentLabel();
        String versionText = environmentLabel.isEmpty()
                ? String.format("V. %s", getVersionApp())
                : String.format("V. %s (%s)", getVersionApp(), environmentLabel);
        tvVersion.setText(versionText);
        getWindow().setBackgroundDrawable(null);
    }

    /**
     *
     */
    private void startApp() {
        if (AppUtilities.getBooleanFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_IS_LOGGED_IN)) {
            initHome();
        } else {
            new Handler().postDelayed(() -> {
                startActivity(new Intent(SplashScreenActivity.this, LoginMicrosoftActivity.class));
                finish();
            }, 2000);
        }
    }

    private void initHome() {
        coppelServicesPresenter = new CoppelServicesPresenter(this, this);

        String strLoginResponse = AppUtilities.getStringFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_LOGIN_RESPONSE);
        loginResponse = new Gson().fromJson(strLoginResponse, LoginResponse.class);

        String email = AppUtilities.getStringFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_EMAIL);
        String token = AppUtilities.getStringFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN);
        String employee = AppUtilities.getStringFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR);
        coppelServicesPresenter.requestProfile(
                employee,
                email,
                token
        );
        String strProfileResponse = AppUtilities.getStringFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_PROFILE_RESPONSE);
        profileResponse = new Gson().fromJson(strProfileResponse, ProfileResponse.class);
    }

    @Override
    public void showResponse(ServicesResponse response) {
        switch (response.getType()) {
            case ServicesRequestType.LOGIN:
                loginResponse = (LoginResponse) response.getResponse();
                manageLoginResponse(loginResponse);
                break;
            case ServicesRequestType.PROFILE:
                profileResponse = (ProfileResponse) response.getResponse();
                manageProfileResponse(profileResponse);
                break;
        }
    }

    /**
     *
     */
    private void manageLoginResponse(LoginResponse loginResponse) {
        String token = AppUtilities.getStringFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN);
        if (loginResponse.getData().getResponse().getErrorCode() == -10) {
            showMessageUser(loginResponse.getData().getResponse().getUserMessage());
        } else {
            String email = AppUtilities.getStringFromSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_EMAIL);
            coppelServicesPresenter.requestProfile(
                    loginResponse.getData().getResponse().getCliente(),
                    email,
                    token
            );
        }
    }

    /**
     *
     */
    private void manageProfileResponse(ProfileResponse profileResponse) {
        ProfileResponse.Response profileInternalResponse = profileResponse.getData().getResponse()[0];
        saveProfileInternalResponse(profileInternalResponse);
        saveBoolean(AppConstants.SHARED_PREFERENCES_FILIAL, profileInternalResponse.getEsFilial() == 1);
        ShareUtil.toSaveMainSection(profileInternalResponse.getSeccionesApp());

        Intent intent = new IntentBuilder(new Intent(this, HomeActivity.class))
                .putSerializableExtra(AppConstants.BUNDLE_LOGIN_RESPONSE, loginResponse)
                .putSerializableExtra(AppConstants.BUNLDE_PROFILE_RESPONSE, profileResponse)
                .build();
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);

        if (notificationDestination != null) {
            IntentExtension.putSerializableExtra(
                    intent,
                    NotificationDestination.NOTIFICATION_DESTINATION,
                    notificationDestination
            );
        }

        if (!goTosection.isEmpty())
            IntentExtension.putStringExtra(intent, BUNDLE_GOTO_SECTION, goTosection);


        startActivity(intent);
        finish();
    }

    /**
     *
     */
    private void saveLoginInternalResponse(LoginResponse.Response loginInternalResponse) {
        saveString(AppConstants.SHARED_PREFERENCES_TOKEN, loginInternalResponse.getToken());
        saveString(AppConstants.SHARED_PREFERENCES_TOKEN_USER, loginInternalResponse.getToken_user());
        saveString(AppConstants.SHARED_PREFERENCES_LOGIN_RESPONSE, new Gson().toJson(loginResponse));
    }

    /**
     *
     */
    private void saveProfileInternalResponse(ProfileResponse.Response profileInternalResponse) {
        saveString(AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR, profileInternalResponse.getColaborador());
        saveString(AppConstants.SHARED_PREFERENCES_STATE_COLABORADOR, String.valueOf(profileInternalResponse.getEstado()));
        saveString(AppConstants.SHARED_PREFERENCES_CITY_COLABORADOR, String.valueOf(profileInternalResponse.getCiudad()));
        saveBoolean(AppConstants.SHARED_PREFERENCES_IS_GTE, profileInternalResponse.getEsGte() == 1);
        saveBoolean(AppConstants.SHARED_PREFERENCES_IS_SUPLENTE, profileInternalResponse.getEsSuplente() == 1);
        saveString(AppConstants.SHARED_PREFERENCES_NUM_GTE, String.valueOf(profileInternalResponse.getGte()));
        saveString(AppConstants.SHARED_PREFERENCES_NUM_SUPLENTE, String.valueOf(profileInternalResponse.getSuplente()));
        saveString(AppConstants.SHARED_PREFERENCES_PROFILE_RESPONSE, new Gson().toJson(profileResponse.getData().getResponse()[0]));
    }

    /**
     *
     */
    private void saveString(String key, String value) {
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), key, value);
    }

    /**
     *
     */
    private void saveBoolean(String key, boolean value) {
        AppUtilities.saveBooleanInSharedPreferences(getApplicationContext(), key, value);
    }

    /**
     *
     */
    @Override
    public void showError(ServicesError coppelServicesError) {
        if (coppelServicesError.isExecuteInBackground()) {
            //startActivity(new Intent(SplashScreenActivity.this, LoginActivity.class));
            startActivity(new Intent(SplashScreenActivity.this, LoginMicrosoftActivity.class));
            finish();
            return;
        }

        if (coppelServicesError.getType() == ServicesRequestType.INVALID_TOKEN) {
            EXPIRED_SESSION = true;
        }
        try {
            dialogFragmentWarning = new DialogFragmentWarning();
            dialogFragmentWarning.setSinlgeOptionData(getString(R.string.attention), coppelServicesError.getMessage(), getString(R.string.accept));
            dialogFragmentWarning.setOnOptionClick(this);
            dialogFragmentWarning.show(getSupportFragmentManager(), DialogFragmentWarning.TAG);
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), coppelServicesError.getMessage(), Toast.LENGTH_SHORT).show();
        }

    }

    /**
     *
     */
    @Override
    public void showProgress() { /* USELESS IMPLEMENTATION */ }

    /**
     *
     */
    @Override
    public void hideProgress() { /* USELESS IMPLEMENTATION */ }

    /**
     *
     */
    @Override
    public void onLeftOptionClick() {
        /* USELESS IMPLEMENTATION */
        Log.i("prueba", "onLeftOptionClick");

    }

    /**
     *
     */
    @Override
    public void onRightOptionClick() {
        Log.i("prueba", "onRightOptionClick");
        dialogFragmentWarning.close();

        if (EXPIRED_SESSION) {
            startActivity(new Intent(SplashScreenActivity.this, LoginMicrosoftActivity.class));
            AppUtilities.saveBooleanInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_IS_LOGGED_IN, false);
            EXPIRED_SESSION = false;
        }

        finish();
    }

    /**
     *
     */
    private void init() {
        mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(TimeUnit.HOURS.toSeconds(12))
                //.setDeveloperModeEnabled(BuildConfig.DEBUG)
                .build();
        mFirebaseRemoteConfig.setConfigSettingsAsync(configSettings).addOnCompleteListener(SplashScreenActivity.this, task -> fetchEndpoints());
    }

    /**
     *
     */
    private void fetchEndpoints() {
        mFirebaseRemoteConfig.fetchAndActivate()
                .addOnCompleteListener(SplashScreenActivity.this, new OnCompleteListener<Boolean>() {
                    @Override
                    public void onComplete(@NonNull Task<Boolean> task) {
                        setEndpoints();
                    }
                });
        mFirebaseRemoteConfig.addOnConfigUpdateListener(new ConfigUpdateListener() {
            @Override
            public void onUpdate(@NonNull ConfigUpdate configUpdate) {
                Log.d("TAG", "Updated keys: " + configUpdate.getUpdatedKeys());
                Log.d("TAG", "Updated keys: " + configUpdate);

                mFirebaseRemoteConfig.activate().addOnCompleteListener(new OnCompleteListener() {
                    @Override
                    public void onComplete(@NonNull Task task) {
                        Log.d("TAG", "onComplete task: " + task);
                        for (String key : configUpdate.getUpdatedKeys()) {
                            updateEndpoints(mFirebaseRemoteConfig, key);
                        }
                    }
                });
            }

            @Override
            public void onError(@NonNull FirebaseRemoteConfigException error) {
                Log.w("TAG", "Config update error with code: " + error.getCode(), error);
            }

        });


    }

    /**
     *
     */
    private void setEndpoints() {
        setEndpointConfig(mFirebaseRemoteConfig, new CustomCallBack() {

            @Override
            public void onComplete(String result) {
                validateVersionMessage();
                //initValues();
            }

            @Override
            public void onFail(String result) {
                //Toast.makeText(getApplicationContext(), result, Toast.LENGTH_SHORT).show();
                Toast.makeText(getApplicationContext(), R.string.default_server_error, Toast.LENGTH_SHORT).show();
                fetchEndpoints();
            }
        });
    }

    /**
     *
     */
    private void showMessageUser(String msg) {
        new Handler().postDelayed(() -> {
            dialogFragmentWarning = new DialogFragmentWarning();
            dialogFragmentWarning.setSinlgeOptionData(getString(R.string.attention), msg, getString(R.string.accept));
            dialogFragmentWarning.setOnOptionClick(SplashScreenActivity.this);
            dialogFragmentWarning.show(getSupportFragmentManager(), DialogFragmentWarning.TAG);

        }, 1500);
    }

    private static boolean checkRootMethod() {
        String[] paths = {"/system/app/Superuser.apk", "/sbin/su", "/system/bin/su", "/system/xbin/su", "/data/local/xbin/su", "/data/local/bin/su", "/system/sd/xbin/su",
                "/system/bin/failsafe/su", "/data/local/su", "/su/bin/su"};
        try {
            for (String path : paths) {
                if (new File(path).exists()) return true;
            }
        } catch (Exception e) {
            Log.i("Exception", "Exception: " + e);
        }
        return false;
    }

    private void validateRoot() {
        new Handler().postDelayed(() -> {
            if (checkRootMethod()) {
                dialogFragmentWarning = new DialogFragmentWarning();
                dialogFragmentWarning.setSinlgeOptionData(getString(R.string.attention), getString(R.string.root_message), getString(R.string.accept));
                dialogFragmentWarning.setOnOptionClick(this);
                dialogFragmentWarning.show(getSupportFragmentManager(), DialogFragmentWarning.TAG);
            } else {
                init();
            }
        }, 1500);
    }

    private Integer validateVersion() {
        generalConfiguration = AppUtilities.getJsonObjectFromSharedPreferences(this, ENDPOINT_GENERAL_CONFIGURATION);
        JsonObject versionAndroid = generalConfiguration.get("AppVersion_Android").getAsJsonObject();
        String min = versionAndroid.get("min").getAsString();
        String max = versionAndroid.get("max").getAsString();
        String versionApp = getVersionApp();
        //comparacion de versiones
        int minr = compareVersions(versionApp, min);
        int maxr = compareVersions(versionApp, max);
        if (minr == -1)
            return -1;
        else if (maxr == -1)
            return 0;
        else
            return 1;
    }

    public void validateVersionMessage() {
        validateVersionCode = validateVersion();

        switch (validateVersionCode) {
            case -1:
                //obligar a actualizar
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle("Actualización Disponible")
                        .setMessage("Una nueva version disponible. Actualiza la app para continuar.")
                        .setPositiveButton("Actualizar", (dialog, which) -> {
                            // Acción al presionar Aceptar
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));
                            finish();
                        })
                        .setCancelable(false)
                        .show();
                break;
            case 0:
                //levantar modal para avisar que hay una nueva pero no es necesario descargar aun
                AlertDialog.Builder builder2 = new AlertDialog.Builder(this);
                builder2.setTitle("Actualización Disponible")
                        .setMessage("Una nueva version disponible. Actualiza la app.")
                        .setPositiveButton("Actualizar", (dialog, which) -> {
                            // Acción al presionar Aceptar
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));
                            finish();
                        })
                        .setNegativeButton("Despues", (dialog, which) -> {
                            dialog.dismiss();
                            initValues();
                        })
                        .setCancelable(false)
                        .show();
                break;
            case 1:
                //dejar pasar normal
                initValues();

                break;
            default:
                System.out.println("El resultado es desconocido.");
        }
    }

    private void showDialogAlt(String message) {
        new SweetAlertDialog(this, SweetAlertDialog.WARNING_TYPE)
                .setTitleText(getString(R.string.attention))
                .setContentText(message)
                .setConfirmText(getString(R.string.accept))
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sweetAlertDialog) {

                    }
                })
                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sweetAlertDialog) {

                    }
                })
                .show();
    }

    public static int compareVersions(String _enApp, String _enServidor) {
        String[] enApp = _enApp.split("\\.");
        String[] enServidor = _enServidor.split("\\.");
        int k = Math.min(enApp.length, enServidor.length);
        int result = 0;

        for (int i = 0; i < k; ++i) {
            int enAppPart = Integer.parseInt(enApp[i]);
            int enServidorPart = Integer.parseInt(enServidor[i]);

            if (enAppPart > enServidorPart) {
                result = 1;
                break;
            } else if (enAppPart < enServidorPart) {
                result = -1;
                break;
            }
        }

        if (result == 0) {
            if (enApp.length == enServidor.length) {
                result = 0;
            } else {
                result = enApp.length < enServidor.length ? -1 : 1;
            }
        }

        return result;
    }

}
