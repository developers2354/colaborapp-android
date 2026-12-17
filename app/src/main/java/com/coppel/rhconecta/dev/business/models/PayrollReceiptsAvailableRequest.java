package com.coppel.rhconecta.dev.business.models;

/**
 * Request model para el nuevo endpoint /payroll-receipts/available
 * Contrato OpenAPI: solo num_empleado como integer (sin campo opcion)
 */
public class PayrollReceiptsAvailableRequest {

    private long num_empleado;

    public PayrollReceiptsAvailableRequest() {
    }

    public PayrollReceiptsAvailableRequest(long num_empleado) {
        this.num_empleado = num_empleado;
    }

    public long getNum_empleado() {
        return num_empleado;
    }

    public void setNum_empleado(long num_empleado) {
        this.num_empleado = num_empleado;
    }
}
