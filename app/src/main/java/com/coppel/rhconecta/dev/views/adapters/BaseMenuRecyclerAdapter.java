package com.coppel.rhconecta.dev.views.adapters;

import android.content.Context;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.coppel.rhconecta.dev.databinding.ItemPayrollVoucherMenuBinding;
import com.coppel.rhconecta.dev.resources.db.models.HomeMenuItem;

import java.util.List;

/**
 * Base RecyclerView adapter for home-menu grids (payroll voucher, employment letters, etc.).
 * <p>
 * Subclasses only need to override {@link #getIconDrawable(int)} to supply the correct
 * icon for each position; all boilerplate (ViewHolder, item sizing, click handling) lives here.
 */
public abstract class BaseMenuRecyclerAdapter
        extends RecyclerView.Adapter<BaseMenuRecyclerAdapter.ViewHolder> {

    protected final Context context;
    protected final List<HomeMenuItem> menu;
    private final int itemSize;
    private OnItemClick onItemClick;

    public BaseMenuRecyclerAdapter(Context context, List<HomeMenuItem> menu, int spanCount) {
        this.context = context;
        this.menu = menu;
        this.itemSize = calculateItemSize(spanCount);
    }

    // ── Abstract hook ────────────────────────────────────────────────────────

    /**
     * Return the {@link Drawable} to display for the item at {@code position}.
     * Subclasses implement this to customise icon selection per menu type.
     */
    protected abstract Drawable getIconDrawable(int position);

    // ── RecyclerView.Adapter ─────────────────────────────────────────────────

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPayrollVoucherMenuBinding binding =
                ItemPayrollVoucherMenuBinding.inflate(
                        LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, int position) {
        holder.ctlContainer.getLayoutParams().width = itemSize;
        holder.ctlContainer.getLayoutParams().height = itemSize;
        holder.imgvIcon.setImageDrawable(getIconDrawable(position));
        holder.txvName.setText(menu.get(position).getName());
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onItemClick != null) {
                    onItemClick.onItemClick(menu.get(holder.getAdapterPosition()).getTAG());
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return menu.size();
    }

    // ── ViewHolder ───────────────────────────────────────────────────────────

    public static class ViewHolder extends RecyclerView.ViewHolder {

        final ConstraintLayout ctlContainer;
        final ImageView imgvIcon;
        final TextView txvName;

        public ViewHolder(@NonNull ItemPayrollVoucherMenuBinding binding) {
            super(binding.getRoot());
            ctlContainer = binding.ctlContainer;
            imgvIcon = binding.imgvIcon;
            txvName = binding.txvName;
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private int calculateItemSize(int spanCount) {
        WindowManager windowManager =
                (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = windowManager.getDefaultDisplay();
        Point point = new Point();
        display.getSize(point);
        return point.x / spanCount;
    }

    // ── Listener ─────────────────────────────────────────────────────────────

    public interface OnItemClick {
        void onItemClick(String tag);
    }

    public void setOnItemClick(OnItemClick onItemClick) {
        this.onItemClick = onItemClick;
    }
}
