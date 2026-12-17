package com.coppel.rhconecta.dev.views.customviews;

import android.content.Context;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.Itinerary;
import com.coppel.rhconecta.dev.databinding.LayoutItinerarioViajeBinding;
import com.coppel.rhconecta.dev.views.adapters.ItineraryRecyclerAdapter;

import java.util.List;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class Itinerario extends RelativeLayout {

    //@BindView(R.id.tipoItinerario)
    TextView tipoItinerario;
    //@BindView(R.id.rcvItinerario)
    RecyclerView rcvItinerario;
    //@BindView(R.id.totalNoches)
    TextView totalNoches;

    private LayoutItinerarioViajeBinding binding;


    public Itinerario(Context context) {
        super(context);
        initViews();
    }

    public Itinerario(Context context, AttributeSet attrs) {
        super(context, attrs);
        initViews();
    }

    private void initViews() {
        //inflate(getContext(), R.layout.layout_itinerario_viaje, this);
        //ButterKnife.bind(this);
        binding = LayoutItinerarioViajeBinding.inflate(LayoutInflater.from(getContext()), this, true);
        tipoItinerario = binding.tipoItinerario;
        rcvItinerario = binding.rcvItinerario;
        totalNoches = binding.totalNoches;
    }


    public TextView getTipoItinerario() {
        return tipoItinerario;
    }

    public void setTipoItinerario(String tipoItinerario) {
        this.tipoItinerario.setText(tipoItinerario);
        this.tipoItinerario.setVisibility(VISIBLE);
    }

    public RecyclerView getRcvItinerario() {
        return rcvItinerario;
    }

    public void setRcvItinerario(RecyclerView rcvItinerario) {
        this.rcvItinerario = rcvItinerario;
    }

    public TextView getTotalNoches() {
        return totalNoches;
    }

    public void setTotalNoches(String totalNoches) {
        this.totalNoches.setText(totalNoches);
    }

    public void setDataRecyclerView(List<Itinerary> itineraryList){

        rcvItinerario.setHasFixedSize(true);
        rcvItinerario.setLayoutManager(new LinearLayoutManager(getContext()));
        ItineraryRecyclerAdapter itineraryRecyclerAdapter = new ItineraryRecyclerAdapter(itineraryList);
        rcvItinerario.setAdapter(itineraryRecyclerAdapter);

    }
}
