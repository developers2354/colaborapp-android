package com.coppel.rhconecta.dev.views.fragments.holidays.gte.calendar;


import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import com.coppel.rhconecta.dev.business.utils.HolidayActionEvents;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.interfaces.IScheduleOptions;
import com.coppel.rhconecta.dev.business.interfaces.IServicesContract;
import com.coppel.rhconecta.dev.business.models.CalendarProposedData;
import com.coppel.rhconecta.dev.business.models.ColaboratorHoliday;
import com.coppel.rhconecta.dev.business.models.HolidayPeriod;
import com.coppel.rhconecta.dev.business.models.HolidayPeriodData;
import com.coppel.rhconecta.dev.business.models.HolidayRequestData;
import com.coppel.rhconecta.dev.business.models.HolidaySchedulePeriodsResponse;
import com.coppel.rhconecta.dev.business.models.HolidayVacationDateData;
import com.coppel.rhconecta.dev.business.models.HolidaysPeriodsResponse;
import com.coppel.rhconecta.dev.business.models.HolidayVacationTypesResponse;
import com.coppel.rhconecta.dev.business.utils.HolidayDateLimitUtils;
import com.coppel.rhconecta.dev.views.utils.HolidayAbsenceTypePicker;
import com.coppel.rhconecta.dev.business.models.MarkHoliday;
import com.coppel.rhconecta.dev.business.presenters.CoppelServicesPresenter;
import com.coppel.rhconecta.dev.business.utils.DateTimeUtil;
import com.coppel.rhconecta.dev.business.utils.ServicesError;
import com.coppel.rhconecta.dev.business.utils.ServicesRequestType;
import com.coppel.rhconecta.dev.business.utils.ServicesResponse;
import com.coppel.rhconecta.dev.databinding.FragmentVacacionesCalendarioGralColaboradorBinding;
import com.coppel.rhconecta.dev.views.activities.VacacionesActivity;
import com.coppel.rhconecta.dev.views.adapters.HolidayRequestRecyclerAdapter;
import com.coppel.rhconecta.dev.views.customviews.HeaderHolidaysColaboratorGte;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentAuthorizeHoliday;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentGetDocument;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentLoader;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentWarning;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.coppel.rhconecta.dev.views.calendar.collapsible.data.CalendarAdapter;
import com.coppel.rhconecta.dev.views.calendar.collapsible.data.Day;
import com.coppel.rhconecta.dev.views.calendar.collapsible.widget.CollapsibleCalendar;
import com.coppel.rhconecta.dev.views.calendar.collapsible.widget.CommandSplice;
import com.wdullaer.datetimepickerholiday.date.DatePickerHolidayDialog;
import com.wdullaer.datetimepickerholiday.date.DaySelectedHoliday;

import com.coppel.rhconecta.dev.business.utils.HolidayHalfDayUtils;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

//import butterknife.BindView;
//import butterknife.ButterKnife;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.GET_CALENDAR_DAYS_PROPOSED;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.SCHEDULE_GTE_HOLIDAY_REQUEST;
import static com.coppel.rhconecta.dev.views.dialogs.DialogFragmentGetDocument.MSG_HOLIDAYS_OK;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAY_CALENDAR_PERIODS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_TOKEN;
import static com.coppel.rhconecta.dev.views.utils.TextUtilities.capitalizeText;
import static com.coppel.rhconecta.dev.views.utils.TextUtilities.formatMonthNameFormat;
import static com.coppel.rhconecta.dev.views.utils.TextUtilities.getDateFormatToHolidays;
import static com.coppel.rhconecta.dev.views.utils.TextUtilities.getDayNameFromDate;

/**
 * A simple {@link Fragment} subclass.
 */
