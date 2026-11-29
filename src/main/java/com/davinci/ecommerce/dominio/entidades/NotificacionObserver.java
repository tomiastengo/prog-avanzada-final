package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class NotificacionObserver implements Observador {
    private String email;

    public NotificacionObserver() {}
    public NotificacionObserver(String email) {
        this.email = email;
    }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

private final transient List<Notificacion> enviadas = new ArrayList<>();

    @Override
    public void actualizar(CambioEstado cambio) {
        Notificacion n = new Notificacion(email, "Estado: " + cambio.getEstadoNuevo(),
                java.time.LocalDateTime.now().toString(), false);
        enviadas.add(n);
        System.out.println("[NOTIFICACIÓN para " + email + "] " + n.getMensaje());
    }

    public void enviar(Notificacion notificacion) {
        enviadas.add(notificacion);
        System.out.println("[NOTIFICACIÓN para " + email + "] " + notificacion.getMensaje());
    }

    public List<Notificacion> getEnviadas() { return enviadas; }
}
