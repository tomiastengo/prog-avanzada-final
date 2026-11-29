package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class Inventario {
    private String id;
    private Producto producto;
    private int stockActual;
    private int stockMinimo;
    private List<MovimientoInventario> movimientos;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public int getStockActual() { return stockActual; }
    public void setStockActual(int stockActual) { this.stockActual = stockActual; }
    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }
    public List<MovimientoInventario> getMovimientos() { return movimientos; }
    public void setMovimientos(List<MovimientoInventario> movimientos) { this.movimientos = movimientos; }

public Inventario() { this.movimientos = new ArrayList<>(); }

    public Inventario(String id, Producto producto, int stockActual, int stockMinimo) {
        this();
        this.id = id;
        this.producto = producto;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
    }

    public void registrar(TipoMovimiento tipo, int cantidad, String motivo) {
        int resultado = switch (tipo) {
            case INGRESO -> stockActual + cantidad;
            case EGRESO -> stockActual - cantidad;
            case AJUSTE -> cantidad;
        };
        if (resultado < 0) throw new IllegalArgumentException("No se permite stock negativo");
        stockActual = resultado;
        producto.setStock(stockActual);
        movimientos.add(new MovimientoInventario(UUID.randomUUID().toString(), tipo, cantidad,
                java.time.LocalDateTime.now().toString(), motivo, stockActual));
    }

    public void ingresarStock(int cantidad, String motivo) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser positiva");
        registrar(TipoMovimiento.INGRESO, cantidad, motivo);
    }

    public void egresarStock(int cantidad, String motivo) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser positiva");
        if (cantidad > stockActual) throw new IllegalArgumentException("Stock insuficiente");
        registrar(TipoMovimiento.EGRESO, cantidad, motivo);
    }

    public void ajustarStock(int nuevoStock, String motivo) {
        if (nuevoStock < 0) throw new IllegalArgumentException("No se permite stock negativo");
        registrar(TipoMovimiento.AJUSTE, nuevoStock, motivo);
    }

    public int consultarStock() { return stockActual; }

    public List<MovimientoInventario> getHistorial() { return movimientos; }
}