public class ColaboratorCalendarGralHolidaysFragment extends Fragment implements  View.OnClickListener, IServicesContract.View,
        DialogFragmentWarning.OnOptionClick,HolidayRequestRecyclerAdapter.OnRequestSelectedClickListener,
        DialogFragmentGetDocument.OnButtonClickListener,DialogFragmentAuthorizeHoliday.OnButonOptionObservationClick  {

    public static final String TAG = ColaboratorCalendarGralHolidaysFragment.class.getSimpleName();

    public static final String BUNDLE_OPTION_DATA_COLABORATOR = "BUNDLE_OPTION_DATA_COLABORATOR";
    public static final String BUNDLE_OPTION_DATA_PERIOD_HOLIDAYS = "BUNDLE_OPTION_DATA_PERIOD_HOLIDAYS";
    private AppCompatActivity parent;


    //@BindView(R.id.layoutContainer)
    RelativeLayout layoutContainer;
    //@BindView(R.id.rcvSolicitudes)
    RecyclerView rcvSolicitudes;

    private DialogFragmentWarning dialogFragmentWarning;

    //@BindView(R.id.headerColaborator)
    HeaderHolidaysColaboratorGte headerView;

    //@BindView(R.id.iconList)
    ImageView iconList;
    //@BindView(R.id.iconCalendarTool)
    ImageView iconCalendarTool;
    //@BindView(R.id.layoutList)
    LinearLayout layoutList;
    //@BindView(R.id.layoutCalendar)
    LinearLayout layoutCalendar;
    //@BindView(R.id.collapsibleCalendarView)
    CollapsibleCalendar collapsibleCalendar;
    //@BindView(R.id.btnSchedule)
    Button btnSchedule;

    //@BindView(R.id.monthName)
    TextView monthName;
    //@BindView(R.id.lastmonth)
    ImageView lastmonth;
    //@BindView(R.id.nextMonth)
    ImageView nextMonth;
    //@BindView(R.id.layoutOptions)
    RelativeLayout layoutOptions;

    //@BindView(R.id.textSplice)
    TextView textSplice;
    //@BindView(R.id.markerSplice)
    View markerSplice;


    private boolean showCalendar= false;
    private boolean finishModule = false;


    private boolean EXPIRED_SESSION;
    private IScheduleOptions IScheduleOptions;

    private ColaboratorHoliday colaboratorHoliday;
    private HolidaysPeriodsResponse holidaysPeriodsResponse;
    /** Tipos del colaborador con su fecha límite (null = aún no se consultan). */
    private List<HolidayVacationTypesResponse.Response> collaboratorVacationTypes;
    private boolean loadingDateLimits;
    /** Tipo de vacaciones elegido por el gerente o suplente (null = no se pudo consultar; se usa "año en curso"). */
    private HolidayVacationTypesResponse.Response selectedVacationType;

    private DialogFragmentGetDocument dialogFragmentGetDocument;
    private DialogFragmentLoader dialogFragmentLoader;
    private CoppelServicesPresenter coppelServicesPresenter;

    private List<HolidayPeriod> holidayPeriodList;
    private HolidayRequestRecyclerAdapter holidayRequestRecyclerAdapter;
    private VacacionesActivity vacacionesActivity;
    private List<Day> dayListSelected;

    private int num_mes;
    private int num_anio;

    private  boolean requestToList;


    private boolean sendRequestSuccess;
    private Day maxDayToCalendar;

    private Day minDayToCalendar;
    private Map<String, List<DaySelectedHoliday>> periods;
    private long mLastClickTime = 0;

    private FragmentVacacionesCalendarioGralColaboradorBinding binding;
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        IScheduleOptions = (VacacionesActivity)getActivity();
        vacacionesActivity = (VacacionesActivity)getActivity();
    }

    public static ColaboratorCalendarGralHolidaysFragment getInstance(CalendarProposedData data){
        ColaboratorCalendarGralHolidaysFragment fragment = new ColaboratorCalendarGralHolidaysFragment();
        Bundle args = new Bundle();
        args.putSerializable(BUNDLE_OPTION_DATA_COLABORATOR,data);
        fragment.setArguments(args);
        return fragment;
    }


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.colaboratorHoliday = ((CalendarProposedData) getArguments().getSerializable(BUNDLE_OPTION_DATA_COLABORATOR)).getColaborator();
        this.dayListSelected = ((CalendarProposedData) getArguments().getSerializable(BUNDLE_OPTION_DATA_COLABORATOR)).getListDaySelected();

        this.num_mes = ((CalendarProposedData) getArguments().getSerializable(BUNDLE_OPTION_DATA_COLABORATOR)).getNum_mes();
        this.num_anio = ((CalendarProposedData) getArguments().getSerializable(BUNDLE_OPTION_DATA_COLABORATOR)).getNum_anio();


    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        //View view = inflater.inflate(R.layout.fragment_vacaciones_calendario_gral_colaborador, container, false);
        //ButterKnife.bind(this, view);

        View view = inflater.inflate(R.layout.fragment_vacaciones_calendario_gral_colaborador, container, false);

        //binding = FragmentVacacionesCalendarioGralColaboradorBinding.inflate(inflater, container, false);
        //View view = binding.getRoot();
        /*

        layoutContainer = binding.layoutContainer;
        rcvSolicitudes = binding.rcvSolicitudes;
        headerView = binding.headerColaborator;
        iconList = binding.iconList;
        iconCalendarTool = binding.iconCalendarTool;
        layoutList = binding.layoutList;
        layoutCalendar = binding.layoutCalendar;
        collapsibleCalendar = binding.collapsibleCalendarView;
        btnSchedule = binding.btnSchedule;
        monthName = binding.monthName;
        lastmonth = binding.lastmonth;
        nextMonth = binding.nextMonth;
        layoutOptions = binding.layoutOptions;
        textSplice = binding.textSplice;
        markerSplice = binding.markerSplice;
        */
        layoutContainer = view.findViewById(R.id.layoutContainer);
        rcvSolicitudes = view.findViewById(R.id.rcvSolicitudes);
        headerView = view.findViewById(R.id.headerColaborator);
        iconList = view.findViewById(R.id.iconList);
        iconCalendarTool = view.findViewById(R.id.iconCalendarTool);
        layoutList = view.findViewById(R.id.layoutList);
        layoutCalendar = view.findViewById(R.id.layoutCalendar);
        collapsibleCalendar = view.findViewById(R.id.collapsibleCalendarView);
        btnSchedule = view.findViewById(R.id.btnSchedule);
        monthName = view.findViewById(R.id.monthName);
        lastmonth = view.findViewById(R.id.lastmonth);
        nextMonth = view.findViewById(R.id.nextMonth);
        layoutOptions = view.findViewById(R.id.layoutOptions);
        textSplice = view.findViewById(R.id.textSplice);
        markerSplice = view.findViewById(R.id.markerSplice);

        setHasOptionsMenu(true);

        iconList.setOnClickListener(this);
        iconCalendarTool.setOnClickListener(this);
        lastmonth.setOnClickListener(this);
        nextMonth.setOnClickListener(this);

        iconList.setImageResource(R.drawable.ic_calendar_list);
        iconCalendarTool.setImageResource(R.drawable.ic_icn_calendar_disable);

        // RF4: solo el colaborador agenda o reagenda sus vacaciones; jefe y suplente no.
        btnSchedule.setVisibility(View.GONE);
        if(getActivity() instanceof VacacionesActivity){
            parent = (VacacionesActivity) getActivity();
            ( (VacacionesActivity) parent).setToolbarTitle(getString(R.string.title_holidays_colaborator_calendar_gral));
        }
        //headerHoliday.setDetailData(configurationHolidaysData.getHolidaysPeriodsResponse());
        //btnRequest.setOnClickListener(this);
        coppelServicesPresenter = new CoppelServicesPresenter(this, parent);
        //headerView.setDetailData(this.colaboratorHoliday,true);
        rcvSolicitudes.setHasFixedSize(true);
        rcvSolicitudes.setLayoutManager(new LinearLayoutManager(getContext()));

        holidayPeriodList = new ArrayList<>();
        holidayRequestRecyclerAdapter = new HolidayRequestRecyclerAdapter(holidayPeriodList,IScheduleOptions,false,true);
        holidayRequestRecyclerAdapter.setHideCheckBox(true);
        holidayRequestRecyclerAdapter.setOnRequestSelectedClickListener(this);
        rcvSolicitudes.setAdapter(holidayRequestRecyclerAdapter);
        //setValuesPeriods(configurationHolidaysData.getTotalDays());
        //Inicializar Calendario
        //To hide or show expand icon
        initializeCalendar();

        return view;
    }

    private void initializeCalendar(){
        Calendar today=new GregorianCalendar();
        today.add(Calendar.DATE,1);
        today.set(Calendar.MONTH,this.num_mes);
        collapsibleCalendar.setExpandIconVisible(true);
        collapsibleCalendar.setMonth(this.num_mes);
        collapsibleCalendar.expand(100);
        collapsibleCalendar.setVisibilityExpandIcon(View.INVISIBLE);
        collapsibleCalendar.setVisibilityBtnNext(View.INVISIBLE);
        collapsibleCalendar.setVisibilityBtnPrev(View.INVISIBLE);
        collapsibleCalendar.setExpandIconVisible(false);
        collapsibleCalendar.setMultipleDays(true);
        collapsibleCalendar.setEnable(true);
        collapsibleCalendar.setSpliceActionEnable(true);
        collapsibleCalendar.setTitleMonthVisible(false);
        collapsibleCalendar.setmSelectedItemBackgroundDrawableSingle(getResources().getDrawable(R.drawable.circle_green_solid_background));
        collapsibleCalendar.setmSelectedItemBackgroundDrawableSplice(getResources().getDrawable(R.drawable.circle_melon_solid_background));


        collapsibleCalendar.setActionSplice(new CommandSplice() {
            @Override
            public void action(Day daySelected) {

                /*
                SpliceSelectedVO data = new SpliceSelectedVO( holidaysPeriodsResponse.getData().getResponse().getPeriodos(),daySelected);
                data.setAddSpliceMarks(true);
                ((VacacionesActivity)getActivity()).onEvent(BUNDLE_OPTION_HOLIDAY_SPLICE_CALENDAR,data);
*/
            }
        });
        monthName.setText(collapsibleCalendar.getMonthCurrentTitle());
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Si la autorizacion automatica al agendar tardo mas de la espera visible, se recarga sola al terminar.
        final long observingSince = SystemClock.elapsedRealtime();
        HolidayActionEvents.completed().observe(getViewLifecycleOwner(), completedAt -> {
            if (completedAt != null && completedAt > observingSince) {
                getPeriodsColaborators(this.colaboratorHoliday.getNum_empleado(), 0, this.num_mes, this.num_anio);
            }
        });
        requestToList = true;
        getPeriodsColaborators(this.colaboratorHoliday.getNum_empleado(),0, this.num_mes, this.num_anio);
    }

    private void getPeriodsColaborators(String numEmployer, int tipo_consulta,int num_mes,int num_anio){
        String token = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_TOKEN);
        //Este colaborador es el gte
        String numGte = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_NUM_COLABORADOR);
        HolidayRequestData holidayRequestData = new HolidayRequestData(GET_CALENDAR_DAYS_PROPOSED, 18);
        holidayRequestData.setNum_gerente(Integer.parseInt(numGte));
        holidayRequestData.setNum_empconsulta(Integer.parseInt(numEmployer));
        holidayRequestData.setPersonId(this.colaboratorHoliday.getPersonId());
        holidayRequestData.setAssignmentId(this.colaboratorHoliday.getAssignmentId());
        holidayRequestData.setLegalEntityId(this.colaboratorHoliday.getLegalEntityId());
        holidayRequestData.setNum_mes(num_mes);
        holidayRequestData.setNum_anio(num_anio);
        /*Tipo de consulta*/
        holidayRequestData.setTipo_consulta(tipo_consulta);
        coppelServicesPresenter.getHolidays(holidayRequestData,token);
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

        if(view == iconList){
            showCalendar = false;
            requestToList = true;
            getPeriodsColaborators(this.colaboratorHoliday.getNum_empleado(),0,this.num_mes,this.num_anio);
        } else if (view == iconCalendarTool) {
            showCalendar = true;
            //this.num_mes = holidayPeriodList.get(0).getFec_ini()
            // Integer[] dateData = getDayPeriodStart(holidayPeriodList.get(0));
            //this.num_anio = dateData[0];
            //this.num_mes = dateData[1];
            getPeriodsColaborators(this.colaboratorHoliday.getNum_empleado(),1,this.num_mes,this.num_anio);
            //   switchView(true);
        } else if (view == lastmonth){
            changeMonth(false);
        } else if (view == nextMonth){
            changeMonth(true);
        }
    }


    private void setVisibilityNextMonth(){

        if(maxDayToCalendar.getYear() == this.num_anio &&
                maxDayToCalendar.getMonth() == this.num_mes){
            nextMonth.setVisibility(View.INVISIBLE);
        }else {
            nextMonth.setVisibility(VISIBLE);
        }
    }

    private void setVisibilityLasttMonth(){

        if(minDayToCalendar.getYear() == this.num_anio &&
                minDayToCalendar.getMonth() == this.num_mes){
            lastmonth.setVisibility(View.INVISIBLE);
        }else {
            lastmonth.setVisibility(VISIBLE);
        }
    }

    private void changeMonth(boolean isNext){
        if(isNext){
             collapsibleCalendar.nextMonth();
        }else {
            collapsibleCalendar.prevMonth();
        }


        this.num_mes = collapsibleCalendar.getMonth() + 1;
        this.num_anio = collapsibleCalendar.getYear();

        getPeriodsColaborators(this.colaboratorHoliday.getNum_empleado(),1,this.num_mes,this.num_anio);
        monthName.setText(collapsibleCalendar.getMonthCurrentTitle());

        setVisibilityLasttMonth();
        setVisibilityNextMonth();
    }

    /** Consulta una vez las fechas límite del colaborador y después abre el calendario. */
    private void openCalendarWithDateLimit() {
        if (collaboratorVacationTypes != null) {
            chooseTypeAndOpenCalendar();
            return;
        }
        loadingDateLimits = true;
        String token = AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_TOKEN);
        coppelServicesPresenter.getHolidays(HolidayDateLimitUtils.buildCollaboratorTypesRequest(
                colaboratorHoliday.getNum_empleado(), colaboratorHoliday.getPersonId(),
                colaboratorHoliday.getAssignmentId(), colaboratorHoliday.getLegalEntityId()), token);
    }

    private void onDateLimitsLoaded(HolidayVacationTypesResponse typesResponse) {
        loadingDateLimits = false;
        collaboratorVacationTypes = typesResponse.getData() != null && typesResponse.getData().getResponse() != null
                ? typesResponse.getData().getResponse() : new ArrayList<>();
        chooseTypeAndOpenCalendar();
    }

    /** El gerente o suplente elige qué tipo de días agendar; el calendario se limita a ese tipo. */
    private void chooseTypeAndOpenCalendar() {
        if (collaboratorVacationTypes == null || collaboratorVacationTypes.isEmpty()) {
            // Sin tipos (la API no los envió): se agenda como antes, "año en curso"; la API valida.
            selectedVacationType = null;
            openCalendar();
            return;
        }
        HolidayAbsenceTypePicker.show(requireContext(), collaboratorVacationTypes, type -> {
            if (type.getDiasDisponibles() <= 0) {
                showWarningDialog("", getString(R.string.error_holiday_collaborator_type_no_days, type.getName()), false);
                return;
            }
            selectedVacationType = type;
            openCalendar();
        });
    }

    private void openCalendar(){
        DatePickerHolidayDialog datePickerDialog = DateTimeUtil.getMaterialDatePicker(dateSetListenerStart);
        datePickerDialog.setThemeHolday(true);
        datePickerDialog.setAccentColor(getResources().getColor(R.color.colorDaySelect));
        datePickerDialog.setTextButtonCalendar(holidaysPeriodsResponse.getData().getResponse().getDes_config());
        datePickerDialog.setCustomTitle(holidaysPeriodsResponse.getData().getResponse().getDes_marca() != null
                && !holidaysPeriodsResponse.getData().getResponse().getDes_marca().isEmpty() ?
                holidaysPeriodsResponse.getData().getResponse().getDes_marca() : "");

        datePickerDialog.setDes_mensaje(holidaysPeriodsResponse.getData().getResponse().getDes_mensaje()!= null &&
                !holidaysPeriodsResponse.getData().getResponse().getDes_mensaje().isEmpty() ?
                holidaysPeriodsResponse.getData().getResponse().getDes_mensaje() : getString(R.string.msg_no_days_available));
        datePickerDialog.setNum_diasagendados(holidaysPeriodsResponse.getData().getResponse().getNum_diasagendados());

        double holidayDaysTotal = holidaysPeriodsResponse.getData().getResponse().getNum_adicionales()
                + holidaysPeriodsResponse.getData().getResponse().getNum_decision()
                + holidaysPeriodsResponse.getData().getResponse().getNum_decisionanterior();

        datePickerDialog.setNum_total_vacaciones(holidayDaysTotal);

        //datePickerDialog.setNum_total_vacaciones(holidaysPeriodsResponse.getData().getResponse().getNum_totalvacaciones());

        double limitDay = holidaysPeriodsResponse.getData().getResponse().getNum_diasvacaciones();
        datePickerDialog.setLimite_dias(limitDay);
        datePickerDialog.setShowHalfDaysOption(holidaysPeriodsResponse.getData().getResponse().getClv_mediodia() == 1 ? true : false);
        datePickerDialog.setDes_mensaje(holidaysPeriodsResponse.getData().getResponse().getDes_mensaje());
        if (selectedVacationType != null) {
            // Solo se pueden seleccionar los días disponibles del tipo elegido.
            datePickerDialog.setNum_total_vacaciones(selectedVacationType.getDiasDisponibles());
            datePickerDialog.setLimite_dias(selectedVacationType.getDiasDisponibles());
        }
        Calendar dateMin = Calendar.getInstance();
        Calendar dateMax = Calendar.getInstance();
        /**Se permiten días anteriores por ser Gte**/
        dateMin.set(Calendar.MONTH,0);
        dateMin.set(Calendar.DAY_OF_MONTH,1);
        datePickerDialog.setMinDate(dateMin);
        //Setear el maximo de 18 meses para seleccionar periodos
        dateMax.add(Calendar.MONTH,18);
        // No se permiten fechas después de la fecha límite del tipo elegido (sin tipo: "año en curso").
        Calendar typeLimit = HolidayDateLimitUtils.getTypeLimitOrLatest(collaboratorVacationTypes,
                selectedVacationType != null ? selectedVacationType.getId() : HolidayDateLimitUtils.DEFAULT_ABSENCE_TYPE_ID);
        if (typeLimit != null && typeLimit.before(dateMin)) {
            showWarningDialog("", getString(R.string.error_holiday_collaborator_no_dates_available), false);
            return;
        }
        dateMax = HolidayDateLimitUtils.capMaxDate(dateMax, typeLimit);
        datePickerDialog.setMaxDate(dateMax);
        periods.clear();
        datePickerDialog.setInitDaysSelectedHolidays(periods);
        datePickerDialog.show(getActivity().getFragmentManager(),"DatePickerHolidayDialog");
    }

    DatePickerHolidayDialog.OnDateSetListener dateSetListenerStart = new DatePickerHolidayDialog.OnDateSetListener() {
        @Override
        public void onDateSet(DatePickerHolidayDialog view, int year, int month, int dayOfMonth) {
        }

        @Override
        public void onDatesSelectedHolidays(Map<String, List<DaySelectedHoliday>> periodsUpdate, double totalDays) {
            periods.clear();
            for (String key : periodsUpdate.keySet()){
                periods.put(key,periodsUpdate.get(key));
            }
            //Recalculamos los totales
            proccessPeriods(periodsUpdate);
            //setTotales(totalDays);
        }

        @Override
        public void onInvalidMaxSelectedDays(String msg) {
            showWarningDialog("",msg,false);
        }
    };

    private void proccessPeriods(Map<String, List<DaySelectedHoliday>> periodsUpdate){

        List<HolidayPeriod> holidayPeriodSchedule = new ArrayList<>();
        for (String key : periodsUpdate.keySet()){
            List<DaySelectedHoliday> daysInPeriod = periodsUpdate.get(key);
            String dateStart = String.format("%s-%s-%s",
                    String.valueOf(daysInPeriod.get(0).getYear()),
                    String.valueOf(daysInPeriod.get(0).getMonth() > 9 ? daysInPeriod.get(0).getMonth() : "0"+ daysInPeriod.get(0).getMonth()),
                    String.valueOf(daysInPeriod.get(0).getDay() > 9 ? daysInPeriod.get(0).getDay() : "0"+ daysInPeriod.get(0).getDay()));

            int indexEndDate = 0;
            if(daysInPeriod.size() > 1){
                indexEndDate = daysInPeriod.size() - 1 ;
            }

            String dateEnd = String.format("%s-%s-%s",
                    String.valueOf(daysInPeriod.get(indexEndDate).getYear()),
                    String.valueOf(daysInPeriod.get(indexEndDate).getMonth() > 9 ? daysInPeriod.get(indexEndDate).getMonth() : "0"+ daysInPeriod.get(indexEndDate).getMonth()),
                    String.valueOf(daysInPeriod.get(indexEndDate).getDay() > 9 ? daysInPeriod.get(indexEndDate).getDay() : "0"+ daysInPeriod.get(indexEndDate).getDay()));

            String numDays = daysInPeriod.size() > 1 ? String.valueOf(daysInPeriod.size()) :
                    (daysInPeriod.size() == 1 && daysInPeriod.get(0).isHalfDay() ? "0.5" : String.valueOf(daysInPeriod.size()));

            holidayPeriodSchedule.add(new HolidayPeriod(key,numDays,dateStart,dateEnd));
        }

        openObservationsAuthorize(holidayPeriodSchedule);
    }

    @Override
    public void onLeftOptionObservationClick() {

    }

    @Override
    public void onRightOptionObservationClick(List<HolidayPeriod> holidayPeriodSchedule, String observations, DialogFragment dialogFragment) {
        sendRequestHolidays(holidayPeriodSchedule,observations);
        dialogFragment.dismiss();
    }

    private void sendRequestHolidays(List<HolidayPeriod> periodsSelected,String observations){
        String token = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_TOKEN);
        //El usuario en sesion es el Gte
        String numGte = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_NUM_COLABORADOR);
        HolidayRequestData holidayRequestData = new HolidayRequestData(SCHEDULE_GTE_HOLIDAY_REQUEST, 14,Integer.parseInt(this.colaboratorHoliday.getNum_empleado()));
        holidayRequestData.setNum_gerente(Integer.parseInt(numGte));
        holidayRequestData.setDes_observaciones(observations);
        holidayRequestData.setPersonId(this.colaboratorHoliday.getPersonId());
        holidayRequestData.setAssignmentId(this.colaboratorHoliday.getAssignmentId());
        holidayRequestData.setLegalEntityId(this.colaboratorHoliday.getLegalEntityId());
        List<HolidayPeriodData> periodsToSend = new ArrayList<>();

        for(HolidayPeriod period : periodsSelected){
            String fechaInicio = getDateFormatToHolidays(period.getFec_ini(),true);
            String fechaFin =  getDateFormatToHolidays(period.getFec_fin(),true);
            periodsToSend.add(new HolidayPeriodData(Double.parseDouble(period.getNum_dias()),fechaInicio,fechaFin));
        }

        holidayRequestData.setPeriodos(periodsToSend);
        if (selectedVacationType != null) {
            holidayRequestData.setAbsenceTypeId(selectedVacationType.getId());
        }
        // Los días disponibles cambian al agendar: la próxima vez se vuelven a consultar.
        collaboratorVacationTypes = null;
        holidayRequestData.setVacationDates(getVacationDatesToSchedule());

        coppelServicesPresenter.getHolidays(holidayRequestData,token);
    }

    private List<HolidayVacationDateData> getVacationDatesToSchedule() {
        List<HolidayVacationDateData> vacationDates = new ArrayList<>();
        for (List<DaySelectedHoliday> daysInPeriod : periods.values()) {
            for (DaySelectedHoliday day : daysInPeriod) {
                boolean halfDay = day.isHalfDay();
                vacationDates.add(new HolidayVacationDateData(
                        String.format("%04d-%02d-%02d", day.getYear(), day.getMonth() + 1, day.getDay()),
                        halfDay ? 0.5 : 1.0,
                        halfDay ? "v" : "c",
                        halfDay ? "Vespertino" : "Completo"
                ));
            }
        }
        return vacationDates;
    }


    private void openObservationsAuthorize(List<HolidayPeriod> holidayPeriodSchedule) {
        DialogFragmentAuthorizeHoliday authorizeHoliday = DialogFragmentAuthorizeHoliday.newInstance();
        authorizeHoliday.setOnButtonClickListener(this);
        authorizeHoliday.setTitle("Observaciones (Opcional)");
        authorizeHoliday.setDescription("Escribe el motivo por el cual agenda las vacaciones al colaborador");
        authorizeHoliday.setHint("Ingresa tus observaciones aquí");
        authorizeHoliday.setHolidayPeriodSchedule(holidayPeriodSchedule);
        authorizeHoliday.show(parent.getSupportFragmentManager(), DialogFragmentAuthorizeHoliday.TAG);
    }


    private void switchView(boolean showCalendar){
        if(showCalendar){
            layoutOptions.setVisibility(VISIBLE);
            iconCalendarTool.setImageResource(R.drawable.ic_icn_calendar);
            iconList.setImageResource(R.drawable.ic_calendar_list_disable);
            layoutCalendar.setVisibility(VISIBLE);
            layoutList.setVisibility(GONE);
        }else {
            layoutOptions.setVisibility(GONE);
            iconCalendarTool.setImageResource(R.drawable.ic_icn_calendar_disable);
            iconList.setImageResource(R.drawable.ic_calendar_list);
            layoutCalendar.setVisibility(GONE);
            layoutList.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void showResponse(ServicesResponse response) {
        switch (response.getType()) {

            case ServicesRequestType.HOLIDAYS:
                if (response.getResponse() instanceof HolidayVacationTypesResponse) {
                    onDateLimitsLoaded((HolidayVacationTypesResponse) response.getResponse());
                    break;
                }
                if(response.getResponse() instanceof HolidaysPeriodsResponse) {
                    holidaysPeriodsResponse = (HolidaysPeriodsResponse)response.getResponse();
                    List<HolidayPeriod> preparedPeriods = preparePeriodsForDisplay(holidaysPeriodsResponse);
                    holidaysPeriodsResponse.getData().getResponse().setPeriodos(new ArrayList<>(preparedPeriods));
                    periods = new HashMap<>();
                    holidayPeriodList.clear();
                    for(HolidayPeriod period : preparedPeriods){
                        holidayPeriodList.add(period);
                    }
                    textSplice.setVisibility(GONE);
                    markerSplice.setVisibility(GONE);
                    for (HolidayPeriod period : preparedPeriods) {
                        if (period.getIdu_marca() == 1) {
                            textSplice.setVisibility(VISIBLE);
                            markerSplice.setVisibility(VISIBLE);
                            break;
                        }
                    }

                    if(holidayPeriodList.size() > 0){
                        setFirstDate(holidayPeriodList.get(0).getFec_ini());
                    }

                   /* if(!showCalendar){
                        holidayRequestRecyclerAdapter.notifyDataSetChanged();
                    }*/

                    headerView.setDetailData(this.colaboratorHoliday,holidaysPeriodsResponse);
                    setColaboratorMarkInCalendar(holidayPeriodList);

                    layoutContainer.setVisibility(VISIBLE);

                    holidayRequestRecyclerAdapter.notifyDataSetChanged();

                    switchView(showCalendar);


                    if(requestToList){
                        requestToList = false;
                        setMaxMonthCalendar(holidayPeriodList);

                    }

                } else if(response.getResponse() instanceof HolidaySchedulePeriodsResponse){
                    HolidaySchedulePeriodsResponse schedulePeriodsResponse = (HolidaySchedulePeriodsResponse) response.getResponse();
                    //  if(schedulePeriodsResponse.getData().getResponse().getClv_estado() == 1){
                    sendRequestSuccess = true;
                    showSuccessDialog(MSG_HOLIDAYS_OK,schedulePeriodsResponse.getData().getResponse().getDes_mensaje(),"");
                    // }
                }

                break;
        }
    }

    private List<HolidayPeriod> preparePeriodsForDisplay(HolidaysPeriodsResponse response) {
        List<HolidayPeriod> preparedPeriods = new ArrayList<>();
        if (response == null || response.getData() == null || response.getData().getResponse() == null
                || response.getData().getResponse().getPeriodos() == null) {
            return preparedPeriods;
        }

        for (HolidayPeriod period : response.getData().getResponse().getPeriodos()) {
            if (period == null) {
                continue;
            }

            HolidayPeriod periodCopy = copyHolidayPeriod(period);
            if (isNullOrEmpty(periodCopy.getNom_empleado())) {
                periodCopy.setNom_empleado(this.colaboratorHoliday.getNom_empleado());
            }
            if (isNullOrEmpty(periodCopy.getNum_empleado())) {
                periodCopy.setNum_empleado(this.colaboratorHoliday.getNum_empleado());
            }
            if (isNullOrEmpty(periodCopy.getFotoperfil())) {
                periodCopy.setFotoperfil(this.colaboratorHoliday.getFotoperfil());
            }
            if (isNullOrEmpty(periodCopy.getPersonId())) {
                periodCopy.setPersonId(this.colaboratorHoliday.getPersonId());
            }
            if (isNullOrEmpty(periodCopy.getAssignmentId())) {
                periodCopy.setAssignmentId(this.colaboratorHoliday.getAssignmentId());
            }
            if (isNullOrEmpty(periodCopy.getLegalEntityId())) {
                periodCopy.setLegalEntityId(this.colaboratorHoliday.getLegalEntityId());
            }
            periodCopy.setFec_ini(formatHolidayDateWithDay(periodCopy.getFec_ini()));
            periodCopy.setFec_fin(formatHolidayDateWithDay(periodCopy.getFec_fin()));
            preparedPeriods.add(periodCopy);
        }

        return preparedPeriods;
    }

    private HolidayPeriod copyHolidayPeriod(HolidayPeriod period) {
        HolidayPeriod copy = new HolidayPeriod();
        copy.setIdu_estatus(period.getIdu_estatus());
        copy.setNom_estatus(period.getNom_estatus());
        copy.setNom_estaus(period.getNom_estaus());
        copy.setColor(period.getColor());
        copy.setNum_dias(period.getNum_dias());
        copy.setFec_ini(period.getFec_ini());
        copy.setFec_fin(period.getFec_fin());
        copy.setIdu_marca(period.getIdu_marca());
        copy.setColor_marca(period.getColor_marca());
        copy.setVer_marca(period.getVer_marca());
        copy.setIdu_folio(period.getIdu_folio());
        copy.setColorletra(period.getColorletra());
        copy.setNum_empleado(period.getNum_empleado());
        copy.setNom_empleado(period.getNom_empleado());
        copy.setFotoperfil(period.getFotoperfil());
        copy.setPersonId(period.getPersonId());
        copy.setAssignmentId(period.getAssignmentId());
        copy.setLegalEntityId(period.getLegalEntityId());
        copy.setDes_comentario(period.getDes_comentario());
        copy.setSelected(period.isSelected());
        copy.setShowMarker(period.isShowMarker());
        copy.setIdPeriod(period.getIdPeriod());
        copy.setHalfDayDates(period.getHalfDayDates());
        copy.setAbsenceDates(period.getAbsenceDates());
        return copy;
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
            if (dateFormat.length != 3) {
                return date;
            }

            String formattedDate;
            if (dateFormat[0].trim().length() == 4) {
                formattedDate = String.format("%s-%s-%s", dateFormat[2], dateFormat[1], dateFormat[0]);
            } else {
                formattedDate = cleanDate;
            }

            return String.format("%s, %s", capitalizeText(getContext(), getDayNameFromDate(formattedDate)), formattedDate);
        } catch (Exception e) {
            return date;
        }
    }

    private boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }


    private void setMaxMonthCalendar(List<HolidayPeriod> periods){

        TreeSet<String> datesStartSorter = new TreeSet<>();
        TreeSet<String> datesEndSorter = new TreeSet<>();
        for(HolidayPeriod p : periods){
            String[] partsStart = getHolidayDateParts(p.getFec_ini());
            if (partsStart != null) {
                datesStartSorter.add(String.format("%s%s%s",partsStart[2],partsStart[1],partsStart[0]));
            }

            String[] partsEnd = getHolidayDateParts(p.getFec_fin());
            if (partsEnd != null) {
                datesEndSorter.add(String.format("%s%s%s",partsEnd[2],partsEnd[1],partsEnd[0]));
            }
        }

        if(!datesStartSorter.isEmpty()){
            String dMin = datesStartSorter.first();
            int yearMin = Integer.parseInt(dMin.substring(0,4));
            int monthMin = Integer.parseInt(dMin.substring(4,6));
            minDayToCalendar = new Day(yearMin,monthMin,30);
        }

        if(!datesEndSorter.isEmpty()){
            String d = datesEndSorter.last();
            int year = Integer.parseInt(d.substring(0,4));
            int month = Integer.parseInt(d.substring(4,6));
            maxDayToCalendar = new Day(year,month,30);
        }



        setVisibilityLasttMonth();

    }


    private void setFirstDate(String date){
        /*
        String[] datePart = date.split(",")[1].split("-");
        this.num_mes = Integer.parseInt(datePart[1]);
        this.num_anio = Integer.parseInt(datePart[2]);
        */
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
        if(sendRequestSuccess){
            getPeriodsColaborators(this.colaboratorHoliday.getNum_empleado(),0,this.num_mes,this.num_anio);
        }

        dialogFragmentGetDocument.close();
    }


    @Override
    public void showError(ServicesError coppelServicesError) {
        if (loadingDateLimits) {
            loadingDateLimits = false;
            if (coppelServicesError.getType() == ServicesRequestType.HOLIDAYS) {
                // Sin fechas límite se abre el calendario igual; la API valida las fechas al guardar.
                selectedVacationType = null;
                openCalendar();
                return;
            }
        }
        if(coppelServicesError.getMessage() != null ){
            switch (coppelServicesError.getType()) {
                case ServicesRequestType.HOLIDAYS:
                    showWarningDialog("",coppelServicesError.getMessage(),true);
                    break;
                case ServicesRequestType.INVALID_TOKEN:
                    EXPIRED_SESSION = true;
                    showWarningDialog("",getString(R.string.expired_session),true);
                    break;
            }

        }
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


          @Override
          public void onRequestSelectedClick(HolidayPeriod holidayPeriod) {
              ColaboratorHoliday colaboratorHoliday = new ColaboratorHoliday(holidayPeriod.getNom_empleado(),
                      holidayPeriod.getFotoperfil(),
                      holidayPeriod.getNum_empleado(),
                      holidayPeriod.getPersonId(),
                      holidayPeriod.getAssignmentId(),
                      holidayPeriod.getLegalEntityId());

              CalendarProposedData calendarProposedData = new CalendarProposedData(holidaysPeriodsResponse,holidayPeriod);
                calendarProposedData.setColaborator(colaboratorHoliday);
              calendarProposedData.setListDaySelected( this.dayListSelected);

              calendarProposedData.setNum_mes(this.num_mes);
              calendarProposedData.setNum_anio(this.num_anio);

              ((VacacionesActivity)getActivity()).onEvent(BUNDLE_OPTION_HOLIDAY_CALENDAR_PERIODS,calendarProposedData);
          }


          private void showWarningDialog(String title,String message,boolean finish) {

            this.finishModule = finish;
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
            if (this.finishModule) {
                this.finishModule = false;
                getActivity().onBackPressed();
            }
        }
    }



    /**Setear los dias en el calednario***/
    private void setColaboratorMarkInCalendar(List<HolidayPeriod> periods){

        HashMap<String,Day> daysInCalendar = new HashMap<>();
        List<Day>  listDaySelected = new ArrayList<>();
        for(HolidayPeriod period : periods){
            setSelectedDays(period,daysInCalendar);
        }
        //Llenamos la lista con los dias con y sin empalmes
        for(String dateAsString : daysInCalendar.keySet()){
            daysInCalendar.get(dateAsString).setHasSplice( -1);
            listDaySelected.add(daysInCalendar.get(dateAsString));
        }

        try {
            //
            for (HolidayPeriod period : periods) {
                //Aqui obtenemos el mes y el año
                Day dayStart = getDayStartPeriod(period.getFec_ini(),true);
                for (MarkHoliday markHoliday : period.getVer_marca()) {
                    for (String dayAsString : markHoliday.getRango_dias()) {
                        Day daySplice = new Day(dayStart.getYear(), dayStart.getMonth(), Integer.parseInt(dayAsString));
                        daySplice.setHasSplice(1);
                        if (!existDayInCalendar(listDaySelected, daySplice)) {
                            listDaySelected.add(daySplice);
                        }else {
                            changeDayInCalendar(listDaySelected, daySplice);
                        }
                    }
                }
            }
        }catch (Exception e) {
            //e.printStackTrace();
        }

        Calendar  calendar = Calendar.getInstance();
        calendar.set(this.num_anio,this.num_mes-1,1);

        CalendarAdapter adapter = new CalendarAdapter(getActivity(), calendar);
        collapsibleCalendar.setAdapter(adapter);

        collapsibleCalendar.select(listDaySelected);


        monthName.setText(collapsibleCalendar.getMonthCurrentTitle());
    }


    private boolean existDayInCalendar(List<Day>  listDaySelected,Day dayToCheck){
        for(Day day : listDaySelected){
            if(day.equals(dayToCheck))
                return true;
        }
        return false;
    }
    private void changeDayInCalendar(List<Day>  listDaySelected,Day dayToCheck){
        for(Day day : listDaySelected){
            if(day.equals(dayToCheck)){
                day.setHasSplice(1);
            }
        }
    }

    private Day getDayStartPeriod(String date, boolean adjustMonth){
        String[] datePart = getHolidayDateParts(date);
        if (datePart == null) {
            return new Day(Calendar.getInstance().get(Calendar.YEAR), Calendar.getInstance().get(Calendar.MONTH), Calendar.getInstance().get(Calendar.DAY_OF_MONTH));
        }
        return new Day(Integer.parseInt(datePart[2]),!adjustMonth ? Integer.parseInt(datePart[1]) : Integer.parseInt(datePart[1]) - 1,Integer.parseInt(datePart[0].trim()));
    }

    private Integer[] getDayPeriodStart(HolidayPeriod period){
        String [] dateParts = getHolidayDateParts(period.getFec_ini());
        if (dateParts == null) {
            Calendar now = Calendar.getInstance();
            return new Integer[]{now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1};
        }
        int year = Integer.parseInt(dateParts[2]);
        int month = Integer.parseInt(dateParts[1]);
        return new Integer[]{year,month};

    }

    private void setSelectedDays(HolidayPeriod period,HashMap<String,Day> daysInCalendar){

        String[] dateParts = null;
        int year;
        int month;
        int day;
        dateParts = getHolidayDateParts(period.getFec_ini());
        if (dateParts == null) {
            return;
        }
        year = Integer.parseInt(dateParts[2]);
        month = Integer.parseInt(dateParts[1])-1;
        day = Integer.parseInt(dateParts[0]);
        Calendar calendar_Ini = Calendar.getInstance();
        calendar_Ini.set(year,month,day);
        //Obtenemos la fecha final
        dateParts = getHolidayDateParts(period.getFec_fin());
        if (dateParts == null) {
            return;
        }
        year = Integer.parseInt(dateParts[2]);
        month = Integer.parseInt(dateParts[1])-1;
        day = Integer.parseInt(dateParts[0]);
        Calendar calendar_Fin = Calendar.getInstance();
        calendar_Fin.set(year,month,day);
        boolean singleDayPeriod = HolidayHalfDayUtils.isSameDay(calendar_Ini, calendar_Fin);
        Calendar  calendar = Calendar.getInstance();
        // Se comparan solo fechas: con la hora actual el ultimo dia quedaba "despues" de la fecha fin
        // y no se pintaba (ej. 28 al 31 pintaba hasta el 30).
        calendar.set(calendar_Ini.get(Calendar.YEAR),calendar_Ini.get(Calendar.MONTH),calendar_Ini.get(Calendar.DAY_OF_MONTH), 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        calendar_Fin.set(calendar_Fin.get(Calendar.YEAR),calendar_Fin.get(Calendar.MONTH),calendar_Fin.get(Calendar.DAY_OF_MONTH), 0, 0, 0);
        calendar_Fin.set(Calendar.MILLISECOND, 0);
        CalendarAdapter adapter = new CalendarAdapter(getActivity(), calendar);
        collapsibleCalendar.setAdapter(adapter);
        do{
            // Un periodo reagendado puede tener huecos (ej. 13 y 18): solo se pintan sus dias reales.
            if (!HolidayHalfDayUtils.isAbsenceDay(period, calendar)) {
                calendar.add(Calendar.DATE,1);
                continue;
            }
            String dateAsString = String.format("%s%s%s",String.valueOf(calendar.get(Calendar.YEAR)),
                    String.valueOf(calendar.get(Calendar.MONTH) > 0 ? calendar.get(Calendar.MONTH) : "0"+calendar.get(Calendar.MONTH)),  String.valueOf(calendar.get(Calendar.DAY_OF_MONTH)));
            //Si ya esta en el map, lo marcamos como con empalme
            if(daysInCalendar.containsKey(dateAsString)){
                daysInCalendar.get(dateAsString).setHasSplice(period.getIdu_marca() == 1 ? period.getIdu_marca() : -1 );
                daysInCalendar.get(dateAsString).setHalfDay(daysInCalendar.get(dateAsString).isHalfDay()
                        && HolidayHalfDayUtils.isHalfDay(period, calendar, singleDayPeriod));
            }else {
                Day dayToAdd = new Day(calendar.get(Calendar.YEAR),calendar.get(Calendar.MONTH),calendar.get(Calendar.DAY_OF_MONTH),
                        period.getIdu_marca() == 1 ? period.getIdu_marca() : -1 );
                dayToAdd.setHalfDay(HolidayHalfDayUtils.isHalfDay(period, calendar, singleDayPeriod));
                daysInCalendar.put(dateAsString,dayToAdd);
            }
            calendar.add(Calendar.DATE,1);
        }while (!calendar.after(calendar_Fin));

    }

    private String[] getHolidayDateParts(String date) {
        if (date == null || date.trim().isEmpty()) {
            return null;
        }

        String normalizedDate = date.trim();
        if (normalizedDate.contains(",")) {
            String[] commaParts = normalizedDate.split(",");
            normalizedDate = commaParts.length > 1 ? commaParts[1].trim() : normalizedDate;
        }
        if (normalizedDate.contains("T")) {
            normalizedDate = normalizedDate.split("T")[0].trim();
        }

        String[] dateParts = normalizedDate.split("-");
        if (dateParts.length != 3) {
            return null;
        }

        if (dateParts[0].trim().length() == 4) {
            return new String[]{dateParts[2].trim(), dateParts[1].trim(), dateParts[0].trim()};
        }

        return new String[]{dateParts[0].trim(), dateParts[1].trim(), dateParts[2].trim()};
    }

}
