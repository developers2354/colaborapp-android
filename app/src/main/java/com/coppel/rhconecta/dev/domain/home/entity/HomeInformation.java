package com.coppel.rhconecta.dev.domain.home.entity;

import java.util.List;
import java.util.Map;

public class HomeInformation {
    private List<Banner> banners;
    private Map<Badge.Type, Badge> badges;
    private List<Convencion> convenciones;

    public HomeInformation(List<Banner> banners, Map<Badge.Type, Badge> badges, List<Convencion> convenciones) {
        this.banners = banners;
        this.badges = badges;
        this.convenciones = convenciones;
    }

    public List<Banner> getBanners() {
        return banners;
    }

    public Map<Badge.Type, Badge> getBadges() {
        return badges;
    }

    public List<Convencion> getConvenciones() {
        return convenciones;
    }
}
