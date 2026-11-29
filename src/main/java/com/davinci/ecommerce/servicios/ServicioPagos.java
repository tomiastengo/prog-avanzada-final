package com.davinci.ecommerce.servicios;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.EstadoPago;
import com.davinci.ecommerce.dominio.interfaces.ProcesadorPago;
import com.davinci.ecommerce.excepciones.*;
import com.davinci.ecommerce.persistencia.*;
import java.util.*;

/** Servicio de pagos: aplica el patrón Strategy según el medio elegido. */
public class ServicioPagos {
    private final PagoDAO pagoDAO;

    public ServicioPagos() { this(DAOFactory.getInstance().crearPagoDAO()); }

    public ServicioPagos(PagoDAO pagoDAO) { this.pagoDAO = pagoDAO; }

    public Pago crear(String metodo, double monto, Map<String, String> datos)
            throws ECommerceException {
        if (monto <= 0) throw new DatosInvalidosException("El monto debe ser positivo");
        ProcesadorPago procesador = fabricar(metodo, datos);
        Pago pago = new Pago("PG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                monto, etiqueta(metodo), procesador);
        if (!pago.procesar()) {
            throw new PagoRechazadoException("El pago fue rechazado por " + etiqueta(metodo));
        }
        pagoDAO.guardar(pago);
        return pago;
    }

    public boolean reembolsar(String idPago) throws ECommerceException {
        Pago pago = buscarPorId(idPago);
        if (!pago.reembolsar()) return false;
        pagoDAO.actualizar(pago);
        return true;
    }

    public Pago buscarPorId(String id) throws ECommerceException {
        Pago pago = pagoDAO.buscarPorId(id);
        if (pago == null) throw new ECommerceException("No existe el pago " + id);
        return pago;
    }

    public List<Pago> listar() { return pagoDAO.obtenerTodos(); }

    public double recaudacionAprobada() {
        return listar().stream()
                .filter(p -> p.getEstado() == EstadoPago.APROBADO)
                .mapToDouble(Pago::getMonto).sum();
    }

    public Map<String, Double> recaudacionPorMetodo() {
        Map<String, Double> resultado = new LinkedHashMap<>();
        for (Pago pago : listar()) {
            if (pago.getEstado() == EstadoPago.APROBADO) {
                resultado.merge(pago.getMetodo(), pago.getMonto(), Double::sum);
            }
        }
        return resultado;
    }

    private ProcesadorPago fabricar(String metodo, Map<String, String> datos)
            throws DatosInvalidosException {
        String clave = metodo == null ? "" : metodo.toLowerCase(Locale.ROOT).replace("_", "");
        Map<String, String> d = datos == null ? Map.of() : datos;
        return switch (clave) {
            case "tarjetacredito", "credito", "tc" -> new PagoTarjetaCredito(
                    d.getOrDefault("numeroTarjeta", ""), d.getOrDefault("vencimiento", ""),
                    d.getOrDefault("cvv", ""));
            case "tarjetadebito", "debito", "td" -> new PagoTarjetaDebito(
                    d.getOrDefault("numeroTarjeta", ""), d.getOrDefault("vencimiento", ""),
                    d.getOrDefault("cvv", ""));
            case "transferencia", "transferenciabancaria" -> new PagoTransferencia(
                    d.getOrDefault("cbu", ""), d.getOrDefault("alias", ""));
            case "billetera", "billeteravirtual", "wallet" -> new PagoBilleteraVirtual(
                    d.getOrDefault("proveedor", ""), d.getOrDefault("emailCuenta", ""));
            case "contraentrega", "efectivo" -> new PagoContraEntrega(
                    Double.parseDouble(d.getOrDefault("montoMaximo", "999999999")));
            default -> throw new DatosInvalidosException("Medio de pago desconocido: " + metodo);
        };
    }

    private String etiqueta(String metodo) {
        return switch (metodo == null ? "" : metodo.toLowerCase(Locale.ROOT).replace("_", "")) {
            case "tarjetacredito", "credito", "tc" -> "Tarjeta de crédito";
            case "tarjetadebito", "debito", "td" -> "Tarjeta de débito";
            case "transferencia", "transferenciabancaria" -> "Transferencia bancaria";
            case "billetera", "billeteravirtual", "wallet" -> "Billetera virtual";
            case "contraentrega", "efectivo" -> "Contra entrega";
            default -> metodo;
        };
    }
}
