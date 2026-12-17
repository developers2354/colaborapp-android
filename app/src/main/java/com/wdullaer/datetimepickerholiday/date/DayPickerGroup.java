package com.wdullaer.datetimepickerholiday.date;

// ─────────────────────────────────────────────────────────────────────────────
// NOTA DE DUPLICIDAD REDUCIDA
// ─────────────────────────────────────────────────────────────────────────────
// Esta clase hereda de com.wdullaer.materialdatepicker.date.DayPickerGroup.
// Solo sobreescribe createDayPickerView() para instanciar el SimpleDayPickerView
// del paquete holiday (que usa MonthView holiday con lógica de selección múltiple).
// ─────────────────────────────────────────────────────────────────────────────

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.AttributeSet;

import com.wdullaer.materialdatepicker.date.DayPickerView;

/**
 * Extensión de {@link com.wdullaer.materialdatepicker.date.DayPickerGroup} para el flujo de vacaciones.
 * Solo sobreescribe createDayPickerView() para usar SimpleDayPickerView (holiday).
 */
public class DayPickerGroup extends com.wdullaer.materialdatepicker.date.DayPickerGroup {

    public DayPickerGroup(Context context) {
        super(context);
    }

    public DayPickerGroup(Context context, @NonNull DatePickerController controller) {
        super(context, controller);
    }

    public DayPickerGroup(Context context, @NonNull DatePickerController controller, boolean enableThemeHoliday) {
        super(context, controller, enableThemeHoliday);
    }

    public DayPickerGroup(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public DayPickerGroup(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * Retorna el SimpleDayPickerView del paquete holiday, que usa MonthView holiday
     * con lógica de selección múltiple de días (vacaciones).
     */
    @Override
    protected DayPickerView createDayPickerView() {
        return new SimpleDayPickerView(getContext(), (DatePickerController) controller, enableTheme);
    }
}
