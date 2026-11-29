package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class Reporte implements Mostrable {
    private String titulo;
    private String fecha;
    private String contenido;

    public Reporte() {}
    public Reporte(String titulo, String fecha, String contenido) {
        this.titulo = titulo;
        this.fecha = fecha;
        this.contenido = contenido;
    }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }

@Override
    public String mostrarInformacion() { return titulo + "\n" + contenido; }

    public String generar() { return mostrarInformacion(); }
}
