package com.coppel.rhconecta.dev.views.customviews;

import android.content.Context;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.AditionalTraveller;
import com.coppel.rhconecta.dev.databinding.LayoutViajerosAdicionalesBinding;
import com.coppel.rhconecta.dev.views.adapters.AditionalTravellersRecyclerAdapter;

import java.util.List;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class ViajerosAdicionales extends RelativeLayout {

    //@BindView(R.id.numViajeros)
    TextView numViajeros;
    //@BindView(R.id.rcvViajeros)
    RecyclerView rcvViajeros;
    private LayoutViajerosAdicionalesBinding binding;


    public ViajerosAdicionales(Context context) {
        super(context);
        initViews();
    }

    public ViajerosAdicionales(Context context, AttributeSet attrs) {
        super(context, attrs);
        initViews();
    }

    private void initViews() {
        //inflate(getContext(), R.layout.layout_viajeros_adicionales, this);
        //ButterKnife.bind(this);
        binding = LayoutViajerosAdicionalesBinding.inflate(LayoutInflater.from(getContext()),this, true);
        numViajeros = binding.numViajeros;
        rcvViajeros = binding.rcvViajeros;


    }


    public void setDataRecyclerView(List<AditionalTraveller> travellerList) {
        rcvViajeros.setHasFixedSize(true);
        rcvViajeros.setLayoutManager(new LinearLayoutManager(getContext()));

        if(travellerList.size() > 0)
            numViajeros.setText(String.valueOf(travellerList.get(0).getTotal_viajeros()));

        AditionalTravellersRecyclerAdapter aditionalTravellersRecyclerAdapter = new AditionalTravellersRecyclerAdapter(travellerList);
        rcvViajeros.setAdapter(aditionalTravellersRecyclerAdapter);
    }
}
