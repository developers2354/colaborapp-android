package com.coppel.rhconecta.dev.views.calendar.collapsible.data;

import android.os.Parcel;
import android.os.Parcelable;

import java.io.Serializable;

public class Day implements Parcelable, Serializable {

    private int mYear;
    private int mMonth;
    private int mDay;
    private int hasSplice;
    /** Vacaciones: el dia es medio dia (se pinta solo con borde). */
    private boolean halfDay;

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Day)) return false;
        Day day = (Day) obj;
        return day.mYear == this.mYear && day.mMonth == this.mMonth && day.mDay == this.mDay;
    }

    @Override
    public int hashCode() {
        int result = mYear;
        result = 31 * result + mMonth;
        result = 31 * result + mDay;
        return result;
    }

    public Day(int year, int month, int day) {
        this.mYear = year;
        this.mMonth = month;
        this.mDay = day;
    }

    public Day(int mYear, int mMonth, int mDay, int hasSplice) {
        this.mYear = mYear;
        this.mMonth = mMonth;
        this.mDay = mDay;
        this.hasSplice = hasSplice;
    }

    public int getMonth() { return mMonth; }
    public int getYear()  { return mYear; }
    public int getDay()   { return mDay; }

    public int getHasSplice() { return hasSplice; }
    public void setHasSplice(int hasSplice) { this.hasSplice = hasSplice; }

    public boolean isHalfDay() { return halfDay; }
    public void setHalfDay(boolean halfDay) { this.halfDay = halfDay; }

    public Day(Parcel in) {
        int[] data = in.createIntArray();
        this.mYear    = data[0];
        this.mMonth   = data[1];
        this.mDay     = data[2];
        this.hasSplice = data[3];
        this.halfDay  = data.length > 4 && data[4] == 1;
    }

    @Override
    public int describeContents() { return 0; }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeIntArray(new int[]{this.mYear, this.mMonth, this.mDay, this.hasSplice, this.halfDay ? 1 : 0});
    }

    public static final Parcelable.Creator<Day> CREATOR = new Parcelable.Creator<Day>() {
        public Day createFromParcel(Parcel in) { return new Day(in); }
        public Day[] newArray(int size)        { return new Day[size]; }
    };
}
