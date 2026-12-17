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
// REFACTORIZACIÓN: ahora hereda de materialdatepicker.MonthAdapter.
// Diferencias funcionales respecto a la clase base:
//   1. setSelectedDay(day, isTapped) — firma extendida con flag isTapped.
//   2. createMonthView() pasa el flag enableThemeHoliday al MonthView.
// ─────────────────────────────────────────────────────────────────────────────

import android.content.Context;

import com.wdullaer.materialdatepicker.date.MonthAdapter.CalendarDay;

/**
 * Extensión de {@link com.wdullaer.materialdatepicker.date.MonthAdapter} para el flujo de vacaciones.
 * Hereda toda la lógica de RecyclerView.Adapter de la clase base.
 * Solo sobreescribe createMonthView() para pasar enableThemeHoliday.
 */
public abstract class MonthAdapter extends com.wdullaer.materialdatepicker.date.MonthAdapter {

    public MonthAdapter(DatePickerController controller, boolean enableThemeHoliday) {
        super(controller, enableThemeHoliday);
    }

    /**
     * Versión extendida de setSelectedDay que acepta un flag isTapped.
     * Delega a la implementación base (que llama notifyDataSetChanged).
     */
    public void setSelectedDay(CalendarDay day, boolean isTapped) {
        setSelectedDay(day);
    }

    @Override
    public abstract com.wdullaer.datetimepickerholiday.date.MonthView createMonthView(
            Context context, boolean enableThemeHoliday);
}
