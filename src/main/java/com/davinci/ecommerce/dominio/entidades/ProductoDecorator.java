package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public abstract class ProductoDecorator extends Producto {
    private Producto producto;

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }

public ProductoDecorator() { super(); }

    public ProductoDecorator(Producto producto) {
        super(producto.getCodigo(), producto.getNombre(), producto.getDescripcion(), producto.getPrecio(),
              producto.getCategoria(), producto.getStock(), producto.getPeso(), producto.getEstado());
        this.producto = producto;
    }
}
