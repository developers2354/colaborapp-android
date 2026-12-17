package com.coppel.rhconecta.dev.views.adapters;

import android.content.Context;
import android.graphics.Point;
import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.databinding.ItemPayrollVoucherMenuBinding;
import com.coppel.rhconecta.dev.databinding.ItemPayrollVoucherMenuVacationBinding;
import com.coppel.rhconecta.dev.resources.db.models.HomeMenuItem;
import com.coppel.rhconecta.dev.views.utils.MenuUtilities;


import java.util.List;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class IconsMenuRecyclerAdapter extends RecyclerView.Adapter<IconsMenuRecyclerAdapter.ViewHolder> {

    private Context context;
    private List<HomeMenuItem> menu;
    private int itemSize;
    private OnItemClick onItemClick;
    private int layout;
    private boolean enableCardView;
    private int width = -1;



    public IconsMenuRecyclerAdapter(Context context, List<HomeMenuItem> menu, int spanCount) {
        this.context = context;
        this.menu = menu;
        itemSize = getItemSize(spanCount);
        layout = R.layout.item_payroll_voucher_menu;
    }
    public IconsMenuRecyclerAdapter(int width, Context context, List<HomeMenuItem> menu, boolean enableCardView) {
        this.context = context;
        this.menu = menu;
        this.enableCardView = enableCardView;
        layout = enableCardView ? R.layout.item_payroll_voucher_menu_vacation : R.layout.item_payroll_voucher_menu;
        this.width = width;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        LayoutInflater inflater = LayoutInflater.from(viewGroup.getContext());
        if (layout == R.layout.item_payroll_voucher_menu_vacation) {

            ItemPayrollVoucherMenuVacationBinding binding =
                    ItemPayrollVoucherMenuVacationBinding.inflate(inflater, viewGroup, false);

            // Pasamos la vista raíz y el objeto binding al ViewHolder
            return new ViewHolder(binding.getRoot(), binding);

        } else {

            ItemPayrollVoucherMenuBinding binding =
                    ItemPayrollVoucherMenuBinding.inflate(inflater, viewGroup, false);

            // Pasamos la vista raíz y el objeto binding al ViewHolder
            return new ViewHolder(binding.getRoot(), binding);
        }
        //View view = LayoutInflater.from(viewGroup.getContext())
          //      .inflate(layout, viewGroup, false);
        //return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {
        if (!enableCardView) {
            viewHolder.ctlContainer.getLayoutParams().width = itemSize;
            viewHolder.ctlContainer.getLayoutParams().height = itemSize;
        }
        viewHolder.imgvIcon.setImageDrawable(MenuUtilities.getIconByTag(menu.get(i).getTAG(), context));
        viewHolder.txvName.setText(menu.get(i).getName());
        if (width != -1){
            ViewGroup.LayoutParams layoutParams = viewHolder.txvName.getLayoutParams();
            layoutParams.width = width;
            viewHolder.txvName.setLayoutParams(layoutParams);
        }
        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(onItemClick != null) {
                    onItemClick.onItemClick(menu.get(viewHolder.getAdapterPosition()).getTAG());
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return menu.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private Object specificBinding;
        //@BindView(R.id.ctlContainer)
        ConstraintLayout ctlContainer;
        //@BindView(R.id.imgvIcon)
        ImageView imgvIcon;
        //@BindView(R.id.txvName)
        TextView txvName;

        public ViewHolder(@NonNull View itemView, @NonNull Object binding) {
            super(itemView);
            //ButterKnife.bind(this, itemView);
            this.specificBinding = binding;

            if (binding instanceof ItemPayrollVoucherMenuBinding) {
                ItemPayrollVoucherMenuBinding b = (ItemPayrollVoucherMenuBinding) binding;
                this.ctlContainer = b.ctlContainer;
                this.imgvIcon = b.imgvIcon;
                this.txvName = b.txvName;
            } else if (binding instanceof ItemPayrollVoucherMenuVacationBinding) {
                ItemPayrollVoucherMenuVacationBinding b = (ItemPayrollVoucherMenuVacationBinding) binding;
                this.ctlContainer = b.ctlContainer;
                this.imgvIcon = b.imgvIcon;
                this.txvName = b.txvName;
            }

        }
    }

    private int getItemSize(int spanCount) {
        WindowManager windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = windowManager.getDefaultDisplay();
        Point point = new Point();
        display.getSize(point);
        return (int ) (point.x / (spanCount*1.3));
    }

    public interface OnItemClick {
        void onItemClick(String tag);
    }

    public void setOnItemClick(OnItemClick onItemClick) {
        this.onItemClick = onItemClick;
    }
}
