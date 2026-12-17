package com.coppel.rhconecta.dev.views.adapters;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.appcompat.content.res.AppCompatResources;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.resources.db.models.HomeMenuItem;
import com.coppel.rhconecta.dev.views.utils.AppConstants;
import com.coppel.rhconecta.dev.views.utils.MenuUtilities;

import java.util.List;

/**
 * Menu adapter for the Payroll Voucher section.
 * Extends {@link BaseMenuRecyclerAdapter}; overrides {@link #getIconDrawable(int)} to
 * substitute a dedicated payroll icon when the item tag matches
 * {@link AppConstants#OPTION_PAYROLL_VOUCHER}.
 */
public class PayrollVoucherMenuRecyclerAdapter extends BaseMenuRecyclerAdapter {

    public PayrollVoucherMenuRecyclerAdapter(Context context, List<HomeMenuItem> menu, int spanCount) {
        super(context, menu, spanCount);
    }

    @Override
    protected Drawable getIconDrawable(int position) {
        if (menu.get(position).getTAG().equals(AppConstants.OPTION_PAYROLL_VOUCHER)) {
            return AppCompatResources.getDrawable(context, R.drawable.ic_payroll_menu);
        }
        return MenuUtilities.getIconByTag(menu.get(position).getTAG(), context);
    }
}
