package com.coppel.rhconecta.dev.data.visionary.model.get_visionary_by_id;

/* */
public class GetVisionaryByIdRequest {

    /**
     * Numero de empleado como string: el OAS vivo de cpl-colaborapp-visionarios-exp-api (basePath /api)
     * lo declara type: string en todos los paths; enviarlo como integer hace que
     * OAS-ValidationColaborapp rechace el request con 500 antes de llegar al backend.
     */
    public String num_empleado;
    /* */
    public int clv_opcion;
    /* */
    public String idu_videos;

    /**
     *
     */
    public GetVisionaryByIdRequest(String num_empleado, int clv_opcion, String idu_videos) {
        this.num_empleado = num_empleado;
        this.clv_opcion = clv_opcion;
        this.idu_videos = idu_videos;
    }

}
