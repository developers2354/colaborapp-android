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

// ─────────────────────────────────────────────────────────────────────────────
// NOTA DE DUPLICIDAD REDUCIDA
// ─────────────────────────────────────────────────────────────────────────────
// Esta clase hereda de com.wdullaer.materialdatepicker.date.DayPickerView.
// Solo sobreescribe:
//   1. createMonthAdapter(): retorna MonthAdapter (holiday) con enableThemeHoliday.
//   2. refreshAdapter(): usa setSelectedDay(day, false) de MonthAdapter (holiday).
//
// CalendarDay ya NO está duplicado: usa materialdatepicker.MonthAdapter.CalendarDay.
// ─────────────────────────────────────────────────────────────────────────────

import android.content.Context;
import android.util.AttributeSet;

import com.wdullaer.materialdatepicker.date.MonthAdapter.CalendarDay;

/**
 * Extensión de {@link com.wdullaer.materialdatepicker.date.DayPickerView} para el flujo de vacaciones.
 * Sobreescribe solo createMonthAdapter() y refreshAdapter() para usar el MonthAdapter holiday.
 */
public abstract class DayPickerView extends com.wdullaer.materialdatepicker.date.DayPickerView {

    public DayPickerView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public DayPickerView(Context context, DatePickerController controller, boolean enableThemeHoliday) {
        super(context, controller, enableThemeHoliday);
    }

    /**
     * Sobreescribe refreshAdapter para usar la firma setSelectedDay(day, isTapped)
     * del MonthAdapter holiday.
     */
    @Override
    protected void refreshAdapter() {
        if (mAdapter == null) {
            mAdapter = createMonthAdapter(mController, enableTheme);
        } else {
            ((com.wdullaer.datetimepickerholiday.date.MonthAdapter) mAdapter).setSelectedDay(mSelectedDay, false);
            if (pageListener != null) pageListener.onPageChanged(getMostVisiblePosition());
        }
        setAdapter(mAdapter);
    }

    @Override
    public abstract com.wdullaer.materialdatepicker.date.MonthAdapter createMonthAdapter(
            com.wdullaer.materialdatepicker.date.DatePickerController controller,
            boolean enableThemeHoliday);
}
