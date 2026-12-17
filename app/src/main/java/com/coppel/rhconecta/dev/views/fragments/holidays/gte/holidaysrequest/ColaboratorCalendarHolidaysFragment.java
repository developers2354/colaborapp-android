package com.coppel.rhconecta.dev.views.fragments.holidays.gte.holidaysrequest;


import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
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
import com.coppel.rhconecta.dev.business.models.HolidayRequestData;
import com.coppel.rhconecta.dev.business.models.HolidaysPeriodsResponse;
import com.coppel.rhconecta.dev.business.models.SpliceSelectedVO;
import com.coppel.rhconecta.dev.business.presenters.CoppelServicesPresenter;
import com.coppel.rhconecta.dev.business.utils.ServicesError;
import com.coppel.rhconecta.dev.business.utils.ServicesRequestType;
import com.coppel.rhconecta.dev.business.utils.ServicesResponse;
import com.coppel.rhconecta.dev.databinding.FragmentVacacionesCalendarioColaboradorBinding;
import com.coppel.rhconecta.dev.views.activities.VacacionesActivity;
import com.coppel.rhconecta.dev.views.adapters.HolidayRequestColaboratorsRecyclerAdapter;
import com.coppel.rhconecta.dev.views.customviews.HeaderHolidaysColaboratorGte;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentLoader;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentWarning;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.coppel.rhconecta.dev.views.calendar.collapsible.data.CalendarAdapter;
import com.coppel.rhconecta.dev.views.calendar.collapsible.data.Day;
import com.coppel.rhconecta.dev.views.calendar.collapsible.widget.CollapsibleCalendar;

import com.coppel.rhconecta.dev.business.utils.HolidayHalfDayUtils;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;

//import butterknife.BindView;
//import butterknife.ButterKnife;
import com.coppel.rhconecta.dev.views.calendar.collapsible.widget.CommandSplice;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.GET_CALENDAR_DAYS_PROPOSED;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_TOKEN;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_OPTION_HOLIDAY_SPLICE_CALENDAR;
import static com.coppel.rhconecta.dev.views.utils.TextUtilities.capitalizeText;
import static com.coppel.rhconecta.dev.views.utils.TextUtilities.getDayNameFromDate;

/**
 * A simple {@link Fragment} subclass.
 */
public class ColaboratorCalendarHolidaysFragment extends Fragment implements  View.OnClickListener, IServicesContract.View, DialogFragmentWarning.OnOptionClick,HolidayRequestColaboratorsRecyclerAdapter.OnRequestSelectedClickListener {

    public static final String TAG = ColaboratorCalendarHolidaysFragment.class.getSimpleName();

    public static final String BUNDLE_OPTION_DATA_COLABORATOR = "BUNDLE_OPTION_DATA_COLABORATOR";
    public static final String BUNDLE_OPTION_DATA_PERIOD_HOLIDAYS = "BUNDLE_OPTION_DATA_PERIOD_HOLIDAYS";
    public static final String BUNDLE_OPTION_DATA_LABEL_SHOW = "BUNDLE_OPTION_DATA_LABEL_SHOW";
    public static final String BUNDLE_OPTION_DATA_HOLIDAYS_PERIODS_RESPONSE = "BUNDLE_OPTION_DATA_HOLIDAYS_PERIODS_RESPONSE";
    private AppCompatActivity parent;
    //@BindView(R.id.rcvSolicitudes)
    RecyclerView rcvSolicitudes;
    //@BindView(R.id.layoutContainer)
    RelativeLayout layoutContainer;
    //@BindView(R.id.layoutSplice)
    RelativeLayout layoutSplice;


    private DialogFragmentWarning dialogFragmentWarning;

    //@BindView(R.id.iconList)
    ImageView iconList;
    //@BindView(R.id.iconCalendar)
    ImageView iconCalendar;
    //@BindView(R.id.layoutList)
    LinearLayout layoutList;
    //@BindView(R.id.layoutCalendar)
    LinearLayout layoutCalendar;
    //@BindView(R.id.collapsibleCalendarView)
    CollapsibleCalendar collapsibleCalendar;
    //@BindView(R.id.headerHoliday)
    HeaderHolidaysColaboratorGte headerHoliday;
    //@BindView(R.id.monthName)
    TextView monthName;
    private boolean EXPIRED_SESSION;
    private IScheduleOptions IScheduleOptions;

