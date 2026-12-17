package com.coppel.rhconecta.dev.views.fragments.holidays.colaborator;


import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.Enums.HolidaysType;
import com.coppel.rhconecta.dev.business.interfaces.IScheduleOptions;
import com.coppel.rhconecta.dev.business.interfaces.IServicesContract;
import com.coppel.rhconecta.dev.business.models.ConfigurationHolidaysData;
import com.coppel.rhconecta.dev.business.models.HolidayChangeStatusResponse;
import com.coppel.rhconecta.dev.business.models.HolidayEmployeePhotoResponse;
import com.coppel.rhconecta.dev.business.models.HolidayPeriod;
import com.coppel.rhconecta.dev.business.models.HolidayPeriodData;
import com.coppel.rhconecta.dev.business.models.HolidayRequestData;
import com.coppel.rhconecta.dev.business.models.HolidaySendPeriodsResponse;
import com.coppel.rhconecta.dev.business.models.HolidayVacationTypesResponse;
import com.coppel.rhconecta.dev.business.models.HolidayVacationDateData;
import com.coppel.rhconecta.dev.business.models.HolidaysPeriodsResponse;
import com.coppel.rhconecta.dev.business.models.HolidayBonusResponse;
import com.coppel.rhconecta.dev.business.presenters.CoppelServicesPresenter;
import com.coppel.rhconecta.dev.business.utils.Command;
import com.coppel.rhconecta.dev.business.utils.DateTimeUtil;
import com.coppel.rhconecta.dev.business.utils.NavigationUtil;
import com.coppel.rhconecta.dev.business.utils.ServicesError;
import com.coppel.rhconecta.dev.business.utils.ServicesRequestType;
import com.coppel.rhconecta.dev.business.utils.ServicesResponse;
import com.coppel.rhconecta.dev.databinding.FragmentVacacionesAgendarBinding;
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
import androidx.appcompat.widget.AppCompatAutoCompleteTextView;
import androidx.appcompat.widget.AppCompatEditText;
import com.wdullaer.datetimepickerholiday.date.DatePickerHolidayDialog;
import com.wdullaer.datetimepickerholiday.date.DaySelectedHoliday;

import com.coppel.rhconecta.dev.business.utils.HolidayDateLimitUtils;
import com.coppel.rhconecta.dev.business.utils.HolidayHalfDayUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

//import butterknife.BindView;
//import butterknife.ButterKnife;

import static android.view.View.VISIBLE;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.EDIT_PERIOD_HOLIDAY;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.SEND_HOLIDAY_REQUEST;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.GET_HOLIDAY_TYPES;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.HOLIDAY_BONUS;
import static com.coppel.rhconecta.dev.views.dialogs.DialogFragmentGetDocument.MSG_HOLIDAYS_OK;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_DATA_HOLIDAYS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAYREQUESTS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAYS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_NUM_GTE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_NUM_SUPLENTE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_HOLIDAYS_PERSON_ID;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_TOKEN;
import static com.coppel.rhconecta.dev.views.utils.TextUtilities.capitalizeText;
import static com.coppel.rhconecta.dev.views.utils.TextUtilities.getDateFormatToHolidaysSchedule;
import static com.coppel.rhconecta.dev.views.utils.TextUtilities.getDayNameFromDate;

/**
 * A simple {@link Fragment} subclass.
 */
