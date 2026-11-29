package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class Reclamo {
    private String numero;
    private Cliente cliente;
    private Orden orden;
    private String motivo;
    private String descripcion;
    private String fecha;
    private EstadoReclamo estado;

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Orden getOrden() { return orden; }
    public void setOrden(Orden orden) { this.orden = orden; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public EstadoReclamo getEstado() { return estado; }
    public void setEstado(EstadoReclamo estado) { this.estado = estado; }

public Reclamo() { this.estado = EstadoReclamo.ABIERTO; }

    public Reclamo(String numero, Cliente cliente, Orden orden, String motivo, String descripcion) {
        this();
        this.numero = numero;
        this.cliente = cliente;
        this.orden = orden;
        this.motivo = motivo;
        this.descripcion = descripcion;
        this.fecha = java.time.LocalDate.now().toString();
    }

    public void abrir() { estado = EstadoReclamo.ABIERTO; }
    public void enRevision() { estado = EstadoReclamo.EN_REVISION; }
    public void resolver() { estado = EstadoReclamo.RESUELTO; }
    public void rechazar() { estado = EstadoReclamo.RECHAZADO; }
}
