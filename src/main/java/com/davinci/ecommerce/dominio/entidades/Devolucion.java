package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class Devolucion {
    private String id;
    private Cliente cliente;
    private Producto producto;
    private String motivo;
    private String fecha;
    private EstadoDevolucion estado;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public EstadoDevolucion getEstado() { return estado; }
    public void setEstado(EstadoDevolucion estado) { this.estado = estado; }

public Devolucion() { this.estado = EstadoDevolucion.SOLICITADA; }

    public Devolucion(String id, Cliente cliente, Producto producto, String motivo) {
        this();
        this.id = id;
        this.cliente = cliente;
        this.producto = producto;
        this.motivo = motivo;
        this.fecha = java.time.LocalDate.now().toString();
    }

    public void solicitar() { estado = EstadoDevolucion.SOLICITADA; }
    public void aprobar() { estado = EstadoDevolucion.APROBADA; }
    public void rechazar() { estado = EstadoDevolucion.RECHAZADA; }
    public void completar() { estado = EstadoDevolucion.COMPLETADA; }
}
