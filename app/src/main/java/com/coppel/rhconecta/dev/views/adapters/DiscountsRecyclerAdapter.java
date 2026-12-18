package com.coppel.rhconecta.dev.views.adapters;

import static com.coppel.rhconecta.dev.views.utils.AppUtilities.getStringFromSharedPreferences;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.BenefitsDiscountsResponse;
import com.coppel.rhconecta.dev.databinding.ItemDiscountBenefitsBinding;
import com.coppel.rhconecta.dev.views.utils.AppConstants;

import java.util.List;

//import butterknife.BindView;
//import butterknife.ButterKnife;

import static com.coppel.rhconecta.dev.system.context.AppContext.getApplicationContext;

public class DiscountsRecyclerAdapter extends RecyclerView.Adapter<DiscountsRecyclerAdapter.ViewHolder> {

    private Context context;
    private List<BenefitsDiscountsResponse.Discount> discounts;
    private OnBenefitsDiscountsClickListener onBenefitsDiscountsClickListener;

    private ItemDiscountBenefitsBinding binding;

    public DiscountsRecyclerAdapter(Context context, List<BenefitsDiscountsResponse.Discount> discounts) {
        this.discounts = discounts;
        this.context = context;
    }

    @NonNull
    @Override
    public DiscountsRecyclerAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        //View view = LayoutInflater.from(viewGroup.getContext())
        //        .inflate(R.layout.item_discount_benefits, viewGroup, false);
        //return new DiscountsRecyclerAdapter.ViewHolder(view);
        binding = ItemDiscountBenefitsBinding.inflate(LayoutInflater.from(viewGroup.getContext()), viewGroup, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {
        final BenefitsDiscountsResponse.Discount currentItem = discounts.get(i);
        //viewHolder.d.setText(currentItem.getDescripciondes());
        viewHolder.discount.setText(currentItem.getDescuento());
        //viewHolder.checkboxElement.setEnabled(currentItem.getOpc_estatus() == 1 ? true : false);
        if(currentItem.getRuta() != null && !currentItem.getRuta().isEmpty()){

            String authHeader = getStringFromSharedPreferences(
                    context,
                    AppConstants.SHARED_PREFERENCES_TOKEN
            );

            // Crear GlideUrl con el header
            GlideUrl glideUrl = new GlideUrl(currentItem.getRuta(), new LazyHeaders.Builder()
                    .addHeader("Authorization", authHeader)
                    .build());

            Glide.with(getApplicationContext())
                    .load(glideUrl)
                    .diskCacheStrategy( DiskCacheStrategy.ALL )
                    .placeholder(R.drawable.placeholder_discount)
                    .into(viewHolder.imageBenefits);

            /*
            Picasso.with(getApplicationContext())
                    .load(currentItem.getRuta())
                    .networkPolicy(NetworkPolicy.OFFLINE)
                    .into(viewHolder.imageBenefits, new Callback() {
                        @Override
                        public void onSuccess() {

                        }

                        @Override
                        public void onError() {
                            //Try again online if cache failed
                            Picasso.with(getApplicationContext())
                                    .load(currentItem.getRuta())
                                    .error(R.drawable.placeholder_discount)
                                    .into(viewHolder.imageBenefits, new Callback() {
                                        @Override
                                        public void onSuccess() {

                                        }

                                        @Override
                                        public void onError() {

                                        }
                                    });
                        }
                    });*/
        }

       // viewHolder.setIsRecyclable(false);
       /* Picasso.with(getApplicationContext())
                .load(currentItem.getRuta())
                .networkPolicy(NetworkPolicy.OFFLINE)
                .into(viewHolder.imageBenefits, new Callback() {
                    @Override
                    public void onSuccess() {

                    }

                    @Override
                    public void onError() {
                        //Try again online if cache failed
                        Picasso.with(getApplicationContext())
                                .load(currentItem.getRuta())
                                .error(R.drawable.placeholder_discount)
                                .into(viewHolder.imageBenefits, new Callback() {
                                    @Override
                                    public void onSuccess() {

                                    }

                                    @Override
                                    public void onError() {

                                    }
                                });
                    }
                });*/

        viewHolder.cardViewDiscounts.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                onBenefitsDiscountsClickListener.onCategoryClick(currentItem);
            }
        });
    }

    public List<BenefitsDiscountsResponse.Discount> getBenefits(){
        return discounts;
    }

    @Override
    public int getItemCount() {
        return discounts.size();
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        private ItemDiscountBenefitsBinding binding;
        //@BindView(R.id.cardViewDiscounts)
        CardView cardViewDiscounts;
        //@BindView(R.id.imageBenefits)
        ImageView imageBenefits;
        //@BindView(R.id.discount)
        TextView discount;

        public ViewHolder(@NonNull ItemDiscountBenefitsBinding binding) {
            super(binding.getRoot());
            //ButterKnife.bind(this, itemView);
            cardViewDiscounts = binding.cardViewDiscounts;
            imageBenefits = binding.imageBenefits;
            discount = binding.discount;

            setIsRecyclable(false);
        }
    }

    public void setOnBenefitsDiscountsClickListener(OnBenefitsDiscountsClickListener onBenefitsDiscountsClickListener) {
        this.onBenefitsDiscountsClickListener = onBenefitsDiscountsClickListener;
    }

    public interface OnBenefitsDiscountsClickListener {
        void onCategoryClick(BenefitsDiscountsResponse.Discount discount);
    }
}
