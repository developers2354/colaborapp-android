package com.coppel.rhconecta.dev.views.adapters;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.coppel.rhconecta.dev.CoppelApp;
import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.AditionalTraveller;
import com.coppel.rhconecta.dev.databinding.ItemViajeroAdicionalBinding;

import java.util.List;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class AditionalTravellersRecyclerAdapter extends RecyclerView.Adapter<AditionalTravellersRecyclerAdapter.ViewHolder> {

    private List<AditionalTraveller> dataItems;
    private ItemViajeroAdicionalBinding binding;

    public AditionalTravellersRecyclerAdapter(List<AditionalTraveller> itineraryList) {
        this.dataItems = itineraryList;
    }

    @NonNull
    @Override
    public AditionalTravellersRecyclerAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        //View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_viajero_adicional, viewGroup, false);
        //return new AditionalTravellersRecyclerAdapter.ViewHolder(view);
        binding = ItemViajeroAdicionalBinding.inflate(LayoutInflater.from(viewGroup.getContext()), viewGroup, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {

        viewHolder.numColaborador.setText(String.valueOf(dataItems.get(i).getNum_colaborador()));
        viewHolder.nombreColaborador.setText(dataItems.get(i).getNom_colaborador());
        viewHolder.centro.setText(dataItems.get(i).getNom_centro());

        if(!dataItems.get(i).getEmpalme().isEmpty()){
            viewHolder.empalme.setText(dataItems.get(i).getEmpalme());
            viewHolder.empalme.setTextColor(CoppelApp.getContext().getResources().getColor(R.color.colorPrimaryCoppelAzul));
            viewHolder.empalme.setVisibility(View.VISIBLE);
        }else{
            viewHolder.empalme.setVisibility(View.GONE);
        }

    }

    @Override
    public int getItemCount() {
        return dataItems.size();
    }

    public List<AditionalTraveller> getDataItems() {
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

        private ItemViajeroAdicionalBinding binding;
        //@BindView(R.id.numColaborador)
        TextView numColaborador;
        //@BindView(R.id.nombreColaborador)
        TextView nombreColaborador;
        //@BindView(R.id.centro)
        TextView centro;
        //@BindView(R.id.empalme)
        TextView empalme;


        public ViewHolder(@NonNull ItemViajeroAdicionalBinding binding) {
            super(binding.getRoot());
            //ButterKnife.bind(this, itemView);
            this.binding = binding;
            numColaborador = binding.numColaborador;
            nombreColaborador = binding.nombreColaborador;
            centro = binding.centro;
            empalme = binding.empalme;

        }
    }


}
