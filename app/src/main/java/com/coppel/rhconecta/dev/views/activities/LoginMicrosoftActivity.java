package com.coppel.rhconecta.dev.views.activities;

import static com.coppel.rhconecta.dev.CoppelApp.getContext;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.setEndpointConfig;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNLDE_PROFILE_RESPONSE;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.interfaces.IServicesContract;
import com.coppel.rhconecta.dev.business.models.LoginResponse;
import com.coppel.rhconecta.dev.business.models.ProfileResponse;
import com.coppel.rhconecta.dev.business.presenters.CoppelServicesPresenter;
import com.coppel.rhconecta.dev.business.utils.CustomCallBack;
import com.coppel.rhconecta.dev.business.utils.MSGraphRequestWrapper;
import com.coppel.rhconecta.dev.business.utils.ServicesError;
import com.coppel.rhconecta.dev.business.utils.ServicesResponse;
import com.coppel.rhconecta.dev.business.utils.ShareUtil;
import com.coppel.rhconecta.dev.presentation.common.builder.IntentBuilder;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentLoader;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentWarning;
import com.coppel.rhconecta.dev.views.utils.AppConstants;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.google.gson.Gson;
import com.microsoft.identity.client.AuthenticationCallback;
import com.microsoft.identity.client.IAccount;
import com.microsoft.identity.client.IAuthenticationResult;
import com.microsoft.identity.client.IPublicClientApplication;
import com.microsoft.identity.client.ISingleAccountPublicClientApplication;
import com.microsoft.identity.client.Prompt;
import com.microsoft.identity.client.PublicClientApplication;
import com.microsoft.identity.client.SignInParameters;
import com.microsoft.identity.client.exception.MsalClientException;
import com.microsoft.identity.client.exception.MsalException;
import com.microsoft.identity.client.exception.MsalServiceException;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class LoginMicrosoftActivity extends AppCompatActivity implements IServicesContract.View, DialogFragmentWarning.OnOptionClick {
    private static final String TAG = LoginMicrosoftActivity.class.getSimpleName();


    private ISingleAccountPublicClientApplication mSingleAccountApp;
    private IAccount mAccount;
    private Button btnLogIn;
    private CoppelServicesPresenter coppelServicesPresenter;
    private DialogFragmentLoader dialogFragmentLoader;

    private FirebaseRemoteConfig mFirebaseRemoteConfig;
    private DialogFragmentWarning dialogFragmentWarning;
    private boolean finishApp = false;
    private String currentAccessToken = null;
    
    private int retryCount = 0;
    private static final int MAX_RETRIES = 3;

    //Inicializa el lanzador de permisos
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Log.i("prueba", "Permiso concedido");
                    // El permiso fue concedido, puedes enviar notificaciones
                } else {
                    Log.i("prueba", "Permiso denegado");
                    // El permiso fue denegado, maneja este caso
                }
            });

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (currentAccessToken != null) {
            outState.putString("currentAccessToken", currentAccessToken);
        }
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState.containsKey("currentAccessToken")) {
            currentAccessToken = savedInstanceState.getString("currentAccessToken");
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (com.coppel.rhconecta.dev.BuildConfig.ENABLE_SECURE_FLAG) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        }
        setContentView(R.layout.activity_login_microsoft);
        btnLogIn = findViewById(R.id.btnLogInMicrosoft);
        // Deshabilitado hasta que setEndpoints() confirme que ServicesConstants ya se repobló
        // desde SharedPreferences (evita que un login iniciado antes de que termine el fetch de
        // Remote Config dispare requests con endpoints vacíos, ej. tras closeApp() sin reinicio).
        btnLogIn.setEnabled(false);
        // Failsafe: initRemoteConfig()/fetchEndpoints() usan addOnCompleteListener(Activity, ...),
        // que Play Services cancela sin avisar si la Activity pasa por onStop() antes de completar
        // (ej. el diálogo del sistema de requestNotificationPermission() más abajo). Sin esto, el
        // botón podría quedar deshabilitado para siempre en un dispositivo real.
        new Handler().postDelayed(() -> {
            if (!isFinishing() && !isDestroyed()) {
                btnLogIn.setEnabled(true);
            }
        }, 5000);

        coppelServicesPresenter = new CoppelServicesPresenter(this, this);
        initializeUI();
        PublicClientApplication.createSingleAccountPublicClientApplication(getContext(),
                R.raw.auth_config_single_account,
                new IPublicClientApplication.ISingleAccountApplicationCreatedListener() {
                    @Override
                    public void onCreated(ISingleAccountPublicClientApplication application) {

                        //mSingleAccountApp.signIn(this, null, getScopes(), getAuthInteractiveCallback());
                        mSingleAccountApp = application;
                        Log.i("prueba", "onCreated: " + mSingleAccountApp);
                        loadAccount();
                    }

                    @Override
                    public void onError(MsalException exception) {
                        FirebaseCrashlytics.getInstance().recordException(exception);
                        showErrorDialog(getString(R.string.attention), getString(R.string.error_login_microsoft));
                    }
                });

        initRemoteConfig();
        requestNotificationPermission();

    }

    private void initializeUI() {

        btnLogIn = findViewById(R.id.btnLogInMicrosoft);
        final String defaultGraphResourceUrl = MSGraphRequestWrapper.MS_GRAPH_ROOT_ENDPOINT + "v1.0/me";
        btnLogIn.setOnClickListener(v -> {
            if (mSingleAccountApp == null) {
                // La creación del cliente MSAL (onCreate) todavía no completa o falló; su propio
                // onError ya registra en Crashlytics y muestra un diálogo. No reintentar en silencio.
                Log.i("prueba", "mSingleAccountApp = null");
                showErrorDialog(getString(R.string.attention), getString(R.string.error_login_microsoft));
                return;
            }

            //mSingleAccountApp.signIn(LoginMicrosoftActivity.this, null, getScopes(), getAuthInteractiveCallback());
            // Crea un nuevo objeto SignInParameters
            SignInParameters.SignInParametersBuilder builder = SignInParameters.builder();

            // Set the activity, login hint, and scopes
            builder.withActivity(LoginMicrosoftActivity.this)
                    .withLoginHint(null) // Optional login hint
                    .withScopes(Arrays.asList(getScopes())); // Define your list of scopes

            // Optionally set the prompt and authentication callback
            builder.withPrompt(Prompt.LOGIN);
            builder.withCallback(getAuthInteractiveCallback());
            // Finally build the parameters object
            SignInParameters parameters = builder.build();

            // Use the parameters with your sign-in call
            retryCount = 0; // Reset retry count on manual login
            mSingleAccountApp.signIn(parameters);
        });
    }

    private String[] getScopes() {
        return new String[]{com.coppel.rhconecta.dev.BuildConfig.MSAL_SCOPE};
    }

    private void loadAccount() {
        if (mSingleAccountApp == null) {
            return;
        }

        mSingleAccountApp.getCurrentAccountAsync(new ISingleAccountPublicClientApplication.CurrentAccountCallback() {
            @Override
            public void onAccountLoaded(@Nullable IAccount activeAccount) {
                // You can use the account data to update your UI or your app database.
                mAccount = activeAccount;
                //updateUI();
            }

            @Override
            public void onAccountChanged(@Nullable IAccount priorAccount, @Nullable IAccount currentAccount) {
                if (currentAccount == null) {
                    // Perform a cleanup task as the signed-in account changed.
                    //showToastOnSignOut();
                }
            }

            @Override
            public void onError(@NonNull MsalException exception) {

                //displayError(exception);
            }
        });
    }

    private void showLoaderDialog() {
        if (isFinishing() || isDestroyed() || getSupportFragmentManager().isStateSaved()) {
            return;
        }
        dialogFragmentLoader = new DialogFragmentLoader();
        dialogFragmentLoader.show(getSupportFragmentManager(), DialogFragmentLoader.TAG);
    }

    private AuthenticationCallback getAuthInteractiveCallback() {
        showLoaderDialog();
        return new AuthenticationCallback() {

            @Override
            public void onSuccess(IAuthenticationResult authenticationResult) {
                retryCount = 0; // Reset retry count on success
                Log.i("token", authenticationResult.getAccessToken());
                /* Successfully got a token, use it to call a protected resource - MSGraph */
                Log.d("SingleAccountModeFrag", "Successfully authenticated");
                if (authenticationResult.getAccount().getClaims() != null) {
                    Log.d("SingleAccountModeFrag", "ID Token: " + authenticationResult.getAccount().getClaims().get("id_token"));
                    Log.i("prueba", "ID Token: " + authenticationResult.getAccount().getClaims().get("id_token"));
                }
                Log.i("prueba", "GET getAccessToken: " + authenticationResult.getAccessToken());
                //Toast.makeText(LoginMicrosoftActivity.this, "Authentication success" + authenticationResult.getAccessToken(), Toast.LENGTH_SHORT).show();
                /* Update account */
                mAccount = authenticationResult.getAccount();
                //updateUI();

                currentAccessToken = authenticationResult.getAccessToken();
                coppelServicesPresenter.requestProfileLogin("", "", "Bearer " + authenticationResult.getAccessToken());
                //coppelServicesPresenter.requestProfileLogin("98450221", "", "Bearer " + authenticationResult.getAccessToken()); //Modificaciones Antonio

                /*
                coppelServicesPresenter.requestProfileLogin("", "", "Bearer " + localtoken);
                AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN, "Bearer " + localtoken);
                AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN_USER, "Bearer "+ localtoken);
                */

                /* call graph */
            }

            @Override
            public void onError(MsalException exception) {
                dialogFragmentLoader.close();
                /* Failed to acquireToken */
                Log.d(TAG, "Authentication failed: " + exception.toString());
                
                if (retryCount < MAX_RETRIES) {
                    retryCount++;
                    Log.d(TAG, "Retrying authentication... Attempt " + retryCount + " of " + MAX_RETRIES);
                    
                    // Show loader again for retry
                    showLoaderDialog();

                    mSingleAccountApp.signOut(new ISingleAccountPublicClientApplication.SignOutCallback() {
                        @Override
                        public void onSignOut() {
                            if (mSingleAccountApp == null) {
                                dialogFragmentLoader.close();
                                return;
                            }

                            // Add a small delay before retrying to avoid immediate loops
                            new Handler().postDelayed(() -> {
                                SignInParameters.SignInParametersBuilder builder = SignInParameters.builder();
                                builder.withActivity(LoginMicrosoftActivity.this)
                                        .withLoginHint(null)
                                        .withScopes(Arrays.asList(getScopes()))
                                        .withPrompt(Prompt.LOGIN)
                                        .withCallback(getAuthInteractiveCallback());
                                
                                SignInParameters parameters = builder.build();
                                mSingleAccountApp.signIn(parameters);
                            }, 1500); // 1.5 seconds delay
                        }

                        @Override
                        public void onError(@NonNull MsalException exception) {
                            dialogFragmentLoader.close();
                            showErrorDialog(getString(R.string.attention), exception.getMessage());
                        }
                    });
                } else {
                    // Max retries reached, show error to user
                    retryCount = 0; // Reset for next manual attempt
                    mSingleAccountApp.signOut(new ISingleAccountPublicClientApplication.SignOutCallback() {
                        @Override
                        public void onSignOut() {
                            showErrorDialog(getString(R.string.attention), getString(R.string.error_login_microsoft));
                        }

                        @Override
                        public void onError(@NonNull MsalException exception) {
                            showErrorDialog(getString(R.string.attention), getString(R.string.error_login_microsoft));
                        }
                    });
                }

                if (exception instanceof MsalClientException) {
                    /* Exception inside MSAL, more info inside MsalError.java */
                } else if (exception instanceof MsalServiceException) {
                    /* Exception when communicating with the STS, likely config issue */
                }
            }

            @Override
            public void onCancel() {
                /* User canceled the authentication */
                dialogFragmentLoader.close();
                Log.d(TAG, "User cancelled login.");
            }
        };
    }

    private void callGraphAPI(final IAuthenticationResult authenticationResult) {
        /*MSGraphRequestWrapper.callGraphAPIUsingVolley(
                getContext(),
                "https://graph.microsoft.com/v1.0/me?$select=employeeId,mail",
                authenticationResult.getAccessToken(),
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        /* Successfully called graph, process data and send to UI */
                        /*Log.i("prueba", "Response json : " + response.toString());

                        Log.i("prueba", "Numero de empleado : " + response.optString("employeeId", ""));
                        String employeeId = response.optString("employeeId", "");
                        String email = response.optString("mail", "");

                        //AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_EMAIL, email);
                        //AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN,  authenticationResult.getAccessToken());
                        //AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN_USER, authenticationResult.getAccessToken());
                        coppelServicesPresenter.requestProfileLogin(employeeId, email, authenticationResult.getAccessToken());
                        //displayGraphResult(response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.d(TAG, "Error: " + error.toString());
                        //displayError(error);
                    }
                });*/



    }

    @Override
    public void showResponse(ServicesResponse response) {
        hideProgress();
        if (currentAccessToken != null) {
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN, "Bearer " + currentAccessToken);
            AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN_USER, "Bearer " + currentAccessToken);
        }

        ProfileResponse profileResponse = (ProfileResponse) response.getResponse();
        LoginResponse loginResponse = new LoginResponse();

        ProfileResponse.Response profile = profileResponse.getData().getResponse()[0];
        /*loginResponse.getData().getResponse().setToken(profile.getToken());
        loginResponse.getData().getResponse().setToken_user(profile.getToken());
        loginResponse.getData().getResponse().setCliente(profile.getColaborador());*/
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_PROFILE_RESPONSE, new Gson().toJson(profile));
        AppUtilities.saveBooleanInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_FILIAL, profile.getEsFilial() == 1);
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_EMAIL, profile.getCorreo());
        AppUtilities.saveBooleanInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_IS_LOGGED_IN, true);
        //AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN, profile.getToken());
        //AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_TOKEN_USER, profile.getToken());
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_LOGIN_RESPONSE, new Gson().toJson(loginResponse));

        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR, profile.getColaborador());

        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_STATE_COLABORADOR, String.valueOf(profile.getEstado()));
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_CITY_COLABORADOR, String.valueOf(profile.getCiudad()));
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_NUM_GTE, String.valueOf(profile.getGte()));
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_NUM_SUPLENTE, String.valueOf(profile.getSuplente()));
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_CENTRO, String.valueOf(profile.getCentro()));
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_REGION, String.valueOf(profile.getRegion()));
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_SECTION, String.valueOf(profile.getSeccion()));
        //BADGE
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_NOMBRE_COLABORADOR, String.valueOf(profile.getNombreColaborador()));
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_APELLIDOP, String.valueOf(profile.getApellidoP()));
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_NUM_EMPRESA, String.valueOf(profile.getEmpresa()));
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_NSS, String.valueOf(profile.getNss()));

        /* Almacenamos la fecha en la que se inicio sesion */
        Date currentTime = Calendar.getInstance().getTime();
        AppUtilities.saveStringInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_LAST_SSO_LOGIN, new Gson().toJson(currentTime));

        /*Almacenamos si es Gerente*/
        AppUtilities.saveBooleanInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_IS_GTE, profile.getEsGte() == 1);
        AppUtilities.saveBooleanInSharedPreferences(getApplicationContext(), AppConstants.SHARED_PREFERENCES_IS_SUPLENTE, profile.getEsSuplente() == 1);
        ShareUtil.toSaveMainSection(profile.getSeccionesApp());


        Intent intent = new IntentBuilder(new Intent(this, HomeActivity.class))
                .putSerializableExtra(BUNLDE_PROFILE_RESPONSE, profileResponse)
                .build();
        startActivity(intent);
        finish();

    }


    private void showErrorDialog(String title, String message) {
        if (isFinishing() || isDestroyed() || getSupportFragmentManager().isStateSaved()) {
            return;
        }
        
        dialogFragmentWarning = new DialogFragmentWarning();
        dialogFragmentWarning.setSinlgeOptionData(title, message != null ? message : getString(R.string.error_login_microsoft), getString(R.string.accept));
        dialogFragmentWarning.setOnOptionClick(LoginMicrosoftActivity.this);
        dialogFragmentWarning.show(getSupportFragmentManager(), DialogFragmentWarning.TAG);
    }

    @Override
    public void showError(ServicesError coppelServicesError) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                hideProgress();
                showErrorDialog(getString(R.string.attention), coppelServicesError.getMessage());
            }
        }, 1500);

    }

    @Override
    public void showProgress() {
        //dialogFragmentLoader = new DialogFragmentLoader();
        //dialogFragmentLoader.show(getSupportFragmentManager(), DialogFragmentLoader.TAG);
    }

    @Override
    public void hideProgress() {
        if (dialogFragmentLoader != null) {
            dialogFragmentLoader.close();
        }
        androidx.fragment.app.Fragment fragment = getSupportFragmentManager().findFragmentByTag(DialogFragmentLoader.TAG);
        if (fragment instanceof DialogFragmentLoader) {
            ((DialogFragmentLoader) fragment).close();
        }
    }

    private void initRemoteConfig() {

        mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                //.setDeveloperModeEnabled(BuildConfig.DEBUG)
                .setMinimumFetchIntervalInSeconds(TimeUnit.HOURS.toSeconds(12))
                .build();
        mFirebaseRemoteConfig.setConfigSettingsAsync(configSettings).addOnCompleteListener(LoginMicrosoftActivity.this, new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                fetchEndpoints();
            }
        });
    }

    private void fetchEndpoints() {
        mFirebaseRemoteConfig.fetchAndActivate()
                .addOnCompleteListener(LoginMicrosoftActivity.this, new OnCompleteListener<Boolean>() {
                    @Override
                    public void onComplete(@NonNull Task<Boolean> task) {
                        setEndpoints();
                    }
                });
    }

    private void setEndpoints() {
        setEndpointConfig(mFirebaseRemoteConfig, new CustomCallBack() {
            @Override
            public void onComplete(String result) {
                btnLogIn.setEnabled(true);
            }

            @Override
            public void onFail(String result) {
                // Fail-open: aunque Remote Config falle, ServicesConstants.getOrFallback() ya
                // sirve valores por defecto razonables para los endpoints protegidos.
                btnLogIn.setEnabled(true);
            }
        });
    }

    private void requestNotificationPermission() {
        // Verifica si el permiso ha sido otorgado
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED) {
                // El permiso ya está concedido, puedes enviar notificaciones
            } else if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.POST_NOTIFICATIONS)) {
                // Muestra una explicación al usuario y luego solicita el permiso
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                // Solicita el permiso directamente
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                Toast.makeText(this, getString(R.string.default_permission_notification), Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onLeftOptionClick() {

    }

    @Override
    public void onRightOptionClick() {
        dialogFragmentWarning.close();
        //dialogFragmentLoader.dismissAllowingStateLoss();
        //dialogFragmentLoader.close();
        if (finishApp) {
            finishApp = false;
            finish();
        }
    }
}