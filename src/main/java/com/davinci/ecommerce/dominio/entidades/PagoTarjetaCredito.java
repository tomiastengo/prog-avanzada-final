package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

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
        if (monto <= 0) return false;
        return validar();
    }

    private boolean validar() { return true; }
}
