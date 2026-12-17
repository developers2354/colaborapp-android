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

import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.DialogFragment;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import android.text.format.DateFormat;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.wdullaer.materialdatepicker.HapticFeedbackController;
import com.coppel.rhconecta.dev.R;
import com.wdullaer.materialdatepicker.TypefaceHelper;
import com.wdullaer.materialdatepicker.Utils;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Abstract base class for date picker dialogs.
 *
 * <p>Contains all shared state, lifecycle methods, configuration setters/getters,
 * and UI wiring that is common to both {@link DatePickerDialog} and
 * {@code DatePickerHolidayDialog}. Subclasses only need to provide:</p>
 * <ul>
 *   <li>{@link #getLayoutResId()} — the layout to inflate</li>
 *   <li>{@link #onViewInflated(View, Activity)} — subclass-specific view setup</li>
 *   <li>{@link #onOkButtonClicked()} — what happens when the user taps OK</li>
 * </ul>
 */
public abstract class BaseDatePickerDialog extends DialogFragment
        implements OnClickListener, DatePickerController {

    // -------------------------------------------------------------------------
    // View-state constants
    // -------------------------------------------------------------------------
    protected static final int UNINITIALIZED = -1;
    protected static final int MONTH_AND_DAY_VIEW = 0;
    protected static final int YEAR_VIEW = 1;

    // -------------------------------------------------------------------------
    // Bundle keys (shared by both subclasses)
    // -------------------------------------------------------------------------
    protected static final String KEY_SELECTED_YEAR = "year";
    protected static final String KEY_SELECTED_MONTH = "month";
    protected static final String KEY_SELECTED_DAY = "day";
    protected static final String KEY_LIST_POSITION = "list_position";
    protected static final String KEY_WEEK_START = "week_start";
    protected static final String KEY_CURRENT_VIEW = "current_view";
    protected static final String KEY_LIST_POSITION_OFFSET = "list_position_offset";
    protected static final String KEY_HIGHLIGHTED_DAYS = "highlighted_days";
    protected static final String KEY_THEME_DARK = "theme_dark";
    protected static final String KEY_THEME_DARK_CHANGED = "theme_dark_changed";
    protected static final String KEY_ACCENT = "accent";
    protected static final String KEY_VIBRATE = "vibrate";
    protected static final String KEY_DISMISS = "dismiss";
    protected static final String KEY_AUTO_DISMISS = "auto_dismiss";
    protected static final String KEY_DEFAULT_VIEW = "default_view";
    protected static final String KEY_TITLE = "title";
    protected static final String KEY_OK_RESID = "ok_resid";
    protected static final String KEY_OK_STRING = "ok_string";
    protected static final String KEY_OK_COLOR = "ok_color";
    protected static final String KEY_CANCEL_RESID = "cancel_resid";
    protected static final String KEY_CANCEL_STRING = "cancel_string";
    protected static final String KEY_CANCEL_COLOR = "cancel_color";
    protected static final String KEY_VERSION = "version";
    protected static final String KEY_TIMEZONE = "timezone";
    protected static final String KEY_DATERANGELIMITER = "daterangelimiter";
    protected static final String KEY_SCROLL_ORIENTATION = "scrollorientation";
    protected static final String KEY_LOCALE = "locale";

    protected static final int ANIMATION_DURATION = 300;
    protected static final int ANIMATION_DELAY = 500;

    // -------------------------------------------------------------------------
    // Date formatters
    // -------------------------------------------------------------------------
    protected SimpleDateFormat YEAR_FORMAT = new SimpleDateFormat("yyyy", Locale.getDefault());
    protected SimpleDateFormat MONTH_FORMAT = new SimpleDateFormat("MMM", Locale.getDefault());
    protected SimpleDateFormat DAY_FORMAT = new SimpleDateFormat("dd", Locale.getDefault());
    protected SimpleDateFormat VERSION_2_FORMAT = new SimpleDateFormat("EEE, MMM d", Locale.getDefault());

    // -------------------------------------------------------------------------
    // State fields
    // -------------------------------------------------------------------------
    protected Calendar mCalendar = Utils.trimToMidnight(Calendar.getInstance(getTimeZone()));
    protected HashSet<DatePickerDialog.OnDateChangedListener> mListeners = new HashSet<>();
    protected DialogInterface.OnCancelListener mOnCancelListener;
    protected DialogInterface.OnDismissListener mOnDismissListener;

    // -------------------------------------------------------------------------
    // Views
    // -------------------------------------------------------------------------
    protected View view;
    protected AccessibleDateAnimator mAnimator;
    protected TextView mDatePickerHeaderView;
    protected LinearLayout mMonthAndDayView;
    protected TextView mSelectedMonthTextView;
    protected TextView mSelectedDayTextView;
    protected TextView mYearView;
    protected DayPickerGroup mDayPickerView;
    protected YearPickerView mYearPickerView;
    protected TextView titleCustomCalendar;

    // -------------------------------------------------------------------------
    // Configuration
    // -------------------------------------------------------------------------
    protected String titleCustom;
    protected int mCurrentView = UNINITIALIZED;
    protected int mWeekStart = mCalendar.getFirstDayOfWeek();
    protected String mTitle;
    protected HashSet<Calendar> highlightedDays = new HashSet<>();
    protected boolean mThemeDark = false;
    protected boolean mThemeDarkChanged = false;
    protected int mAccentColor = -1;
    protected boolean mVibrate = true;
    protected boolean mDismissOnPause = false;
    protected boolean mAutoDismiss = false;
    protected int mDefaultView = MONTH_AND_DAY_VIEW;
    protected int mOkResid = R.string.mdtp_ok;
    protected String mOkString;
    protected int mOkColor = -1;
    protected int mCancelResid = R.string.mdtp_cancel;
    protected String mCancelString;
    protected int mCancelColor = -1;
    protected DatePickerDialog.Version mVersion;
    protected DatePickerDialog.ScrollOrientation mScrollOrientation;
    protected TimeZone mTimezone;
    protected Locale mLocale = Locale.getDefault();
    protected DefaultDateRangeLimiter mDefaultLimiter = new DefaultDateRangeLimiter();
    protected DateRangeLimiter mDateRangeLimiter = mDefaultLimiter;
    protected HapticFeedbackController mHapticFeedbackController;
    protected boolean mDelayAnimation = true;

    // Accessibility strings
    protected String mDayPickerDescription;
    protected String mSelectDay;
    protected String mYearPickerDescription;
    protected String mSelectYear;

    // =========================================================================
    // Abstract hook methods — subclasses must implement these
    // =========================================================================

    /** Returns the layout resource ID to inflate for this dialog. */
    protected abstract int getLayoutResId();

    /**
     * Called after the shared views have been found and the common setup is done.
     * Subclasses use this to find and configure their own views, set up their
     * DayPickerGroup variant, and wire their specific buttons.
     *
     * @param view     the inflated root view
     * @param activity the host activity
     */
    protected abstract void onViewInflated(View view, Activity activity);

    /** Called when the user taps the OK button. */
    protected abstract void onOkButtonClicked();

    // =========================================================================
    // Initialization helpers (called by subclass factory methods)
    // =========================================================================

    public void initialize(Calendar initialSelection) {
        mCalendar = Utils.trimToMidnight((Calendar) initialSelection.clone());
        mScrollOrientation = null;
        //noinspection deprecation
        setTimeZone(mCalendar.getTimeZone());
        mVersion = Build.VERSION.SDK_INT < Build.VERSION_CODES.M
                ? DatePickerDialog.Version.VERSION_1
                : DatePickerDialog.Version.VERSION_2;
    }

    public void initialize(int year, int monthOfYear, int dayOfMonth) {
        Calendar cal = Calendar.getInstance(getTimeZone());
        cal.set(Calendar.YEAR, year);
        cal.set(Calendar.MONTH, monthOfYear);
        cal.set(Calendar.DAY_OF_MONTH, dayOfMonth);
        initialize(cal);
    }

    // =========================================================================
    // Lifecycle
    // =========================================================================

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final Activity activity = getActivity();
        activity.getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        mCurrentView = UNINITIALIZED;
        if (savedInstanceState != null) {
            mCalendar.set(Calendar.YEAR, savedInstanceState.getInt(KEY_SELECTED_YEAR));
            mCalendar.set(Calendar.MONTH, savedInstanceState.getInt(KEY_SELECTED_MONTH));
            mCalendar.set(Calendar.DAY_OF_MONTH, savedInstanceState.getInt(KEY_SELECTED_DAY));
            mDefaultView = savedInstanceState.getInt(KEY_DEFAULT_VIEW);
        }
        if (Build.VERSION.SDK_INT < 18) {
            VERSION_2_FORMAT = new SimpleDateFormat(
                    activity.getResources().getString(R.string.mdtp_date_v2_daymonthyear), mLocale);
        } else {
            VERSION_2_FORMAT = new SimpleDateFormat(
                    DateFormat.getBestDateTimePattern(mLocale, "EEEE MMMM dd"), mLocale);
        }
        VERSION_2_FORMAT.setTimeZone(getTimeZone());
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SELECTED_YEAR, mCalendar.get(Calendar.YEAR));
        outState.putInt(KEY_SELECTED_MONTH, mCalendar.get(Calendar.MONTH));
        outState.putInt(KEY_SELECTED_DAY, mCalendar.get(Calendar.DAY_OF_MONTH));
        outState.putInt(KEY_WEEK_START, mWeekStart);
        outState.putInt(KEY_CURRENT_VIEW, mCurrentView);
        int listPosition = -1;
        if (mCurrentView == MONTH_AND_DAY_VIEW) {
            listPosition = mDayPickerView.getMostVisiblePosition();
        } else if (mCurrentView == YEAR_VIEW) {
            listPosition = mYearPickerView.getFirstVisiblePosition();
            outState.putInt(KEY_LIST_POSITION_OFFSET, mYearPickerView.getFirstPositionOffset());
        }
        outState.putInt(KEY_LIST_POSITION, listPosition);
        outState.putSerializable(KEY_HIGHLIGHTED_DAYS, highlightedDays);
        outState.putBoolean(KEY_THEME_DARK, mThemeDark);
        outState.putBoolean(KEY_THEME_DARK_CHANGED, mThemeDarkChanged);
        outState.putInt(KEY_ACCENT, mAccentColor);
        outState.putBoolean(KEY_VIBRATE, mVibrate);
        outState.putBoolean(KEY_DISMISS, mDismissOnPause);
        outState.putBoolean(KEY_AUTO_DISMISS, mAutoDismiss);
        outState.putInt(KEY_DEFAULT_VIEW, mDefaultView);
        outState.putString(KEY_TITLE, mTitle);
        outState.putInt(KEY_OK_RESID, mOkResid);
        outState.putString(KEY_OK_STRING, mOkString);
        outState.putInt(KEY_OK_COLOR, mOkColor);
        outState.putInt(KEY_CANCEL_RESID, mCancelResid);
        outState.putString(KEY_CANCEL_STRING, mCancelString);
        outState.putInt(KEY_CANCEL_COLOR, mCancelColor);
        outState.putSerializable(KEY_VERSION, mVersion);
        outState.putSerializable(KEY_SCROLL_ORIENTATION, mScrollOrientation);
        outState.putSerializable(KEY_TIMEZONE, mTimezone);
        outState.putParcelable(KEY_DATERANGELIMITER, mDateRangeLimiter);
        outState.putSerializable(KEY_LOCALE, mLocale);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        int listPosition = -1;
        int listPositionOffset = 0;
        int currentView = mDefaultView;

        if (mScrollOrientation == null) {
            mScrollOrientation = mVersion == DatePickerDialog.Version.VERSION_1
                    ? DatePickerDialog.ScrollOrientation.VERTICAL
                    : DatePickerDialog.ScrollOrientation.HORIZONTAL;
        }

        if (savedInstanceState != null) {
            mWeekStart = savedInstanceState.getInt(KEY_WEEK_START);
            currentView = savedInstanceState.getInt(KEY_CURRENT_VIEW);
            listPosition = savedInstanceState.getInt(KEY_LIST_POSITION);
            listPositionOffset = savedInstanceState.getInt(KEY_LIST_POSITION_OFFSET);
            //noinspection unchecked
            highlightedDays = (HashSet<Calendar>) savedInstanceState.getSerializable(KEY_HIGHLIGHTED_DAYS);
            mThemeDark = savedInstanceState.getBoolean(KEY_THEME_DARK);
            mThemeDarkChanged = savedInstanceState.getBoolean(KEY_THEME_DARK_CHANGED);
            mAccentColor = savedInstanceState.getInt(KEY_ACCENT);
            mVibrate = savedInstanceState.getBoolean(KEY_VIBRATE);
            mDismissOnPause = savedInstanceState.getBoolean(KEY_DISMISS);
            mAutoDismiss = savedInstanceState.getBoolean(KEY_AUTO_DISMISS);
            mTitle = savedInstanceState.getString(KEY_TITLE);
            mOkResid = savedInstanceState.getInt(KEY_OK_RESID);
            mOkString = savedInstanceState.getString(KEY_OK_STRING);
            mOkColor = savedInstanceState.getInt(KEY_OK_COLOR);
            mCancelResid = savedInstanceState.getInt(KEY_CANCEL_RESID);
            mCancelString = savedInstanceState.getString(KEY_CANCEL_STRING);
            mCancelColor = savedInstanceState.getInt(KEY_CANCEL_COLOR);
            mVersion = (DatePickerDialog.Version) savedInstanceState.getSerializable(KEY_VERSION);
            mScrollOrientation = (DatePickerDialog.ScrollOrientation) savedInstanceState.getSerializable(KEY_SCROLL_ORIENTATION);
            mTimezone = (TimeZone) savedInstanceState.getSerializable(KEY_TIMEZONE);
            mDateRangeLimiter = savedInstanceState.getParcelable(KEY_DATERANGELIMITER);

            /*
             * We need to update some variables when setting the locale, so use the setter rather
             * than a plain assignment.
             */
            setLocale((Locale) savedInstanceState.getSerializable(KEY_LOCALE));

            /*
             * If the user supplied a custom limiter, we need to create a new default one to
             * prevent null pointer exceptions on the configuration methods.
             * If the user did not supply a custom limiter we need to ensure both mDefaultLimiter
             * and mDateRangeLimiter are the same reference, so that the config methods actually
             * affect the behaviour of the picker.
             */
            if (mDateRangeLimiter instanceof DefaultDateRangeLimiter) {
                mDefaultLimiter = (DefaultDateRangeLimiter) mDateRangeLimiter;
            } else {
                mDefaultLimiter = new DefaultDateRangeLimiter();
            }
        }

        mDefaultLimiter.setController(this);

        view = inflater.inflate(getLayoutResId(), container, false);

        // Round the initial selection if necessary
        mCalendar = mDateRangeLimiter.setToNearestDate(mCalendar);

        // Find shared views
        titleCustomCalendar = view.findViewById(R.id.titleCustomCalendar);
        mDatePickerHeaderView = view.findViewById(R.id.mdtp_date_picker_header);
        mMonthAndDayView = view.findViewById(R.id.mdtp_date_picker_month_and_day);
        mMonthAndDayView.setOnClickListener(this);
        mSelectedMonthTextView = view.findViewById(R.id.mdtp_date_picker_month_v1);
        mSelectedDayTextView = view.findViewById(R.id.mdtp_date_picker_day);
        mYearView = view.findViewById(R.id.mdtp_date_picker_year);
        mYearView.setOnClickListener(this);

        if (titleCustomCalendar != null) {
            titleCustomCalendar.setText(titleCustom);
        }

        final Activity activity = getActivity();

        // Let the subclass create its DayPickerGroup variant and configure its own views
        onViewInflated(view, activity);

        // if theme mode has not been set by java code, check if it is specified in Style.xml
        if (!mThemeDarkChanged) {
            mThemeDark = Utils.isDarkTheme(activity, mThemeDark);
        }

        Resources res = getResources();
        mDayPickerDescription = res.getString(R.string.mdtp_day_picker_description);
        mSelectDay = res.getString(R.string.mdtp_select_day);
        mYearPickerDescription = res.getString(R.string.mdtp_year_picker_description);
        mSelectYear = res.getString(R.string.mdtp_select_year);

        // Animator setup (subclass must have set mAnimator and added mDayPickerView/mYearPickerView)
        mAnimator.setDateMillis(mCalendar.getTimeInMillis());
        Animation animIn = new AlphaAnimation(0.0f, 1.0f);
        animIn.setDuration(ANIMATION_DURATION);
        mAnimator.setInAnimation(animIn);
        Animation animOut = new AlphaAnimation(1.0f, 0.0f);
        animOut.setDuration(ANIMATION_DURATION);
        mAnimator.setOutAnimation(animOut);

        // OK button
        String buttonTypeface = activity.getResources().getString(R.string.mdtp_button_typeface);
        Button okButton = view.findViewById(R.id.mdtp_ok);
        okButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                tryVibrate();
                onOkButtonClicked();
            }
        });
        okButton.setTypeface(TypefaceHelper.get(activity, buttonTypeface));

        // Cancel button
        Button cancelButton = view.findViewById(R.id.mdtp_cancel);
        cancelButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                tryVibrate();
                if (getDialog() != null) getDialog().cancel();
            }
        });
        cancelButton.setTypeface(TypefaceHelper.get(activity, buttonTypeface));
        cancelButton.setVisibility(isCancelable() ? View.VISIBLE : View.GONE);

        // Accent color
        if (mAccentColor == -1) {
            mAccentColor = Utils.getAccentColorFromThemeIfAvailable(getActivity());
        }
        if (mDatePickerHeaderView != null) {
            mDatePickerHeaderView.setBackgroundColor(Utils.darkenColor(mAccentColor));
        }

        if (getDialog() == null) {
            view.findViewById(R.id.mdtp_done_background).setVisibility(View.GONE);
        }

        updateDisplay(false);
        setCurrentView(currentView);

        if (listPosition != -1) {
            if (currentView == MONTH_AND_DAY_VIEW) {
                mDayPickerView.postSetSelection(listPosition);
            } else if (currentView == YEAR_VIEW) {
                mYearPickerView.postSetSelectionFromTop(listPosition, listPositionOffset);
            }
        }

        mHapticFeedbackController = new HapticFeedbackController(activity);
        return view;
    }

    @Override
    public void onConfigurationChanged(final Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        ViewGroup viewGroup = (ViewGroup) getView();
        if (viewGroup != null) {
            viewGroup.removeAllViewsInLayout();
            View v = onCreateView(getActivity().getLayoutInflater(), viewGroup, null);
            viewGroup.addView(v);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        mHapticFeedbackController.start();
    }

    @Override
    public void onPause() {
        super.onPause();
        mHapticFeedbackController.stop();
        if (mDismissOnPause) dismiss();
    }

    @Override
    public void onCancel(DialogInterface dialog) {
        super.onCancel(dialog);
        if (mOnCancelListener != null) mOnCancelListener.onCancel(dialog);
    }

    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        if (mOnDismissListener != null) mOnDismissListener.onDismiss(dialog);
    }

    // =========================================================================
    // Internal view logic
    // =========================================================================

    protected void setCurrentView(final int viewIndex) {
        long millis = mCalendar.getTimeInMillis();

        switch (viewIndex) {
            case MONTH_AND_DAY_VIEW:
                mDayPickerView.onDateChanged();
                if (mCurrentView != viewIndex) {
                    mMonthAndDayView.setSelected(true);
                    mYearView.setSelected(false);
                    mAnimator.setDisplayedChild(MONTH_AND_DAY_VIEW);
                    mCurrentView = viewIndex;
                }
                if (mVersion == DatePickerDialog.Version.VERSION_1) {
                    ObjectAnimator pulseAnimator = Utils.getPulseAnimator(mMonthAndDayView, 0.9f, 1.05f);
                    if (mDelayAnimation) {
                        pulseAnimator.setStartDelay(ANIMATION_DELAY);
                        mDelayAnimation = false;
                    }
                    pulseAnimator.start();
                }
                int flags = DateUtils.FORMAT_SHOW_DATE;
                String dayString = DateUtils.formatDateTime(getActivity(), millis, flags);
                mAnimator.setContentDescription(mDayPickerDescription + ": " + dayString);
                Utils.tryAccessibilityAnnounce(mAnimator, mSelectDay);
                break;

            case YEAR_VIEW:
                mYearPickerView.onDateChanged();
                if (mCurrentView != viewIndex) {
                    mMonthAndDayView.setSelected(false);
                    mYearView.setSelected(true);
                    mAnimator.setDisplayedChild(YEAR_VIEW);
                    mCurrentView = viewIndex;
                }
                if (mVersion == DatePickerDialog.Version.VERSION_1) {
                    ObjectAnimator pulseAnimator = Utils.getPulseAnimator(mYearView, 0.85f, 1.1f);
                    if (mDelayAnimation) {
                        pulseAnimator.setStartDelay(ANIMATION_DELAY);
                        mDelayAnimation = false;
                    }
                    pulseAnimator.start();
                }
                CharSequence yearString = YEAR_FORMAT.format(millis);
                mAnimator.setContentDescription(mYearPickerDescription + ": " + yearString);
                Utils.tryAccessibilityAnnounce(mAnimator, mSelectYear);
                break;
        }
    }

    protected void updateDisplay(boolean announce) {
        mYearView.setText(YEAR_FORMAT.format(mCalendar.getTime()));

        if (mVersion == DatePickerDialog.Version.VERSION_1) {
            if (mDatePickerHeaderView != null) {
                if (mTitle != null) {
                    mDatePickerHeaderView.setText(mTitle);
                } else {
                    mDatePickerHeaderView.setText(mCalendar.getDisplayName(
                            Calendar.DAY_OF_WEEK, Calendar.LONG, mLocale));
                }
            }
            if (mSelectedMonthTextView == null) {
                mSelectedMonthTextView = view.findViewById(R.id.mdtp_date_picker_month_v1);
            }
            if (mSelectedMonthTextView != null) {
                mSelectedMonthTextView.setText(MONTH_FORMAT.format(mCalendar.getTime()));
            }
            if (mSelectedDayTextView != null) {
                mSelectedDayTextView.setText(DAY_FORMAT.format(mCalendar.getTime()));
            }
        }

        if (mVersion == DatePickerDialog.Version.VERSION_2) {
            if (mSelectedDayTextView != null) {
                mSelectedDayTextView.setText(VERSION_2_FORMAT.format(mCalendar.getTime()));
            }
            if (mDatePickerHeaderView != null) {
                if (mTitle != null) {
                    mDatePickerHeaderView.setText(mTitle.toUpperCase(mLocale));
                } else {
                    mDatePickerHeaderView.setVisibility(View.GONE);
                }
            }
        }

        // Accessibility
        long millis = mCalendar.getTimeInMillis();
        mAnimator.setDateMillis(millis);
        int flags = DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_NO_YEAR;
        String monthAndDayText = DateUtils.formatDateTime(getActivity(), millis, flags);
        mMonthAndDayView.setContentDescription(monthAndDayText);

        if (announce) {
            flags = DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR;
            String fullDateText = DateUtils.formatDateTime(getActivity(), millis, flags);
            Utils.tryAccessibilityAnnounce(mAnimator, fullDateText);
        }
    }

    private Calendar adjustDayInMonthIfNeeded(Calendar calendar) {
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        if (day > daysInMonth) {
            calendar.set(Calendar.DAY_OF_MONTH, daysInMonth);
        }
        return mDateRangeLimiter.setToNearestDate(calendar);
    }

    private void updatePickers() {
        for (DatePickerDialog.OnDateChangedListener listener : mListeners) {
            listener.onDateChanged();
        }
    }

    // =========================================================================
    // DatePickerController implementation
    // =========================================================================

    @Override
    public void onClick(View v) {
        tryVibrate();
        if (v.getId() == R.id.mdtp_date_picker_year) {
            setCurrentView(YEAR_VIEW);
        } else if (v.getId() == R.id.mdtp_date_picker_month_and_day) {
            setCurrentView(MONTH_AND_DAY_VIEW);
        }
    }

    @Override
    public void onYearSelected(int year) {
        mCalendar.set(Calendar.YEAR, year);
        mCalendar = adjustDayInMonthIfNeeded(mCalendar);
        updatePickers();
        setCurrentView(MONTH_AND_DAY_VIEW);
        updateDisplay(true);
    }

    @Override
    public void onDayOfMonthSelected(int year, int month, int day) {
        mCalendar.set(Calendar.YEAR, year);
        mCalendar.set(Calendar.MONTH, month);
        mCalendar.set(Calendar.DAY_OF_MONTH, day);
        updatePickers();
        updateDisplay(true);
        if (mAutoDismiss) {
            notifyOnDateListener();
            dismiss();
        }
    }

    @Override
    public MonthAdapter.CalendarDay getSelectedDay() {
        return new MonthAdapter.CalendarDay(mCalendar, getTimeZone());
    }

    @Override
    public Calendar getStartDate() {
        return mDateRangeLimiter.getStartDate();
    }

    @Override
    public Calendar getEndDate() {
        return mDateRangeLimiter.getEndDate();
    }

    @Override
    public int getMinYear() {
        return mDateRangeLimiter.getMinYear();
    }

    @Override
    public int getMaxYear() {
        return mDateRangeLimiter.getMaxYear();
    }

    @Override
    public boolean isOutOfRange(int year, int month, int day) {
        return mDateRangeLimiter.isOutOfRange(year, month, day);
    }

    @Override
    public int getFirstDayOfWeek() {
        return mWeekStart;
    }

    @Override
    public boolean isHighlighted(int year, int month, int day) {
        Calendar date = Calendar.getInstance(getTimeZone());
        date.set(Calendar.YEAR, year);
        date.set(Calendar.MONTH, month);
        date.set(Calendar.DAY_OF_MONTH, day);
        Utils.trimToMidnight(date);
        return highlightedDays.contains(date);
    }

    @Override
    public void registerOnDateChangedListener(DatePickerDialog.OnDateChangedListener listener) {
        mListeners.add(listener);
    }

    @Override
    public void unregisterOnDateChangedListener(DatePickerDialog.OnDateChangedListener listener) {
        mListeners.remove(listener);
    }

    @Override
    public void tryVibrate() {
        if (mVibrate) mHapticFeedbackController.tryVibrate();
    }

    @Override
    public TimeZone getTimeZone() {
        return mTimezone == null ? TimeZone.getDefault() : mTimezone;
    }

    @Override
    public boolean isThemeDark() {
        return mThemeDark;
    }

    @Override
    public int getAccentColor() {
        return mAccentColor;
    }

    @Override
    public DatePickerDialog.Version getVersion() {
        return mVersion;
    }

    @Override
    public DatePickerDialog.ScrollOrientation getScrollOrientation() {
        return mScrollOrientation;
    }

    @Override
    public Locale getLocale() {
        return mLocale;
    }

    // =========================================================================
    // Public notification helper
    // =========================================================================

    /**
     * Notifies the single-date callback. Subclasses call this from
     * {@link #onOkButtonClicked()} or from {@link #onDayOfMonthSelected} when
     * auto-dismiss is enabled.
     */
    protected void notifyOnDateListener() {
        // Subclasses override to call their own typed callback.
    }

    // =========================================================================
    // Configuration setters
    // =========================================================================

    public void vibrate(boolean vibrate) {
        mVibrate = vibrate;
    }

    public void dismissOnPause(boolean dismissOnPause) {
        mDismissOnPause = dismissOnPause;
    }

    @SuppressWarnings("unused")
    public void autoDismiss(boolean autoDismiss) {
        mAutoDismiss = autoDismiss;
    }

    public void setThemeDark(boolean themeDark) {
        mThemeDark = themeDark;
        mThemeDarkChanged = true;
    }

    @SuppressWarnings("unused")
    public void setAccentColor(String color) {
        mAccentColor = Color.parseColor(color);
    }

    public void setAccentColor(@ColorInt int color) {
        mAccentColor = Color.argb(255, Color.red(color), Color.green(color), Color.blue(color));
    }

    @SuppressWarnings("unused")
    public void setOkColor(String color) {
        mOkColor = Color.parseColor(color);
    }

    @SuppressWarnings("unused")
    public void setOkColor(@ColorInt int color) {
        mOkColor = Color.argb(255, Color.red(color), Color.green(color), Color.blue(color));
    }

    @SuppressWarnings("unused")
    public void setCancelColor(String color) {
        mCancelColor = Color.parseColor(color);
    }

    @SuppressWarnings("unused")
    public void setCancelColor(@ColorInt int color) {
        mCancelColor = Color.argb(255, Color.red(color), Color.green(color), Color.blue(color));
    }

    public void showYearPickerFirst(boolean yearPicker) {
        mDefaultView = yearPicker ? YEAR_VIEW : MONTH_AND_DAY_VIEW;
    }

    @SuppressWarnings("unused")
    public void setFirstDayOfWeek(int startOfWeek) {
        if (startOfWeek < Calendar.SUNDAY || startOfWeek > Calendar.SATURDAY) {
            throw new IllegalArgumentException("Value must be between Calendar.SUNDAY and " +
                    "Calendar.SATURDAY");
        }
        mWeekStart = startOfWeek;
        if (mDayPickerView != null) {
            mDayPickerView.onChange();
        }
    }

    @SuppressWarnings("unused")
    public void setYearRange(int startYear, int endYear) {
        mDefaultLimiter.setYearRange(startYear, endYear);
        if (mDayPickerView != null) {
            mDayPickerView.onChange();
        }
    }

    @SuppressWarnings("unused")
    public void setMinDate(Calendar calendar) {
        mDefaultLimiter.setMinDate(calendar);
        if (mDayPickerView != null) {
            mDayPickerView.onChange();
        }
    }

    @SuppressWarnings("unused")
    public Calendar getMinDate() {
        return mDefaultLimiter.getMinDate();
    }

    @SuppressWarnings("unused")
    public void setMaxDate(Calendar calendar) {
        mDefaultLimiter.setMaxDate(calendar);
        if (mDayPickerView != null) {
            mDayPickerView.onChange();
        }
    }

    @SuppressWarnings("unused")
    public Calendar getMaxDate() {
        return mDefaultLimiter.getMaxDate();
    }

    @SuppressWarnings("unused")
    public void setHighlightedDays(Calendar[] days) {
        for (Calendar day : days) {
            this.highlightedDays.add(Utils.trimToMidnight((Calendar) day.clone()));
        }
        if (mDayPickerView != null) mDayPickerView.onChange();
    }

    @SuppressWarnings("unused")
    public Calendar[] getHighlightedDays() {
        if (highlightedDays.isEmpty()) return null;
        Calendar[] output = highlightedDays.toArray(new Calendar[0]);
        Arrays.sort(output);
        return output;
    }

    @SuppressWarnings("unused")
    public void setSelectableDays(Calendar[] selectableDays) {
        mDefaultLimiter.setSelectableDays(selectableDays);
        if (mDayPickerView != null) mDayPickerView.onChange();
    }

    @SuppressWarnings("unused")
    public Calendar[] getSelectableDays() {
        return mDefaultLimiter.getSelectableDays();
    }

    @SuppressWarnings("unused")
    public void setDisabledDays(Calendar[] disabledDays) {
        mDefaultLimiter.setDisabledDays(disabledDays);
        if (mDayPickerView != null) mDayPickerView.onChange();
    }

    @SuppressWarnings("unused")
    public Calendar[] getDisabledDays() {
        return mDefaultLimiter.getDisabledDays();
    }

    @SuppressWarnings("unused")
    public void setDateRangeLimiter(DateRangeLimiter dateRangeLimiter) {
        mDateRangeLimiter = dateRangeLimiter;
    }

    public void setTitle(String title) {
        mTitle = title;
    }

    @SuppressWarnings("unused")
    public void setOkText(String okString) {
        mOkString = okString;
    }

    @SuppressWarnings("unused")
    public void setOkText(@StringRes int okResid) {
        mOkString = null;
        mOkResid = okResid;
    }

    @SuppressWarnings("unused")
    public void setCancelText(String cancelString) {
        mCancelString = cancelString;
    }

    @SuppressWarnings("unused")
    public void setCancelText(@StringRes int cancelResid) {
        mCancelString = null;
        mCancelResid = cancelResid;
    }

    public void setVersion(DatePickerDialog.Version version) {
        mVersion = version;
    }

    public void setScrollOrientation(DatePickerDialog.ScrollOrientation orientation) {
        mScrollOrientation = orientation;
    }

    @SuppressWarnings("DeprecatedIsStillUsed")
    @Deprecated
    public void setTimeZone(TimeZone timeZone) {
        mTimezone = timeZone;
        mCalendar.setTimeZone(timeZone);
        YEAR_FORMAT.setTimeZone(timeZone);
        MONTH_FORMAT.setTimeZone(timeZone);
        DAY_FORMAT.setTimeZone(timeZone);
    }

    public void setLocale(Locale locale) {
        mLocale = locale;
        mWeekStart = Calendar.getInstance(mTimezone, mLocale).getFirstDayOfWeek();
        YEAR_FORMAT = new SimpleDateFormat("yyyy", locale);
        MONTH_FORMAT = new SimpleDateFormat("MMM", locale);
        DAY_FORMAT = new SimpleDateFormat("dd", locale);
    }

    @SuppressWarnings("unused")
    public void setOnCancelListener(DialogInterface.OnCancelListener onCancelListener) {
        mOnCancelListener = onCancelListener;
    }

    @SuppressWarnings("unused")
    public void setOnDismissListener(DialogInterface.OnDismissListener onDismissListener) {
        mOnDismissListener = onDismissListener;
    }

    public void setCustomTitle(String title) {
        titleCustom = title;
    }
}
