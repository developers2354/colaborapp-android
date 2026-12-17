package com.coppel.rhconecta.dev.views.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.interfaces.IScheduleOptions;
import com.coppel.rhconecta.dev.business.models.HolidayPeriod;
import com.coppel.rhconecta.dev.databinding.ItemSolicitudVacacionesBinding;

import java.util.List;

import static android.view.View.GONE;
import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

public class HolidayRequestRecyclerAdapter
        extends BaseHolidayRequestAdapter<HolidayRequestRecyclerAdapter.ViewHolder> {

    private boolean showIcon;
    private OnRescheduleClickListener onRescheduleClickListener;
    private OnRequestSelectedClickListener onRequestSelectedClickListener;
    private ItemSolicitudVacacionesBinding binding;

    public HolidayRequestRecyclerAdapter(List<HolidayPeriod> holidays,
                                         IScheduleOptions scheduleOptions,
                                         boolean isSchedule,
                                         boolean showIcon) {
        super(holidays, scheduleOptions, isSchedule);
        this.showIcon = showIcon;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        binding = ItemSolicitudVacacionesBinding.inflate(
                LayoutInflater.from(viewGroup.getContext()), viewGroup, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {
        viewHolder.itemView.setHasTransientState(true);
        viewHolder.fechaInicio.setText(formatHolidayDateWithDay(dataItems.get(i).getFec_ini()));
        viewHolder.fechaFin.setText(formatHolidayDateWithDay(dataItems.get(i).getFec_fin()));

        viewHolder.diasVacaciones.setText(formatDaysNumber(dataItems.get(i)));
        viewHolder.layoutEstatusContainer.setVisibility(
                hasEstatus(dataItems.get(i).getNom_estatus(), dataItems.get(i).getNom_estaus()) ? VISIBLE : GONE);

        int visibilityCheckElement = !hideCheckBox && showCheckOption(dataItems.get(i)) ? VISIBLE :
                fullHorizontalView ? GONE : INVISIBLE;
        viewHolder.checkboxElement.setVisibility(visibilityCheckElement);
        viewHolder.cbxLayout.setVisibility(visibilityCheckElement);

        viewHolder.checkboxElement.setOnCheckedChangeListener(null);
        viewHolder.checkboxElement.setChecked(dataItems.get(i).isSelected());

        viewHolder.ic_solicitud.setVisibility(showIcon ? VISIBLE : INVISIBLE);
        if (showIcon) {
            viewHolder.ic_solicitud.setImageResource(getIcon(dataItems.get(i).getIdu_estatus()));
        }

        viewHolder.markerSplice.setVisibility(dataItems.get(i).getIdu_marca() == 1 ? VISIBLE : GONE);
        boolean canReschedule = onRescheduleClickListener != null && isReschedulable(dataItems.get(i));
        viewHolder.icReagendar.setVisibility(canReschedule ? VISIBLE : GONE);
        viewHolder.icReagendar.setOnClickListener(canReschedule
                ? view -> onRescheduleClickListener.onRescheduleClick(dataItems.get(i)) : null);

        viewHolder.checkboxElement.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    dataItems.get(i).setSelected(true);
                    if (isGte) {
                        IScheduleOptions.showAuthorizeOption(true);
                        IScheduleOptions.showEliminatedOption(true, "Rechazar");
                    } else {
                        IScheduleOptions.showEliminatedOption(true, isSchedule ? "Eliminar" : "Cancelar vacaciones");
                    }
                    IScheduleOptions.showTitle(false);
                } else {
                    dataItems.get(i).setSelected(false);
                    hideEliminateOptionIfIsNecessary();
                }
                if (ICalendarView != null) {
                    ICalendarView.enableCalendarOption(isSingleSelection());
                }
            }
        });

        viewHolder.cardview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (visibilityCheckElement == VISIBLE)
                    viewHolder.checkboxElement.setChecked(!viewHolder.checkboxElement.isChecked());
            }
        });

        if (!isSchedule) {
            applyStatusStyle(viewHolder.estatus, dataItems.get(i));
        }

        viewHolder.ic_solicitud.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onRequestSelectedClickListener.onRequestSelectedClick(dataItems.get(i));
                unCheckedAll();
            }
        });
    }

    private int getIcon(int status) {
        switch (status) {
            case 1:
                return R.drawable.ic_icn_calendar;
            case 4:
            case 3:
            case 2:
                return R.drawable.ic_icn_masinfo;
            default:
                return R.drawable.ic_icn_calendar;
        }
    }

    private boolean isReschedulable(HolidayPeriod period) {
        String status = period.getNom_estatus() != null ? period.getNom_estatus() : period.getNom_estaus();
        if (status == null) return false;
        String normalizedStatus = status.trim().toLowerCase(java.util.Locale.ROOT);
        // Mismas reglas que la web y la API: el colaborador solo modifica solicitudes Pendientes.
        if (!normalizedStatus.contains("pendiente")) {
            return false;
        }
        // Oracle HCM no permite reagendar periodos que ya empezaron o ya pasaron (responde con error),
        // asi que el reagendado solo se ofrece si la fecha de inicio es posterior a hoy.
        return startsAfterToday(period);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private ItemSolicitudVacacionesBinding binding;
        CardView cardview;
        CheckBox checkboxElement;
        LinearLayout layoutEstatus;
        RelativeLayout layoutEstatusContainer;
        TextView estatus;
        ImageView ic_solicitud;
        ImageView icReagendar;
        TextView fechaInicio;
        TextView fechaFin;
        TextView diasVacaciones;
        View markerSplice;
        RelativeLayout cbxLayout;

        public ViewHolder(@NonNull ItemSolicitudVacacionesBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            cardview = binding.cardview;
            checkboxElement = binding.checkboxElement;
            layoutEstatus = binding.layoutEstatus;
            layoutEstatusContainer = binding.layoutEstatusContainer;
            estatus = binding.estatus;
            ic_solicitud = binding.icSolicitud;
            icReagendar = binding.icReagendar;
            fechaInicio = binding.fechaInicio;
            fechaFin = binding.fechaFin;
            diasVacaciones = binding.diasVacaciones;
            markerSplice = binding.markerSplice;
            cbxLayout = binding.cbxLayout;
        }
    }

    public interface OnRequestSelectedClickListener {
        void onRequestSelectedClick(HolidayPeriod holidayPeriod);
    }

    public interface OnRescheduleClickListener {
        void onRescheduleClick(HolidayPeriod holidayPeriod);
    }

    public void setOnRescheduleClickListener(OnRescheduleClickListener listener) {
        onRescheduleClickListener = listener;
        notifyDataSetChanged();
    }

    public void setOnRequestSelectedClickListener(
            HolidayRequestRecyclerAdapter.OnRequestSelectedClickListener onRequestSelectedClickListener) {
        this.onRequestSelectedClickListener = onRequestSelectedClickListener;
    }
}
