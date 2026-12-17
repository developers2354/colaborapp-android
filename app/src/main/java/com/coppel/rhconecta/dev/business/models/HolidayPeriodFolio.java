package com.coppel.rhconecta.dev.business.models;

import java.io.Serializable;

public class HolidayPeriodFolio implements Serializable {

    private long idu_folio;

    public HolidayPeriodFolio(long idu_folio) {
        this.idu_folio = idu_folio;
    }

    public long getIdu_folio() {
        return idu_folio;
    }

    public void setIdu_folio(long idu_folio) {
        this.idu_folio = idu_folio;
    }
}
