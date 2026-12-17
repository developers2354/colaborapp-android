package com.coppel.rhconecta.dev.views.adapters;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.Itinerary;
import com.coppel.rhconecta.dev.databinding.ItemItinerarioViajeBinding;

import java.util.List;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class ItineraryRecyclerAdapter extends RecyclerView.Adapter<ItineraryRecyclerAdapter.ViewHolder> {

    private List<Itinerary> dataItems;

   // private OnGasVoucherClickListener onGasVoucherClickListener;

    private ItemItinerarioViajeBinding binding;

    public ItineraryRecyclerAdapter(List<Itinerary> itineraryList) {
        this.dataItems = itineraryList;
    }

    @NonNull
    @Override
    public ItineraryRecyclerAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        //View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_itinerario_viaje, viewGroup, false);
        //return new ItineraryRecyclerAdapter.ViewHolder(view);
        binding = ItemItinerarioViajeBinding.inflate(LayoutInflater.from(viewGroup.getContext()),viewGroup,false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {
        //viewHolder.itemView.setHasTransientState(true);

    //dataItems.get(i).getControl()
        viewHolder.ciudadOrigen.setText(dataItems.get(i).getDes_ciudadO());
        viewHolder.fechaSalida.setText(dataItems.get(i).getFec_salida());
        viewHolder.ciudadDestino.setText(dataItems.get(i).getDes_ciudadD());
        viewHolder.fechaLlegada.setText(dataItems.get(i).getFec_cambio());
        viewHolder.numNoches.setText(String.valueOf(dataItems.get(i).getNum_noches()));
        viewHolder.imgIcon.setImageResource(getIcon(dataItems.get(i).getClv_transporte()));

    }


    private int getIcon(int clv_transporte){
        switch (clv_transporte){

            case 0:

                return R.drawable.ic_autobus;

            case 1:

                return R.drawable.ic_icn_avi_n;

        }

        return 0;

    }

    @Override
    public int getItemCount() {
        return dataItems.size();
    }

    public List<Itinerary> getDataItems() {
        return dataItems;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }


    public class ViewHolder extends RecyclerView.ViewHolder {

        private ItemItinerarioViajeBinding binding;
        //@BindView(R.id.ciudadOrigen)
        TextView ciudadOrigen;
        //@BindView(R.id.fechaSalida)
        TextView fechaSalida;
        //@BindView(R.id.ciudadDestino)
        TextView ciudadDestino;
        //@BindView(R.id.fechaLlegada)
        TextView fechaLlegada;
        //@BindView(R.id.numNoches)
        TextView numNoches;
        //@BindView(R.id.imgIcon)
        ImageView imgIcon;


        public ViewHolder(@NonNull ItemItinerarioViajeBinding binding) {
            super(binding.getRoot());
            //ButterKnife.bind(this, itemView);
            this.binding = binding;
            ciudadOrigen = binding.ciudadOrigen;
            fechaSalida = binding.fechaSalida;
            ciudadDestino = binding.ciudadDestino;
            fechaLlegada = binding.fechaLlegada;
            numNoches = binding.numNoches;
            imgIcon = binding.imgIcon;
        }
    }


}
