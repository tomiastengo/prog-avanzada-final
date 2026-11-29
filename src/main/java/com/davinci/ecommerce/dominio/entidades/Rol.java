package com.davinci.ecommerce.dominio.entidades;

import java.util.*;

public class Rol {
    private String codigo;
    private String nombre;
    private String descripcion;
    private boolean activo;
    private Set<Permiso> permisos;

    public Rol() {}
    public Rol(String codigo, String nombre, String descripcion, boolean activo, Set<Permiso> permisos) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activo = activo;
        this.permisos = permisos;
    }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public boolean getActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public Set<Permiso> getPermisos() { return permisos; }
    public void setPermisos(Set<Permiso> permisos) { this.permisos = permisos; }

public Rol(String codigo, String nombre, String descripcion) {
        this(codigo, nombre, descripcion, true, new HashSet<>());
    }

    public boolean puede(String accion) {
        if (!activo) return false;
        return permisos.stream().anyMatch(p -> p.getCodigo().equals(accion) || p.getCodigo().equals("*"));
    }

    public void agregarPermiso(Permiso permiso) { permisos.add(permiso); }
}
