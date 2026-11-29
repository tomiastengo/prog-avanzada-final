package com.davinci.ecommerce.servicios;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.EstadoProducto;
import com.davinci.ecommerce.excepciones.*;
import com.davinci.ecommerce.persistencia.*;
import java.util.*;

/** Servicio de stock y movimientos de inventario. */
public class ServicioInventario {
    private final InventarioDAO inventarioDAO;
    private final ProductoDAO productoDAO;

    public ServicioInventario() {
        DAOFactory fabrica = DAOFactory.getInstance();
        this.inventarioDAO = fabrica.crearInventarioDAO();
        this.productoDAO = fabrica.crearProductoDAO();
    }

    public ServicioInventario(InventarioDAO inventarioDAO, ProductoDAO productoDAO) {
        this.inventarioDAO = inventarioDAO;
        this.productoDAO = productoDAO;
    }

    public Inventario crear(Producto producto, int stockActual, int stockMinimo)
            throws ECommerceException {
        if (stockActual < 0 || stockMinimo < 0) {
            throw new DatosInvalidosException("El stock no puede ser negativo");
        }
        Inventario anterior = inventarioDAO.buscarPorProducto(producto.getCodigo());
        if (anterior != null) return anterior;
        Inventario inventario = new Inventario("INV-" + producto.getCodigo(), producto,
                stockActual, stockMinimo);
        inventarioDAO.guardar(inventario);
        sincronizarProducto(producto.getCodigo(), stockActual);
        return inventario;
    }

    public void ingresarStock(String codigo, int cantidad, String motivo) throws ECommerceException {
        validarCantidad(cantidad);
        Inventario inventario = buscar(codigo);
        inventario.ingresarStock(cantidad, motivo);
        inventarioDAO.actualizar(inventario);
        sincronizarProducto(codigo, inventario.getStockActual());
    }

    public void egresarStock(String codigo, int cantidad, String motivo) throws ECommerceException {
        validarCantidad(cantidad);
        Inventario inventario = buscar(codigo);
        inventario.egresarStock(cantidad, motivo);
        inventarioDAO.actualizar(inventario);
        sincronizarProducto(codigo, inventario.getStockActual());
    }

    public void ajustarStock(String codigo, int nuevoStock, String motivo) throws ECommerceException {
        if (nuevoStock < 0) throw new DatosInvalidosException("El stock no puede ser negativo");
        Inventario inventario = buscar(codigo);
        inventario.ajustarStock(nuevoStock, motivo);
        inventarioDAO.actualizar(inventario);
        sincronizarProducto(codigo, inventario.getStockActual());
    }

    public int consultarStock(String codigo) throws ECommerceException {
        return buscar(codigo).consultarStock();
    }

    public List<MovimientoInventario> historial(String codigo) throws ECommerceException {
        return new ArrayList<>(buscar(codigo).getHistorial());
    }

    public boolean hayStock(String codigo, int cantidad) throws ECommerceException {
        Producto producto = productoDAO.buscarPorCodigo(codigo);
        if (producto == null) throw new ProductoNoEncontradoException("No existe el producto " + codigo);
        return producto.validarDisponibilidad(cantidad) && buscar(codigo).getStockActual() >= cantidad;
    }

    public void validar(String codigo, int cantidad) throws ECommerceException {
        if (!hayStock(codigo, cantidad)) {
            throw new StockInsuficienteException("Stock insuficiente para " + codigo
                    + " (se solicitan " + cantidad + " unidades)");
        }
    }

    public void descontar(String codigo, int cantidad, String motivo) throws ECommerceException {
        validar(codigo, cantidad);
        egresarStock(codigo, cantidad, motivo);
        if (consultarStock(codigo) == 0) {
            Producto producto = productoDAO.buscarPorCodigo(codigo);
            producto.setEstado(EstadoProducto.SIN_STOCK);
            productoDAO.actualizar(producto);
        }
    }

    public List<Inventario> listar() { return inventarioDAO.obtenerTodos(); }

    private Inventario buscar(String codigo) throws ProductoNoEncontradoException {
        Inventario inventario = inventarioDAO.buscarPorProducto(codigo);
        if (inventario == null) {
            throw new ProductoNoEncontradoException("No hay inventario para " + codigo);
        }
        return inventario;
    }

    private void validarCantidad(int cantidad) throws DatosInvalidosException {
        if (cantidad <= 0) throw new DatosInvalidosException("La cantidad debe ser positiva");
    }

    private void sincronizarProducto(String codigo, int stock) throws ProductoNoEncontradoException {
        Producto producto = productoDAO.buscarPorCodigo(codigo);
        if (producto != null) {
            producto.setStock(stock);
            productoDAO.actualizar(producto);
        }
    }
}
