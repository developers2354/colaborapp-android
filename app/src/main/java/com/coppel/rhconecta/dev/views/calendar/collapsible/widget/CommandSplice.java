package com.coppel.rhconecta.dev.views.calendar.collapsible.widget;

import com.coppel.rhconecta.dev.views.calendar.collapsible.data.Day;

/**
 * Callback interface for day selection in CollapsibleCalendar.
 * Migrated from collapsiblecalendarview library to app module.
 */
public interface CommandSplice {
    void action(Day daySelected);
}
