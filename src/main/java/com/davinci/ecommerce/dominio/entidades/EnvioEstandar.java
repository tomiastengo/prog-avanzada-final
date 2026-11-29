package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class EnvioEstandar implements EstrategiaEnvio {
    private int diasHabiles;
    private double tarifa;

    public EnvioEstandar() {}
    public EnvioEstandar(int diasHabiles, double tarifa) {
        this.diasHabiles = diasHabiles;
        this.tarifa = tarifa;
    }
    public int getDiasHabiles() { return diasHabiles; }
    public void setDiasHabiles(int diasHabiles) { this.diasHabiles = diasHabiles; }
    public double getTarifa() { return tarifa; }
    public void setTarifa(double tarifa) { this.tarifa = tarifa; }

@Override
    public double calcularCosto(double peso, double distancia) { return getTarifa() + peso * 0.5 + distancia * 0.1; }

    @Override
    public String getNombre() { return "EnvioEstandar"; }
}
