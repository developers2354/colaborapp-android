/*
 * Copyright (C) 2017 Wouter Dullaert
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

import android.os.Parcel;

/**
 * Re-export de la clase base para evitar duplicidad de código.
 * La lógica completa reside en
 * {@link com.wdullaer.materialdatepicker.date.DefaultDateRangeLimiter}.
 *
 * <p>Dado que {@link DatePickerController} (holiday) extiende
 * {@link com.wdullaer.materialdatepicker.date.DatePickerController} (base),
 * podemos pasar el controller directamente a la superclase sin ningún adaptador.</p>
 *
 * @see com.wdullaer.materialdatepicker.date.DefaultDateRangeLimiter
 */
class DefaultDateRangeLimiter extends com.wdullaer.materialdatepicker.date.DefaultDateRangeLimiter
        implements DateRangeLimiter {

    DefaultDateRangeLimiter() {
        super();
    }

    public DefaultDateRangeLimiter(Parcel in) {
        super(in);
    }

    /**
     * Accepts the holiday-package {@link DatePickerController}, which already extends
     * {@link com.wdullaer.materialdatepicker.date.DatePickerController}, so we can
     * pass it directly to the superclass without any adapter.
     */
    void setController(DatePickerController controller) {
        super.setController(controller);
    }
}
