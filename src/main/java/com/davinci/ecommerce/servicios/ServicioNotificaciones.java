package com.davinci.ecommerce.servicios;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.excepciones.*;
import com.davinci.ecommerce.persistencia.*;
import java.util.*;

/** Registra observadores de cambios de estado y notifica a los clientes (Observer). */
public class ServicioNotificaciones {
    private final OrdenDAO ordenDAO;
    private final Map<String, NotificacionObserver> observadores = new LinkedHashMap<>();

    public ServicioNotificaciones() { this(DAOFactory.getInstance().crearOrdenDAO()); }

    public ServicioNotificaciones(OrdenDAO ordenDAO) { this.ordenDAO = ordenDAO; }

    public NotificacionObserver adjuntar(String numeroOrden, String email) throws ECommerceException {
        Orden orden = ordenDAO.buscarPorNumero(numeroOrden);
        if (orden == null) throw new OrdenNoEncontradaException("No existe la orden " + numeroOrden);
        NotificacionObserver observador = observadores.computeIfAbsent(email, NotificacionObserver::new);
        orden.agregarObservador(observador);
        return observador;
    }

    public void notificar(String numeroOrden) throws ECommerceException {
        Orden orden = ordenDAO.buscarPorNumero(numeroOrden);
        if (orden == null) throw new OrdenNoEncontradaException("No existe la orden " + numeroOrden);
        CambioEstado cambio = orden.getHistorial().isEmpty()
                ? new CambioEstado("-", orden.getEstado().name(),
                        java.time.LocalDateTime.now().toString(), "Orden creada")
                : orden.getHistorial().get(orden.getHistorial().size() - 1);
        for (NotificacionObserver observador : observadores.values()) {
            observador.actualizar(cambio);
        }
    }

    public List<Notificacion> enviadas(String email) {
        NotificacionObserver observador = observadores.get(email);
        return observador == null ? List.of() : observador.getEnviadas();
    }

    public Map<String, NotificacionObserver> getObservadores() { return observadores; }
}
