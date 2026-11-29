package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class DescuentoTemporada extends ProductoDecorator {
    private String temporada;
    private double porcentaje;

    public String getTemporada() { return temporada; }
    public void setTemporada(String temporada) { this.temporada = temporada; }
    public double getPorcentaje() { return porcentaje; }
    public void setPorcentaje(double porcentaje) { this.porcentaje = porcentaje; }

public DescuentoTemporada() { super(); }

    public DescuentoTemporada(Producto producto, String temporada, double porcentaje) {
        super(producto);
        this.temporada = temporada;
        this.porcentaje = porcentaje;
    }

    @Override
    public double calcularPrecioFinal() { return getProducto().calcularPrecioFinal() * (1 - porcentaje / 100.0); }
}
