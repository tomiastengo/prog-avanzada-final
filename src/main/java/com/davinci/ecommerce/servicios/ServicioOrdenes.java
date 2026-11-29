package com.davinci.ecommerce.servicios;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.EstadoOrden;
import com.davinci.ecommerce.dominio.enums.EstadoPago;
import com.davinci.ecommerce.dominio.interfaces.Observador;
import com.davinci.ecommerce.excepciones.*;
import com.davinci.ecommerce.persistencia.*;
import java.util.*;

/** Servicio de generación y administración de órdenes de compra. */
public class ServicioOrdenes {
    private final OrdenDAO ordenDAO;
    private final PagoDAO pagoDAO;
    private final EnvioDAO envioDAO;
    private final CarritoDAO carritoDAO;
    private final ServicioInventario servicioInventario;

    public ServicioOrdenes() {
        DAOFactory fabrica = DAOFactory.getInstance();
        this.ordenDAO = fabrica.crearOrdenDAO();
        this.pagoDAO = fabrica.crearPagoDAO();
        this.envioDAO = fabrica.crearEnvioDAO();
        this.carritoDAO = fabrica.crearCarritoDAO();
        this.servicioInventario = new ServicioInventario();
    }

    public ServicioOrdenes(DAOFactory fabrica, ServicioInventario servicioInventario) {
        this.ordenDAO = fabrica.crearOrdenDAO();
        this.pagoDAO = fabrica.crearPagoDAO();
        this.envioDAO = fabrica.crearEnvioDAO();
        this.carritoDAO = fabrica.crearCarritoDAO();
        this.servicioInventario = servicioInventario;
    }

    public Orden generarOrden(Cliente cliente, Carrito carrito, Pago pago, Envio envio)
            throws ECommerceException {
        if (carrito == null || carrito.getItems().isEmpty()) {
            throw new CarritoVacioException("No se puede generar una orden con el carrito vacío");
        }
        OrdenBuilder constructor = new OrdenBuilder()
                .conNumero("ORD-" + String.format("%04d", ordenDAO.obtenerTodos().size() + 1))
                .conCliente(cliente);

        for (ItemCarrito item : carrito.getItems()) {
            String codigo = item.getProducto().getCodigo();
            servicioInventario.validar(codigo, item.getCantidad());
            servicioInventario.descontar(codigo, item.getCantidad(), "Venta - orden pendiente");
            ItemOrden itemOrden = new ItemOrden(item.getProducto(), item.getCantidad(),
                    item.getPrecioUnitario(), 0);
            constructor.conItem(itemOrden);
        }
        if (pago != null) constructor.conPago(pago);
        if (envio != null) constructor.conEnvio(envio);

        Orden orden = constructor.build();
        ordenDAO.guardar(orden);
        if (pago != null) pagoDAO.guardar(pago);
        if (envio != null) envioDAO.guardar(envio);

        carrito.vaciar();
        carritoDAO.actualizar(carrito);
        cliente.getPedidos().add(orden);
        return orden;
    }

    public Orden buscarPorNumero(String numero) throws OrdenNoEncontradaException {
        Orden orden = ordenDAO.buscarPorNumero(numero);
        if (orden == null) throw new OrdenNoEncontradaException("No existe la orden " + numero);
        return orden;
    }

    public List<Orden> listar() { return ordenDAO.obtenerTodos(); }

    public List<Orden> listarPorCliente(String idCliente) {
        return listar().stream()
                .filter(o -> o.getCliente() != null && Objects.equals(o.getCliente().getId(), idCliente))
                .toList();
    }

    public void cambiarEstado(String numero, EstadoOrden estado) throws ECommerceException {
        Orden orden = buscarPorNumero(numero);
        orden.cambiarEstado(estado);
        ordenDAO.actualizar(orden);
    }

    public void cancelar(String numero) throws ECommerceException {
        cambiarEstado(numero, EstadoOrden.CANCELADA);
    }

    public boolean confirmar(String numero) throws ECommerceException {
        Orden orden = buscarPorNumero(numero);
        if (orden.getPago() == null || orden.getPago().getEstado() != EstadoPago.APROBADO) {
            return false;
        }
        cambiarEstado(numero, EstadoOrden.PAGADA);
        return true;
    }

    public void agregarObservador(String numero, Observador observador) throws ECommerceException {
        buscarPorNumero(numero).agregarObservador(observador);
    }

    public String generarReporte(String numero) throws ECommerceException {
        return buscarPorNumero(numero).generarReporte();
    }
}
