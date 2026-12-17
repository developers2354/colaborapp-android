package com.coppel.rhconecta.dev.views.adapters;

import androidx.recyclerview.widget.RecyclerView;

import com.coppel.rhconecta.dev.business.interfaces.IScheduleOptions;
import com.coppel.rhconecta.dev.business.models.HolidayPeriod;
import com.coppel.rhconecta.dev.views.fragments.holidays.gte.holidaysrequest.ColaboratorRequestHolidaysFragment;
import com.coppel.rhconecta.dev.views.utils.TextUtilities;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Base adapter containing shared logic for holiday request list adapters.
 * Subclasses must implement onCreateViewHolder and onBindViewHolder with their
 * specific layout bindings.
 */
public abstract class BaseHolidayRequestAdapter<VH extends RecyclerView.ViewHolder>
        extends RecyclerView.Adapter<VH> {

    protected List<HolidayPeriod> dataItems;
    protected IScheduleOptions IScheduleOptions;
    protected boolean isSchedule;
    protected boolean hideCheckBox;
    protected boolean fullHorizontalView;
    protected boolean showAuthorize;
    protected boolean changeStyleCheckbox;
    protected boolean isGte;

    protected ColaboratorRequestHolidaysFragment.ICalendarView ICalendarView;

    protected BaseHolidayRequestAdapter(List<HolidayPeriod> holidays,
                                        IScheduleOptions scheduleOptions,
                                        boolean isSchedule) {
        this.dataItems = holidays;
        this.isSchedule = isSchedule;
        this.IScheduleOptions = scheduleOptions;
    }

    // -------------------------------------------------------------------------
    // Shared utility methods
    // -------------------------------------------------------------------------

    protected boolean hasEstatus(String status, String staus) {
        return status != null || staus != null;
    }

    /**
     * Formats the number of vacation days as a display string (e.g. "3 días" or "1 día").
     * Shared by both holiday request adapter subclasses.
     */
    protected String formatDaysNumber(HolidayPeriod period) {
        String daysNumber;
        try {
            daysNumber = String.valueOf(period.getNum_dias()).split(" ")[0].trim();
            if (Double.parseDouble(daysNumber) % 1 == 0) {
                daysNumber = String.valueOf((int) Double.parseDouble(daysNumber));
            }
        } catch (Exception e) {
            daysNumber = String.valueOf(period.getNum_dias());
        }
        return String.format("%s %s", daysNumber, daysNumber.equals("1") ? "día" : "días");
    }

    /**
     * Applies the status text and background color to the given TextView.
     * Shared by both holiday request adapter subclasses.
     */
    protected void applyStatusStyle(android.widget.TextView estatusView, HolidayPeriod period) {
        if (period.getColorletra() != null && !period.getColorletra().isEmpty()) {
            estatusView.setTextColor(android.graphics.Color.parseColor(period.getColorletra()));
        }
        String statusText = period.getNom_estatus() != null
                ? period.getNom_estatus()
                : (period.getNom_estaus() != null ? period.getNom_estaus() : "");
        estatusView.setText(statusText);
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
        gd.setColor(android.graphics.Color.parseColor(period.getColor()));
        gd.setCornerRadius(80);
        estatusView.setBackgroundDrawable(gd);
    }

    protected boolean isSingleSelection() {
        int selectedCount = 0;
        for (HolidayPeriod period : dataItems) {
            if (period.isSelected()) {
                selectedCount++;
            }
        }
        return selectedCount == 1;
    }

    public void unCheckedAll() {
        for (HolidayPeriod period : dataItems) {
            period.setSelected(false);
        }
        IScheduleOptions.showTitle(true);
        notifyDataSetChanged();
        if (ICalendarView != null) {
            ICalendarView.enableCalendarOption(false);
        }
    }

    protected boolean showCheckOption(HolidayPeriod period) {
        if (isSchedule) return true;

        // Regla: solo las solicitudes Pendientes se pueden seleccionar para cancelar, autorizar,
        // rechazar o reagendar (aplica a colaborador, gerente y suplente). Las autorizadas no se cancelan.
        if (period.getIdu_estatus() != 1) {
            return false;
        }

        return startsAfterToday(period);
    }

    /** true si la fecha de inicio del periodo es posterior a hoy (no ha empezado). */
    protected boolean startsAfterToday(HolidayPeriod period) {
        String normalizedDate = formatHolidayDateWithDay(period.getFec_ini());
        if (normalizedDate == null || !normalizedDate.contains(",")) return false;
        String[] dateFormat = normalizedDate.substring(normalizedDate.indexOf(',') + 1).trim().split("-");
        if (dateFormat.length != 3) return false;
        try {
            Calendar datePeriod = Calendar.getInstance();
            datePeriod.set(Calendar.YEAR, Integer.parseInt(dateFormat[2].trim()));
            datePeriod.set(Calendar.MONTH, Integer.parseInt(dateFormat[1].trim()) - 1);
            datePeriod.set(Calendar.DAY_OF_MONTH, Integer.parseInt(dateFormat[0].trim()));
            return datePeriod.after(Calendar.getInstance());
        } catch (NumberFormatException e) {
            return false;
        }
    }

    protected String formatHolidayDateWithDay(String date) {
        if (date == null || date.trim().isEmpty() || date.contains(",")) return date;
        String cleanDate = date.trim().split("T")[0];
        String[] parts = cleanDate.split("-");
        if (parts.length != 3) return date;
        String formattedDate = parts[0].length() == 4
                ? String.format("%s-%s-%s", parts[2], parts[1], parts[0]) : cleanDate;
        try {
            return String.format("%s, %s", TextUtilities.capitalizeText(
                    com.coppel.rhconecta.dev.CoppelApp.getContext(),
                    TextUtilities.getDayNameFromDate(formattedDate)), formattedDate);
        } catch (Exception e) {
            return date;
        }
    }

    protected void hideEliminateOptionIfIsNecessary() {
        for (HolidayPeriod period : dataItems) {
            if (period.isSelected()) {
                if (isGte) {
                    IScheduleOptions.showEliminatedOption(true, "Rechazar");
                    IScheduleOptions.showAuthorizeOption(true);
                } else {
                    IScheduleOptions.showEliminatedOption(true, isSchedule ? "Eliminar" : "Cancelar vacaciones");
                }
                return;
            }
        }
        IScheduleOptions.showAuthorizeOption(false);
        IScheduleOptions.showEliminatedOption(false, "");
        IScheduleOptions.showTitle(true);
    }

    // -------------------------------------------------------------------------
    // RecyclerView.Adapter overrides
    // -------------------------------------------------------------------------

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    @Override
    public int getItemCount() {
        return dataItems.size();
    }

    // -------------------------------------------------------------------------
    // Public accessors
    // -------------------------------------------------------------------------

    public List<HolidayPeriod> getDataItemsSelected() {
        List<HolidayPeriod> periodsSelected = new ArrayList<>();
        for (HolidayPeriod period : dataItems) {
            if (period.isSelected()) {
                periodsSelected.add(period);
            }
        }
        return periodsSelected;
    }

    public List<HolidayPeriod> getAllItems() {
        return dataItems;
    }

    public void setShowAuthorize(boolean showAuthorize) {
        this.showAuthorize = showAuthorize;
    }

    public void setHideCheckBox(boolean hideCheckBox) {
        this.hideCheckBox = hideCheckBox;
    }

    public void setGte(boolean gte) {
        isGte = gte;
    }

    public void setICalendarView(ColaboratorRequestHolidaysFragment.ICalendarView ICalendarView) {
        this.ICalendarView = ICalendarView;
    }

    public void setChangeStyleCheckbox(boolean changeStyleCheckbox) {
        this.changeStyleCheckbox = changeStyleCheckbox;
    }
}
