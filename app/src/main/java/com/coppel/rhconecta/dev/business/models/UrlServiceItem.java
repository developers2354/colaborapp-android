package com.coppel.rhconecta.dev.business.models;

/**
 * Shared URL-service item used by {@link CollageResponse} and {@link ExternalUrlResponse}.
 * Both endpoints return a list of items with the same {@code clv_urlservicio} / {@code flag} shape.
 */
public class UrlServiceItem {

    private String clv_urlservicio;
    public int flag;

    public String getClv_urlservicio() {
        return clv_urlservicio;
    }

    public void setClv_urlservicio(String clv_urlservicio) {
        this.clv_urlservicio = clv_urlservicio;
    }

    public int getFlag() {
        return flag;
    }

    public void setFlag(int flag) {
        this.flag = flag;
    }
}
