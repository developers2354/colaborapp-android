package com.coppel.rhconecta.dev.views.fragments.holidays.gte.aditionaldays;


import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AppCompatActivity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RelativeLayout;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.interfaces.IScheduleOptions;
import com.coppel.rhconecta.dev.business.interfaces.IServicesContract;
import com.coppel.rhconecta.dev.business.models.ColaboratorHoliday;
import com.coppel.rhconecta.dev.business.models.HolidayPeriod;
import com.coppel.rhconecta.dev.business.models.HolidayRequestData;
import com.coppel.rhconecta.dev.business.models.HolidayRolCheckResponse;
import com.coppel.rhconecta.dev.business.models.HolidaySendAditionalDaysResponse;
import com.coppel.rhconecta.dev.business.models.HolidaysPeriodsResponse;
import com.coppel.rhconecta.dev.business.presenters.CoppelServicesPresenter;
import com.coppel.rhconecta.dev.business.utils.ServicesError;
import com.coppel.rhconecta.dev.business.utils.ServicesRequestType;
import com.coppel.rhconecta.dev.business.utils.ServicesResponse;
import com.coppel.rhconecta.dev.databinding.FragmentVacacionesAdicionalesColaboradorBinding;
import com.coppel.rhconecta.dev.views.activities.VacacionesActivity;
import com.coppel.rhconecta.dev.views.adapters.HolidayRequestRecyclerAdapter;
import com.coppel.rhconecta.dev.views.customviews.HeaderHolidaysColaboratorGte;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentControlAditionalDays;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentDeletePeriods;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentGetDocument;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentLoader;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentWarning;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;

//import butterknife.BindView;
//import butterknife.ButterKnife;

import static android.view.View.VISIBLE;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.GET_COLABORATOR_IDENTITY;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.GET_PERIODS_COLABORATORS;
import static com.coppel.rhconecta.dev.views.dialogs.DialogFragmentGetDocument.MSG_HOLIDAYS_OK;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_DATA_HOLIDAYS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_TOKEN;

/**
 * A simple {@link Fragment} subclass.
 */
