package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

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
        if (monto <= 0) return false;
        return validar();
    }

    private boolean validar() { return true; }
}
