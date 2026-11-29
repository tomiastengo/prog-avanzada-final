package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.interfaces.ProcesadorPago;

/** Estrategia concreta de pago: PagoTarjetaCredito. */
public class PagoTarjetaCredito implements ProcesadorPago {
    private String numeroTarjeta;
    private String vencimiento;
    private String cvv;

    public PagoTarjetaCredito() {}

    public PagoTarjetaCredito(String numeroTarjeta, String vencimiento, String cvv) {
        this.numeroTarjeta = numeroTarjeta;
        this.vencimiento = vencimiento;
        this.cvv = cvv;
    }

    public String getNumeroTarjeta() { return numeroTarjeta; }
    public void setNumeroTarjeta(String numeroTarjeta) { this.numeroTarjeta = numeroTarjeta; }
    public String getVencimiento() { return vencimiento; }
    public void setVencimiento(String vencimiento) { this.vencimiento = vencimiento; }
    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }

    @Override
    public boolean procesarPago(double monto) {
        if (monto <= 0 || numeroTarjeta == null || vencimiento == null || cvv == null) return false;
        String numero = numeroTarjeta.replace(" ", "");
        return numero.matches("\\d{13,19}") && cvv.matches("\\d{3,4}")
                && vencimiento.matches("\\d{2}/\\d{2}");
    }
}
