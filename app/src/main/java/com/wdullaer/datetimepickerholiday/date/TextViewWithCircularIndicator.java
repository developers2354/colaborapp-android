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

/**
 * Re-export de la clase base para evitar duplicidad de código.
 * Esta clase es idéntica a {@link com.wdullaer.materialdatepicker.date.TextViewWithCircularIndicator}.
 *
 * @see com.wdullaer.materialdatepicker.date.TextViewWithCircularIndicator
 */
public class TextViewWithCircularIndicator
        extends com.wdullaer.materialdatepicker.date.TextViewWithCircularIndicator {

    public TextViewWithCircularIndicator(android.content.Context context, android.util.AttributeSet attrs) {
        super(context, attrs);
    }
}
