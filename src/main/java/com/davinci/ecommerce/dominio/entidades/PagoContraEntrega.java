package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.interfaces.ProcesadorPago;

/** Estrategia concreta de pago: PagoContraEntrega. */
public class PagoContraEntrega implements ProcesadorPago {
    private double montoMaximo;

    public PagoContraEntrega() {}

    public PagoContraEntrega(double montoMaximo) {
        this.montoMaximo = montoMaximo;
    }

    public double getMontoMaximo() { return montoMaximo; }
    public void setMontoMaximo(double montoMaximo) { this.montoMaximo = montoMaximo; }

    @Override
    public boolean procesarPago(double monto) {
        return monto > 0 && monto <= montoMaximo;
    }
}
