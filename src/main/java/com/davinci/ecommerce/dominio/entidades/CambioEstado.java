package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class CambioEstado {
    private String estadoAnterior;
    private String estadoNuevo;
    private String fecha;
    private String observacion;

    public CambioEstado() {}
    public CambioEstado(String estadoAnterior, String estadoNuevo, String fecha, String observacion) {
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.fecha = fecha;
        this.observacion = observacion;
    }
    public String getEstadoAnterior() { return estadoAnterior; }
    public void setEstadoAnterior(String estadoAnterior) { this.estadoAnterior = estadoAnterior; }
    public String getEstadoNuevo() { return estadoNuevo; }
    public void setEstadoNuevo(String estadoNuevo) { this.estadoNuevo = estadoNuevo; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
