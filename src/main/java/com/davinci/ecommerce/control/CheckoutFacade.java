package com.davinci.ecommerce.control;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.excepciones.*;
import com.davinci.ecommerce.persistencia.DAOFactory;
import com.davinci.ecommerce.servicios.*;

/** Fachada que simplifica el proceso completo de compra. */
public class CheckoutFacade {
    private final DAOFactory daoFactory;
    private final ServicioOrdenes servicioOrdenes;
    private final ServicioCarrito servicioCarrito;

    public CheckoutFacade() {
        this(DAOFactory.getInstance(), new ServicioOrdenes(), new ServicioCarrito());
    }

    public CheckoutFacade(DAOFactory daoFactory, ServicioOrdenes servicioOrdenes,
                          ServicioCarrito servicioCarrito) {
        this.daoFactory = daoFactory;
        this.servicioOrdenes = servicioOrdenes;
        this.servicioCarrito = servicioCarrito;
    }

    public Orden checkout(Cliente cliente, Carrito carrito, Pago pago, Envio envio)
            throws ECommerceException {
        if (carrito == null || carrito.getItems().isEmpty()) {
            throw new CarritoVacioException("El carrito está vacío");
        }
        if (pago == null || pago.getEstado() != com.davinci.ecommerce.dominio.enums.EstadoPago.APROBADO) {
            throw new PagoRechazadoException("El pago debe estar aprobado antes del checkout");
        }
        if (pago.getMonto() <= 0) pago.setMonto(carrito.calcularTotal());
        return servicioOrdenes.generarOrden(cliente, carrito, pago, envio);
    }

    public Orden checkout(String idCliente, Pago pago, Envio envio) throws ECommerceException {
        Cliente cliente = buscarCliente(idCliente);
        return checkout(cliente, servicioCarrito.obtenerOCrear(idCliente), pago, envio);
    }

    public boolean confirmarOrden(String numero) throws ECommerceException {
        return servicioOrdenes.confirmar(numero);
    }

    public DAOFactory getDaoFactory() { return daoFactory; }

    private Cliente buscarCliente(String id) throws UsuarioNoEncontradoException {
        var usuario = daoFactory.crearUsuarioDAO().buscarPorId(id);
        if (!(usuario instanceof Cliente cliente)) {
            throw new UsuarioNoEncontradoException("No existe el cliente " + id);
        }
        return cliente;
    }
}