    private ColaboratorHoliday colaboratorHoliday;
    private HolidaysPeriodsResponse holidaysPeriodsResponse;

    private DialogFragmentLoader dialogFragmentLoader;
    private CoppelServicesPresenter coppelServicesPresenter;
    private List<HolidayPeriod> holidayPeriodList;
    private HolidayRequestColaboratorsRecyclerAdapter holidayRequestRecyclerAdapter;
    private VacacionesActivity vacacionesActivity;
    private boolean showLayoutSplice;
    private List<Day>  listDaySelectedCurrent;
    private List<HolidayPeriod> periodos;

    private HolidayPeriod periodSelected;
    private String name = "";

    private long mLastClickTime = 0;

    private FragmentVacacionesCalendarioColaboradorBinding binding;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        IScheduleOptions = (VacacionesActivity)getActivity();
        vacacionesActivity = (VacacionesActivity)getActivity();
    }

    public static ColaboratorCalendarHolidaysFragment getInstance(CalendarProposedData data){
        ColaboratorCalendarHolidaysFragment fragment = new ColaboratorCalendarHolidaysFragment();
        Bundle args = new Bundle();
        args.putSerializable(BUNDLE_OPTION_DATA_COLABORATOR,data.getColaborator());
        args.putSerializable(BUNDLE_OPTION_DATA_PERIOD_HOLIDAYS,data.getPeriod());
        args.putBoolean(BUNDLE_OPTION_DATA_LABEL_SHOW,data.isShowLabel());
        args.putSerializable(BUNDLE_OPTION_DATA_HOLIDAYS_PERIODS_RESPONSE, data.getHolidaysPeriodsResponse());
        fragment.setArguments(args);
        return fragment;
    }


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.colaboratorHoliday = (ColaboratorHoliday) getArguments().getSerializable(BUNDLE_OPTION_DATA_COLABORATOR);
        this.periodSelected = (HolidayPeriod) getArguments().getSerializable(BUNDLE_OPTION_DATA_PERIOD_HOLIDAYS);
        this.holidaysPeriodsResponse = (HolidaysPeriodsResponse) getArguments().getSerializable(BUNDLE_OPTION_DATA_HOLIDAYS_PERIODS_RESPONSE);
        showLayoutSplice =  getArguments().getBoolean(BUNDLE_OPTION_DATA_LABEL_SHOW);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_vacaciones_calendario_colaborador, container, false);
        //ButterKnife.bind(this, view);
        //binding = FragmentVacacionesCalendarioColaboradorBinding.inflate(inflater, container, false);
        //View view = binding.getRoot();

        /*
        rcvSolicitudes = binding.rcvSolicitudes;
        layoutContainer = binding.layoutContainer;
        layoutSplice = binding.layoutSplice;
        iconList = binding.iconList;
        iconCalendar = binding.iconCalendar;
        layoutList = binding.layoutList;
        layoutCalendar = binding.layoutCalendar;
        collapsibleCalendar = binding.collapsibleCalendarView;
        headerHoliday = binding.headerHoliday;
        monthName = binding.monthName;
        */

        rcvSolicitudes = view.findViewById(R.id.rcvSolicitudes);
        layoutContainer = view.findViewById(R.id.layoutContainer);
        layoutSplice = view.findViewById(R.id.layoutSplice);
        iconList = view.findViewById(R.id.iconList);
        iconCalendar = view.findViewById(R.id.iconCalendar);
        layoutList = view.findViewById(R.id.layoutList);
        layoutCalendar = view.findViewById(R.id.layoutCalendar);
        collapsibleCalendar = view.findViewById(R.id.collapsibleCalendarView);
        headerHoliday = view.findViewById(R.id.headerHoliday);
        monthName = view.findViewById(R.id.monthName);

        setHasOptionsMenu(true);

        iconList.setOnClickListener(this);
        iconCalendar.setOnClickListener(this);
        iconList.setImageResource(R.drawable.ic_calendar_list);
        iconCalendar.setImageResource(R.drawable.ic_icn_calendar_disable);
        if(getActivity() instanceof VacacionesActivity){
            parent = (VacacionesActivity) getActivity();
            ( (VacacionesActivity) parent).setToolbarTitle(getString(R.string.title_holidays_colaborator_calendar));
        }
        //headerHoliday.setDetailData(configurationHolidaysData.getHolidaysPeriodsResponse());
        //btnRequest.setOnClickListener(this);
        coppelServicesPresenter = new CoppelServicesPresenter(this, parent);
        this.periodSelected.setNom_empleado(colaboratorHoliday.getNom_empleado());
        this.periodSelected.setFotoperfil(colaboratorHoliday.getFotoperfil());
