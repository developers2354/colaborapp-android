package com.coppel.rhconecta.dev.views.customviews;

import android.content.Context;
import android.util.AttributeSet;

/**
 * Custom view for displaying header titles in expenses lists.
 * Extends {@link HeaderTitlesList} to reuse all shared functionality.
 */
public class HeaderTitlesExpensesList extends HeaderTitlesList {

    public HeaderTitlesExpensesList(Context context) {
        super(context);
    }

    public HeaderTitlesExpensesList(Context context, AttributeSet attrs) {
        super(context, attrs);
    }
}
