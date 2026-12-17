package com.coppel.rhconecta.dev.views.utils;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.HolidayVacationTypesResponse;
import com.coppel.rhconecta.dev.business.utils.HolidayDateLimitUtils;

import java.util.List;
import java.util.Locale;

/**
 * Lista de tipos de vacaciones (con días disponibles y fecha límite) para que el gerente o
 * suplente elija qué días agendarle al colaborador. Mismo renglón que el combo del colaborador.
 */
public final class HolidayAbsenceTypePicker {

    public interface OnTypeSelectedListener {
        void onTypeSelected(HolidayVacationTypesResponse.Response type);
    }

    private HolidayAbsenceTypePicker() {
    }

    public static void show(@NonNull Context context,
                            @NonNull List<HolidayVacationTypesResponse.Response> types,
                            @NonNull OnTypeSelectedListener listener) {
        ArrayAdapter<HolidayVacationTypesResponse.Response> adapter =
                new ArrayAdapter<HolidayVacationTypesResponse.Response>(context, R.layout.item_holiday_absence_type_dropdown, types) {
                    @NonNull
                    @Override
                    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                        View itemView = convertView != null ? convertView
                                : LayoutInflater.from(parent.getContext()).inflate(R.layout.item_holiday_absence_type_dropdown, parent, false);
                        HolidayVacationTypesResponse.Response item = types.get(position);
                        ((TextView) itemView.findViewById(R.id.txtAbsenceTypeName)).setText(item.getName());
                        ((TextView) itemView.findViewById(R.id.txtAbsenceTypeDays)).setText(getAvailabilityText(parent.getContext(), item));
                        return itemView;
                    }
                };

        new AlertDialog.Builder(context)
                .setTitle(R.string.error_holiday_absence_type)
                .setAdapter(adapter, (dialog, which) -> listener.onTypeSelected(types.get(which)))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** "X días disponibles · hasta el dd/MM/yyyy" (sin la fecha si la API no la envía). */
    public static String getAvailabilityText(Context context, HolidayVacationTypesResponse.Response item) {
        String days = formatDays(item.getDiasDisponibles());
        String limitText = HolidayDateLimitUtils.formatDate(item.getFechaLimite());
        return limitText != null
                ? context.getString(R.string.days_available_until_format, days, limitText)
                : context.getString(R.string.days_available_format, days);
    }

    public static String formatDays(double days) {
        if (days % 1 == 0) {
            return String.valueOf((int) days);
        }
        return String.format(Locale.US, "%.1f", days);
    }
}
