package com.coppel.rhconecta.dev.views.adapters;

import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_CENTRO;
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
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.bumptech.glide.request.RequestOptions;
import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.BenefitsCategoriesResponse;
import com.coppel.rhconecta.dev.data.analytics.AnalyticsRepositoryImpl;
import com.coppel.rhconecta.dev.databinding.ItemBenefitsBinding;
import com.coppel.rhconecta.dev.views.utils.AppConstants;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.squareup.picasso.Picasso;

import java.util.List;

//import butterknife.BindView;
//import butterknife.ButterKnife;

import static com.coppel.rhconecta.dev.system.context.AppContext.getApplicationContext;

public class BenefitsRecyclerAdapter extends RecyclerView.Adapter<BenefitsRecyclerAdapter.ViewHolder> {

    private Context context;
    private OnBenefitsCategoryClickListener onBenefitsCategoryClickListener;

    private List<BenefitsCategoriesResponse.Category> categories;
    private ItemBenefitsBinding binding;

    public BenefitsRecyclerAdapter(Context context, List<BenefitsCategoriesResponse.Category> categories) {
        this.categories = categories;
        this.context = context;
    }

    @NonNull
    @Override
    public BenefitsRecyclerAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        //View view = LayoutInflater.from(viewGroup.getContext())
        //        .inflate(R.layout.item_benefits, viewGroup, false);
        //return new BenefitsRecyclerAdapter.ViewHolder(view);
        binding = ItemBenefitsBinding.inflate(LayoutInflater.from(viewGroup.getContext()), viewGroup, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {
        final BenefitsCategoriesResponse.Category currentItem = categories.get(i);
        AnalyticsRepositoryImpl analyticsRepositoryImpl = new AnalyticsRepositoryImpl();
        viewHolder.name.setText(currentItem.getNombre());
        viewHolder.description.setText(currentItem.getDescripcion());

        String authHeader = getStringFromSharedPreferences(
                context,
                AppConstants.SHARED_PREFERENCES_TOKEN
        );

        // Crear GlideUrl con el header
        GlideUrl glideUrl = new GlideUrl(currentItem.getLogo(), new LazyHeaders.Builder()
                .addHeader("Authorization", authHeader)
                .build());

        Glide.with(context)
                .load(glideUrl)
                .placeholder(R.drawable.placeholder_category)
                .error(R.drawable.placeholder_category)
                .into(viewHolder.imageBenefits);

        // ImageLoaderUtil.loadPictureFromURLPlaceholder(context,currentItem.getLogo(),viewHolder.imageBenefits,R.drawable.placeholder_category);
        viewHolder.cardViewBenefits.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBenefitsCategoryClickListener.onCategoryClick(currentItem);
                sendVisitCategory(currentItem);
            }
        });
    }


    public void setOnBenefitsCategoryClickListener(OnBenefitsCategoryClickListener onBenefitsCategoryClickListener) {
        this.onBenefitsCategoryClickListener = onBenefitsCategoryClickListener;
    }

    public List<BenefitsCategoriesResponse.Category> getBenefits() {
        return categories;
    }

    @Override
    public int getItemCount() {
        return categories.size();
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

        private ItemBenefitsBinding binding;
        //@BindView(R.id.cardViewBenefits)
        CardView cardViewBenefits;
        //@BindView(R.id.imageBenefits)
        ImageView imageBenefits;
        //@BindView(R.id.name)
        TextView name;
        //@BindView(R.id.description)
        TextView description;

        public ViewHolder(@NonNull ItemBenefitsBinding binding) {
            super(binding.getRoot());
            //ButterKnife.bind(this, itemView);
            cardViewBenefits = binding.cardViewBenefits;
            imageBenefits = binding.imageBenefits;
            name = binding.name;
            description = binding.description;
        }

    }

    public interface OnBenefitsCategoryClickListener {
        void onCategoryClick(BenefitsCategoriesResponse.Category category);
    }

    public void sendVisitCategory(BenefitsCategoriesResponse.Category currentItem) {
        int flowId = -1;
        switch (currentItem.getCve()) {
            case 1:  flowId = 20; break;
            case 2:  flowId = 21; break;
            case 3:  flowId = 22; break;
            case 4:  flowId = 23; break;
            case 5:  flowId = 24; break;
            case 6:  flowId = 31; break;
            case 7:  flowId = 25; break;
            case 8:  flowId = 26; break;
            case 11: flowId = 27; break;
            case 12: flowId = 28; break;
            case 14: flowId = 29; break;
        }

        if (flowId != -1) {
            int numCentro = Integer.parseInt(AppUtilities.getStringFromSharedPreferences(context, SHARED_PREFERENCES_CENTRO));
            new AnalyticsRepositoryImpl().sendVisitFlow(23, flowId, numCentro);
        }
    }

}
