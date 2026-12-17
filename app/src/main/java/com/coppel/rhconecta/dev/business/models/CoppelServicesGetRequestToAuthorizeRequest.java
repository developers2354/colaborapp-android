package com.coppel.rhconecta.dev.business.models;

/**
 * Request model for fetching requests pending authorization.
 * Shares the same fields as {@link CoppelServicesGetControlsGteRequest}; extends it
 * so the Retrofit interface can distinguish the two endpoints by type while
 * avoiding field duplication.
 */
public class CoppelServicesGetRequestToAuthorizeRequest extends CoppelServicesGetControlsGteRequest {

    public CoppelServicesGetRequestToAuthorizeRequest(int clv_estatus, String nom_empleado, int num_centro) {
        super(clv_estatus, nom_empleado, num_centro);
    }

    public CoppelServicesGetRequestToAuthorizeRequest(Object num_empleado, int opcion, int clv_estatus, String nom_empleado, int num_centro) {
        super(num_empleado, opcion, clv_estatus, nom_empleado, num_centro);
    }
}
