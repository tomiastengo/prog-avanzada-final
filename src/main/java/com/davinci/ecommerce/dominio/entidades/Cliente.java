package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class Cliente extends Usuario {


// Colecciones derivadas: se reconstruyen en memoria, no se persisten.
    private transient Carrito carrito;
    private transient List<Orden> pedidos = new ArrayList<>();
    private transient List<Reclamo> reclamos = new ArrayList<>();
    private transient List<Calificacion> calificaciones = new ArrayList<>();

    public Cliente() { super(); }

    public Cliente(String id, String nombre, String apellido, String email, String password, String fechaAlta, Rol rol) {
        super(id, nombre, apellido, email, password, fechaAlta, EstadoUsuario.ACTIVO, rol);
    }

    public Carrito getCarrito() { return carrito; }
    public void setCarrito(Carrito carrito) { this.carrito = carrito; }
    public List<Orden> getPedidos() { return pedidos; }
    public List<Reclamo> getReclamos() { return reclamos; }
    public List<Calificacion> getCalificaciones() { return calificaciones; }

    public Reclamo generarReclamo(Orden orden, String motivo) {
        Reclamo reclamo = new Reclamo("REC-" + UUID.randomUUID().toString().substring(0, 8)
                .toUpperCase(), this, orden, motivo, motivo);
        reclamos.add(reclamo);
        return reclamo;
    }

    public void calificar(Producto producto, int puntaje, String comentario) {
        Calificacion calificacion = new Calificacion(
                "CAL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                this, producto, puntaje, comentario, java.time.LocalDate.now().toString());
        if (calificacion.esValida()) calificaciones.add(calificacion);
    }

    public void realizarCompra() {
        // La compra se ejecuta en CheckoutFacade; este método mantiene la API del caso de uso.
        System.out.println("Use CheckoutFacade.checkout() para finalizar la compra de " + getEmail());
    }
}
