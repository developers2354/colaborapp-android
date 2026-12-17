package com.coppel.rhconecta.dev.views.adapters;

import android.graphics.Typeface;
import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.DetailRequest;
import com.coppel.rhconecta.dev.databinding.ItemImporteBinding;
import com.coppel.rhconecta.dev.views.customviews.TextViewDetail;
import com.coppel.rhconecta.dev.views.utils.TextUtilities;

import java.util.List;

//import butterknife.BindView;
//import butterknife.ButterKnife;

import static com.coppel.rhconecta.dev.CoppelApp.getContext;

public class AmountsRecyclerAdapter extends RecyclerView.Adapter<AmountsRecyclerAdapter.ViewHolder> {

    private List<DetailRequest> dataItems;
    boolean isEdit;
    private ItemImporteBinding binding;

    public AmountsRecyclerAdapter(List<DetailRequest> itineraryList) {
        this.dataItems = itineraryList;
    }

    @NonNull
    @Override
    public AmountsRecyclerAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        //View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_importe, viewGroup, false);
        //return new AmountsRecyclerAdapter.ViewHolder(view);
        binding = ItemImporteBinding.inflate(LayoutInflater.from(viewGroup.getContext()), viewGroup, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {
        //viewHolder.itemView.setHasTransientState(true);
    //dataItems.get(i).getControl()

        if(!isEdit){
            viewHolder.detailAmount.setTexts(TextUtilities.capitalizeText(getContext(),dataItems.get(i).getDes_tipoGasto()),
                    String.format("$%s",String.valueOf(dataItems.get(i).getImp_total())));
        }else {
            String amount = dataItems.get(i).getImp_total().replace(",","");
            viewHolder.detailAmount.setTexts(TextUtilities.capitalizeText(getContext(),dataItems.get(i).getDes_tipoGasto()),
                    String.format("%s", TextUtilities.getNumberInCurrencyFormat(
                            Double.parseDouble( amount))));
        }

    }

    public void setEdit(boolean edit) {
        isEdit = edit;
    }

    @Override
    public int getItemCount() {
        return dataItems.size();
    }

    public List<DetailRequest> getDataItems() {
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

        private ItemImporteBinding binding;
        //@BindView(R.id.detailAmount)
        TextViewDetail detailAmount;



        public ViewHolder(@NonNull ItemImporteBinding binding) {
            super(binding.getRoot());
            //ButterKnife.bind(this, itemView);
            this.binding = binding;
            detailAmount = binding.detailAmount;

            Typeface font = ResourcesCompat.getFont(getContext(), R.font.lineto_circular_pro_book);
            detailAmount.setStartFont(font);
            detailAmount.setEndFont(font);

            detailAmount.setStartTextSize(13);
            detailAmount.setEndTextSize(13);
            detailAmount.setStartTextColor(getContext().getResources().getColor(R.color.colorSavingHeaderText));
            detailAmount.setEndTextSize(getContext().getResources().getColor(R.color.colorBackgroundCoppelNegro));

            /*detailAmount.setColorTitle2(R.color.colorBackgroundCoppelNegro);
            detailAmount.setColorTitle3(R.color.colorBackgroundCoppelNegro);
            detailAmount.setColorTitle4(R.color.colorBackgroundCoppelNegro);
            detailAmount.setVisibilityDivider(View.VISIBLE);*/
        }
    }


}
