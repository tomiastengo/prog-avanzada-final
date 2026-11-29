package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class Pago implements Mostrable {
    private String id;
    private double monto;
    private String fecha;
    private EstadoPago estado;
    private String transaccionId;
    private String metodo;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public EstadoPago getEstado() { return estado; }
    public void setEstado(EstadoPago estado) { this.estado = estado; }
    public String getTransaccionId() { return transaccionId; }
    public void setTransaccionId(String transaccionId) { this.transaccionId = transaccionId; }
    public String getMetodo() { return metodo; }
    public void setMetodo(String metodo) { this.metodo = metodo; }

private transient ProcesadorPago procesador;

    public Pago() { this.estado = EstadoPago.PENDIENTE; }

    public Pago(String id, double monto, String metodo, ProcesadorPago procesador) {
        this();
        this.id = id;
        this.monto = monto;
        this.metodo = metodo;
        this.fecha = java.time.LocalDateTime.now().toString();
        this.procesador = procesador;
    }

    public ProcesadorPago getProcesador() { return procesador; }
    public void setProcesador(ProcesadorPago procesador) { this.procesador = procesador; }

    public boolean procesar() {
        if (procesador == null) throw new IllegalStateException("Procesador de pago no asignado");
        boolean ok = procesador.procesarPago(monto);
        estado = ok ? EstadoPago.APROBADO : EstadoPago.RECHAZADO;
        if (ok) transaccionId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return ok;
    }

    public boolean reembolsar() {
        if (estado != EstadoPago.APROBADO) return false;
        estado = EstadoPago.REEMBOLSADO;
        return true;
    }

    @Override
    public String mostrarInformacion() {
        return id + " | " + metodo + " | $" + String.format("%.2f", monto)
                + " | " + estado + " | TX: " + transaccionId;
    }
}
