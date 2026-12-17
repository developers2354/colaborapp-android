package com.coppel.rhconecta.dev.views.fragments.holidays.colaborator;


import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.Enums.HolidaysType;
import com.coppel.rhconecta.dev.business.interfaces.IScheduleOptions;
import com.coppel.rhconecta.dev.business.interfaces.IServicesContract;
import com.coppel.rhconecta.dev.business.interfaces.ISurveyNotification;
import com.coppel.rhconecta.dev.business.models.ConfigurationHolidaysData;
import com.coppel.rhconecta.dev.business.models.HolidayPeriod;
import com.coppel.rhconecta.dev.business.models.HolidayPeriodFolio;
import com.coppel.rhconecta.dev.business.models.HolidayRequestData;
import com.coppel.rhconecta.dev.business.models.HolidaysCancelResponse;
import com.coppel.rhconecta.dev.business.models.HolidaysPeriodsResponse;
import com.coppel.rhconecta.dev.business.models.HolidayBonusResponse;
import com.coppel.rhconecta.dev.business.presenters.CoppelServicesPresenter;
import com.coppel.rhconecta.dev.business.utils.Command;
import com.coppel.rhconecta.dev.business.utils.DateTimeUtil;
import com.coppel.rhconecta.dev.business.utils.NavigationUtil;
import com.coppel.rhconecta.dev.business.utils.ServicesError;
import com.coppel.rhconecta.dev.business.utils.ServicesRequestType;
import com.coppel.rhconecta.dev.business.utils.ServicesResponse;
import com.coppel.rhconecta.dev.databinding.FragmentVacacionesColaboradorBinding;
import com.coppel.rhconecta.dev.views.activities.HomeActivity;
import com.coppel.rhconecta.dev.views.activities.VacacionesActivity;
import com.coppel.rhconecta.dev.views.adapters.HolidayRequestRecyclerAdapter;
import com.coppel.rhconecta.dev.views.customviews.HeaderHolidaysColaborator;
import com.coppel.rhconecta.dev.views.customviews.TextViewDetail;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentAhorroAdicional;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentDeletePeriods;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentGetDocument;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentLoader;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentWarning;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.coppel.rhconecta.dev.views.utils.TextUtilities;
import com.wdullaer.datetimepickerholiday.date.DatePickerHolidayDialog;
import com.wdullaer.datetimepickerholiday.date.DaySelectedHoliday;
//import com.wdullaer.materialdatetimepicker.date.DatePickerHolidayDialog;
//import com.wdullaer.materialdatepicker.date.DatePickerHolidayDialog;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//import butterknife.BindView;
//import butterknife.ButterKnife;

import static android.app.Activity.RESULT_OK;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.CANCEL_HOLIDAYS;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.CONSULTA_VACACIONES;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.HOLIDAY_BONUS;
import static com.coppel.rhconecta.dev.views.dialogs.DialogFragmentGetDocument.MSG_HOLIDAYS_OK;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_COLABORATOR_SCHEDULE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_DATA_HOLIDAYS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAYREQUESTS_DETAIL;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAYS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_NUM_GTE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_NUM_SUPLENTE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_TOKEN;

/**
 * A simple {@link Fragment} subclass.
 */
