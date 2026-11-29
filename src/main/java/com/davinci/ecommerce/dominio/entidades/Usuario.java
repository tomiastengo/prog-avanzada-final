package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public abstract class Usuario implements Mostrable {
    private String id;
    private String nombre;
    private String apellido;
    private String email;
    private String password;
    private String fechaAlta;
    private EstadoUsuario estado;
    private Rol rol;

    public Usuario() {}
    public Usuario(String id, String nombre, String apellido, String email, String password, String fechaAlta, EstadoUsuario estado, Rol rol) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.password = password;
        this.fechaAlta = fechaAlta;
        this.estado = estado;
        this.rol = rol;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFechaAlta() { return fechaAlta; }
    public void setFechaAlta(String fechaAlta) { this.fechaAlta = fechaAlta; }
    public EstadoUsuario getEstado() { return estado; }
    public void setEstado(EstadoUsuario estado) { this.estado = estado; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

public boolean validarCredenciales(String email, String password) {
        return this.email.equals(email) && this.password.equals(password) && estado == EstadoUsuario.ACTIVO;
    }

    public void activar() { this.estado = EstadoUsuario.ACTIVO; }
    public void desactivar() { this.estado = EstadoUsuario.INACTIVO; }

    public boolean tienePermiso(String accion) { return rol != null && rol.puede(accion); }

    @Override
    public String mostrarInformacion() {
        return id + " | " + nombre + " " + apellido + " | " + email + " | " + (rol == null ? "-" : rol.getNombre());
    }
}
