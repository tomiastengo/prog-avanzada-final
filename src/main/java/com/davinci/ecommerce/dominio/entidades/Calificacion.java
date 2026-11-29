package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class Calificacion {
    private String id;
    private Cliente cliente;
    private Producto producto;
    private int puntaje;
    private String comentario;
    private String fecha;

    public Calificacion() {}
    public Calificacion(String id, Cliente cliente, Producto producto, int puntaje, String comentario, String fecha) {
        this.id = id;
        this.cliente = cliente;
        this.producto = producto;
        this.puntaje = puntaje;
        this.comentario = comentario;
        this.fecha = fecha;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public int getPuntaje() { return puntaje; }
    public void setPuntaje(int puntaje) { this.puntaje = puntaje; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

public boolean esValida() { return puntaje >= 1 && puntaje <= 5 && comentario != null && !comentario.isBlank(); }
}
