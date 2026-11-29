package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class DescuentoPorcentaje extends ProductoDecorator {
    private double porcentaje;

    public double getPorcentaje() { return porcentaje; }
    public void setPorcentaje(double porcentaje) { this.porcentaje = porcentaje; }

public DescuentoPorcentaje() { super(); }

    public DescuentoPorcentaje(Producto producto, double porcentaje) {
        super(producto);
        this.porcentaje = porcentaje;
    }

    @Override
    public double calcularPrecioFinal() { return getProducto().calcularPrecioFinal() * (1 - porcentaje / 100.0); }
}
