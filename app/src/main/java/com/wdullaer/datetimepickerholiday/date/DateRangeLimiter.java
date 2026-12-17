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

/**
 * Re-exportación de la interfaz base para evitar duplicidad de código.
 * Toda la definición reside en
 * {@link com.wdullaer.materialdatepicker.date.DateRangeLimiter}.
 *
 * <p>Este tipo alias permite que el paquete holiday use su propio nombre
 * de tipo sin duplicar la declaración de la interfaz.</p>
 */
public interface DateRangeLimiter extends com.wdullaer.materialdatepicker.date.DateRangeLimiter {
    // Sin métodos adicionales: toda la API está en la interfaz base.
}
