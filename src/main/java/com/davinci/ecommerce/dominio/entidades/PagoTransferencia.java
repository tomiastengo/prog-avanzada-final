package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.interfaces.ProcesadorPago;

/** Estrategia concreta de pago: PagoTransferencia. */
public class PagoTransferencia implements ProcesadorPago {
    private String cbu;
    private String alias;

    public PagoTransferencia() {}

    public PagoTransferencia(String cbu, String alias) {
        this.cbu = cbu;
        this.alias = alias;
    }

    public String getCbu() { return cbu; }
    public void setCbu(String cbu) { this.cbu = cbu; }
    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }

    @Override
    public boolean procesarPago(double monto) {
        if (monto <= 0 || alias == null || alias.isBlank()) return false;
        return cbu == null || cbu.isBlank() || cbu.replace(" ", "").matches("\\d{20,22}");
    }
}
