package com.coppel.rhconecta.dev.data.visionary.model.get_visionaries_previews;

/* */
public class GetVisionariesPreviewsRequest {

    /**
     * Numero de empleado como string: el OAS vivo de cpl-colaborapp-visionarios-exp-api (basePath /api)
     * lo declara type: string en todos los paths; enviarlo como integer hace que
     * OAS-ValidationColaborapp rechace el request con 500 antes de llegar al backend.
     */
    public String num_empleado;
    /* */
    public int clv_opcion;
    /* */
    public Integer opc_acceso;

    /**
     *
     */
    public GetVisionariesPreviewsRequest(String num_empleado, int clv_opcion, Integer opc_acceso) {
        this.num_empleado = num_empleado;
        this.clv_opcion = clv_opcion;
        this.opc_acceso = opc_acceso;
    }

}