//        headerView.setDetailData(this.periodSelected,true);
        rcvSolicitudes.setHasFixedSize(true);
        rcvSolicitudes.setLayoutManager(new LinearLayoutManager(getContext()));

        holidayPeriodList = new ArrayList<>();
        holidayRequestRecyclerAdapter = new HolidayRequestColaboratorsRecyclerAdapter(holidayPeriodList,IScheduleOptions);
        holidayRequestRecyclerAdapter.setEnableThemeHoliday(true);
        holidayRequestRecyclerAdapter.setOnRequestSelectedClickListener(this);
        rcvSolicitudes.setAdapter(holidayRequestRecyclerAdapter);
        //setValuesPeriods(configurationHolidaysData.getTotalDays());
        //Inicializar Calendario
        //To hide or show expand icon
        collapsibleCalendar.setExpandIconVisible(true);
        Calendar today=new GregorianCalendar();
        today.add(Calendar.DATE,1);
        collapsibleCalendar.expand(100);
        collapsibleCalendar.setVisibilityExpandIcon(View.INVISIBLE);
        collapsibleCalendar.setVisibilityBtnNext(View.INVISIBLE);
        collapsibleCalendar.setVisibilityBtnPrev(View.INVISIBLE);
        collapsibleCalendar.setExpandIconVisible(false);
        collapsibleCalendar.setNameDayGray(true);
        collapsibleCalendar.setMultipleDays(true);
        collapsibleCalendar.setEnable(true);
        collapsibleCalendar.setmSelectedItemBackgroundDrawableSingle(getResources().getDrawable(R.drawable.circle_green_solid_background));
        collapsibleCalendar.setmSelectedItemBackgroundDrawableSplice(getResources().getDrawable(R.drawable.circle_melon_solid_background));
        collapsibleCalendar.setTitleMonthVisible(false);
        monthName.setText(collapsibleCalendar.getMonthCurrentTitle());
        layoutSplice.setVisibility(showLayoutSplice ? VISIBLE: GONE);
        collapsibleCalendar.setSpliceActionEnable(true);
        collapsibleCalendar.setActionSplice(new CommandSplice() {
            @Override
            public void action(Day daySelected) {
                SpliceSelectedVO data = new SpliceSelectedVO( periodos,daySelected);
                data.setListDaySelectedCurrent(listDaySelectedCurrent);
                data.setShowDetail(true);
                data.setEnableAction(false);
                ((VacacionesActivity)getActivity()).onEvent(BUNDLE_OPTION_HOLIDAY_SPLICE_CALENDAR,data);
            }
        });
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getPeriodsColaborators();
    }

    private void getPeriodsColaborators(){
        String token = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_TOKEN);
        HolidayRequestData holidayRequestData = new HolidayRequestData(GET_CALENDAR_DAYS_PROPOSED, 11);
        holidayRequestData.setIdu_folio(this.periodSelected.getIdu_folio());
        holidayRequestData.setNum_empleado(parseEmployeeNumber(this.colaboratorHoliday.getNum_empleado()));
        holidayRequestData.setNom_empleado(this.colaboratorHoliday.getNom_empleado());
        holidayRequestData.setPersonId(getFirstNonEmpty(this.periodSelected.getPersonId(), this.colaboratorHoliday.getPersonId()));
        holidayRequestData.setAssignmentId(getFirstNonEmpty(this.periodSelected.getAssignmentId(), this.colaboratorHoliday.getAssignmentId()));
        holidayRequestData.setLegalEntityId(getFirstNonEmpty(this.periodSelected.getLegalEntityId(), this.colaboratorHoliday.getLegalEntityId()));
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
            switchView(false);

        } else if (view == iconCalendar) {
            switchView(true);

        }
    }


    private void switchView(boolean showCalendar){
        if(showCalendar){
            iconCalendar.setImageResource(R.drawable.ic_icn_calendar);
            iconList.setImageResource(R.drawable.ic_calendar_list_disable);
            layoutCalendar.setVisibility(VISIBLE);
            layoutList.setVisibility(GONE);
        }else {
            iconCalendar.setImageResource(R.drawable.ic_icn_calendar_disable);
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
                if(response.getResponse() instanceof HolidaysPeriodsResponse) {
                    HolidaysPeriodsResponse holidaysPeriodsResponse = mergeHeaderData((HolidaysPeriodsResponse)response.getResponse());
                    this.holidaysPeriodsResponse = holidaysPeriodsResponse;
                    headerHoliday.setDetailData(this.colaboratorHoliday,holidaysPeriodsResponse);
                    holidayPeriodList.clear();
                    periodos = enrichCombinedPeriods(getCombinedPeriods(holidaysPeriodsResponse));
                    for(HolidayPeriod period : periodos){
                        holidayPeriodList.add(copyHolidayPeriod(period));
                    }
                    setColaboratorMarkInCalendar(periodos);
                    formatedDatesList();

                    layoutContainer.setVisibility(VISIBLE);

                    monthName.setText(collapsibleCalendar.getMonthCurrentTitle());
                }

                break;
        }
    }

    private void formatedDatesList() {
        for(HolidayPeriod period : holidayRequestRecyclerAdapter.getAllItems()){
            period.setFec_ini(formatHolidayDateWithDay(period.getFec_ini()));
            period.setFec_fin(formatHolidayDateWithDay(period.getFec_fin()));
        }
        holidayRequestRecyclerAdapter.notifyDataSetChanged();
    }

    private HolidaysPeriodsResponse mergeHeaderData(HolidaysPeriodsResponse detailResponse) {
        if (detailResponse == null || detailResponse.getData() == null || detailResponse.getData().getResponse() == null) {
            return holidaysPeriodsResponse;
        }

        if (holidaysPeriodsResponse == null || holidaysPeriodsResponse.getData() == null || holidaysPeriodsResponse.getData().getResponse() == null) {
            return detailResponse;
        }

        HolidaysPeriodsResponse.Response currentHeader = holidaysPeriodsResponse.getData().getResponse();
        HolidaysPeriodsResponse.Response detailHeader = detailResponse.getData().getResponse();

        currentHeader.setPeriodos(detailHeader.getPeriodos());
        currentHeader.setDetalle(detailHeader.getDetalle());
        currentHeader.setEmpalmes(detailHeader.getEmpalmes());
        currentHeader.setClv_mensaje(detailHeader.getClv_mensaje());
        currentHeader.setDes_mensaje(detailHeader.getDes_mensaje());
        currentHeader.setNum_diasporautorizar(detailHeader.getNum_diasporautorizar());
        currentHeader.setNum_diasvacaciones(detailHeader.getNum_diasvacaciones());
        currentHeader.setNum_adicionales(detailHeader.getNum_adicionales());
        currentHeader.setNum_diasautorizados(detailHeader.getNum_diasautorizados());
        currentHeader.setNum_decision(detailHeader.getNum_decision());
        currentHeader.setNum_adicionalesagregadas(detailHeader.getNum_adicionalesagregadas());
        if (detailHeader.getDes_marca() != null) {
            currentHeader.setDes_marca(detailHeader.getDes_marca());
        }
        if (detailHeader.getDes_config() != null) {
            currentHeader.setDes_config(detailHeader.getDes_config());
        }
        if (detailHeader.getDes_nota() != null) {
            currentHeader.setDes_nota(detailHeader.getDes_nota());
        }

        return holidaysPeriodsResponse;
    }

    private List<HolidayPeriod> getDetailPeriods(HolidaysPeriodsResponse holidaysPeriodsResponse) {
        List<HolidayPeriod> periods = new ArrayList<>();
        if (holidaysPeriodsResponse == null || holidaysPeriodsResponse.getData() == null || holidaysPeriodsResponse.getData().getResponse() == null) {
            return periods;
        }

        if (holidaysPeriodsResponse.getData().getResponse().getDetalle() != null
                && !holidaysPeriodsResponse.getData().getResponse().getDetalle().isEmpty()) {
            for (HolidayPeriod period : holidaysPeriodsResponse.getData().getResponse().getDetalle()) {
                if (period != null) {
                    periods.add(period);
                }
            }
            return periods;
        }

        if (holidaysPeriodsResponse.getData().getResponse().getPeriodos() != null) {
            for (HolidayPeriod period : holidaysPeriodsResponse.getData().getResponse().getPeriodos()) {
                if (period != null) {
                    periods.add(period);
                }
            }
        }

        return periods;
    }

    private List<HolidayPeriod> getCombinedPeriods(HolidaysPeriodsResponse holidaysPeriodsResponse) {
        List<HolidayPeriod> periods = new ArrayList<>();
        if (holidaysPeriodsResponse == null || holidaysPeriodsResponse.getData() == null || holidaysPeriodsResponse.getData().getResponse() == null) {
            return periods;
        }

        if (holidaysPeriodsResponse.getData().getResponse().getDetalle() != null) {
            for (HolidayPeriod period : holidaysPeriodsResponse.getData().getResponse().getDetalle()) {
                if (period != null) {
                    periods.add(period);
                }
            }
        }

        if (holidaysPeriodsResponse.getData().getResponse().getEmpalmes() != null) {
            for (HolidayPeriod period : holidaysPeriodsResponse.getData().getResponse().getEmpalmes()) {
                if (period != null) {
                    periods.add(period);
                }
            }
        }

        if (!periods.isEmpty()) {
            return periods;
        }

        if (holidaysPeriodsResponse.getData().getResponse().getPeriodos() != null) {
            for (HolidayPeriod period : holidaysPeriodsResponse.getData().getResponse().getPeriodos()) {
                if (period != null) {
                    periods.add(period);
                }
            }
        }

        return periods;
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

            return String.format("%s, %s",capitalizeText(getContext(),getDayNameFromDate(formattedDate)),formattedDate);
        } catch (Exception e) {
            return date;
        }
    }

    private String getFirstNonEmpty(String firstValue, String secondValue) {
        if (firstValue != null && !firstValue.trim().isEmpty()) {
            return firstValue;
        }
        return secondValue;
    }

    private List<HolidayPeriod> enrichCombinedPeriods(List<HolidayPeriod> periods) {
        List<HolidayPeriod> enrichedPeriods = new ArrayList<>();
        for (HolidayPeriod period : periods) {
            HolidayPeriod item = copyHolidayPeriod(period);
            boolean isCurrentCollaborator = isCurrentCollaboratorPeriod(item);
            if (isNullOrEmpty(item.getNom_empleado())) {
                item.setNom_empleado(this.colaboratorHoliday.getNom_empleado());
            }
            if (isNullOrEmpty(item.getNum_empleado())) {
                item.setNum_empleado(this.colaboratorHoliday.getNum_empleado());
            }
            if (isCurrentCollaborator && isNullOrEmpty(item.getFotoperfil())) {
                item.setFotoperfil(this.colaboratorHoliday.getFotoperfil());
            }
            if (isCurrentCollaborator && isNullOrEmpty(item.getPersonId())) {
                item.setPersonId(this.colaboratorHoliday.getPersonId());
            }
            if (isCurrentCollaborator && isNullOrEmpty(item.getAssignmentId())) {
                item.setAssignmentId(this.colaboratorHoliday.getAssignmentId());
            }
            if (isCurrentCollaborator && isNullOrEmpty(item.getLegalEntityId())) {
                item.setLegalEntityId(this.colaboratorHoliday.getLegalEntityId());
            }
            enrichedPeriods.add(item);
        }
        return enrichedPeriods;
    }

    private boolean isCurrentCollaboratorPeriod(HolidayPeriod period) {
        if (!isNullOrEmpty(period.getPersonId()) && !isNullOrEmpty(this.colaboratorHoliday.getPersonId())) {
            return period.getPersonId().equals(this.colaboratorHoliday.getPersonId());
        }

        if (!isNullOrEmpty(period.getNum_empleado()) && !isNullOrEmpty(this.colaboratorHoliday.getNum_empleado())) {
            return period.getNum_empleado().equals(this.colaboratorHoliday.getNum_empleado());
        }

        return isNullOrEmpty(period.getNom_empleado());
    }

    private void applyCurrentCollaboratorData(HolidayPeriod period) {
        if (period == null) {
            return;
        }
        period.setNom_empleado(this.colaboratorHoliday.getNom_empleado());
        period.setFotoperfil(this.colaboratorHoliday.getFotoperfil());
        period.setNum_empleado(this.colaboratorHoliday.getNum_empleado());
        if (isNullOrEmpty(period.getPersonId())) {
            period.setPersonId(this.colaboratorHoliday.getPersonId());
        }
        if (isNullOrEmpty(period.getAssignmentId())) {
            period.setAssignmentId(this.colaboratorHoliday.getAssignmentId());
        }
        if (isNullOrEmpty(period.getLegalEntityId())) {
            period.setLegalEntityId(this.colaboratorHoliday.getLegalEntityId());
        }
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
        copy.setIdPeriod(period.getIdPeriod());
        copy.setShowMarker(period.isShowMarker());
        copy.setSelected(period.isSelected());
        copy.setHalfDayDates(period.getHalfDayDates());
        copy.setAbsenceDates(period.getAbsenceDates());
        return copy;
    }

    private int parseEmployeeNumber(String employeeNumber) {
        try {
            return employeeNumber != null && !employeeNumber.trim().isEmpty()
                    ? Integer.parseInt(employeeNumber.trim()) : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    private boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }


    @Override
    public void showError(ServicesError coppelServicesError) {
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
        dialogFragmentLoader = new DialogFragmentLoader();
        dialogFragmentLoader.show(parent.getSupportFragmentManager(), DialogFragmentLoader.TAG);
    }

    @Override
    public void hideProgress() {
        if(dialogFragmentLoader != null) dialogFragmentLoader.close();
    }

    @Override
    public void showLabelSplice(boolean enable) {
        if (enable){
            layoutSplice.setVisibility(VISIBLE);
            showLayoutSplice = enable;
        }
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
            getActivity().onBackPressed();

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
            listDaySelected.add(daysInCalendar.get(dateAsString));
        }
        listDaySelectedCurrent = listDaySelected;
        collapsibleCalendar.select(listDaySelected);
    }

    private void setSelectedDays(HolidayPeriod period,HashMap<String,Day> daysInCalendar){
        Calendar calendar_Ini = parseHolidayCalendarDate(period.getFec_ini());
        Calendar calendar_Fin = parseHolidayCalendarDate(period.getFec_fin());
        if (calendar_Ini == null || calendar_Fin == null) {
            return;
        }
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
                    String.valueOf(calendar.get(Calendar.MONTH)),  String.valueOf(calendar.get(Calendar.DAY_OF_MONTH)));
            //Si ya esta en el map, lo marcamos como con empalme
            if(daysInCalendar.containsKey(dateAsString)){
                daysInCalendar.get(dateAsString).setHasSplice(1);
                daysInCalendar.get(dateAsString).setHalfDay(daysInCalendar.get(dateAsString).isHalfDay()
                        && HolidayHalfDayUtils.isHalfDay(period, calendar, singleDayPeriod));
            }else {
                Day dayToAdd = new Day(calendar.get(Calendar.YEAR),calendar.get(Calendar.MONTH),calendar.get(Calendar.DAY_OF_MONTH), -1);
                dayToAdd.setHalfDay(HolidayHalfDayUtils.isHalfDay(period, calendar, singleDayPeriod));
                daysInCalendar.put(dateAsString,dayToAdd);
            }


            calendar.add(Calendar.DATE,1);

        }while (!calendar.after(calendar_Fin));




    }

    private Calendar parseHolidayCalendarDate(String date) {
        try {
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

            int year;
            int month;
            int day;
            if (dateParts[0].trim().length() == 4) {
                year = Integer.parseInt(dateParts[0].trim());
                month = Integer.parseInt(dateParts[1].trim()) - 1;
                day = Integer.parseInt(dateParts[2].trim());
            } else {
                day = Integer.parseInt(dateParts[0].trim());
                month = Integer.parseInt(dateParts[1].trim()) - 1;
                year = Integer.parseInt(dateParts[2].trim());
            }

            Calendar calendar = Calendar.getInstance();
            calendar.set(year, month, day, 0, 0, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            return calendar;
        } catch (Exception e) {
            return null;
        }
    }
}
