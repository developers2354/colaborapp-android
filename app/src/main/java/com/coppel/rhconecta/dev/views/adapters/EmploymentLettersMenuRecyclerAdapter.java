package com.coppel.rhconecta.dev.views.adapters;

import android.content.Context;
import android.graphics.drawable.Drawable;

import com.coppel.rhconecta.dev.resources.db.models.HomeMenuItem;
import com.coppel.rhconecta.dev.views.utils.MenuUtilities;

import java.util.List;

/**
 * Menu adapter for the Employment Letters section.
 * Extends {@link BaseMenuRecyclerAdapter}; icon resolution is delegated to
 * {@link MenuUtilities#getIconByTag(String, Context)}.
 */
public class EmploymentLettersMenuRecyclerAdapter extends BaseMenuRecyclerAdapter {

    public EmploymentLettersMenuRecyclerAdapter(Context context, List<HomeMenuItem> menu, int spanCount) {
        super(context, menu, spanCount);
    }

    @Override
    protected Drawable getIconDrawable(int position) {
        return MenuUtilities.getIconByTag(menu.get(position).getTAG(), context);
    }
}
