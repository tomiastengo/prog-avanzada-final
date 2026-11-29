package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class Carrito {
    private String id;
    private Cliente cliente;
    private boolean activo;
    private List<ItemCarrito> items;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public boolean getActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public List<ItemCarrito> getItems() { return items; }
    public void setItems(List<ItemCarrito> items) { this.items = items; }

public Carrito() { this.items = new ArrayList<>(); this.activo = true; }

    public Carrito(String id, Cliente cliente) { this(); this.id = id; this.cliente = cliente; }

    public void agregarProducto(Producto producto, int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("Cantidad inválida");
        ItemCarrito existente = items.stream().filter(i -> i.getProducto().getCodigo().equals(producto.getCodigo()))
                .findFirst().orElse(null);
        if (existente != null) {
            existente.setCantidad(existente.getCantidad() + cantidad);
            existente.setPrecioUnitario(producto.calcularPrecioFinal());
            existente.recalcular();
        } else {
            ItemCarrito item = new ItemCarrito(producto, cantidad, producto.calcularPrecioFinal(), 0);
            item.recalcular();
            items.add(item);
        }
    }

    public void eliminarProducto(String codigo) { items.removeIf(i -> i.getProducto().getCodigo().equals(codigo)); }

    public void modificarCantidad(String codigo, int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("Cantidad inválida");
        items.stream().filter(i -> i.getProducto().getCodigo().equals(codigo)).findFirst()
                .ifPresent(i -> { i.setCantidad(cantidad); i.recalcular(); });
    }

    public void vaciar() { items.clear(); }

    public double calcularSubtotal() { return items.stream().mapToDouble(ItemCarrito::getSubtotal).sum(); }

    public double calcularTotal() { return calcularSubtotal(); }

    public String visualizar() {
        if (items.isEmpty()) return "Carrito vacío";
        StringBuilder sb = new StringBuilder();
        for (ItemCarrito i : items) sb.append(i.getProducto().getNombre()).append(" x")
                .append(i.getCantidad()).append(" = $").append(String.format("%.2f", i.getSubtotal())).append("\n");
        sb.append("Total: $").append(String.format("%.2f", calcularTotal()));
        return sb.toString();
    }
}
