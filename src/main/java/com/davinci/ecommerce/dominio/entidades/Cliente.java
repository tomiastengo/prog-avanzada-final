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
}
