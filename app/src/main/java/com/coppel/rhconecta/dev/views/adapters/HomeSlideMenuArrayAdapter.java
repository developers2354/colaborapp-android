package com.coppel.rhconecta.dev.views.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.coppel.rhconecta.dev.databinding.ItemSliderHomeMenuBinding;
import com.coppel.rhconecta.dev.resources.db.models.HomeMenuItem;
import com.coppel.rhconecta.dev.views.utils.MenuUtilities;

import java.util.List;

public class HomeSlideMenuArrayAdapter extends ArrayAdapter<HomeMenuItem> {


    public HomeSlideMenuArrayAdapter(@NonNull Context context, @NonNull List<HomeMenuItem> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

        ViewHolder holder;

        if (convertView == null) {

            ItemSliderHomeMenuBinding binding = ItemSliderHomeMenuBinding.inflate(
                    LayoutInflater.from(getContext()), parent, false
            );

            convertView = binding.getRoot();
            holder = new ViewHolder(binding);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        HomeMenuItem option = getItem(position);

        if (option != null) {
            holder.binding.imgvOptionIcon.setImageDrawable(MenuUtilities.getIconByTag(option.getTAG(), getContext()));
            holder.binding.txvOptionName.setText(option.getName());
        }
        return convertView;
    }

    private static class ViewHolder {

        final ItemSliderHomeMenuBinding binding;

        ViewHolder(ItemSliderHomeMenuBinding binding) {
            this.binding = binding;
        }
    }
}