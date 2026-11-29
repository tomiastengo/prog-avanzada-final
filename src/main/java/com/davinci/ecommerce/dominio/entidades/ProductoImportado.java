package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class ProductoImportado extends Producto {
    private String paisOrigen;
    private double arancel;

    public ProductoImportado(String paisOrigen, double arancel) {
        this.paisOrigen = paisOrigen;
        this.arancel = arancel;
    }
    public String getPaisOrigen() { return paisOrigen; }
    public void setPaisOrigen(String paisOrigen) { this.paisOrigen = paisOrigen; }
    public double getArancel() { return arancel; }
    public void setArancel(double arancel) { this.arancel = arancel; }

public ProductoImportado() { super(); }

    @Override
    public double calcularPrecioFinal() { return getPrecio() * (1 + arancel / 100.0); }
}
