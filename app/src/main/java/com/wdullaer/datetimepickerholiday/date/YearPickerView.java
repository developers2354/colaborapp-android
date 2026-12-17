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

/**
 * Re-exportación de {@link com.wdullaer.materialdatepicker.date.YearPickerView}
 * para el paquete holiday.
 *
 * <p>Dado que {@link DatePickerController} extiende
 * {@link com.wdullaer.materialdatepicker.date.DatePickerController}, el controller
 * de este paquete es directamente compatible con el constructor de la clase base,
 * por lo que no se necesita ninguna lógica adicional aquí.</p>
 */
public class YearPickerView extends com.wdullaer.materialdatepicker.date.YearPickerView {

    public YearPickerView(Context context, DatePickerController controller) {
        // DatePickerController holiday extiende DatePickerController base,
        // por lo que es directamente compatible con el constructor del padre.
        super(context, controller);
    }
}
