package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class EnvioExpress implements EstrategiaEnvio {
    private double recargo;
    private double tarifa;

    public EnvioExpress() {}
    public EnvioExpress(double recargo, double tarifa) {
        this.recargo = recargo;
        this.tarifa = tarifa;
    }
    public double getRecargo() { return recargo; }
    public void setRecargo(double recargo) { this.recargo = recargo; }
    public double getTarifa() { return tarifa; }
    public void setTarifa(double tarifa) { this.tarifa = tarifa; }

@Override
    public double calcularCosto(double peso, double distancia) { return getTarifa() + peso * 0.5 + distancia * 0.1; }

    @Override
    public String getNombre() { return "EnvioExpress"; }
}