public class ColaboratorHolidaysFragment extends Fragment implements  View.OnClickListener, DialogFragmentWarning.OnOptionClick,
        IServicesContract.View,HolidayRequestRecyclerAdapter.OnRequestSelectedClickListener,
        HolidayRequestRecyclerAdapter.OnRescheduleClickListener,DialogFragmentGetDocument.OnButtonClickListener
      {

    public static final String TAG = ColaboratorHolidaysFragment.class.getSimpleName();
    private AppCompatActivity parent;

    //@BindView(R.id.layoutContainer)
    RelativeLayout layoutContainer;
    //@BindView(R.id.rcvSolicitudes)
    RecyclerView rcvSolicitudes;
    //@BindView(R.id.headerHoliday)
    HeaderHolidaysColaborator headerHoliday;
    //@BindView(R.id.vacacionesAgendadas)
    TextViewDetail vacacionesAgendadas;
    TextViewDetail vacacionesPorAutorizar;
    //@BindView(R.id.btnSchedule)
    Button btnSchedule;
    //@BindView(R.id.tituloSolicitudes)
    TextView tituloSolicitudes;


    private DialogFragmentGetDocument dialogFragmentGetDocument;
    private DialogFragmentWarning dialogFragmentWarning;
    private IScheduleOptions IScheduleOptions;
    private VacacionesActivity vacacionesActivity;
    private boolean isCanceled;
    private HolidaysPeriodsResponse holidaysPeriodsResponse;
    private DialogFragmentDeletePeriods dialogFragmentDeletePeriods;
    private DialogFragmentLoader dialogFragmentLoader;
    private CoppelServicesPresenter coppelServicesPresenter;
    private List<HolidayPeriod> holidayPeriodList;
    private HolidayRequestRecyclerAdapter holidayRequestRecyclerAdapter;
    private long mLastClickTime = 0;
    private boolean EXPIRED_SESSION;
    private String dateHolidayBonus = null;

    private ISurveyNotification ISurveyNotification;

    private FragmentVacacionesColaboradorBinding binding;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        IScheduleOptions= (IScheduleOptions)getActivity();
        if(getActivity() instanceof VacacionesActivity){
            vacacionesActivity = (VacacionesActivity)getActivity();
        }else if(getActivity() instanceof HomeActivity){
            ISurveyNotification = (HomeActivity)getActivity();
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        //View view = inflater.inflate(R.layout.fragment_vacaciones_colaborador, container, false);
        //ButterKnife.bind(this, view);
        binding = FragmentVacacionesColaboradorBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        layoutContainer = binding.layoutContainer;
        rcvSolicitudes = binding.rcvSolicitudes;
        headerHoliday = binding.headerHoliday;
        vacacionesAgendadas = binding.vacacionesAgendadas;
        vacacionesPorAutorizar = binding.vacacionesPorAutorizar;
        btnSchedule = binding.btnSchedule;
        tituloSolicitudes = binding.tituloSolicitudes;

        setHasOptionsMenu(true);

        if(getActivity() instanceof VacacionesActivity){
            parent = (VacacionesActivity) getActivity();
            ( (VacacionesActivity) parent).setToolbarTitle(getString(R.string.title_my_holidays));
        }else if(getActivity() instanceof HomeActivity){
            parent = (HomeActivity) getActivity();
            ( (HomeActivity) parent).setToolbarTitle(getString(R.string.title_my_holidays));
        }

        //btnRequest.setOnClickListener(this);
        coppelServicesPresenter = new CoppelServicesPresenter(this, parent);
        rcvSolicitudes.setHasFixedSize(true);
        rcvSolicitudes.setLayoutManager(new LinearLayoutManager(getContext()));
        btnSchedule.setOnClickListener(this);
        holidayPeriodList = new ArrayList<>();
        holidayRequestRecyclerAdapter = new HolidayRequestRecyclerAdapter(holidayPeriodList, IScheduleOptions,false,true);
        holidayRequestRecyclerAdapter.setOnRequestSelectedClickListener(this);
        holidayRequestRecyclerAdapter.setOnRescheduleClickListener(this);
        rcvSolicitudes.setAdapter(holidayRequestRecyclerAdapter);
        IScheduleOptions.setActionEliminatedOption(new Command() {
            @Override
            public void execute(Object... params) {
                //Accion al eliminar un periodo
                showAlertDialogDeletePeriods( holidayRequestRecyclerAdapter.getDataItemsSelected());
            }
        });

        /*requireActivity().getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Verifica la pila de fragments
                if (getChildFragmentManager().getBackStackEntryCount() == 1) {
                    // Si no hay fragments en la pila, cierra la Activity
                    requireActivity().finish();
                } else if(getChildFragmentManager().getBackStackEntryCount() > 1){
                    // Si hay fragments en la pila, regresa al fragment anterior
                    getChildFragmentManager().popBackStack();
                }
            }
        });*/


        return view;
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getHolidayBonusGeneric(HOLIDAY_BONUS, 1, null);
        getHolidaysPeriods();
    }

    private void getHolidaysPeriods(){
        String numEmployer = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_NUM_COLABORADOR);
        String token = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_TOKEN);
        HolidayRequestData  holidayRequestData = new HolidayRequestData(CONSULTA_VACACIONES, 2,Integer.parseInt(numEmployer));
        coppelServicesPresenter.getHolidays(holidayRequestData,token);
    }

    private void getHolidayBonusGeneric(HolidaysType holidaysType, int option, String dateSelected) {
        String numEmployer = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_NUM_COLABORADOR);
        String token = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_TOKEN);
        HolidayRequestData holidayRequestData = new HolidayRequestData(holidaysType, option,Integer.parseInt(numEmployer));
        if( dateSelected!=null){
            //holidayRequestData.setNum_empconsulta(Integer.parseInt(dateSelectReplace));
            holidayRequestData.setFec_ini(dateSelected);
        }
        coppelServicesPresenter.getHolidays(holidayRequestData, token);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                holidayRequestRecyclerAdapter.unCheckedAll();
                if(getActivity() instanceof VacacionesActivity){
                    parent.onBackPressed();
                }else if(getActivity() instanceof HomeActivity){
                    ( (HomeActivity) parent).hideOptionToolbar();
                }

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

        if(view == btnSchedule){
            if(holidaysPeriodsResponse != null && holidaysPeriodsResponse.getData().getResponse().getClv_mensaje() == 1 &&
                    !holidaysPeriodsResponse.getData().getResponse().getDes_mensaje().isEmpty()){
                showWarningDialog(holidaysPeriodsResponse.getData().getResponse().getDes_mensaje());
                return;
            }

            holidayRequestRecyclerAdapter.unCheckedAll();
            openCalendar();

            IScheduleOptions.showEliminatedOption(false,"");
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == 989 && resultCode == RESULT_OK){
            getHolidaysPeriods();
        }

    }

    @Override
    public void showResponse(ServicesResponse response) {
        switch (response.getType()) {

            case ServicesRequestType.HOLIDAYS:
                if(response.getResponse() instanceof HolidaysPeriodsResponse) {
                    holidaysPeriodsResponse = (HolidaysPeriodsResponse) response.getResponse();
                    if (dateHolidayBonus != null) {
                        holidaysPeriodsResponse.getData().getResponse().setFec_primavacacional(dateHolidayBonus);
                    }
                    headerHoliday.setDetailData(holidaysPeriodsResponse);
                    if(holidaysPeriodsResponse.getData().getResponse().getPeriodos().size() > 0){
                        holidayPeriodList.clear();
                        tituloSolicitudes.setVisibility(VISIBLE);
                        for (HolidayPeriod period : holidaysPeriodsResponse.getData().getResponse().getPeriodos()){
                            formatPeriodDates(period);
                            holidayPeriodList.add(period);
                        }
                        holidayRequestRecyclerAdapter.notifyDataSetChanged();
                    }else {

                        tituloSolicitudes.setVisibility(View.INVISIBLE);
                    }

                    // Por autorizar = dias Pendientes de aprobacion; Agendadas = dias Autorizados.
                    showDaysCounter(vacacionesPorAutorizar, getString(R.string.holidays_to_authorized),
                            holidaysPeriodsResponse.getData().getResponse().getNum_diasporautorizar());
                    showDaysCounter(vacacionesAgendadas, getString(R.string.holidays_scheduled),
                            holidaysPeriodsResponse.getData().getResponse().getNum_diasautorizados());

                    layoutContainer.setVisibility(VISIBLE);

                } else if(response.getResponse() instanceof HolidaysCancelResponse) {
                    HolidaysCancelResponse responseDetail = (HolidaysCancelResponse)response.getResponse();
                    showSuccessDialog(MSG_HOLIDAYS_OK,responseDetail.getData().getResponse().get(0).getDes_mensaje(), "");
                    isCanceled = true;
                } else if (response.getResponse() instanceof HolidayBonusResponse) {
                    HolidayBonusResponse.Response bonus = ((HolidayBonusResponse) response.getResponse()).getData().getResponse();
                    // RF2: la fecha de prima vacacional solo se consulta, no se modifica desde la app.
                    // Solo se usa la fecha validada, no el objeto de la respuesta.
                    String bonusDate = TextUtilities.sanitizeBonusDate(bonus.getFec_diaprimavacacional());
                    if (bonus.getClv_estado() == 0 && !bonusDate.isEmpty()) {
                        dateHolidayBonus = bonusDate;
                    }
                    headerHoliday.setDataHolidayBonus(bonusDate);
                }

                break;
        }

        hideProgress();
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
              if(isCanceled){
                  getHolidaysPeriods();
              }

              dialogFragmentGetDocument.close();
          }

    private void showWarningDialog(String message) {
        dialogFragmentWarning = new DialogFragmentWarning();
        dialogFragmentWarning.setSinlgeOptionData(getString(R.string.attention), message, getString(R.string.accept));
        dialogFragmentWarning.setOnOptionClick(this);
        dialogFragmentWarning.show(parent.getSupportFragmentManager(), DialogFragmentWarning.TAG);
    }

    @Override
    public void onLeftOptionClick() {
              dialogFragmentWarning.close();
          }

    @Override
    public void onRightOptionClick() {
        if (EXPIRED_SESSION) {
            AppUtilities.closeApp(parent);
        }

        dialogFragmentWarning.close();
        //getActivity().onBackPressed();

    }

    @Override
    public void showError(ServicesError coppelServicesError) {
        if(coppelServicesError.getMessage() != null ){
            switch (coppelServicesError.getType()) {
                case ServicesRequestType.HOLIDAYS:
                    showWarningDialog(coppelServicesError.getMessage());

                 break;
                case ServicesRequestType.INVALID_TOKEN:
                          EXPIRED_SESSION = true;
                          showWarningDialog(getString(R.string.expired_session));
                          break;
              }
        }
    }

    @Override
    public void showProgress() {
        if(dialogFragmentLoader !=null){
            dialogFragmentLoader.dismiss();
        }
        dialogFragmentLoader = new DialogFragmentLoader();
        dialogFragmentLoader.show(parent.getSupportFragmentManager(), DialogFragmentLoader.TAG);
    }

    @Override
    public void hideProgress() {

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if(dialogFragmentLoader != null) dialogFragmentLoader.close();

                if(getActivity() instanceof HomeActivity){
                    ((HomeActivity)getActivity()).hideProgress();
                }
            }
        },200);


    }

    @Override
    public void onRequestSelectedClick(HolidayPeriod holidayPeriod) {
        IScheduleOptions.showEliminatedOption(false,"");
        if(vacacionesActivity != null){
            vacacionesActivity.onEvent(BUNDLE_OPTION_HOLIDAYREQUESTS_DETAIL,holidayPeriod);
        }else {
            NavigationUtil.openActivityParamsSerializable(getActivity(), VacacionesActivity.class,
                    BUNDLE_OPTION_DATA_HOLIDAYS,holidayPeriod,
                    BUNDLE_OPTION_HOLIDAYS,BUNDLE_OPTION_HOLIDAYREQUESTS_DETAIL);
        }

        /*  NavigationUtil.openActivityWithStringParam(getActivity(), VacacionesActivity.class,
                     BUNDLE_OPTION_HOLIDAYS,BUNDLE_OPTION_HOLIDAYREQUESTS_DETAIL);
        */
    }

    @Override
    public void onRescheduleClick(HolidayPeriod holidayPeriod) {
        IScheduleOptions.showEliminatedOption(false, "");

        ConfigurationHolidaysData configuration = new ConfigurationHolidaysData();
        configuration.setHolidaysPeriodsResponse(holidaysPeriodsResponse);
        configuration.setDaysConfiguration(new HashMap<>());
        configuration.setTotalDays(0);
        configuration.setHolidayPeriod(holidayPeriod);
        configuration.setReschedule(true);

        if (vacacionesActivity != null) {
            vacacionesActivity.onEvent(BUNDLE_OPTION_COLABORATOR_SCHEDULE, configuration);
        } else {
            configuration.setColaborator(true);
            NavigationUtil.openActivityParamsSerializableRequestCode(getActivity(), VacacionesActivity.class,
                    BUNDLE_OPTION_DATA_HOLIDAYS, configuration,
                    BUNDLE_OPTION_HOLIDAYS, BUNDLE_OPTION_COLABORATOR_SCHEDULE, 989);
        }
    }

    private void openCalendar(){
        DatePickerHolidayDialog datePickerDialog = DateTimeUtil.getMaterialDatePicker(dateSetListenerStart);
        datePickerDialog.setThemeHolday(true);
        datePickerDialog.setAccentColor(getResources().getColor(R.color.errorPressBubble));
        datePickerDialog.setTextButtonCalendar(holidaysPeriodsResponse.getData().getResponse().getDes_config());
        datePickerDialog.setCustomTitle(holidaysPeriodsResponse.getData().getResponse().getDes_marca() != null ?
                holidaysPeriodsResponse.getData().getResponse().getDes_marca() : "");

        //TODO Validar que esta suma sea correcta
        double holidayDaysTotal = holidaysPeriodsResponse.getData().getResponse().getNum_adicionales() +
                holidaysPeriodsResponse.getData().getResponse().getNum_decision() +
                 holidaysPeriodsResponse.getData().getResponse().getNum_decisionanterior();


        datePickerDialog.setNum_diasagendados(holidaysPeriodsResponse.getData().getResponse().getNum_diasagendados());
        datePickerDialog.setNum_total_vacaciones(holidayDaysTotal);
        double limitDay = holidaysPeriodsResponse.getData().getResponse().getNum_totalvacaciones() - holidaysPeriodsResponse.getData().getResponse().getNum_diasagendados();
        datePickerDialog.setLimite_dias(limitDay);
        datePickerDialog.setShowHalfDaysOption(holidaysPeriodsResponse.getData().getResponse().getClv_mediodia() == 1 ? true : false);
        datePickerDialog.setDes_mensaje(holidaysPeriodsResponse.getData().getResponse().getDes_mensaje());
        Calendar today = Calendar.getInstance();
        today.add(Calendar.DAY_OF_MONTH,1);
        datePickerDialog.setMinDate(today);



        //Setear el maximo de 18 meses para seleccionar periodos
        today.add(Calendar.MONTH,18);
        datePickerDialog.setMaxDate(today);

        datePickerDialog.show(getActivity().getFragmentManager(),"DatePickerHolidayDialog");
      }

    private void showDaysCounter(TextViewDetail view, String label, double days) {
        if (days <= 0) {
            view.setVisibility(GONE);
            return;
        }
        String daysText = days % 1 == 0 ? String.valueOf((long) days) : String.valueOf(days);
        view.setTexts(label, String.format("%s %s", daysText, days > 1 ? "días" : "día"));
        view.hideDivider();
        view.setStartTextColor(getResources().getColor(R.color.textBlack));
        view.setEndTextColor(getResources().getColor(R.color.textBlack));
        view.setTextsSize(12, 12);
        view.setVisibility(VISIBLE);
    }

    private void formatPeriodDates(HolidayPeriod period) {
        period.setFec_ini(formatHolidayDateWithDay(period.getFec_ini()));
        period.setFec_fin(formatHolidayDateWithDay(period.getFec_fin()));
    }

    private String formatHolidayDateWithDay(String date) {
        try {
            if (date == null || date.trim().isEmpty() || date.contains(",")) {
                return date;
            }

            String cleanDate = date.trim();
            if (cleanDate.contains("T")) {
                cleanDate = cleanDate.split("T")[0].trim();
            }

            String[] dateFormat = cleanDate.split("-");
            if (dateFormat.length != 3 || dateFormat[0].trim().length() != 4) {
                return date;
            }

            String formattedDate = String.format("%s-%s-%s", dateFormat[2], dateFormat[1], dateFormat[0]);
            return String.format("%s, %s",
                    TextUtilities.capitalizeText(getContext(), TextUtilities.getDayNameFromDate(formattedDate)),
                    formattedDate);
        } catch (Exception e) {
            return date;
        }
    }


      DatePickerHolidayDialog.OnDateSetListener dateSetListenerStart = new DatePickerHolidayDialog.OnDateSetListener() {

        @Override
        public void onDateSet(DatePickerHolidayDialog view, int year, int month, int dayOfMonth) {

        }

        @Override
        public void onDatesSelectedHolidays(Map<String, List<DaySelectedHoliday>> periods, double totalDays) {
            ConfigurationHolidaysData configurationHolidaysData = new ConfigurationHolidaysData();
            configurationHolidaysData.setHolidaysPeriodsResponse(holidaysPeriodsResponse);
            configurationHolidaysData.setDaysConfiguration(periods);
            configurationHolidaysData.setTotalDays(totalDays);

            if(vacacionesActivity != null){
                vacacionesActivity.onEvent(BUNDLE_OPTION_COLABORATOR_SCHEDULE,configurationHolidaysData);

            }else{

                configurationHolidaysData.setColaborator(true);
                NavigationUtil.openActivityParamsSerializableRequestCode(getActivity(), VacacionesActivity.class,
                        BUNDLE_OPTION_DATA_HOLIDAYS,configurationHolidaysData,
                        BUNDLE_OPTION_HOLIDAYS,BUNDLE_OPTION_COLABORATOR_SCHEDULE,989);
            }

                 /* NavigationUtil.openActivityParamsSerializable(getActivity(), VacacionesActivity.class,
                          BUNDLE_OPTION_DATA_HOLIDAYS, configurationHolidaysData,
                          BUNDLE_OPTION_HOLIDAYS,BUNDLE_OPTION_COLABORATOR_SCHEDULE);*/
        }


        @Override
        public void onInvalidMaxSelectedDays(String msg) {
            showWarningDialog(msg);
        }
    };

    private void showAlertDialogDeletePeriods( List<HolidayPeriod> periods) {
        dialogFragmentDeletePeriods = new DialogFragmentDeletePeriods();
        dialogFragmentDeletePeriods.setOnOptionClick(new DialogFragmentDeletePeriods.OnOptionClick() {
            @Override
            public void onAccept() {
                cancelHolidayRequest(periods);
                IScheduleOptions.showEliminatedOption(false,"");
                IScheduleOptions.showTitle(true);
                dialogFragmentDeletePeriods.close();
            }

            @Override
            public void onCancel() {
                dialogFragmentDeletePeriods.close();
            }
        });
        dialogFragmentDeletePeriods.setVisibleCancelButton(VISIBLE);
        dialogFragmentDeletePeriods.setTitle("Atención");
        dialogFragmentDeletePeriods.setMsg("¿Quieres cancelar las vacaciones?");
        dialogFragmentDeletePeriods.show(parent.getSupportFragmentManager(), DialogFragmentAhorroAdicional.TAG);
    }


    private void cancelHolidayRequest(List<HolidayPeriod> periodsSelected){
        String numEmployer = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_NUM_COLABORADOR);
        String token = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_TOKEN);
        String numGte = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_NUM_GTE);
        String numSuplente = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_NUM_SUPLENTE);

        HolidayRequestData holidayRequestData = new HolidayRequestData(CANCEL_HOLIDAYS, 5,Integer.parseInt(numEmployer));
        holidayRequestData.setNum_gerente(Integer.parseInt(numGte));
        holidayRequestData.setNum_suplente(Integer.parseInt(numSuplente));
        List<HolidayPeriodFolio> periodsToCancel = new ArrayList<>();
        for(HolidayPeriod holidayPeriod : periodsSelected){
            periodsToCancel.add(new HolidayPeriodFolio(holidayPeriod.getIdu_folio()));
        }

        holidayRequestData.setPeriodsChangeStatus(periodsToCancel);
        coppelServicesPresenter.getHolidays(holidayRequestData,token);
        }

      }
