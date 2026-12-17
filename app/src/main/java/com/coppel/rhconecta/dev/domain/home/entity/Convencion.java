package com.coppel.rhconecta.dev.domain.home.entity;

public class Convencion {
    private  String convencion_id;
    private String nom_convencion;
    private String nombre_completo;
    public String url_banner;
    private String nombre_acompanante_completo;
    private String vuelo_ida;
    private String hotel_asignado;
    private String hora_reservacion_entrada;
    private String hora_reservacion_salida;
    private String vuelo_regreso;

    public Convencion(String id, String title, String nombre, String urlBanner, String pareja, String vueloIda, String hotel, String checkIn, String checkOut, String vueloRegreso) {
        this.convencion_id = id;
        this.nom_convencion = title;
        this.nombre_completo = nombre;
        this.url_banner = urlBanner;
        this.nombre_acompanante_completo = pareja;
        this.vuelo_ida = vueloIda;
        this.hotel_asignado = hotel;
        this.hora_reservacion_entrada = checkIn;
        this.hora_reservacion_salida = checkOut;
        this.vuelo_regreso = vueloRegreso;
    }

    public String getConvencion_id() {
        return convencion_id;
    }

    public String getNom_convencion() {
        return nom_convencion;
    }
    public String getNombre_completo() {
        return nombre_completo;
    }
    public String getNombre_acompanante_completo() {
        return nombre_acompanante_completo;
    }
    public String getVuelo_ida() {
        return vuelo_ida;
    }
    public String getHotel_asignado() {
        return hotel_asignado;
    }
    public String getHora_reservacion_entrada() {
        return hora_reservacion_entrada;
    }
    public String getHora_reservacion_salida() {
        return hora_reservacion_salida;
    }
    public String getVuelo_regreso() {
        return vuelo_regreso;
    }

}
