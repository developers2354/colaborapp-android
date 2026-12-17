package com.coppel.rhconecta.dev.data.visionary.model.update_visionary_status_by_id;

/* */
public class UpdateVisionaryStatusByIdRequest {

    /* */
    public String iduVideos;
    /**
     * Numero de empleado como string: el OAS vivo de cpl-colaborapp-visionarios-exp-api (basePath /api)
     * lo declara type: string en todos los paths; enviarlo como integer hace que
     * OAS-ValidationColaborapp rechace el request con 500 antes de llegar al backend.
     */
    public String numEmpleado;
    /* */
    public int clvOpcion;
    /**
     * El OAS de Apigee (openapi-visionarios.yaml) exige string aquí -- confirmado con Debug/Trace
     * real contra ambos dominios (videos y stayhome). Enviarlo como int hace que
     * OAS-ValidationColaborapp rechace el request con 500 antes de llegar al backend.
     */
    public String clvTipolog;
    /**
     * El OAS de Apigee exige integer aquí para ambos dominios (videos y stayhome) --
     * confirmado con Debug/Trace real. No usar el tipo de los DTOs Java del backend
     * (VideosRequest/StayHomeRequest) como referencia: no coinciden con lo que exige el OAS.
     */
    public Integer opcCalificar;

    /**
     *
     */
    public UpdateVisionaryStatusByIdRequest(String iduVideos, String numEmpleado, int clvOpcion, String clvTipolog, Integer opcCalificar) {
        this.iduVideos = iduVideos;
        this.numEmpleado = numEmpleado;
        this.clvOpcion = clvOpcion;
        this.clvTipolog = clvTipolog;
        this.opcCalificar = opcCalificar;
    }
}
