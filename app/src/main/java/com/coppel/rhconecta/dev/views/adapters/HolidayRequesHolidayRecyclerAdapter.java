package com.coppel.rhconecta.dev.views.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.coppel.rhconecta.dev.business.interfaces.IScheduleOptions;
import com.coppel.rhconecta.dev.business.models.HolidayPeriod;
import com.coppel.rhconecta.dev.databinding.ItemRequestHolidayBinding;

import java.util.List;

import static android.view.View.GONE;
import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

public class HolidayRequesHolidayRecyclerAdapter
        extends BaseHolidayRequestAdapter<HolidayRequesHolidayRecyclerAdapter.ViewHolder> {

    private OnRequestSelectedClickListener onRequestSelectedClickListener;
    private ItemRequestHolidayBinding binding;

    public HolidayRequesHolidayRecyclerAdapter(List<HolidayPeriod> holidays,
                                               IScheduleOptions scheduleOptions,
                                               boolean isSchedule) {
        super(holidays, scheduleOptions, isSchedule);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        binding = ItemRequestHolidayBinding.inflate(LayoutInflater.from(viewGroup.getContext()), viewGroup, false);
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

        boolean show = dataItems.get(i).getIdu_marca() == 1;
        viewHolder.markerSplice.setVisibility(show ? VISIBLE : GONE);
        if (show) onRequestSelectedClickListener.showLabelSplice(true);

        viewHolder.checkboxElement.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                dataItems.get(i).setSelected(isChecked);
                onRequestSelectedClickListener.showOptions(isChecked);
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
                onRequestSelectedClickListener.onRequestSelectedClick(dataItems.get(i), show);
                unCheckedAll();
            }
        });
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private ItemRequestHolidayBinding binding;
        CardView cardview;
        CheckBox checkboxElement;
        LinearLayout layoutEstatus;
        RelativeLayout layoutEstatusContainer;
        TextView estatus;
        TextView ic_solicitud;
        TextView fechaInicio;
        TextView fechaFin;
        TextView diasVacaciones;
        View markerSplice;
        RelativeLayout cbxLayout;

        public ViewHolder(@NonNull ItemRequestHolidayBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            cardview = binding.cardview;
            checkboxElement = binding.checkboxElement;
            layoutEstatus = binding.layoutEstatus;
            layoutEstatusContainer = binding.layoutEstatusContainer;
            estatus = binding.estatus;
            ic_solicitud = binding.icSolicitud;
            fechaInicio = binding.fechaInicio;
            fechaFin = binding.fechaFin;
            diasVacaciones = binding.diasVacaciones;
            markerSplice = binding.markerSplice;
            cbxLayout = binding.cbxLayout;
        }
    }

    public interface OnRequestSelectedClickListener {
        void onRequestSelectedClick(HolidayPeriod holidayPeriod, boolean show);
        void showOptions(boolean show);
        void showLabelSplice(boolean show);
    }

    public void setOnRequestSelectedClickListener(
            OnRequestSelectedClickListener onRequestSelectedClickListener) {
        this.onRequestSelectedClickListener = onRequestSelectedClickListener;
    }
}