public class ColaboratorHolidaysScheduleFragment extends Fragment implements View.OnClickListener, IServicesContract.View,
        DialogFragmentWarning.OnOptionClick, HolidayRequestRecyclerAdapter.OnRequestSelectedClickListener, DialogFragmentGetDocument.OnButtonClickListener {

    public static final String TAG = ColaboratorHolidaysScheduleFragment.class.getSimpleName();
    private AppCompatActivity parent;
    //@BindView(R.id.rcvSolicitudes)
    RecyclerView rcvSolicitudes;
    private DialogFragmentWarning dialogFragmentWarning;
    //@BindView(R.id.totalSolicitados)
    TextViewDetail totalSolicitados;
    //@BindView(R.id.diasPorAgendar)
    TextViewDetail diasPorAgendar;
    //@BindView(R.id.headerHoliday)
    HeaderHolidaysColaborator headerHoliday;
    //@BindView(R.id.btnSchedule)
    Button btnSchedule;
    //@BindView(R.id.btnSendRequest)
    Button btnSendRequest;
    AppCompatAutoCompleteTextView dropdownAbsenceType;
    AppCompatEditText edtRescheduleComments;
    LinearLayout layoutAbsenceTypeContainer;
    LinearLayout layoutRescheduleComments;
    TextView txtAbsenceTypeLabel;
    private boolean sendRequestSuccess;
    private boolean isReschedule;
    private boolean EXPIRED_SESSION;
    private IScheduleOptions IScheduleOptions;

    private ConfigurationHolidaysData configurationHolidaysData;
    private HolidaysPeriodsResponse holidaysPeriodsResponse;

    private DialogFragmentLoader dialogFragmentLoader;
    private int pendingProgressCount = 0;
    private CoppelServicesPresenter coppelServicesPresenter;
    double daysToSchedule = 0.0;
    private List<HolidayPeriod> holidayPeriodList;
    private HolidayRequestRecyclerAdapter holidayRequestRecyclerAdapter;

    private Map<String, List<DaySelectedHoliday>> periods;
    private List<HolidayVacationTypesResponse.Response> vacationTypes;
    private String selectedAbsenceTypeId;
    private boolean isLoadingVacationTypes = false;
    /** Al reagendar: se consultan los tipos solo para conocer las fechas límite antes de abrir el calendario. */
    private boolean loadingRescheduleDateLimits = false;

    private DialogFragmentDeletePeriods dialogFragmentDeletePeriods;
    private DialogFragmentGetDocument dialogFragmentGetDocument;

    private VacacionesActivity vacacionesActivity;

    private long mLastClickTime = 0;

    private FragmentVacacionesAgendarBinding binding;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        IScheduleOptions = (VacacionesActivity) getActivity();
        vacacionesActivity = (VacacionesActivity) getActivity();
    }

    public static ColaboratorHolidaysScheduleFragment getInstance(ConfigurationHolidaysData configurationHolidaysData) {
        ColaboratorHolidaysScheduleFragment fragment = new ColaboratorHolidaysScheduleFragment();
        Bundle args = new Bundle();
        args.putSerializable(BUNDLE_OPTION_DATA_HOLIDAYS, configurationHolidaysData);
        fragment.setArguments(args);
        return fragment;
    }


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurationHolidaysData = (ConfigurationHolidaysData) getArguments().getSerializable(BUNDLE_OPTION_DATA_HOLIDAYS);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        //View view = inflater.inflate(R.layout.fragment_vacaciones_agendar, container, false);
        //ButterKnife.bind(this, view);
        binding = FragmentVacacionesAgendarBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        rcvSolicitudes = binding.rcvSolicitudes;
        totalSolicitados = binding.totalSolicitados;
        diasPorAgendar = binding.diasPorAgendar;
        headerHoliday = binding.headerHoliday;
        btnSchedule = binding.btnSchedule;
        btnSendRequest = binding.btnSendRequest;
        dropdownAbsenceType = binding.dropdownAbsenceType;
        edtRescheduleComments = binding.edtRescheduleComments;
        layoutAbsenceTypeContainer = binding.layoutAbsenceTypeContainer;
        layoutRescheduleComments = binding.layoutRescheduleComments;
        txtAbsenceTypeLabel = binding.txtAbsenceTypeLabel;

        isReschedule = configurationHolidaysData.isReschedule();

        setHasOptionsMenu(true);

        if (getActivity() instanceof VacacionesActivity) {
            parent = (VacacionesActivity) getActivity();
            ((VacacionesActivity) parent).setToolbarTitle(getString(isReschedule
                    ? R.string.title_reschedule_holidays
                    : R.string.title_my_holidays));
        }

        btnSchedule.setOnClickListener(this);
        btnSendRequest.setOnClickListener(this);
        holidaysPeriodsResponse = configurationHolidaysData.getHolidaysPeriodsResponse();
        periods = configurationHolidaysData.getDaysConfiguration();
        if (periods == null) {
            periods = new HashMap<>();
        }

        if (isReschedule) {
            txtAbsenceTypeLabel.setVisibility(View.GONE);
            layoutAbsenceTypeContainer.setVisibility(View.GONE);
            layoutRescheduleComments.setVisibility(VISIBLE);
            diasPorAgendar.setVisibility(View.GONE);
            btnSchedule.setText(R.string.btn_select_new_holiday_dates);
            btnSchedule.setSingleLine(true);
            btnSendRequest.setText(R.string.btn_reschedule_holidays);
            edtRescheduleComments.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence text, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence text, int start, int before, int count) {
                    if (!TextUtils.isEmpty(text.toString().trim())) {
                        edtRescheduleComments.setError(null);
                    }
                }

                @Override
                public void afterTextChanged(Editable editable) {
                }
            });
        }

        headerHoliday.setDetailData(configurationHolidaysData.getHolidaysPeriodsResponse());
        //btnRequest.setOnClickListener(this);
        coppelServicesPresenter = new CoppelServicesPresenter(this, parent);
        rcvSolicitudes.setHasFixedSize(true);
        rcvSolicitudes.setLayoutManager(new LinearLayoutManager(getContext()));

        holidayPeriodList = new ArrayList<>();
        vacationTypes = new ArrayList<>();
        holidayRequestRecyclerAdapter = new HolidayRequestRecyclerAdapter(holidayPeriodList, IScheduleOptions, true, false);
        holidayRequestRecyclerAdapter.setOnRequestSelectedClickListener(this);
        rcvSolicitudes.setAdapter(holidayRequestRecyclerAdapter);
        setupAbsenceTypeDropdown();
        setValuesPeriods(configurationHolidaysData.getTotalDays());


        IScheduleOptions.setActionEliminatedOption(new Command() {
            @Override
            public void execute(Object... params) {
                //Accion al eliminar un periodo


                List<HolidayPeriod> periodsSelected = holidayRequestRecyclerAdapter.getDataItemsSelected();
                showAlertDialogDeletePeriods(periodsSelected);


            }
        });

        return view;
    }

    private void getHolidayBonusGeneric(HolidaysType holidaysType, int option, String dateSelected) {
        String numEmployer = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_NUM_COLABORADOR);
        String token = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_TOKEN);
        HolidayRequestData holidayRequestData = new HolidayRequestData(holidaysType, option, Integer.parseInt(numEmployer));
        if (dateSelected != null) {
            holidayRequestData.setNum_empconsulta(Integer.parseInt(dateSelected));
        }
        coppelServicesPresenter.getHolidays(holidayRequestData, token);
    }


    private void setValuesPeriods(double totalDays) {

        holidayPeriodList.clear();
        for (String key : periods.keySet()) {
            List<DaySelectedHoliday> daysInPeriod = periods.get(key);
            String dateStart = String.format("%s-%s-%s",
                    String.valueOf(daysInPeriod.get(0).getDay() > 9 ? daysInPeriod.get(0).getDay() : "0" + daysInPeriod.get(0).getDay()),
                    String.valueOf(daysInPeriod.get(0).getMonth() + 1 > 9 ? daysInPeriod.get(0).getMonth() + 1 : "0" + (daysInPeriod.get(0).getMonth() + 1)),
                    String.valueOf(daysInPeriod.get(0).getYear()));

            dateStart = String.format("%s, %s", capitalizeText(getContext(), getDayNameFromDate(dateStart)), dateStart);

            int indexEndDate = 0;
            if (daysInPeriod.size() > 1) {
                indexEndDate = daysInPeriod.size() - 1;
            }

            String dateEnd = String.format("%s-%s-%s",
                    String.valueOf(daysInPeriod.get(indexEndDate).getDay() > 9 ? daysInPeriod.get(indexEndDate).getDay() : "0" + daysInPeriod.get(indexEndDate).getDay()),
                    String.valueOf(daysInPeriod.get(indexEndDate).getMonth() + 1 > 9 ? daysInPeriod.get(indexEndDate).getMonth() + 1 : "0" + (daysInPeriod.get(indexEndDate).getMonth() + 1)),
                    String.valueOf(daysInPeriod.get(indexEndDate).getYear()));

            dateEnd = String.format("%s, %s", capitalizeText(getContext(), getDayNameFromDate(dateEnd)), dateEnd);


            String numDays = daysInPeriod.size() > 1 ? String.valueOf(daysInPeriod.size()) :
                    (daysInPeriod.size() == 1 && daysInPeriod.get(0).isHalfDay() ? "0.5" : String.valueOf(daysInPeriod.size()));

            holidayPeriodList.add(new HolidayPeriod(key, numDays, dateStart, dateEnd));
        }

        holidayRequestRecyclerAdapter.notifyDataSetChanged();
        IScheduleOptions.showAuthorizeOption(false);
        IScheduleOptions.showEliminatedOption(false, "");
        IScheduleOptions.showTitle(true);
        totalSolicitados.setTextsSize(14, 18);

        String totalDaysAsString = String.valueOf(totalDays);
        if (totalDays % 1 == 0) {
            totalDaysAsString = totalDaysAsString.substring(0, totalDaysAsString.indexOf("."));
            totalDaysAsString = String.valueOf(Integer.parseInt(totalDaysAsString));
        }

        totalSolicitados.setTexts(getString(R.string.title_total_request_days), String.format("%s días", totalDaysAsString));
        totalSolicitados.setStartTextColor(getResources().getColor(R.color.textBlack));
        totalSolicitados.setEndTextColor(getResources().getColor(R.color.textBlack));

        daysToSchedule = holidaysPeriodsResponse.getData().getResponse().getNum_diasvacaciones() - totalDays;
        diasPorAgendar.setTextsSize(14, 14);
        diasPorAgendar.hideDivider();

        String daysToScheduleAsString = String.valueOf(daysToSchedule);
        if (daysToSchedule % 1 == 0) {
            daysToScheduleAsString = daysToScheduleAsString.substring(0, daysToScheduleAsString.indexOf("."));
            daysToScheduleAsString = String.valueOf(Integer.parseInt(daysToScheduleAsString));
        }

        diasPorAgendar.setTexts(getString(R.string.title_days_to_schedule), String.format("%s días", daysToScheduleAsString));
        diasPorAgendar.setStartTextColor(getResources().getColor(R.color.textBlack));
        diasPorAgendar.setEndTextColor(getResources().getColor(R.color.textBlack));

        updateSendRequestButtonState();


    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (isReschedule) {
            // Primero las fechas límite de los tipos; al llegar (o si fallan) se abre el calendario.
            loadingRescheduleDateLimits = true;
            String rescheduleNumEmployer = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_NUM_COLABORADOR);
            String rescheduleToken = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_TOKEN);
            int rescheduleEmployee = 0;
            try {
                rescheduleEmployee = Integer.parseInt(rescheduleNumEmployer);
            } catch (Exception ignored) {
            }
            coppelServicesPresenter.getHolidays(new HolidayRequestData(GET_HOLIDAY_TYPES, 0, rescheduleEmployee), rescheduleToken);
            return;
        }

        String numEmployer = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_NUM_COLABORADOR);
        String token = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_TOKEN);
        // coppelServicesPresenter.getExpensesTravel(expensesTravelRequestData,token);
        getHolidayBonusGeneric(HOLIDAY_BONUS, 1, null);
        setAbsenceTypeLoadingState(true);
        HolidayRequestData holidayRequestData = new HolidayRequestData(GET_HOLIDAY_TYPES, 0, Integer.parseInt(numEmployer));
        coppelServicesPresenter.getHolidays(holidayRequestData, token);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:

                cleanSelection();
                parent.onBackPressed();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void cleanSelection() {
        if (holidayRequestRecyclerAdapter != null) holidayRequestRecyclerAdapter.unCheckedAll();
    }

    @Override
    public void onClick(View view) {

        if (SystemClock.elapsedRealtime() - mLastClickTime < 1200) {
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();
        if(view == btnSchedule){
            if (!isReschedule && holidaysPeriodsResponse != null && holidaysPeriodsResponse.getData().getResponse().getClv_mensaje() == 1 &&
                    !holidaysPeriodsResponse.getData().getResponse().getDes_mensaje().isEmpty()) {
                showWarningDialog("", holidaysPeriodsResponse.getData().getResponse().getDes_mensaje());

                return;
            }

            openCalendar();
        } else if (view == btnSendRequest) {
            sendRequest();
        }

    }

    private void sendRequest() {
        if (isReschedule) {
            sendRescheduleRequest();
            return;
        }

        if (selectedAbsenceTypeId == null || selectedAbsenceTypeId.trim().isEmpty()) {
            dropdownAbsenceType.setError(getString(R.string.error_holiday_absence_type));
            showWarningDialog("", getString(R.string.error_holiday_absence_type));
            return;
        }
        // No se permite adelantar días: todas las fechas deben caer dentro del periodo del tipo elegido.
        String dateLimitError = getSelectedTypeDateLimitError();
        if (dateLimitError != null) {
            dropdownAbsenceType.setError(dateLimitError);
            showWarningDialog("", dateLimitError);
            return;
        }
       /* List<HolidayPeriod> periodsList = holidayRequestRecyclerAdapter.getAllItems();
        if(periodsList.size() > 0){
            sendRequestHolidays(periodsList);
        }else {*/
        sendRequestHolidays(holidayRequestRecyclerAdapter.getAllItems());
        // }
    }

    private void sendRescheduleRequest() {
        HolidayPeriod originalPeriod = configurationHolidaysData.getHolidayPeriod();
        if (originalPeriod == null) {
            showWarningDialog("", getString(R.string.error_generic_service));
            return;
        }

        List<HolidayVacationDateData> vacationDates = getVacationDatesToSend();
        if (vacationDates.isEmpty()) {
            showWarningDialog("", getString(R.string.error_reschedule_holiday_dates));
            return;
        }

        String comments = edtRescheduleComments.getText() != null
                ? edtRescheduleComments.getText().toString().trim()
                : "";
        if (TextUtils.isEmpty(comments)) {
            edtRescheduleComments.setError(getString(R.string.error_reschedule_comments));
            edtRescheduleComments.requestFocus();
            showWarningDialog("", getString(R.string.error_reschedule_comments));
            return;
        }

        String numEmployer = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_NUM_COLABORADOR);
        String token = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_TOKEN);
        String personId = AppUtilities.getStringFromSharedPreferences(
                getActivity(),
                SHARED_PREFERENCES_HOLIDAYS_PERSON_ID
        );
        if (TextUtils.isEmpty(personId) && !TextUtils.isEmpty(originalPeriod.getPersonId())) {
            personId = originalPeriod.getPersonId();
        }
        if (TextUtils.isEmpty(personId)) {
            showWarningDialog("", getString(R.string.error_generic_service));
            return;
        }

        HolidayRequestData holidayRequestData = new HolidayRequestData(
                EDIT_PERIOD_HOLIDAY,
                12,
                Integer.parseInt(numEmployer)
        );
        holidayRequestData.setIdu_folio(originalPeriod.getIdu_folio());
        holidayRequestData.setPersonId(personId);
        holidayRequestData.setDes_observaciones(comments);
        holidayRequestData.setDes_comentario(comments);
        holidayRequestData.setVacationDates(vacationDates);
        coppelServicesPresenter.getHolidays(holidayRequestData, token);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);


    }

    @Override
    public void showResponse(ServicesResponse response) {
        // Esta pantalla no muestra fotos: la respuesta de foto (personId + imagen) se descarta
        // antes de llegar a cualquier vista o dialogo.
        if (response == null || response.getResponse() instanceof HolidayEmployeePhotoResponse) {
            return;
        }
        switch (response.getType()) {

            case ServicesRequestType.HOLIDAYS:
                if (response.getResponse() instanceof HolidaySendPeriodsResponse) {
                    HolidaySendPeriodsResponse sendPeriodsResponse = (HolidaySendPeriodsResponse) response.getResponse();
                    if (sendPeriodsResponse.getData().getResponse().get(0).getClv_estado() == 1) {
                        sendRequestSuccess = true;
                        showSuccessDialog(MSG_HOLIDAYS_OK, sendPeriodsResponse.getData().getResponse().get(0).getDes_mensaje(),
                                sendPeriodsResponse.getData().getResponse().get(0).getDes_otromensaje());
                    } else {
                        showWarningDialog("", sendPeriodsResponse.getData().getResponse().get(0).getDes_mensaje());
                    }
                } else if (response.getResponse() instanceof HolidayChangeStatusResponse) {
                    HolidayChangeStatusResponse changeStatusResponse = (HolidayChangeStatusResponse) response.getResponse();
                    if (changeStatusResponse.getData() != null
                            && changeStatusResponse.getData().getResponse() != null
                            && changeStatusResponse.getData().getResponse().getClv_estado() == 1) {
                        sendRequestSuccess = true;
                        showSuccessDialog(
                                MSG_HOLIDAYS_OK,
                                changeStatusResponse.getData().getResponse().getDes_mensaje(),
                                ""
                        );
                    } else {
                        showWarningDialog("", getString(R.string.error_generic_service));
                    }
                } else if (response.getResponse() instanceof HolidayBonusResponse) {
                    HolidayBonusResponse.Response bonus = ((HolidayBonusResponse) response.getResponse()).getData().getResponse();
                    // RF2: la fecha de prima vacacional solo se consulta, no se modifica desde la app.
                    // Solo se muestra la fecha validada, no el valor crudo de la respuesta.
                    headerHoliday.setDataHolidayBonus(TextUtilities.sanitizeBonusDate(bonus.getFec_diaprimavacacional()));
                } else if (response.getResponse() instanceof HolidayVacationTypesResponse) {
                    HolidayVacationTypesResponse holidayVacationTypesResponse = (HolidayVacationTypesResponse) response.getResponse();
                    if (isReschedule) {
                        loadingRescheduleDateLimits = false;
                        vacationTypes = holidayVacationTypesResponse.getData() != null
                                ? holidayVacationTypesResponse.getData().getResponse() : null;
                        openCalendar();
                        break;
                    }
                    bindHolidayTypes(holidayVacationTypesResponse);
                }
                break;
        }
    }


    private void showSuccessDialog(int type, String title, String content) {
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
        if (sendRequestSuccess) {
            sendRequestSuccess = false;
            if (configurationHolidaysData.isColaborator()) {
                getActivity().setResult(Activity.RESULT_OK);
            } else {
                NavigationUtil.openActivityWithStringParam(
                        getActivity(),
                        VacacionesActivity.class,
                        BUNDLE_OPTION_HOLIDAYS,
                        BUNDLE_OPTION_HOLIDAYREQUESTS
                );
            }
            getActivity().finish();
        }
        dialogFragmentGetDocument.close();
    }

    @Override
    public void showError(ServicesError coppelServicesError) {
        if (loadingRescheduleDateLimits) {
            loadingRescheduleDateLimits = false;
            if (coppelServicesError.getType() == ServicesRequestType.HOLIDAYS) {
                // Sin fechas límite se abre el calendario igual; la API valida las fechas al guardar.
                openCalendar();
                return;
            }
        }
        if (vacationTypes != null && vacationTypes.isEmpty()) {
            setAbsenceTypeLoadingState(false);
        }
        if (coppelServicesError.getMessage() != null) {
            switch (coppelServicesError.getType()) {
                case ServicesRequestType.HOLIDAYS:
                    showWarningDialog("", coppelServicesError.getMessage());
                    break;
                case ServicesRequestType.INVALID_TOKEN:
                    EXPIRED_SESSION = true;
                    showWarningDialog("", getString(R.string.expired_session));
                    break;
            }

        }
    }

    @Override
    public void showProgress() {
        pendingProgressCount++;
        if (dialogFragmentLoader != null) {
            return;
        }

        dialogFragmentLoader = new DialogFragmentLoader();
        dialogFragmentLoader.show(parent.getSupportFragmentManager(), DialogFragmentLoader.TAG);
    }

    @Override
    public void hideProgress() {
        if (pendingProgressCount > 0) {
            pendingProgressCount--;
        }

        if (pendingProgressCount > 0) {
            return;
        }

        pendingProgressCount = 0;
        if (dialogFragmentLoader != null) {
            dialogFragmentLoader.close();
            dialogFragmentLoader = null;
        }
    }


    @Override
    public void onRequestSelectedClick(HolidayPeriod holidayPeriod) {

    }


    private void openCalendar() {
        DatePickerHolidayDialog datePickerDialog = DateTimeUtil.getMaterialDatePicker(dateSetListenerStart);
        datePickerDialog.setAccentColor(getResources().getColor(R.color.colorDaySelect));
        datePickerDialog.setTextButtonCalendar(holidaysPeriodsResponse.getData().getResponse().getDes_config());
        datePickerDialog.setCustomTitle(holidaysPeriodsResponse.getData().getResponse().getDes_marca() != null ?
                holidaysPeriodsResponse.getData().getResponse().getDes_marca() : "");
        if (isReschedule) {
            double originalPeriodDays = getOriginalPeriodDays();
            datePickerDialog.setNum_diasagendados(0);
            datePickerDialog.setNum_total_vacaciones(originalPeriodDays);
            datePickerDialog.setLimite_dias(originalPeriodDays);
        } else {
            //TODO Validar que esta suma sea correcta
            double holidayDaysTotal = holidaysPeriodsResponse.getData().getResponse().getNum_adicionales() +
                    holidaysPeriodsResponse.getData().getResponse().getNum_decision() +
                    holidaysPeriodsResponse.getData().getResponse().getNum_decisionanterior();

            datePickerDialog.setNum_diasagendados(holidaysPeriodsResponse.getData().getResponse().getNum_diasagendados());
            datePickerDialog.setNum_total_vacaciones(holidayDaysTotal);
            double limitDay = holidaysPeriodsResponse.getData().getResponse().getNum_totalvacaciones() - holidaysPeriodsResponse.getData().getResponse().getNum_diasagendados();
            datePickerDialog.setLimite_dias(limitDay);
        }

        datePickerDialog.setShowHalfDaysOption(holidaysPeriodsResponse.getData().getResponse().getClv_mediodia() == 1 ? true : false);
        if (isReschedule) {
            // Al reagendar el limite son los dias del periodo original, no el saldo de vacaciones.
            datePickerDialog.setDes_mensaje(getString(R.string.error_reschedule_max_days));
        } else {
            datePickerDialog.setDes_mensaje(holidaysPeriodsResponse.getData().getResponse().getDes_mensaje());
        }
        Calendar today = Calendar.getInstance();
        today.add(Calendar.DAY_OF_MONTH, 1);
        datePickerDialog.setMinDate(today);
        //Setear el maximo de 18 meses para seleccionar periodos
        Calendar maxDate = (Calendar) today.clone();
        maxDate.add(Calendar.MONTH, 18);
        if (!isReschedule) {
            // Los días solo se pueden usar dentro de su periodo (aniversario / 6 meses para pendientes):
            // el calendario no permite fechas posteriores a la fecha límite que envía la API.
            Calendar typeLimit = getCalendarDateLimit();
            if (typeLimit != null) {
                if (typeLimit.before(today) && !HolidayHalfDayUtils.isSameDay(typeLimit, today)) {
                    showWarningDialog("", getString(R.string.error_holiday_no_dates_available));
                    return;
                }
                if (typeLimit.before(maxDate)) {
                    maxDate = typeLimit;
                }
            }
        } else {
            // Al reagendar no se sabe el tipo de la ausencia: tope = la fecha límite más lejana
            // (ningún día puede pasar del aniversario). Pendientes con límite menor lo valida la API.
            Calendar latestLimit = HolidayDateLimitUtils.getLatestLimit(vacationTypes);
            if (latestLimit != null && latestLimit.before(today) && !HolidayHalfDayUtils.isSameDay(latestLimit, today)) {
                showWarningDialog("", getString(R.string.error_holiday_no_dates_available));
                return;
            }
            maxDate = HolidayDateLimitUtils.capMaxDate(maxDate, latestLimit);
        }
        datePickerDialog.setMaxDate(maxDate);

        datePickerDialog.setInitDaysSelectedHolidays(periods);
        datePickerDialog.show(getActivity().getFragmentManager(), "DatePickerHolidayDialog");

    }

    private double getOriginalPeriodDays() {
        HolidayPeriod originalPeriod = configurationHolidaysData.getHolidayPeriod();
        if (originalPeriod == null || originalPeriod.getNum_dias() == null) {
            return 1;
        }

        try {
            return Double.parseDouble(originalPeriod.getNum_dias().trim().split("\\s+")[0]);
        } catch (Exception ignored) {
            return 1;
        }
    }

    DatePickerHolidayDialog.OnDateSetListener dateSetListenerStart = new DatePickerHolidayDialog.OnDateSetListener() {

        @Override
        public void onDateSet(DatePickerHolidayDialog view, int year, int month, int dayOfMonth) {
        }

        @Override
        public void onDatesSelectedHolidays(Map<String, List<DaySelectedHoliday>> periodsUpdate, double totalDays) {
            periods.clear();
            for (String key : periodsUpdate.keySet()) {
                periods.put(key, periodsUpdate.get(key));
            }

            //Recalculamos los totales
            setValuesPeriods(totalDays);

            // Si ya hay un tipo elegido, avisar de inmediato si alguna fecha pasa de su fecha límite.
            String dateLimitError = getSelectedTypeDateLimitError();
            dropdownAbsenceType.setError(dateLimitError);
            if (dateLimitError != null) {
                showWarningDialog("", dateLimitError);
            }
        }

        @Override
        public void onInvalidMaxSelectedDays(String msg) {

            showWarningDialog("", msg);
        }
    };


    private void showWarningDialog(String title, String message) {
        if (title.isEmpty())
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
        } else {
            dialogFragmentWarning.close();
            //getActivity().onBackPressed();
        }
    }

    private void showAlertDialogDeletePeriods(List<HolidayPeriod> periodsSelected) {
        dialogFragmentDeletePeriods = new DialogFragmentDeletePeriods();
        dialogFragmentDeletePeriods.setOnOptionClick(new DialogFragmentDeletePeriods.OnOptionClick() {
            @Override
            public void onAccept() {

                for (HolidayPeriod period : periodsSelected) {
                    periods.remove(period.getIdPeriod());
                }

                double totalDays = 0.0;
                for (String key : periods.keySet()) {
                    List<DaySelectedHoliday> daysInPeriod = periods.get(key);
                    for (DaySelectedHoliday day : daysInPeriod) {
                        totalDays += day.isHalfDay() ? 0.5 : 1;
                    }
                }

                setValuesPeriods(totalDays);
                IScheduleOptions.showEliminatedOption(false, "");
                dialogFragmentDeletePeriods.close();

                IScheduleOptions.showTitle(true);
                IScheduleOptions.showEliminatedOption(false, "");

                showSuccessDialog(MSG_HOLIDAYS_OK, getString(R.string.msg_holiday_request_deleted), "");


            }

            @Override
            public void onCancel() {

                dialogFragmentDeletePeriods.close();

            }
        });

        dialogFragmentDeletePeriods.setTitle("Atención");
        dialogFragmentDeletePeriods.setMsg("¿Quieres eliminar estas fechas?");
        dialogFragmentDeletePeriods.setVisibleCancelButton(VISIBLE);
        dialogFragmentDeletePeriods.show(parent.getSupportFragmentManager(), DialogFragmentAhorroAdicional.TAG);
    }

    private void sendRequestHolidays(List<HolidayPeriod> periodsSelected) {
        String numEmployer = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_NUM_COLABORADOR);
        String token = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_TOKEN);
        String numGte = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_NUM_GTE);
        String numSuplente = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_NUM_SUPLENTE);

        HolidayRequestData holidayRequestData = new HolidayRequestData(SEND_HOLIDAY_REQUEST, 3, Integer.parseInt(numEmployer));
        holidayRequestData.setNum_gerente(Integer.parseInt(numGte));
        holidayRequestData.setNum_suplente(Integer.parseInt(numSuplente));
        List<HolidayPeriodData> periodsToSend = new ArrayList<>();

        for (HolidayPeriod period : periodsSelected) {
            String fechaInicio = getDateFormatToHolidaysSchedule(period.getFec_ini().split(",")[1].trim(), false);
            String fechaFin = getDateFormatToHolidaysSchedule(period.getFec_fin().split(",")[1].trim(), false);
            periodsToSend.add(new HolidayPeriodData(Double.parseDouble(period.getNum_dias()), fechaInicio, fechaFin));
        }

        holidayRequestData.setPeriodos(periodsToSend);
        holidayRequestData.setVacationDates(getVacationDatesToSend());
        holidayRequestData.setAbsenceTypeId(selectedAbsenceTypeId);

        coppelServicesPresenter.getHolidays(holidayRequestData, token);
    }

    private List<HolidayVacationDateData> getVacationDatesToSend() {
        List<HolidayVacationDateData> vacationDates = new ArrayList<>();

        for (String key : periods.keySet()) {
            List<DaySelectedHoliday> daysInPeriod = periods.get(key);
            for (DaySelectedHoliday day : daysInPeriod) {
                boolean isHalfDay = day.isHalfDay();
                vacationDates.add(new HolidayVacationDateData(
                        String.format("%04d-%02d-%02d", day.getYear(), day.getMonth() + 1, day.getDay()),
                        isHalfDay ? 0.5 : 1.0,
                        isHalfDay ? "v" : "c",
                        isHalfDay ? "Vespertino" : "Completo"
                ));
            }
        }

        Collections.sort(vacationDates, new Comparator<HolidayVacationDateData>() {
            @Override
            public int compare(HolidayVacationDateData first, HolidayVacationDateData second) {
                return first.getDate().compareTo(second.getDate());
            }
        });

        return vacationDates;
    }

    private void setupAbsenceTypeDropdown() {
        dropdownAbsenceType.setKeyListener(null);
        dropdownAbsenceType.setOnClickListener(v -> showAbsenceTypeDropdown());
        layoutAbsenceTypeContainer.setOnClickListener(v -> showAbsenceTypeDropdown());
        dropdownAbsenceType.setOnItemClickListener((parent, view, position, id) -> {
            HolidayVacationTypesResponse.Response selectedType = vacationTypes.get(position);
            selectedAbsenceTypeId = selectedType.getId();
            dropdownAbsenceType.setText(selectedType.getName(), false);
            String dateLimitError = getSelectedTypeDateLimitError();
            dropdownAbsenceType.setError(dateLimitError);
            if (dateLimitError != null) {
                showWarningDialog("", dateLimitError);
            }
            updateSendRequestButtonState();
        });
        setAbsenceTypeLoadingState(false);
        updateSendRequestButtonState();
    }

    private void bindHolidayTypes(HolidayVacationTypesResponse holidayVacationTypesResponse) {
        setAbsenceTypeLoadingState(false);
        vacationTypes.clear();
        if (holidayVacationTypesResponse.getData() != null
                && holidayVacationTypesResponse.getData().getResponse() != null) {
            vacationTypes.addAll(holidayVacationTypesResponse.getData().getResponse());
        }

        ArrayAdapter<HolidayVacationTypesResponse.Response> adapter = new ArrayAdapter<HolidayVacationTypesResponse.Response>(
                requireContext(),
                R.layout.item_holiday_absence_type_dropdown,
                vacationTypes) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                return getAbsenceTypeItemView(position, convertView, parent, false);
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                return getAbsenceTypeItemView(position, convertView, parent, true);
            }
        };
        dropdownAbsenceType.setAdapter(adapter);
        selectedAbsenceTypeId = null;
        dropdownAbsenceType.setText("", false);
        dropdownAbsenceType.setHint(getString(R.string.hint_holiday_absence_type));
        updateSendRequestButtonState();
    }

    private void updateSendRequestButtonState() {
        boolean hasSelectedDates = periods != null && !periods.isEmpty();
        boolean enableSendRequest = isReschedule
                ? hasSelectedDates
                : hasSelectedDates
                && !isLoadingVacationTypes
                && selectedAbsenceTypeId != null
                && !selectedAbsenceTypeId.trim().isEmpty();

        btnSendRequest.setEnabled(enableSendRequest);
        btnSendRequest.setBackgroundResource(enableSendRequest ? R.drawable.background_blue_rounded : R.drawable.backgroud_rounder_grey);
    }

    private void setAbsenceTypeLoadingState(boolean isLoading) {
        isLoadingVacationTypes = isLoading;
        dropdownAbsenceType.setEnabled(!isLoading);
        layoutAbsenceTypeContainer.setEnabled(!isLoading);
        if (isLoading) {
            selectedAbsenceTypeId = null;
            dropdownAbsenceType.setError(null);
            dropdownAbsenceType.setText("", false);
            dropdownAbsenceType.setHint(getString(R.string.loading_holiday_absence_type));
        } else if (selectedAbsenceTypeId == null || selectedAbsenceTypeId.trim().isEmpty()) {
            dropdownAbsenceType.setText("", false);
            dropdownAbsenceType.setHint(getString(R.string.hint_holiday_absence_type));
        }
        updateSendRequestButtonState();
    }

    private void showAbsenceTypeDropdown() {
        if (!isLoadingVacationTypes && vacationTypes != null && !vacationTypes.isEmpty()) {
            dropdownAbsenceType.showDropDown();
        }
    }

    private View getAbsenceTypeItemView(int position, View convertView, ViewGroup parent, boolean showAvailability) {
        View itemView = convertView;
        if (itemView == null) {
            itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_holiday_absence_type_dropdown, parent, false);
        }

        HolidayVacationTypesResponse.Response item = vacationTypes.get(position);
        TextView txtAbsenceTypeName = itemView.findViewById(R.id.txtAbsenceTypeName);
        TextView txtAbsenceTypeDays = itemView.findViewById(R.id.txtAbsenceTypeDays);

        txtAbsenceTypeName.setText(item.getName());
        if (showAvailability) {
            txtAbsenceTypeDays.setVisibility(VISIBLE);
            String limitText = formatDateLimit(item.getFechaLimite());
            txtAbsenceTypeDays.setText(limitText != null
                    ? getString(R.string.days_available_until_format, formatDaysAvailable(item.getDiasDisponibles()), limitText)
                    : getString(R.string.days_available_format, formatDaysAvailable(item.getDiasDisponibles())));
        } else {
            txtAbsenceTypeDays.setVisibility(View.GONE);
        }

        return itemView;
    }

    private String formatDaysAvailable(double daysAvailable) {
        if (daysAvailable % 1 == 0) {
            return String.valueOf((int) daysAvailable);
        }
        return String.format(Locale.US, "%.1f", daysAvailable);
    }

    /** Tipo de vacaciones elegido en el combo, o null si aún no se elige. */
    private HolidayVacationTypesResponse.Response getSelectedVacationType() {
        if (selectedAbsenceTypeId == null || vacationTypes == null) {
            return null;
        }
        for (HolidayVacationTypesResponse.Response type : vacationTypes) {
            if (selectedAbsenceTypeId.equals(type.getId())) {
                return type;
            }
        }
        return null;
    }

    /**
     * Fecha máxima del calendario según la API: la fecha límite del tipo elegido o, si aún no se
     * elige tipo, la más lejana de los tipos con días disponibles. Null si la API no envía fechas.
     */
    private Calendar getCalendarDateLimit() {
        HolidayVacationTypesResponse.Response selectedType = getSelectedVacationType();
        if (selectedType != null) {
            return parseIsoDate(selectedType.getFechaLimite());
        }
        String latestWithDays = null;
        String latestAny = null;
        if (vacationTypes != null) {
            for (HolidayVacationTypesResponse.Response type : vacationTypes) {
                String limit = type.getFechaLimite();
                if (parseIsoDate(limit) == null) {
                    continue;
                }
                if (latestAny == null || limit.compareTo(latestAny) > 0) {
                    latestAny = limit;
                }
                if (type.getDiasDisponibles() > 0 && (latestWithDays == null || limit.compareTo(latestWithDays) > 0)) {
                    latestWithDays = limit;
                }
            }
        }
        return parseIsoDate(latestWithDays != null ? latestWithDays : latestAny);
    }

    /**
     * Mensaje de error si alguna fecha seleccionada pasa de la fecha límite del tipo elegido
     * (no se permite adelantar días del siguiente periodo); null si todo está dentro del límite.
     */
    private String getSelectedTypeDateLimitError() {
        HolidayVacationTypesResponse.Response selectedType = getSelectedVacationType();
        if (selectedType == null || parseIsoDate(selectedType.getFechaLimite()) == null || periods == null) {
            return null;
        }
        String limit = selectedType.getFechaLimite();
        boolean anyBeyondLimit = false;
        for (HolidayVacationDateData date : getVacationDatesToSend()) {
            if (date.getDate() != null && date.getDate().compareTo(limit) > 0) {
                anyBeyondLimit = true;
                break;
            }
        }
        if (!anyBeyondLimit) {
            return null;
        }
        String today = HolidayHalfDayUtils.toIsoDate(Calendar.getInstance());
        return getString(limit.compareTo(today) < 0
                        ? R.string.error_holiday_type_date_limit_expired
                        : R.string.error_holiday_type_date_limit,
                selectedType.getName(), formatDateLimit(limit));
    }

    /** yyyy-MM-dd -> dd/MM/yyyy para mostrar; null si la fecha no es válida. */
    private String formatDateLimit(String isoDate) {
        return HolidayDateLimitUtils.formatDate(isoDate);
    }

    private Calendar parseIsoDate(String isoDate) {
        return HolidayDateLimitUtils.parseIsoDate(isoDate);
    }

    @Override
    public void onDestroyView() {
        pendingProgressCount = 0;
        if (dialogFragmentLoader != null) {
            dialogFragmentLoader.close();
            dialogFragmentLoader = null;
        }
        super.onDestroyView();
    }

}
