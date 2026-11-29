package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class Orden {
    private String numero;
    private Cliente cliente;
    private String fecha;
    private List<ItemOrden> items;
    private double total;
    private EstadoOrden estado;
    private Pago pago;
    private Envio envio;
    private List<CambioEstado> historial;

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public List<ItemOrden> getItems() { return items; }
    public void setItems(List<ItemOrden> items) { this.items = items; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public EstadoOrden getEstado() { return estado; }
    public void setEstado(EstadoOrden estado) { this.estado = estado; }
    public Pago getPago() { return pago; }
    public void setPago(Pago pago) { this.pago = pago; }
    public Envio getEnvio() { return envio; }
    public void setEnvio(Envio envio) { this.envio = envio; }
    public List<CambioEstado> getHistorial() { return historial; }
    public void setHistorial(List<CambioEstado> historial) { this.historial = historial; }

private transient List<Observador> observadores = new ArrayList<>();

    public Orden() { this.items = new ArrayList<>(); this.historial = new ArrayList<>(); }

    public Orden(String numero, Cliente cliente, List<ItemOrden> items, double total, Pago pago, Envio envio) {
        this();
        this.numero = numero;
        this.cliente = cliente;
        this.fecha = java.time.LocalDateTime.now().toString();
        this.items = items;
        this.total = total;
        this.estado = EstadoOrden.CREADA;
        this.pago = pago;
        this.envio = envio;
        registrarCambio("CREADA", "Orden generada");
    }

    public void agregarItem(ItemOrden item) { items.add(item); }

    public double calcularTotal() { return items.stream().mapToDouble(ItemOrden::getSubtotal).sum(); }

    public void registrarCambio(String estadoNuevo, String observacion) {
        historial.add(new CambioEstado(this.estado == null ? "-" : this.estado.name(),
                estadoNuevo, java.time.LocalDateTime.now().toString(), observacion));
    }

    public void cambiarEstado(EstadoOrden nuevo) {
        registrarCambio(nuevo.name(), "Cambio de estado");
        this.estado = nuevo;
        notificar();
    }

    public void agregarObservador(Observador observador) { observadores.add(observador); }

    public void notificar() {
        CambioEstado cambio = historial.isEmpty()
                ? new CambioEstado("-", estado.name(), java.time.LocalDateTime.now().toString(), "Orden creada")
                : historial.get(historial.size() - 1);
        observadores.forEach(o -> o.actualizar(cambio));
    }

    public String generarReporte() {
        StringBuilder sb = new StringBuilder();
        sb.append("Orden ").append(numero).append(" | ").append(fecha).append('\n');
        sb.append("Cliente: ").append(cliente == null ? "-" : cliente.getEmail()).append('\n');
        for (ItemOrden item : items) {
            sb.append(item.getProducto().getNombre()).append(" x").append(item.getCantidad())
                    .append(" = $").append(String.format("%.2f", item.getSubtotal())).append('\n');
        }
        sb.append("Total: $").append(String.format("%.2f", total))
                .append(" | Estado: ").append(estado).append('\n');
        sb.append("Historial: ").append(historial.size()).append(" cambios");
        return sb.toString();
    }
}
