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

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Paint.Align;
import android.graphics.Paint.Style;
import android.os.Build;
import android.text.format.DateFormat;
import android.util.AttributeSet;

import androidx.core.content.ContextCompat;

import com.coppel.rhconecta.dev.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Extensión de {@link com.wdullaer.materialdatepicker.date.MonthView} para el flujo de vacaciones.
 *
 * Hereda toda la lógica de dibujo y navegación de la clase base.
 * Solo sobreescribe:
 *   1. Constructor: ajusta colores y paint adicional (mSelectedHalfCirclePaint).
 *   2. onAfterDayClick(): llama a mController.setIsTappedSelected(true).
 *   3. onAfterDrawMonthNums(): llama a mController.validateSelection().
 *   4. getMonthAndYearString(): capitaliza el nombre del mes.
 *   5. drawMonthDayLabels(): dibuja etiquetas en mayúsculas.
 *   6. setMonthParams(boolean, int, int, int, int): sobrecarga con flag isFirsTime.
 */
public abstract class MonthView extends com.wdullaer.materialdatepicker.date.MonthView {

    /** Paint adicional para días de medio día (half-day). */
    protected Paint mSelectedHalfCirclePaint;

    /** Controller con capacidades holiday (validateSelection, setIsTappedSelected, etc.). */
    protected DatePickerController mHolidayController;

    public MonthView(Context context) {
        this(context, null, null, false);
    }

    public MonthView(Context context, AttributeSet attr, DatePickerController controller, boolean enableThemeHoliday) {
        super(context, attr, controller, enableThemeHoliday);
        mHolidayController = controller;

        // Ajustar colores específicos del tema holiday
        mHighlightedDayTextColor = ContextCompat.getColor(context, R.color.mdtp_accent_color_dark);
        mTodayNumberColor = ContextCompat.getColor(context, R.color.main_color_blue);

        if (enableThemeHoliday) {
            mDayTextColor = ContextCompat.getColor(context, R.color.holidayPickerText);
            mTodayNumberColor = ContextCompat.getColor(context, R.color.primaryBubble);
        }

        // Titulo del mes ("diciembre de 2026"): la base usa textBlack, que en modo oscuro es blanco,
        // y el fondo del selector es blanco en ambos modos -> el mes no se veia. Mismo color que los dias.
        mMonthTitlePaint.setColor(ContextCompat.getColor(context, R.color.holidayPickerText));

        // Ajustar tamaño de texto de etiquetas de días
        mMonthDayLabelPaint.setTextSize(enableThemeHoliday ? 28 : MONTH_DAY_LABEL_TEXT_SIZE);
        mMonthDayLabelPaint.setColor(enableThemeHoliday
                ? ContextCompat.getColor(context, R.color.holidayPickerText)
                : ContextCompat.getColor(context, R.color.mdtp_date_picker_text_disabled));

        // Ajustar color del círculo de selección
        mSelectedCirclePaint.setColor(mTodayNumberColor);

        // Paint adicional para medio día (stroke circle)
        mSelectedHalfCirclePaint = new Paint();
        mSelectedHalfCirclePaint.setFakeBoldText(true);
        mSelectedHalfCirclePaint.setAntiAlias(true);
        mSelectedHalfCirclePaint.setStrokeWidth(2);
        mSelectedHalfCirclePaint.setColor(mTodayNumberColor);
        mSelectedHalfCirclePaint.setTextAlign(Align.CENTER);
        mSelectedHalfCirclePaint.setStyle(Style.STROKE);
    }

    /**
     * Sobrecarga con parámetro isFirsTime (ignorado en la base, disponible para subclases).
     */
    public void setMonthParams(boolean isFirsTime, int selectedDay, int year, int month, int weekStart) {
        setMonthParams(selectedDay, year, month, weekStart);
    }

    // ─── Hooks sobreescritos ───────────────────────────────────────────────────

    @Override
    protected void onAfterDayClick(int day) {
        mHolidayController.setIsTappedSelected(true);
    }

    @Override
    protected void onAfterDrawMonthNums(Canvas canvas) {
        mHolidayController.validateSelection();
    }

    @Override
    protected String getMonthAndYearString() {
        Locale locale = mController.getLocale();
        String pattern = "MMMM yyyy";

        if (Build.VERSION.SDK_INT < 18) {
            pattern = getContext().getResources().getString(R.string.mdtp_date_v1_monthyear);
        } else {
            pattern = DateFormat.getBestDateTimePattern(locale, pattern);
        }

        SimpleDateFormat fmt = new SimpleDateFormat(pattern, locale);
        fmt.setTimeZone(mController.getTimeZone());
        String raw = fmt.format(getCalendarForMonth().getTime());
        String[] parts = raw.split(" ");
        parts[0] = parts[0].substring(0, 1).toUpperCase(locale) + parts[0].substring(1).toLowerCase(locale);
        return String.format("%s %s", parts[0], (parts.length == 3) ? parts[2] : parts[1]);
    }

    @Override
    protected void drawMonthDayLabels(Canvas canvas) {
        int y = getMonthHeaderSize() - (MONTH_DAY_LABEL_TEXT_SIZE / 2);
        int dayWidthHalf = (mWidth - mEdgePadding * 2) / (mNumDays * 2);

        for (int i = 0; i < mNumDays; i++) {
            int x = (2 * i + 1) * dayWidthHalf + mEdgePadding;
            int calendarDay = (i + mWeekStart) % mNumDays;
            mDayLabelCalendar.set(Calendar.DAY_OF_WEEK, calendarDay);
            String weekString = getWeekDayLabel(mDayLabelCalendar).toUpperCase(Locale.US);
            canvas.drawText(weekString, x, y, mMonthDayLabelPaint);
        }
    }

    /**
     * Retorna un Calendar configurado con el mes/año actual de esta vista.
     * Necesario para getMonthAndYearString() sin acceso directo a mCalendar (private en base).
     */
    private Calendar getCalendarForMonth() {
        Calendar cal = Calendar.getInstance(mController.getTimeZone(), mController.getLocale());
        cal.set(Calendar.MONTH, mMonth);
        cal.set(Calendar.YEAR, mYear);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        return cal;
    }
}
