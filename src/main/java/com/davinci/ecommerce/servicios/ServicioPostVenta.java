package com.davinci.ecommerce.servicios;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.excepciones.*;
import com.davinci.ecommerce.persistencia.*;
import java.util.*;

/** Servicio de reclamos, devoluciones y calificaciones. */
public class ServicioPostVenta {
    private final ReclamoDAO reclamoDAO;
    private final DevolucionDAO devolucionDAO;
    private final CalificacionDAO calificacionDAO;
    private final UsuarioDAO usuarioDAO;
    private final ProductoDAO productoDAO;
    private final OrdenDAO ordenDAO;

    public ServicioPostVenta() {
        DAOFactory fabrica = DAOFactory.getInstance();
        this.reclamoDAO = fabrica.crearReclamoDAO();
        this.devolucionDAO = fabrica.crearDevolucionDAO();
        this.calificacionDAO = fabrica.crearCalificacionDAO();
        this.usuarioDAO = fabrica.crearUsuarioDAO();
        this.productoDAO = fabrica.crearProductoDAO();
        this.ordenDAO = fabrica.crearOrdenDAO();
    }

    public Reclamo generarReclamo(String idCliente, String numeroOrden, String motivo)
            throws ECommerceException {
        if (motivo == null || motivo.isBlank()) {
            throw new DatosInvalidosException("El motivo del reclamo es obligatorio");
        }
        Cliente cliente = cliente(idCliente);
        Orden orden = ordenDAO.buscarPorNumero(numeroOrden);
        if (orden == null) throw new OrdenNoEncontradaException("No existe la orden " + numeroOrden);
        Reclamo reclamo = cliente.generarReclamo(orden, motivo);
        reclamoDAO.guardar(reclamo);
        return reclamo;
    }

    public List<Reclamo> listarReclamos() { return reclamoDAO.obtenerTodos(); }

    public Reclamo buscarReclamo(String numero) throws ECommerceException {
        Reclamo reclamo = reclamoDAO.buscarPorNumero(numero);
        if (reclamo == null) throw new ECommerceException("No existe el reclamo " + numero);
        return reclamo;
    }

    public void abrirReclamo(String numero) throws ECommerceException {
        Reclamo reclamo = buscarReclamo(numero);
        reclamo.abrir();
        reclamoDAO.actualizar(reclamo);
    }

    public void enRevision(String numero) throws ECommerceException {
        Reclamo reclamo = buscarReclamo(numero);
        reclamo.enRevision();
        reclamoDAO.actualizar(reclamo);
    }

    public void resolver(String numero) throws ECommerceException {
        Reclamo reclamo = buscarReclamo(numero);
        reclamo.resolver();
        reclamoDAO.actualizar(reclamo);
    }

    public void rechazar(String numero) throws ECommerceException {
        Reclamo reclamo = buscarReclamo(numero);
        reclamo.rechazar();
        reclamoDAO.actualizar(reclamo);
    }

    public Devolucion solicitarDevolucion(String idCliente, String codigoProducto, String motivo)
            throws ECommerceException {
        if (motivo == null || motivo.isBlank()) {
            throw new DatosInvalidosException("El motivo de la devolución es obligatorio");
        }
        Producto producto = productoDAO.buscarPorCodigo(codigoProducto);
        if (producto == null) {
            throw new ProductoNoEncontradoException("No existe el producto " + codigoProducto);
        }
        Devolucion devolucion = new Devolucion(
                "DEV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                cliente(idCliente), producto, motivo);
        devolucionDAO.guardar(devolucion);
        return devolucion;
    }

    public List<Devolucion> listarDevoluciones() { return devolucionDAO.obtenerTodos(); }

    public void aprobarDevolucion(String id) throws ECommerceException {
        Devolucion devolucion = buscarDevolucion(id);
        devolucion.aprobar();
        devolucionDAO.actualizar(devolucion);
    }

    public void rechazarDevolucion(String id) throws ECommerceException {
        Devolucion devolucion = buscarDevolucion(id);
        devolucion.rechazar();
        devolucionDAO.actualizar(devolucion);
    }

    public void completarDevolucion(String id) throws ECommerceException {
        Devolucion devolucion = buscarDevolucion(id);
        devolucion.completar();
        devolucionDAO.actualizar(devolucion);
    }

    public Calificacion calificar(String idCliente, String codigoProducto,
                                  int puntaje, String comentario) throws ECommerceException {
        Producto producto = productoDAO.buscarPorCodigo(codigoProducto);
        if (producto == null) {
            throw new ProductoNoEncontradoException("No existe el producto " + codigoProducto);
        }
        Cliente cliente = cliente(idCliente);
        Calificacion calificacion = new Calificacion(
                "CAL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                cliente, producto, puntaje, comentario, java.time.LocalDate.now().toString());
        if (!calificacion.esValida()) {
            throw new DatosInvalidosException("Puntaje entre 1 y 5 y comentario obligatorio");
        }
        cliente.calificar(producto, puntaje, comentario);
        calificacionDAO.guardar(calificacion);
        return calificacion;
    }

    public List<Calificacion> listarCalificaciones(String codigoProducto) {
        return calificacionDAO.obtenerTodos().stream()
                .filter(c -> c.getProducto() != null
                        && Objects.equals(c.getProducto().getCodigo(), codigoProducto))
                .toList();
    }

    public double promedioCalificaciones(String codigoProducto) {
        List<Calificacion> calificaciones = listarCalificaciones(codigoProducto);
        return calificaciones.isEmpty() ? 0
                : calificaciones.stream().mapToInt(Calificacion::getPuntaje).average().orElse(0);
    }

    private Devolucion buscarDevolucion(String id) throws ECommerceException {
        Devolucion devolucion = devolucionDAO.buscarPorId(id);
        if (devolucion == null) throw new ECommerceException("No existe la devolución " + id);
        return devolucion;
    }

    private Cliente cliente(String id) throws ECommerceException {
        Usuario usuario = usuarioDAO.buscarPorId(id);
        if (!(usuario instanceof Cliente cliente)) {
            throw new UsuarioNoEncontradoException("No existe el cliente " + id);
        }
        return cliente;
    }
}
