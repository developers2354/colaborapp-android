package com.coppel.rhconecta.dev.business.models;

/**
 * Request model para el nuevo endpoint /payroll-receipts/dates
 * Contrato: tipo_Constancia (int) y num_empleado (integer/long)
 */
public class PayrollReceiptsDatesRequest {

    private int tipo_Constancia;
    private long num_empleado;

    public PayrollReceiptsDatesRequest() {
    }

    public PayrollReceiptsDatesRequest(String num_empleado, int tipo_Constancia) {
        try {
            this.num_empleado = Long.parseLong(num_empleado);
        } catch (NumberFormatException e) {
            this.num_empleado = 0L;
        }
        this.tipo_Constancia = tipo_Constancia;
    }

    public int getTipo_Constancia() {
        return tipo_Constancia;
    }

    public void setTipo_Constancia(int tipo_Constancia) {
        this.tipo_Constancia = tipo_Constancia;
    }

    public long getNum_empleado() {
        return num_empleado;
    }

    public void setNum_empleado(long num_empleado) {
        this.num_empleado = num_empleado;
    }
}
