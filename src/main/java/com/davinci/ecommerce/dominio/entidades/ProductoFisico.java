package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class ProductoFisico extends Producto implements Enviable {
    private String dimensiones;
    private boolean requiereEnvio;

    public ProductoFisico(String dimensiones, boolean requiereEnvio) {
        this.dimensiones = dimensiones;
        this.requiereEnvio = requiereEnvio;
    }
    public String getDimensiones() { return dimensiones; }
    public void setDimensiones(String dimensiones) { this.dimensiones = dimensiones; }
    public boolean getRequiereEnvio() { return requiereEnvio; }
    public void setRequiereEnvio(boolean requiereEnvio) { this.requiereEnvio = requiereEnvio; }

public ProductoFisico() { super(); }

    @Override
    public double calcularPrecioFinal() { return getPrecio(); }

    @Override
    public double getPeso() { return super.getPeso(); }
}