public class ColaboratorAditionalDaysHolidaysFragment extends Fragment implements  View.OnClickListener, IServicesContract.View,
        DialogFragmentWarning.OnOptionClick,HolidayRequestRecyclerAdapter.OnRequestSelectedClickListener,
        DialogFragmentControlAditionalDays.OnButonOptionReasonClick,DialogFragmentGetDocument.OnButtonClickListener{

    public static final String TAG = ColaboratorAditionalDaysHolidaysFragment.class.getSimpleName();
    private AppCompatActivity parent;

    //@BindView(R.id.layoutContainer)
    RelativeLayout layoutContainer;
    //@BindView(R.id.headerHoliday)
    HeaderHolidaysColaboratorGte headerHoliday;
    //@BindView(R.id.btnAditionalDays)
    Button btnAditionalDays;

    private DialogFragmentGetDocument dialogFragmentGetDocument;
    private DialogFragmentWarning dialogFragmentWarning;
    private boolean EXPIRED_SESSION;
    private IScheduleOptions IScheduleOptions;
    private ColaboratorHoliday colaboratorHoliday;
    private HolidaysPeriodsResponse holidaysPeriodsResponse;
    private DialogFragmentLoader dialogFragmentLoader;
    private CoppelServicesPresenter coppelServicesPresenter;
    private DialogFragmentDeletePeriods dialogFragmentDeletePeriods;
    private VacacionesActivity vacacionesActivity;
    private long mLastClickTime = 0;

    private boolean updateInfoColaborator;
    private boolean openAdditionalDaysAfterWarning;

    /*
     * Oracle aplica los dias adicionales con una carga HDL asincrona: la API responde 200 antes de que el
     * saldo cambie. Despues de agregar dias se consulta el resumen cada 3 s hasta ver el total esperado.
     * Los primeros 15 s se muestra el loader; si no se refleja, se avisa que esta en proceso y se sigue
     * consultando en segundo plano (sin loader ni errores) hasta 3 min para actualizar el encabezado solo.
     */
    private static final long BALANCE_POLL_INTERVAL_MS = 3000;
    private static final long BALANCE_POLL_VISIBLE_MS = 15000;
    private static final long BALANCE_POLL_MAX_MS = 180000;
    private final Handler balancePollHandler = new Handler(Looper.getMainLooper());
    private final Runnable balancePollRunnable = this::requestBalanceRefresh;
    private Double expectedHolidayDays;
    private int pendingAddedDays;
    private long balancePollStartedAt;
    private boolean balancePolling;
    private boolean balancePollingSilent;

    private FragmentVacacionesAdicionalesColaboradorBinding binding;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        IScheduleOptions = (VacacionesActivity)getActivity();
        vacacionesActivity = (VacacionesActivity)getActivity();
    }

    public static ColaboratorAditionalDaysHolidaysFragment getInstance(ColaboratorHoliday colaboratorHoliday){
        ColaboratorAditionalDaysHolidaysFragment fragment = new ColaboratorAditionalDaysHolidaysFragment();
        Bundle args = new Bundle();
        args.putSerializable(BUNDLE_OPTION_DATA_HOLIDAYS,colaboratorHoliday);
        fragment.setArguments(args);
        return fragment;
    }


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.colaboratorHoliday = (ColaboratorHoliday) getArguments().getSerializable(BUNDLE_OPTION_DATA_HOLIDAYS);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        //View view = inflater.inflate(R.layout.fragment_vacaciones_adicionales_colaborador, container, false);
        //ButterKnife.bind(this, view);
        binding = FragmentVacacionesAdicionalesColaboradorBinding.inflate(inflater, container, false);
        View view = binding.getRoot();
        layoutContainer = binding.layoutContainer;
        headerHoliday = binding.headerHoliday;
        btnAditionalDays = binding.btnAditionalDays;

        setHasOptionsMenu(true);

        if(getActivity() instanceof VacacionesActivity){
            parent = (VacacionesActivity) getActivity();
            ( (VacacionesActivity) parent).setToolbarTitle(getString(R.string.title_add_aditional_days_toolbar));
        }

        btnAditionalDays.setOnClickListener(this);

        //headerHoliday.setDetailData(configurationHolidaysData.getHolidaysPeriodsResponse());
        //btnRequest.setOnClickListener(this);
        coppelServicesPresenter = new CoppelServicesPresenter(this, parent);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (!hasCollaboratorSummaryIdentity()) {
            requestCollaboratorIdentity();
            return;
        }
        getHolidaysPeriods(this.colaboratorHoliday.getNum_empleado());
    }

    private void requestCollaboratorIdentity() {
        try {
            String token = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_TOKEN);
            HolidayRequestData requestData = new HolidayRequestData(GET_COLABORATOR_IDENTITY, 21,
                    Integer.parseInt(colaboratorHoliday.getNum_empleado()));
            coppelServicesPresenter.getHolidays(requestData, token);
        } catch (Exception e) {
            showWarningDialog("", getString(R.string.error_generic_service));
        }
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

        if(view == btnAditionalDays){
            openAdditionalDaysAfterWarning = true;
            showWarningDialog("", getString(R.string.msg_holiday_validation_additional_days));

        }
    }

    private void openControlAditionalDays(int maxDays){
        String days = String.valueOf(holidaysPeriodsResponse.getData().getResponse().getNum_adicionales());
        days = days.substring(0,days.indexOf("."));
        int pendingAditionalDays = Integer.parseInt(days);
        DialogFragmentControlAditionalDays controlAditionalDays = DialogFragmentControlAditionalDays.newInstance(maxDays,pendingAditionalDays);
        controlAditionalDays.setOnButtonClickListener(this);
        controlAditionalDays.show(parent.getSupportFragmentManager(), DialogFragmentControlAditionalDays.TAG);


        /*TEclado no se oculta*/
        /*controlAditionalDays.getReason().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {


                if(s.toString().contains("\n")){
                    String text = s.toString().replace("\n","");
                    controlAditionalDays.getReason().setText(text);
                    controlAditionalDays.getReason().setSelection(text.length());

                    DeviceManager.hideKeyBoard(getActivity());
                    return;
                }
            }
            @Override
            public void afterTextChanged(Editable s) {

            }
        });*/

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void showResponse(ServicesResponse response) {
        switch (response.getType()) {
            case ServicesRequestType.HOLIDAYS:
                if(response.getResponse() instanceof HolidaysPeriodsResponse) {
                    holidaysPeriodsResponse = (HolidaysPeriodsResponse) response.getResponse();
                    headerHoliday.setDetailData(this.colaboratorHoliday,holidaysPeriodsResponse);
                    layoutContainer.setVisibility(VISIBLE);
                    if (balancePolling) {
                        onBalanceRefreshed(holidaysPeriodsResponse);
                    }
                }else if(response.getResponse() instanceof HolidayRolCheckResponse) {
                    applyCollaboratorIdentity((HolidayRolCheckResponse) response.getResponse());
                }else if(response.getResponse() instanceof HolidaySendAditionalDaysResponse) {
                    HolidaySendAditionalDaysResponse aditionalDaysResponse = (HolidaySendAditionalDaysResponse)response.getResponse();
                    showSuccessDialog(MSG_HOLIDAYS_OK,aditionalDaysResponse.getData().getResponse().getDes_mensaje(), "");
                    updateInfoColaborator = true;
                }

                break;
        }
    }

    private void applyCollaboratorIdentity(HolidayRolCheckResponse identityResponse) {
        if (identityResponse.getData() == null || identityResponse.getData().getResponse() == null) {
            showWarningDialog("", getString(R.string.error_generic_service));
            return;
        }

        HolidayRolCheckResponse.Response identity = identityResponse.getData().getResponse();
        colaboratorHoliday.setPersonId(identity.getPersonId());
        colaboratorHoliday.setAssignmentId(identity.getAssignmentId());
        colaboratorHoliday.setAssignmentNumber(identity.getAssignmentNumber());
        colaboratorHoliday.setLegalEntityId(identity.getLegalEntityId());

        if (!hasCollaboratorSummaryIdentity()) {
            showWarningDialog("", getString(R.string.error_generic_service));
            return;
        }

        getHolidaysPeriods(colaboratorHoliday.getNum_empleado());
    }

    private boolean hasCollaboratorSummaryIdentity() {
        return colaboratorHoliday != null
                && !isEmptyIdentityValue(colaboratorHoliday.getPersonId())
                && !isEmptyIdentityValue(colaboratorHoliday.getAssignmentId())
                && !isEmptyIdentityValue(colaboratorHoliday.getLegalEntityId());
    }

    private boolean isEmptyIdentityValue(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void showSuccessDialog(int type,String title,String content) {
        dialogFragmentGetDocument = new DialogFragmentGetDocument();
        dialogFragmentGetDocument.setContentText(title);
        dialogFragmentGetDocument.setMsgText(content);
        dialogFragmentGetDocument.setType(type, parent);
        dialogFragmentGetDocument.setOnButtonClickListener(this);
        dialogFragmentGetDocument.show(parent.getSupportFragmentManager(), DialogFragmentGetDocument.TAG);
    }


    @Override
    public void onSend(String email) {

    }

    @Override
    public void onAccept() {
        dialogFragmentGetDocument.close();

        if(updateInfoColaborator){
            updateInfoColaborator = false;
            //Actualizamos la información de Dias adicionales (esperando a que Oracle aplique el ajuste)
            startBalancePolling();
        }
    }

    private void startBalancePolling() {
        if (holidaysPeriodsResponse == null || holidaysPeriodsResponse.getData() == null
                || holidaysPeriodsResponse.getData().getResponse() == null || pendingAddedDays == 0) {
            getHolidaysPeriods(this.colaboratorHoliday.getNum_empleado());
            return;
        }
        expectedHolidayDays = holidaysPeriodsResponse.getData().getResponse().getNum_diasvacaciones() + pendingAddedDays;
        balancePollStartedAt = SystemClock.elapsedRealtime();
        balancePolling = true;
        balancePollingSilent = false;
        showProgress();
        requestBalanceRefresh();
    }

    private void requestBalanceRefresh() {
        if (!balancePolling || !isAdded() || getActivity() == null) {
            return;
        }
        getHolidaysPeriods(this.colaboratorHoliday.getNum_empleado());
    }

    private void onBalanceRefreshed(HolidaysPeriodsResponse refreshed) {
        boolean applied = refreshed.getData() != null && refreshed.getData().getResponse() != null
                && expectedHolidayDays != null
                && Math.abs(refreshed.getData().getResponse().getNum_diasvacaciones() - expectedHolidayDays) < 0.01;
        long elapsed = SystemClock.elapsedRealtime() - balancePollStartedAt;

        if (applied || elapsed >= BALANCE_POLL_MAX_MS) {
            stopBalancePolling();
            return;
        }
        if (!balancePollingSilent && elapsed >= BALANCE_POLL_VISIBLE_MS) {
            // Pasa a segundo plano: se quita el loader y se avisa una sola vez.
            balancePollingSilent = true;
            closeBalanceLoader();
            showWarningDialog("", getString(R.string.holiday_action_still_processing));
        }
        balancePollHandler.postDelayed(balancePollRunnable, BALANCE_POLL_INTERVAL_MS);
    }

    private void stopBalancePolling() {
        balancePollHandler.removeCallbacks(balancePollRunnable);
        boolean wasVisible = balancePolling && !balancePollingSilent;
        balancePolling = false;
        balancePollingSilent = false;
        expectedHolidayDays = null;
        pendingAddedDays = 0;
        if (wasVisible) {
            closeBalanceLoader();
        }
    }

    private void closeBalanceLoader() {
        if (dialogFragmentLoader != null) {
            dialogFragmentLoader.close();
            dialogFragmentLoader = null;
        }
    }

    @Override
    public void onDestroyView() {
        balancePollHandler.removeCallbacks(balancePollRunnable);
        balancePolling = false;
        super.onDestroyView();
    }

    @Override
    public void showError(ServicesError coppelServicesError) {
        if (balancePolling && coppelServicesError.getType() != ServicesRequestType.INVALID_TOKEN) {
            // Un fallo al consultar el resumen no debe interrumpir: se reintenta en el siguiente ciclo.
            if (SystemClock.elapsedRealtime() - balancePollStartedAt < BALANCE_POLL_MAX_MS) {
                balancePollHandler.postDelayed(balancePollRunnable, BALANCE_POLL_INTERVAL_MS);
            } else {
                stopBalancePolling();
            }
            return;
        }
        if (balancePolling) {
            stopBalancePolling();
        }
        if(coppelServicesError.getMessage() != null ){
            switch (coppelServicesError.getType()) {
                case ServicesRequestType.HOLIDAYS:
                    showWarningDialog("",coppelServicesError.getMessage());
                    break;
                case ServicesRequestType.INVALID_TOKEN:
                    EXPIRED_SESSION = true;
                    showWarningDialog("",getString(R.string.expired_session));
                    break;
            }

        }
    }

    @Override
    public void showProgress() {
        // Durante la espera del saldo se mantiene un solo loader (visible) o ninguno (segundo plano).
        if (balancePolling && (balancePollingSilent || dialogFragmentLoader != null)) {
            return;
        }
        dialogFragmentLoader = new DialogFragmentLoader();
        dialogFragmentLoader.show(parent.getSupportFragmentManager(), DialogFragmentLoader.TAG);
    }

    @Override
    public void hideProgress() {
        if (balancePolling) {
            return;
        }
        if(dialogFragmentLoader != null) dialogFragmentLoader.close();
    }


          @Override
          public void onRequestSelectedClick(HolidayPeriod holidayPeriod) {

          }


          private void showWarningDialog(String title,String message) {
              if(title.isEmpty())
                  title = getString(R.string.attention);

              dialogFragmentWarning = new DialogFragmentWarning();
              dialogFragmentWarning.setSinlgeOptionData(title, message, getString(R.string.accept));
              dialogFragmentWarning.setOnOptionClick(this);
              dialogFragmentWarning.show(parent.getSupportFragmentManager(), DialogFragmentWarning.TAG);
          }

    @Override
    public void onLeftOptionClick() {

    }

    @Override
    public void onRightOptionClick() {
        if (EXPIRED_SESSION) {
            AppUtilities.closeApp(parent);
        }else {
            dialogFragmentWarning.close();
            if (openAdditionalDaysAfterWarning) {
                openAdditionalDaysAfterWarning = false;
                openControlAditionalDays(0);
            }
        }
    }

    @Override
    public void onLeftOptionReasonClick() {

    }

    @Override
    public void onRightOptionReasonClick(HolidayRequestData data, DialogFragment dialogFragment) {
        String token = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_TOKEN);
        data.setNum_empleado(Integer.parseInt(this.colaboratorHoliday.getNum_empleado()));//Agregamos el número de empleado
        data.setPersonId(this.colaboratorHoliday.getPersonId());
        data.setPersonNumber(this.colaboratorHoliday.getNum_empleado());
        data.setAssignmentNumber(getAssignmentNumberForCurrentCollaborator());
        pendingAddedDays = data.getNum_adicionales();
        coppelServicesPresenter.getHolidays(data,token);

        dialogFragment.dismiss();
    }

    private String getAssignmentNumberForCurrentCollaborator() {
        if (colaboratorHoliday == null) {
            return "";
        }

        if (colaboratorHoliday.getAssignmentNumber() != null && !colaboratorHoliday.getAssignmentNumber().isEmpty()) {
            return colaboratorHoliday.getAssignmentNumber();
        }

        return colaboratorHoliday.getNum_empleado() != null && !colaboratorHoliday.getNum_empleado().isEmpty()
                ? "E" + colaboratorHoliday.getNum_empleado()
                : "";
    }

    private void getHolidaysPeriods(String numEmployer ){
        String token = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_TOKEN);
        //Este colaborador es el gte
        String numGte = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_NUM_COLABORADOR);
        HolidayRequestData  holidayRequestData = new HolidayRequestData(GET_PERIODS_COLABORATORS, 8,Integer.parseInt(numEmployer));
        holidayRequestData.setNum_gerente(Integer.parseInt(numGte));
        holidayRequestData.setPersonId(colaboratorHoliday.getPersonId());
        holidayRequestData.setAssignmentId(colaboratorHoliday.getAssignmentId());
        holidayRequestData.setLegalEntityId(colaboratorHoliday.getLegalEntityId());
        coppelServicesPresenter.getHolidays(holidayRequestData,token);
    }

}
