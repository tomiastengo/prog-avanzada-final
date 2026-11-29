package com.davinci.ecommerce.servicios;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.EstrategiaEnvio;
import com.davinci.ecommerce.excepciones.*;
import com.davinci.ecommerce.persistencia.*;
import java.util.*;

/** Servicio de envíos: aplica Strategy para calcular costos y gestiona el seguimiento. */
public class ServicioEnvios {
    private final EnvioDAO envioDAO;
    private final OrdenDAO ordenDAO;

    public ServicioEnvios() {
        DAOFactory fabrica = DAOFactory.getInstance();
        this.envioDAO = fabrica.crearEnvioDAO();
        this.ordenDAO = fabrica.crearOrdenDAO();
    }

    public ServicioEnvios(EnvioDAO envioDAO, OrdenDAO ordenDAO) {
        this.envioDAO = envioDAO;
        this.ordenDAO = ordenDAO;
    }

    public Envio crear(String direccion, String provincia, String ciudad, String codigoPostal,
                       TipoEnvio tipo, double peso, double distancia, Map<String, String> datos)
            throws ECommerceException {
        if (direccion == null || direccion.isBlank() || ciudad == null || ciudad.isBlank()) {
            throw new DatosInvalidosException("Dirección y ciudad son obligatorias");
        }
        Map<String, String> d = datos == null ? Map.of() : datos;
        EstrategiaEnvio estrategia = fabricar(tipo, d);
        String codigo = "ENV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Envio envio = new Envio(codigo, direccion, provincia, ciudad, codigoPostal, tipo, estrategia);
        envio.setCosto(estrategia.calcularCosto(peso, distancia));
        int dias = switch (tipo) {
            case RETIRO_SUCURSAL -> 0;
            case EXPRESS -> 1;
            case INTERNACIONAL -> 15;
            default -> (int) numero(d, "dias", 5);
        };
        envio.setFechaEstimada(java.time.LocalDate.now().plusDays(dias).toString());
        envioDAO.guardar(envio);
        return envio;
    }

    public Envio consultar(String codigoSeguimiento) throws EnvioNoEncontradoException {
        Envio envio = envioDAO.buscarPorSeguimiento(codigoSeguimiento);
        if (envio == null) {
            throw new EnvioNoEncontradoException("No existe el envío " + codigoSeguimiento);
        }
        return envio;
    }

    public List<Envio> listar() { return envioDAO.obtenerTodos(); }

    public List<Envio> listarPendientes() {
        return listar().stream()
                .filter(e -> e.getEstado() == EstadoEnvio.PENDIENTE
                        || e.getEstado() == EstadoEnvio.PREPARACION
                        || e.getEstado() == EstadoEnvio.DESPACHADO
                        || e.getEstado() == EstadoEnvio.EN_TRANSITO)
                .toList();
    }

    public void actualizarEstado(String codigoSeguimiento, EstadoEnvio estado)
            throws ECommerceException {
        Envio envio = consultar(codigoSeguimiento);
        envio.actualizarEstado(estado);
        envioDAO.actualizar(envio);
    }

    public List<CambioEstado> historial(String codigoSeguimiento) throws ECommerceException {
        return new ArrayList<>(consultar(codigoSeguimiento).getHistorial());
    }

    public String fechaEstimada(String codigoSeguimiento) throws ECommerceException {
        return consultar(codigoSeguimiento).getFechaEstimada();
    }

    public Envio buscarPorOrden(String numeroOrden) throws OrdenNoEncontradaException {
        Orden orden = ordenDAO.buscarPorNumero(numeroOrden);
        if (orden == null) throw new OrdenNoEncontradaException("No existe la orden " + numeroOrden);
        return orden.getEnvio();
    }

    public double calcularCosto(TipoEnvio tipo, double peso, double distancia,
                                Map<String, String> datos) throws DatosInvalidosException {
        return fabricar(tipo, datos == null ? Map.of() : datos).calcularCosto(peso, distancia);
    }

    private EstrategiaEnvio fabricar(TipoEnvio tipo, Map<String, String> datos)
            throws DatosInvalidosException {
        if (tipo == null) throw new DatosInvalidosException("El tipo de envío es obligatorio");
        return switch (tipo) {
            case RETIRO_SUCURSAL -> new RetiroSucursal(
                    datos.getOrDefault("sucursal", "Casa central"), numero(datos, "tarifa", 0));
            case ESTANDAR -> new EnvioEstandar(
                    (int) numero(datos, "dias", 5), numero(datos, "tarifa", 2500));
            case EXPRESS -> new EnvioExpress(
                    numero(datos, "recargo", 1500), numero(datos, "tarifa", 3000));
            case INTERNACIONAL -> new EnvioInternacional(
                    datos.getOrDefault("pais", "Sin destino"), numero(datos, "arancel", 20),
                    numero(datos, "tarifa", 9000));
        };
    }

    private double numero(Map<String, String> datos, String clave, double porDefecto) {
        try {
            String valor = datos.get(clave);
            return valor == null || valor.isBlank() ? porDefecto : Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }
}
