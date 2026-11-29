package com.davinci.ecommerce.servicios;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.excepciones.*;
import com.davinci.ecommerce.persistencia.*;
import java.util.Objects;

/** Servicio que administra el carrito activo de cada cliente. */
public class ServicioCarrito {
    private final CarritoDAO carritoDAO;
    private final UsuarioDAO usuarioDAO;
    private final ServicioProductos servicioProductos;

    public ServicioCarrito() {
        DAOFactory fabrica = DAOFactory.getInstance();
        this.carritoDAO = fabrica.crearCarritoDAO();
        this.usuarioDAO = fabrica.crearUsuarioDAO();
        this.servicioProductos = new ServicioProductos();
    }

    public ServicioCarrito(CarritoDAO carritoDAO, UsuarioDAO usuarioDAO,
                           ServicioProductos servicioProductos) {
        this.carritoDAO = carritoDAO;
        this.usuarioDAO = usuarioDAO;
        this.servicioProductos = servicioProductos;
    }

    public Carrito obtenerOCrear(String idCliente) throws ECommerceException {
        Carrito existente = carritoDAO.buscarPorCliente(idCliente);
        if (existente != null) return existente;
        Cliente cliente = cliente(idCliente);
        Carrito carrito = new Carrito("CAR-" + idCliente, cliente);
        cliente.setCarrito(carrito);
        carritoDAO.guardar(carrito);
        return carrito;
    }

    public Carrito obtener(String idCliente) {
        return carritoDAO.buscarPorCliente(idCliente);
    }

    public void agregar(String idCliente, String codigoProducto, int cantidad)
            throws ECommerceException {
        if (cantidad <= 0) throw new DatosInvalidosException("La cantidad debe ser positiva");
        Producto producto = servicioProductos.buscarPorCodigo(codigoProducto);
        servicioProductos.getServicioInventario().validar(codigoProducto, cantidad);
        Carrito carrito = obtenerOCrear(idCliente);
        carrito.agregarProducto(producto, cantidad);
        carritoDAO.actualizar(carrito);
    }

    public void eliminar(String idCliente, String codigoProducto) throws ECommerceException {
        Carrito carrito = obtenerOCrear(idCliente);
        carrito.eliminarProducto(codigoProducto);
        carritoDAO.actualizar(carrito);
    }

    public void modificarCantidad(String idCliente, String codigoProducto, int cantidad)
            throws ECommerceException {
        if (cantidad <= 0) throw new DatosInvalidosException("La cantidad debe ser positiva");
        servicioProductos.getServicioInventario().validar(codigoProducto, cantidad);
        Carrito carrito = obtenerOCrear(idCliente);
        carrito.modificarCantidad(codigoProducto, cantidad);
        carritoDAO.actualizar(carrito);
    }

    public void vaciar(String idCliente) throws ECommerceException {
        Carrito carrito = obtenerOCrear(idCliente);
        carrito.vaciar();
        carritoDAO.actualizar(carrito);
    }

    public String visualizar(String idCliente) throws ECommerceException {
        return obtenerOCrear(idCliente).visualizar();
    }

    public double calcularTotal(String idCliente) throws ECommerceException {
        return obtenerOCrear(idCliente).calcularTotal();
    }

    public void guardar(Carrito carrito) { carritoDAO.actualizar(carrito); }

    private Cliente cliente(String idCliente) throws ECommerceException {
        Usuario usuario = usuarioDAO.buscarPorId(idCliente);
        if (!(usuario instanceof Cliente cliente)) {
            throw new DatosInvalidosException("El usuario " + idCliente + " no es cliente");
        }
        return cliente;
    }
}
