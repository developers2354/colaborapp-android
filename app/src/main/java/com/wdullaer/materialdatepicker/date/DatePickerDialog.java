/*
 * Copyright (C) 2013 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.wdullaer.materialdatepicker.date;

import android.app.Activity;
import android.app.Dialog;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import android.view.View;
import android.view.Window;

import com.coppel.rhconecta.dev.R;
import com.wdullaer.materialdatepicker.Utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Dialog allowing users to select a date.
 *
 * <p>Extends {@link BaseDatePickerDialog} which holds all shared state and logic.
 * This class only contains what is unique to the standard (non-holiday) picker:
 * the {@code enableNewStyle} flag, the custom title formatter, and the single-date
 * callback.</p>
 */
public class DatePickerDialog extends BaseDatePickerDialog {

    public enum Version {
        VERSION_1,
        VERSION_2
    }

    public enum ScrollOrientation {
        HORIZONTAL,
        VERTICAL
    }

    // -------------------------------------------------------------------------
    // Exclusive to DatePickerDialog: new-style flag and title formatters
    // -------------------------------------------------------------------------
    private boolean enableNewStyle = false;
    private final SimpleDateFormat dayFormater = new SimpleDateFormat("EEEE", Locale.getDefault());
    private final SimpleDateFormat monthFormater = new SimpleDateFormat("MMM", Locale.getDefault());
    private final SimpleDateFormat numberDayFormater = new SimpleDateFormat("dd", Locale.getDefault());

    // -------------------------------------------------------------------------
    // Callback
    // -------------------------------------------------------------------------
    private OnDateSetListener mCallBack;

    /**
     * The callback used to indicate the user is done filling in the date.
     */
    public interface OnDateSetListener {

        /**
         * @param view        The view associated with this listener.
         * @param year        The year that was set.
         * @param monthOfYear The month that was set (0-11) for compatibility
         *                    with {@link java.util.Calendar}.
         * @param dayOfMonth  The day of the month that was set.
         */
        void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth);
    }

    /**
     * The callback used to notify other date picker components of a change in selected date.
     */
    @SuppressWarnings("WeakerAccess")
    public interface OnDateChangedListener {
        void onDateChanged();
    }

    public DatePickerDialog() {
        // Empty constructor required for dialog fragment.
    }

    // =========================================================================
    // Factory methods
    // =========================================================================

    /**
     * Create a new DatePickerDialog instance with a specific initial selection.
     */
    public static DatePickerDialog newInstance(OnDateSetListener callBack, int year, int monthOfYear, int dayOfMonth) {
        DatePickerDialog ret = new DatePickerDialog();
        ret.initialize(callBack, year, monthOfYear, dayOfMonth);
        return ret;
    }

    /**
     * Create a new DatePickerDialog instance initialised to the current system date.
     */
    @SuppressWarnings("unused")
    public static DatePickerDialog newInstance(OnDateSetListener callback) {
        Calendar now = Calendar.getInstance();
        return DatePickerDialog.newInstance(callback, now);
    }

    /**
     * Create a new DatePickerDialog instance with a specific initial selection.
     */
    @SuppressWarnings("unused")
    public static DatePickerDialog newInstance(OnDateSetListener callback, Calendar initialSelection) {
        DatePickerDialog ret = new DatePickerDialog();
        ret.initialize(callback, initialSelection);
        return ret;
    }

    // =========================================================================
    // Initialization (typed overloads that capture the callback)
    // =========================================================================

    public void initialize(OnDateSetListener callBack, Calendar initialSelection) {
        mCallBack = callBack;
        super.initialize(initialSelection);
    }

    public void initialize(OnDateSetListener callBack, int year, int monthOfYear, int dayOfMonth) {
        mCallBack = callBack;
        super.initialize(year, monthOfYear, dayOfMonth);
    }

    // =========================================================================
    // BaseDatePickerDialog hook implementations
    // =========================================================================

    @Override
    protected int getLayoutResId() {
        return R.layout.mdtp_date_picker_dialog_v2;
    }

    @Override
    protected void onViewInflated(View view, Activity activity) {
        // Set title text color
        if (titleCustomCalendar != null) {
            titleCustomCalendar.setTextColor(ContextCompat.getColor(activity, R.color.textWhiteBubble));
        }

        // Background color
        int bgColorResource = mThemeDark
                ? R.color.mdtp_date_picker_view_animator_dark_theme
                : R.color.mdtp_date_picker_view_animator;
        view.setBackgroundColor(ContextCompat.getColor(activity, bgColorResource));

        // Create pickers
        mDayPickerView = new DayPickerGroup(activity, this, enableNewStyle);
        mYearPickerView = new YearPickerView(activity, this);

        // Wire animator
        mAnimator = view.findViewById(R.id.mdtp_animator_base);
        mAnimator.addView(mDayPickerView);
        mAnimator.addView(mYearPickerView);
    }

    @Override
    protected void onOkButtonClicked() {
        notifyOnDateListener();
        dismiss();
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }

    // =========================================================================
    // Notification
    // =========================================================================

    @Override
    public void notifyOnDateListener() {
        if (mCallBack != null) {
            mCallBack.onDateSet(DatePickerDialog.this,
                    mCalendar.get(Calendar.YEAR),
                    mCalendar.get(Calendar.MONTH),
                    mCalendar.get(Calendar.DAY_OF_MONTH));
        }
    }

    // =========================================================================
    // Exclusive feature: new-style flag
    // =========================================================================

    public void enableNewStyle(boolean enable) {
        enableNewStyle = enable;
    }

    // =========================================================================
    // Exclusive feature: custom title generator (VERSION_2 header)
    // =========================================================================

    private String generateTitle() {
        StringBuilder st = new StringBuilder();
        Date date = mCalendar.getTime();
        String temp = dayFormater.format(date);
        st.append(temp.substring(0, 1).toUpperCase());
        st.append(temp.substring(1)).append(". ");
        temp = monthFormater.format(date);
        st.append(temp.substring(0, 1).toUpperCase())
                .append(temp.substring(1))
                .append(" ")
                .append(numberDayFormater.format(date));
        return st.toString();
    }

    /**
     * Overrides the base {@code updateDisplay} to use the custom title generator
     * for VERSION_2 instead of the plain {@code VERSION_2_FORMAT}.
     */
    @Override
    protected void updateDisplay(boolean announce) {
        // Let the base handle everything, then patch the VERSION_2 day text
        super.updateDisplay(announce);
        if (mVersion == Version.VERSION_2 && mSelectedDayTextView != null) {
            mSelectedDayTextView.setText(generateTitle());
        }
    }

    // =========================================================================
    // Callback accessor
    // =========================================================================

    @SuppressWarnings("unused")
    public void setOnDateSetListener(OnDateSetListener listener) {
        mCallBack = listener;
    }

    @SuppressWarnings("unused")
    public OnDateSetListener getOnDateSetListener() {
        return mCallBack;
    }
}
