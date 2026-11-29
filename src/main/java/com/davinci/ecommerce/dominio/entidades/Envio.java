package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class Envio implements Mostrable {
    private String codigoSeguimiento;
    private String direccion;
    private String provincia;
    private String ciudad;
    private String codigoPostal;
    private TipoEnvio tipo;
    private EstadoEnvio estado;
    private double costo;
    private String fechaEstimada;
    private List<CambioEstado> historial;

    public String getCodigoSeguimiento() { return codigoSeguimiento; }
    public void setCodigoSeguimiento(String codigoSeguimiento) { this.codigoSeguimiento = codigoSeguimiento; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getProvincia() { return provincia; }
    public void setProvincia(String provincia) { this.provincia = provincia; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public String getCodigoPostal() { return codigoPostal; }
    public void setCodigoPostal(String codigoPostal) { this.codigoPostal = codigoPostal; }
    public TipoEnvio getTipo() { return tipo; }
    public void setTipo(TipoEnvio tipo) { this.tipo = tipo; }
    public EstadoEnvio getEstado() { return estado; }
    public void setEstado(EstadoEnvio estado) { this.estado = estado; }
    public double getCosto() { return costo; }
    public void setCosto(double costo) { this.costo = costo; }
    public String getFechaEstimada() { return fechaEstimada; }
    public void setFechaEstimada(String fechaEstimada) { this.fechaEstimada = fechaEstimada; }
    public List<CambioEstado> getHistorial() { return historial; }
    public void setHistorial(List<CambioEstado> historial) { this.historial = historial; }

private transient EstrategiaEnvio estrategia;

    public Envio() { this.historial = new ArrayList<>(); this.estado = EstadoEnvio.PENDIENTE; }

    public Envio(String codigoSeguimiento, String direccion, String provincia, String ciudad,
                 String codigoPostal, TipoEnvio tipo, EstrategiaEnvio estrategia) {
        this();
        this.codigoSeguimiento = codigoSeguimiento;
        this.direccion = direccion;
        this.provincia = provincia;
        this.ciudad = ciudad;
        this.codigoPostal = codigoPostal;
        this.tipo = tipo;
        this.estrategia = estrategia;
        this.costo = estrategia.calcularCosto(1, 10);
        this.fechaEstimada = java.time.LocalDate.now().plusDays(3).toString();
        registrarCambio(EstadoEnvio.PENDIENTE.name(), "Envío creado");
    }

    public EstrategiaEnvio getEstrategia() { return estrategia; }
    public void setEstrategia(EstrategiaEnvio estrategia) { this.estrategia = estrategia; }

    public double calcularCosto() { return estrategia == null ? costo : estrategia.calcularCosto(1, 10); }

    public void registrarCambio(String nuevo, String observacion) {
        historial.add(new CambioEstado(estado == null ? "-" : estado.name(), nuevo,
                java.time.LocalDateTime.now().toString(), observacion));
    }

    public void actualizarEstado(EstadoEnvio nuevo) {
        registrarCambio(nuevo.name(), "Actualización de entrega");
        this.estado = nuevo;
    }

    public EstadoEnvio consultarEstado() { return estado; }

    @Override
    public String mostrarInformacion() {
        return codigoSeguimiento + " | " + tipo + " | " + estado + " | $" + String.format("%.2f", costo);
    }
}
