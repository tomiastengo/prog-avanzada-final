package com.davinci.ecommerce.dominio.entidades;

public class Permiso {
    private String codigo;
    private String descripcion;
    private String modulo;

    public Permiso() {}
    public Permiso(String codigo, String descripcion, String modulo) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.modulo = modulo;
    }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getModulo() { return modulo; }
    public void setModulo(String modulo) { this.modulo = modulo; }
}
