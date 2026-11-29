package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class Notificacion {
    private String destinatario;
    private String mensaje;
    private String fecha;
    private boolean leida;

    public Notificacion() {}
    public Notificacion(String destinatario, String mensaje, String fecha, boolean leida) {
        this.destinatario = destinatario;
        this.mensaje = mensaje;
        this.fecha = fecha;
        this.leida = leida;
    }
    public String getDestinatario() { return destinatario; }
    public void setDestinatario(String destinatario) { this.destinatario = destinatario; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public boolean getLeida() { return leida; }
    public void setLeida(boolean leida) { this.leida = leida; }

    public void marcarLeida() { this.leida = true; }

    public String getContenido() { return mensaje; }
}
