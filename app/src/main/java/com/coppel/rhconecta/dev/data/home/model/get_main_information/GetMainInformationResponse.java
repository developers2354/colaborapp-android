package com.coppel.rhconecta.dev.data.home.model.get_main_information;

import com.coppel.rhconecta.dev.domain.home.entity.Badge;
import com.coppel.rhconecta.dev.domain.home.entity.Banner;


import java.util.List;

/**
 *
 */
public class GetMainInformationResponse {

    /* */
    public Data data;

    /**
     *
     */
    public static class Data {

        /* */
        public Response response;

    }

    /**
     *
     */
    public static class Response {

        /* */
        public List<BannerServer> Carrusel;
        /* */
        public Badges Badges;

        public String clv_chatActivo;

        public List<convencion> convencion;

        public Integer errorCode;

        public String userMessage;
    }

    /**
     *
     */
    public static class BannerServer {

        /* */
        public String idu_videos;
        /* */
        public String src;
        /* */
        public String img_caratula;
        /* */
        public int clv_visionarios;
        /* */
        public String url_link;

        /**
         *
         */
        public BannerServer(String idu_videos, String src, String img_caratula, int clv_visionarios, String url_link) {
            this.idu_videos = idu_videos;
            this.src = src;
            this.img_caratula = img_caratula;
            this.clv_visionarios = clv_visionarios;
            this.url_link = url_link;
        }

        /**
         *
         */
        public Banner toBanner() {
            return new Banner(
                    idu_videos,
                    src,
                    img_caratula,
                    clv_visionarios,
                    getUrlIfNotNA()
            );
        }

        /**
         *
         */
        private String getUrlIfNotNA() {
            if (url_link == null)
                return null;
            return url_link.equals("N/A") ? null : url_link;
        }

    }

    /**
     *
     */
    public static class Badges {

        /* */
        public int num_noVistosComunicados;
        /* */
        public int num_noVistosVideos;
        /* */
        public int num_noVistosCampana;
        /* */
        public int opc_encuesta;

        /**
         *
         */
        public Badge getReleaseBadge() {
            return new Badge(num_noVistosComunicados, Badge.Type.RELEASE);
        }

        /**
         *
         */
        public Badge getVisionaryBadge() {
            return new Badge(num_noVistosVideos, Badge.Type.VISIONARY);
        }

        /**
         *
         */
        public Badge getCollaboratorAtHomeBadge() {
            return new Badge(num_noVistosCampana, Badge.Type.COLLABORATOR_AT_HOME);
        }

        /**
         *
         */
        public Badge getPollBadge() {
            return new Badge(opc_encuesta, Badge.Type.POLL);
        }

    }

    /**
     *
     */
    public static class convencion {
        /* */
        public String convencion_id;
        /* */
        public String nom_convencion;
        /* */
        public String url_banner;
        public String nombre_completo;
        /* */
        public String nombre_acompanante_completo;
        /* */
        public String vuelo_ida;
        /* */
        public String hotel_asignado;
        /* */
        public String hora_reservacion_entrada;
        /* */
        public String hora_reservacion_salida;
        /* */
        public String vuelo_regreso;

        public convencion(String convencion_id, String nom_convencion, String url_banner, String nombre_completo, String nombre_acompanante_completo, String vuelo_ida, String hotel_asignado, String hora_reservacion_entrada, String hora_reservacion_salida, String vuelo_regreso) {
            this.convencion_id = convencion_id;
            this.nom_convencion = nom_convencion;
            this.url_banner = url_banner;
            this.nombre_completo = nombre_completo;
            this.nombre_acompanante_completo = nombre_acompanante_completo;
            this.vuelo_ida = vuelo_ida;
            this.hotel_asignado = hotel_asignado;
            this.hora_reservacion_entrada = hora_reservacion_entrada;
            this.hora_reservacion_salida = hora_reservacion_salida;
            this.vuelo_regreso = vuelo_regreso;
        }

        public com.coppel.rhconecta.dev.domain.home.entity.Convencion toDomainConvencion() {
            return new com.coppel.rhconecta.dev.domain.home.entity.Convencion(
                    convencion_id,
                    nom_convencion,
                    nombre_completo,
                    url_banner,
                    nombre_acompanante_completo,
                    vuelo_ida,
                    hotel_asignado,
                    hora_reservacion_entrada,
                    hora_reservacion_salida,
                    vuelo_regreso
            );
        }
    }

}
