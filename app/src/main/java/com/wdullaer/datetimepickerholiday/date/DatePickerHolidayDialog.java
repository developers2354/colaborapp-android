/*
 * Copyright (C) 2013 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.wdullaer.datetimepickerholiday.date;

import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.app.Activity;
import android.app.Dialog;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.wdullaer.materialdatepicker.date.BaseDatePickerDialog;
import com.wdullaer.materialdatepicker.date.AccessibleDateAnimator;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Dialog allowing users to select one or more holiday dates.
 *
 * <p>Extends {@link BaseDatePickerDialog} which holds all shared state and logic.
 * This class only contains what is unique to the holiday picker: multi-day selection,
 * half-day support, the flip-card configuration panel, and the holiday-specific
 * callback.</p>
 */
public class DatePickerHolidayDialog extends BaseDatePickerDialog
        implements DatePickerController {

    // -------------------------------------------------------------------------
    // Holiday-exclusive fields
    // -------------------------------------------------------------------------
    private boolean isTappedSelected;
    private String titleButtonCalendar = null;
    private boolean isThemeHoliday = false;
    private boolean isEnabledCalendar = false;

    // Holiday day-count UI
    private TextView daysAvailable;
    private TextView daysSelected;
    private TextView daysSelectedConfig;
    TextView configDaysBtn;

    // Flip-card views
    private View mCardFrontLayout;
    private View mCardBackLayout;
    private AnimatorSet mSetRightOut;
    private AnimatorSet mSetLeftIn;
    private boolean mIsBackVisible = false;

    // RecyclerView for half-day configuration
    private RecyclerView recyclerViewConfig;

    // Selection data
    private List<DaySelectedHoliday> daySelectedHolidayList;
    private HashMap<String, DaySelectedHoliday> daysSelectedMap = new HashMap<>();
    Map<Long, DaySelectedHoliday> datesSorted;
    private DaysConfigRecyclerAdapter daysConfigRecyclerAdapter;

    // Configuration parameters
    private boolean showHalfDaysOption = false;
    private double num_total_vacaciones;
    private double num_diasagendados;
    private double limite_dias;
    private double currentDaysScheduled;
    private String des_mensaje;

    // Callback
    private OnDateSetListener mCallBack;

    // -------------------------------------------------------------------------
    // Callback interface
    // -------------------------------------------------------------------------

    /**
     * The callback used to indicate the user is done filling in the date(s).
     */
    public interface OnDateSetListener {

        /**
         * @param view        The view associated with this listener.
         * @param year        The year that was set.
         * @param monthOfYear The month that was set (0-11).
         * @param dayOfMonth  The day of the month that was set.
         */
        void onDateSet(DatePickerHolidayDialog view, int year, int monthOfYear, int dayOfMonth);

        void onDatesSelectedHolidays(Map<String, List<DaySelectedHoliday>> periods, double totalDays);

        void onInvalidMaxSelectedDays(String msg);
    }

    public DatePickerHolidayDialog() {
        // Empty constructor required for dialog fragment.
    }

    // =========================================================================
    // Factory methods
    // =========================================================================

    public static DatePickerHolidayDialog newInstance(OnDateSetListener callBack, int year, int monthOfYear, int dayOfMonth) {
        DatePickerHolidayDialog ret = new DatePickerHolidayDialog();
        ret.initialize(callBack, year, monthOfYear, dayOfMonth);
        return ret;
    }

    @SuppressWarnings("unused")
    public static DatePickerHolidayDialog newInstance(OnDateSetListener callback) {
        Calendar now = Calendar.getInstance();
        return DatePickerHolidayDialog.newInstance(callback, now);
    }

    @SuppressWarnings("unused")
    public static DatePickerHolidayDialog newInstance(OnDateSetListener callback, Calendar initialSelection) {
        DatePickerHolidayDialog ret = new DatePickerHolidayDialog();
        ret.initialize(callback, initialSelection);
        return ret;
    }

    // =========================================================================
    // Initialization (typed overloads that capture the callback)
    // =========================================================================

    public void initialize(OnDateSetListener callBack, Calendar initialSelection) {
        mCallBack = callBack;
        super.initialize(initialSelection);
        // Holiday dialog always uses VERSION_2
        mVersion = com.wdullaer.materialdatepicker.date.DatePickerDialog.Version.VERSION_2;
    }

    public void initialize(OnDateSetListener callBack, int year, int monthOfYear, int dayOfMonth) {
        mCallBack = callBack;
        super.initialize(year, monthOfYear, dayOfMonth);
        mVersion = com.wdullaer.materialdatepicker.date.DatePickerDialog.Version.VERSION_2;
    }

    // =========================================================================
    // BaseDatePickerDialog hook implementations
    // =========================================================================

    @Override
    protected int getLayoutResId() {
        return R.layout.dialog_holiday_calendar;
    }

    @Override
    protected void onViewInflated(View view, Activity activity) {
        // Holiday-specific counter views
        daysAvailable = view.findViewById(R.id.daysAvailable);
        daysSelectedConfig = view.findViewById(R.id.daysSelectedConfig);
        daysSelected = view.findViewById(R.id.daysSelected);

        // Flip-card views
        mCardFrontLayout = view.findViewById(R.id.card_front);
        mCardBackLayout = view.findViewById(R.id.card_back);

        // RecyclerView for half-day config
        recyclerViewConfig = view.findViewById(R.id.rcvFields);
        recyclerViewConfig.setHasFixedSize(true);
        recyclerViewConfig.setLayoutManager(new LinearLayoutManager(activity));
        daySelectedHolidayList = new ArrayList<>();
        daysConfigRecyclerAdapter = new DaysConfigRecyclerAdapter(activity, daySelectedHolidayList);
        daysConfigRecyclerAdapter.setTotalDaysTxt(daysSelectedConfig);
        recyclerViewConfig.setAdapter(daysConfigRecyclerAdapter);

        // Days-available label
        String totalVacacionesAsString = String.valueOf(num_total_vacaciones);
        if (num_total_vacaciones % 1 == 0) {
            totalVacacionesAsString = totalVacacionesAsString.substring(0, totalVacacionesAsString.indexOf("."));
            totalVacacionesAsString = String.valueOf(Integer.parseInt(totalVacacionesAsString));
        }
        daysAvailable.setText(String.format("%s %s", totalVacacionesAsString,
                num_total_vacaciones > 1 ? "días" : "día"));

        // Create pickers (holiday variant uses isThemeHoliday flag)
        mDayPickerView = new DayPickerGroup(activity, this, isThemeHoliday);
        mYearPickerView = new YearPickerView(activity, this);

        // Apply holiday theme styling to header
        if (isThemeHoliday) {
            LinearLayout containerHeader = view.findViewById(R.id.mdtp_day_picker_selected_date_layout);
            containerHeader.setBackgroundColor(ContextCompat.getColor(activity, R.color.primaryBubble));
            containerHeader.setPadding(30, 30, 30, 50);
            if (titleCustomCalendar != null) {
                titleCustomCalendar.setTextColor(ContextCompat.getColor(activity, R.color.textWhiteBubble));
                titleCustomCalendar.setPadding(0, 0, 0, 10);
            }
            daysAvailable.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
            daysAvailable.setText(String.format("%s %s", totalVacacionesAsString,
                    num_total_vacaciones > 1 ? "Días" : "Día"));
            daysAvailable.setTextSize(12f);
            daysSelected.setTextSize(12f);
            daysSelected.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
            TextView titleDaysAvailable = view.findViewById(R.id.titleDayAvailable);
            TextView titleDaysSelected = view.findViewById(R.id.titleDaysSelected);
            titleDaysAvailable.setTextSize(12f);
            titleDaysSelected.setTextSize(12f);
        }

        // Background (holiday dialog uses transparent)
        view.setBackgroundColor(ContextCompat.getColor(activity, R.color.transparent));

        // Wire animator
        mAnimator = view.findViewById(R.id.mdtp_animator_holiday);
        mAnimator.addView(mDayPickerView);
        mAnimator.addView(mYearPickerView);

        // Config button (flip to half-day panel)
        configDaysBtn = view.findViewById(R.id.configDays);
        if (titleButtonCalendar != null && !titleButtonCalendar.isEmpty()) {
            configDaysBtn.setText(titleButtonCalendar);
        }
        if (isThemeHoliday) {
            Button okButton = view.findViewById(R.id.mdtp_ok);
            Button cancelButton = view.findViewById(R.id.mdtp_cancel);
            okButton.setBackground(ContextCompat.getDrawable(activity, R.drawable.background_blue_rounded));
            cancelButton.setBackground(ContextCompat.getDrawable(activity, R.drawable.background_blue_rounded));
            cancelButton.setText(R.string.holiday_label_button_cancel);
            // configDaysBtn keeps its XML style (blue border + blue text) in all themes
        }

        // Hidden initially; shown dynamically once the user selects at least one day
        configDaysBtn.setVisibility(View.GONE);
        if (showHalfDaysOption) {
            configDaysBtn.setOnClickListener(new OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (daysSelectedMap != null && daysSelectedMap.size() > 0) {
                        setConfigData();
                        List<DaySelectedHoliday> daySelectedHolidaysSource = new ArrayList<>();
                        for (DaySelectedHoliday daySelectedHoliday : daySelectedHolidayList) {
                            daySelectedHolidaysSource.add(new DaySelectedHoliday(daySelectedHoliday));
                        }
                        daysConfigRecyclerAdapter.setDaySelectedHolidayListInitial(daySelectedHolidaysSource);
                        changeView();
                    }
                }
            });
        } else {
            configDaysBtn.setOnClickListener(null);
        }

        // Back-panel OK button
        Button okButtonBack = view.findViewById(R.id.mdtp_ok_back);
        okButtonBack.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                updateDaysSelection();
                changeView();
            }
        });

        // Back-panel Cancel button
        Button cancelButtonBack = view.findViewById(R.id.mdtp_cancel_back);
        cancelButtonBack.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                daysConfigRecyclerAdapter.setDaySelectedHolidaysOriginal();
                changeView();
            }
        });
        okButtonBack.setEnabled(showHalfDaysOption);
        cancelButtonBack.setEnabled(showHalfDaysOption);
    }

    @Override
    protected void onOkButtonClicked() {
        if (daysSelectedMap != null && daysSelectedMap.size() > 0) {
            setConfigData();
            notifyOnDatesHolidaysListener();
        }
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_iset_alert);
        return dialog;
    }

    // =========================================================================
    // Notification
    // =========================================================================

    @Override
    public void notifyOnDateListener() {
        if (mCallBack != null) {
            mCallBack.onDateSet(DatePickerHolidayDialog.this,
                    mCalendar.get(Calendar.YEAR),
                    mCalendar.get(Calendar.MONTH),
                    mCalendar.get(Calendar.DAY_OF_MONTH));
        }
    }

    public void notifyOnDatesHolidaysListener() {
        if (mCallBack != null && this.daysSelectedMap != null) {
            Map<String, List<DaySelectedHoliday>> periods = getPeriods(datesSorted);
            double totalDays = 0;
            for (String key : periods.keySet()) {
                List<DaySelectedHoliday> daysInPeriod = periods.get(key);
                for (DaySelectedHoliday day : daysInPeriod) {
                    totalDays += day.isHalfDay() ? 0.5 : 1;
                }
            }
            if (totalDays <= (limite_dias + currentDaysScheduled)) {
                mCallBack.onDatesSelectedHolidays(periods, totalDays);
                dismiss();
            } else {
                mCallBack.onInvalidMaxSelectedDays(getInvalidMaxDaysMessage());
            }
        }
    }

    /**
     * des_mensaje solo trae texto cuando el servicio manda un aviso (clv_mensaje = 1); en el caso
     * normal viene vacio y el dialogo quedaba solo con el titulo "Atencion". Se arma un mensaje por defecto.
     */
    private String getInvalidMaxDaysMessage() {
        if (des_mensaje != null && !des_mensaje.trim().isEmpty()) {
            return des_mensaje;
        }
        return getString(R.string.error_holiday_max_days);
    }

    // =========================================================================
    // DatePickerController (holiday-specific) implementation
    // =========================================================================

    @Override
    public void setIsTappedSelected(boolean isTappedSelected) {
        this.isTappedSelected = isTappedSelected;
    }

    @Override
    public boolean isTappedSelected() {
        return this.isTappedSelected;
    }

    @Override
    public void setDaysSelected(HashMap<String, DaySelectedHoliday> daysSelected) {
        this.daysSelectedMap = daysSelected;
    }

    @Override
    public HashMap<String, DaySelectedHoliday> getDaysSelected() {
        return this.daysSelectedMap;
    }

    @Override
    public void validateSelection() {
        String days = String.valueOf(getTotalDaysSelected());
        if (days.contains(".5")) {
            daysSelected.setText(String.format("%s %s",
                    days.equals("0.0") ? "0" : days,
                    isThemeHoliday ? "Días" : "días"));
            daysSelectedConfig.setText(String.format("%s %s",
                    days.equals("0.0") ? "0" : days,
                    isThemeHoliday ? "Días" : "días"));
        } else {
            daysSelected.setText(String.format("%s %s",
                    days.equals("0.0") ? "0" : days.replace(".0", "").trim(),
                    isThemeHoliday ? "Días" : "días"));
            daysSelectedConfig.setText(String.format("%s %s",
                    days.equals("0.0") ? "0" : days.replace(".0", "").trim(),
                    isThemeHoliday ? "Días" : "días"));
        }
        // Show "Configurar medios días" only when at least one day is selected
        if (showHalfDaysOption && configDaysBtn != null) {
            configDaysBtn.setVisibility(
                    daysSelectedMap != null && daysSelectedMap.size() > 0
                            ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public boolean isLimit() {
        return isEnabledCalendar;
    }

    @Override
    public void setInitDaysSelectedHolidays(Map<String, List<DaySelectedHoliday>> periodsDefault) {
        for (String key : periodsDefault.keySet()) {
            List<DaySelectedHoliday> daysInPeriod = periodsDefault.get(key);
            for (DaySelectedHoliday selectedHoliday : daysInPeriod) {
                this.daysSelectedMap.put(selectedHoliday.getId(), selectedHoliday);
            }
        }
    }

    // =========================================================================
    // Holiday-exclusive configuration setters
    // =========================================================================

    public void setThemeHolday(boolean enable) {
        isThemeHoliday = enable;
    }

    public void setCustomTitle(String title) {
        titleCustom = title;
    }

    public void setTextButtonCalendar(String text) {
        titleButtonCalendar = text;
    }

    public void setShowHalfDaysOption(boolean showHalfDaysOption) {
        this.showHalfDaysOption = showHalfDaysOption;
    }

    public void setNum_total_vacaciones(double num_total_vacaciones) {
        this.num_total_vacaciones = num_total_vacaciones;
    }

    public void setNum_diasagendados(double num_diasagendados) {
        this.num_diasagendados = num_diasagendados;
    }

    public double getLimite_dias() {
        return limite_dias;
    }

    public void setLimite_dias(double limite_dias) {
        this.limite_dias = limite_dias;
    }

    public String getDes_mensaje() {
        return des_mensaje;
    }

    public void setDes_mensaje(String des_mensaje) {
        this.des_mensaje = des_mensaje;
    }

    public void setCurrentDaysScheduled(double currentDaysScheduled) {
        this.currentDaysScheduled = currentDaysScheduled;
    }

    @SuppressWarnings("unused")
    public void setOnDateSetListener(OnDateSetListener listener) {
        mCallBack = listener;
    }

    @SuppressWarnings("unused")
    public OnDateSetListener getOnDateSetListener() {
        return mCallBack;
    }

    // =========================================================================
    // Internal helpers
    // =========================================================================

    private double getTotalDaysSelected() {
        double totalDays = 0.0;
        for (String key : this.daysSelectedMap.keySet()) {
            totalDays += !this.daysSelectedMap.get(key).isHalfDay() ? 1 : 0.5;
        }
        return totalDays;
    }

    private void setConfigData() {
        daySelectedHolidayList.clear();
        datesSorted = getOrderDates(daysSelectedMap);
        for (Long key : datesSorted.keySet()) {
            daySelectedHolidayList.add(daysSelectedMap.get(String.valueOf(key)));
        }
        daysConfigRecyclerAdapter.notifyDataSetChanged();
    }

    private void updateDaysSelection() {
        this.daysSelectedMap.clear();
        List<DaySelectedHoliday> daysUpdate = daysConfigRecyclerAdapter.getDaySelectedHolidays();
        for (DaySelectedHoliday day : daysUpdate) {
            daysSelectedMap.put(day.getId(), day);
        }
    }

    // =========================================================================
    // Flip-card animation
    // =========================================================================

    private void changeView() {
        loadAnimations();
        changeCameraDistance();
        flipCard();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!mIsBackVisible) {
                    mCardFrontLayout.setVisibility(View.VISIBLE);
                    mCardBackLayout.setVisibility(View.GONE);
                } else {
                    mCardFrontLayout.setVisibility(View.GONE);
                    mCardBackLayout.setVisibility(View.VISIBLE);
                }
            }
        }, 1800);
    }

    private void changeCameraDistance() {
        int distance = 4000;
        float scale = getResources().getDisplayMetrics().density * distance;
        mCardFrontLayout.setCameraDistance(scale);
        mCardBackLayout.setCameraDistance(scale);
    }

    private void loadAnimations() {
        mSetRightOut = (AnimatorSet) AnimatorInflater.loadAnimator(getActivity(), R.animator.out_animation);
        mSetLeftIn = (AnimatorSet) AnimatorInflater.loadAnimator(getActivity(), R.animator.in_animation);
    }

    public void flipCard() {
        if (!mIsBackVisible) {
            mSetRightOut.setTarget(mCardFrontLayout);
            mSetLeftIn.setTarget(mCardBackLayout);
            mSetRightOut.start();
            mSetLeftIn.start();
            mIsBackVisible = true;
        } else {
            mSetRightOut.setTarget(mCardBackLayout);
            mSetLeftIn.setTarget(mCardFrontLayout);
            mSetRightOut.start();
            mSetLeftIn.start();
            mIsBackVisible = false;
        }
    }

    // =========================================================================
    // Period / date-sorting logic
    // =========================================================================

    private Map<Long, DaySelectedHoliday> getOrderDates(HashMap<String, DaySelectedHoliday> datesSource) {
        HashMap<Long, DaySelectedHoliday> datesSorter = new HashMap<>();
        List<Long> listDates = new ArrayList<>();
        for (String key : datesSource.keySet()) {
            listDates.add(Long.parseLong(key));
        }
        Collections.sort(listDates, Collections.reverseOrder());
        Collections.reverse(listDates);
        for (Long date : listDates) {
            datesSorter.put(date, datesSource.get(String.valueOf(date)));
        }
        return new TreeMap<>(datesSorter);
    }

    public Map<String, List<DaySelectedHoliday>> getPeriods(Map<Long, DaySelectedHoliday> selectionSorted) {
        Map<String, List<DaySelectedHoliday>> mapPeriods = new TreeMap<>();
        List<Long> halfDays = new ArrayList<>();

        // Separate half-days into their own single-day periods
        for (Long key : selectionSorted.keySet()) {
            if (selectionSorted.get(key).isHalfDay()) {
                List<DaySelectedHoliday> daysInPeriod = new ArrayList<>();
                daysInPeriod.add(selectionSorted.get(key));
                mapPeriods.put(String.valueOf(key), daysInPeriod);
                halfDays.add(key);
            }
        }
        for (Long key : halfDays) {
            selectionSorted.remove(key);
        }

        if (selectionSorted.size() > 0) {
            checkConsecutiveDays(selectionSorted, mapPeriods);
        }
        return mapPeriods;
    }

    private void checkConsecutiveDays(Map<Long, DaySelectedHoliday> selectionSortedFilter,
                                      Map<String, List<DaySelectedHoliday>> periods) {
        List<Long> daysToCheck = new ArrayList<>();
        HashMap<Long, Calendar> calendarDatesMapAll = getCalendarDates(selectionSortedFilter);
        HashMap<Long, Calendar> calendarDatesCurrent = new HashMap<>();
        List<String> calendarCurrent = new ArrayList<>();

        do {
            daysToCheck.clear();
            calendarDatesCurrent.clear();
            calendarCurrent.clear();
            for (Long key : selectionSortedFilter.keySet()) {
                calendarDatesCurrent.put(key, calendarDatesMapAll.get(key));
                calendarCurrent.add(getDateAsString(calendarDatesMapAll.get(key)));
                daysToCheck.add(key);
            }

            if (daysToCheck.size() > 1) {
                Calendar starDay = calendarDatesMapAll.get(daysToCheck.get(0));
                List<DaySelectedHoliday> daysInPeriod = new ArrayList<>();
                daysInPeriod.add(selectionSortedFilter.get(daysToCheck.get(0)));
                selectionSortedFilter.remove(daysToCheck.get(0));
                String keyPeriod = String.valueOf(daysToCheck.get(0));
                periods.put(keyPeriod, daysInPeriod);
                Calendar nextDay = Calendar.getInstance();

                for (int index = 1; index < daysToCheck.size(); index++) {
                    nextDay.set(starDay.get(Calendar.YEAR), starDay.get(Calendar.MONTH),
                            starDay.get(Calendar.DAY_OF_MONTH));
                    nextDay.add(Calendar.DATE, index);
                    String nextKey = getDateAsString(nextDay);
                    if (!calendarCurrent.contains(nextKey)) {
                        break;
                    } else {
                        long keyDateNextDay = Long.parseLong(getDateAsString(nextDay));
                        periods.get(keyPeriod).add(selectionSortedFilter.get(keyDateNextDay));
                        selectionSortedFilter.remove(keyDateNextDay);
                    }
                }
            } else {
                List<DaySelectedHoliday> daysInPeriod = new ArrayList<>();
                daysInPeriod.add(selectionSortedFilter.get(daysToCheck.get(0)));
                selectionSortedFilter.remove(daysToCheck.get(0));
                String keyPeriod = String.valueOf(daysToCheck.get(0));
                periods.put(keyPeriod, daysInPeriod);
            }
        } while (selectionSortedFilter.size() > 0);
    }

    private String getDateAsString(Calendar calendar) {
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int month = calendar.get(Calendar.MONTH);
        int year = calendar.get(Calendar.YEAR);
        return String.format("%s%s%s", year,
                month < 10 ? "0" + month : month,
                day < 10 ? "0" + day : day);
    }

    private HashMap<Long, Calendar> getCalendarDates(Map<Long, DaySelectedHoliday> selectionSortedFilter) {
        HashMap<Long, Calendar> listCalendarAll = new HashMap<>();
        for (Long key : selectionSortedFilter.keySet()) {
            DaySelectedHoliday daySelected = selectionSortedFilter.get(key);
            Calendar dayCalendar = Calendar.getInstance();
            dayCalendar.set(daySelected.getYear(), daySelected.getMonth(), daySelected.getDay());
            listCalendarAll.put(key, dayCalendar);
        }
        return listCalendarAll;
    }
}
