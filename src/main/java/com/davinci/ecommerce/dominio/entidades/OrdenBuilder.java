package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class OrdenBuilder {

    public OrdenBuilder() {}

private Orden orden = new Orden();

    public OrdenBuilder conCliente(Cliente cliente) { orden.setCliente(cliente); return this; }
    public OrdenBuilder conNumero(String numero) { orden.setNumero(numero); return this; }
    public OrdenBuilder conItem(ItemOrden item) { orden.agregarItem(item); return this; }
    public OrdenBuilder conPago(Pago pago) { orden.setPago(pago); return this; }
    public OrdenBuilder conEnvio(Envio envio) { orden.setEnvio(envio); return this; }

    public Orden build() {
        if (orden.getNumero() == null || orden.getCliente() == null) throw new IllegalArgumentException("Orden incompleta");
        orden.setFecha(java.time.LocalDateTime.now().toString());
        if (orden.getEstado() == null) orden.setEstado(EstadoOrden.CREADA);
        orden.setTotal(orden.calcularTotal());
        orden.registrarCambio(EstadoOrden.CREADA.name(), "Orden construida");
        return orden;
    }
}
