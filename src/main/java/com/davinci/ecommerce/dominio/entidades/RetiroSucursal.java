package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class RetiroSucursal implements EstrategiaEnvio {
    private String sucursal;
    private double tarifa;

    public RetiroSucursal() {}
    public RetiroSucursal(String sucursal, double tarifa) {
        this.sucursal = sucursal;
        this.tarifa = tarifa;
    }
    public String getSucursal() { return sucursal; }
    public void setSucursal(String sucursal) { this.sucursal = sucursal; }
    public double getTarifa() { return tarifa; }
    public void setTarifa(double tarifa) { this.tarifa = tarifa; }

@Override
    public double calcularCosto(double peso, double distancia) { return getTarifa() + peso * 0.5 + distancia * 0.1; }

    @Override
    public String getNombre() { return "RetiroSucursal"; }
}
