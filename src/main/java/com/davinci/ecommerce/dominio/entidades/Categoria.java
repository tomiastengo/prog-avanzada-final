package com.davinci.ecommerce.dominio.entidades;

import java.util.*;

public class Categoria {
    private String id;
    private String nombre;
    private String descripcion;
    private boolean activo;

    public Categoria() {}
    public Categoria(String id, String nombre, String descripcion, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activo = activo;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public boolean getActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

private transient List<Producto> productos = new ArrayList<>();

    public Categoria(String id, String nombre, String descripcion) {
        this(id, nombre, descripcion, true);
    }

    public List<Producto> getProductos() { return productos; }
    public void agregarProducto(Producto producto) { productos.add(producto); }
    public void setProductos(List<Producto> productos) { this.productos = productos; }
}
