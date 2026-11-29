package com.davinci.ecommerce.servicios;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.EstadoProducto;
import com.davinci.ecommerce.excepciones.*;
import com.davinci.ecommerce.persistencia.*;
import java.util.*;

/** Servicio de productos, categorías, descuentos e inventario asociado. */
public class ServicioProductos {
    private final ProductoDAO productoDAO;
    private final CategoriaDAO categoriaDAO;
    private final ServicioInventario servicioInventario;

    public ServicioProductos() {
        DAOFactory fabrica = DAOFactory.getInstance();
        this.productoDAO = fabrica.crearProductoDAO();
        this.categoriaDAO = fabrica.crearCategoriaDAO();
        this.servicioInventario = new ServicioInventario();
    }

    public ServicioProductos(ProductoDAO productoDAO, CategoriaDAO categoriaDAO,
                             ServicioInventario servicioInventario) {
        this.productoDAO = productoDAO;
        this.categoriaDAO = categoriaDAO;
        this.servicioInventario = servicioInventario;
    }

    public Producto registrar(String codigo, String nombre, String descripcion, double precio,
                              String idCategoria, int stock, double peso, String tipo,
                              String datoExtra, double valorExtra) throws ECommerceException {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()) {
            throw new DatosInvalidosException("Código y nombre son obligatorios");
        }
        if (precio <= 0 || peso < 0) {
            throw new DatosInvalidosException("Precio y peso deben ser válidos");
        }
        if (productoDAO.buscarPorCodigo(codigo) != null) {
            throw new ProductoDuplicadoException("Ya existe el producto " + codigo);
        }
        Categoria categoria = categoriaDAO.buscarPorId(idCategoria);
        if (categoria == null) {
            throw new CategoriaNoEncontradaException("No existe la categoría " + idCategoria);
        }

        Producto producto = switch (tipo.toLowerCase(Locale.ROOT)) {
            case "fisico" -> {
                ProductoFisico fisico = new ProductoFisico();
                fisico.setDimensiones(datoExtra);
                fisico.setRequiereEnvio(true);
                yield fisico;
            }
            case "digital" -> {
                ProductoDigital digital = new ProductoDigital();
                digital.setUrlDescarga(datoExtra);
                digital.setTamanoMB(valorExtra);
                yield digital;
            }
            case "importado" -> {
                ProductoImportado importado = new ProductoImportado();
                importado.setPaisOrigen(datoExtra);
                importado.setArancel(valorExtra);
                yield importado;
            }
            default -> throw new DatosInvalidosException("Tipo de producto desconocido: " + tipo);
        };
        producto.setCodigo(codigo);
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(precio);
        producto.setCategoria(categoria);
        producto.setStock(stock);
        producto.setPeso(peso);
        producto.setEstado(stock > 0 ? EstadoProducto.ACTIVO : EstadoProducto.SIN_STOCK);

        productoDAO.guardar(producto);
        servicioInventario.crear(producto, stock, 0);
        categoria.agregarProducto(producto);
        return producto;
    }

    public void modificar(String codigo, String nombre, String descripcion, double precio,
                          String idCategoria, double peso) throws ECommerceException {
        Producto producto = buscarPorCodigo(codigo);
        if (precio <= 0 || peso < 0) throw new DatosInvalidosException("Precio y peso inválidos");
        Categoria categoria = categoriaDAO.buscarPorId(idCategoria);
        if (categoria == null) {
            throw new CategoriaNoEncontradaException("No existe la categoría " + idCategoria);
        }
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(precio);
        producto.setCategoria(categoria);
        producto.setPeso(peso);
        productoDAO.actualizar(producto);
    }

    public void eliminar(String codigo) throws ECommerceException {
        if (productoDAO.buscarPorCodigo(codigo) == null) {
            throw new ProductoNoEncontradoException("No existe el producto " + codigo);
        }
        productoDAO.eliminar(codigo);
    }

    public Producto buscarPorCodigo(String codigo) throws ECommerceException {
        Producto producto = productoDAO.buscarPorCodigo(codigo);
        if (producto == null) {
            throw new ProductoNoEncontradoException("No existe el producto " + codigo);
        }
        return producto;
    }

    public List<Producto> listar() { return productoDAO.obtenerTodos(); }

    public List<Producto> listarDisponibles() {
        return listar().stream().filter(p -> p.getEstado() == EstadoProducto.ACTIVO).toList();
    }

    public List<Producto> buscarPorNombre(String texto) {
        String filtro = texto == null ? "" : texto.toLowerCase(Locale.ROOT);
        return listar().stream()
                .filter(p -> p.getNombre().toLowerCase(Locale.ROOT).contains(filtro)).toList();
    }

    /** Devuelve el producto decorado sin alterar el precio base persistido. */
    public Producto aplicarDescuento(String codigo, double porcentaje, String temporada)
            throws ECommerceException {
        Producto producto = buscarPorCodigo(codigo);
        if (porcentaje <= 0 || porcentaje >= 100) {
            throw new DatosInvalidosException("El porcentaje debe estar entre 0 y 100");
        }
        if (temporada == null || temporada.isBlank()) {
            return new DescuentoPorcentaje(producto, porcentaje);
        }
        return new DescuentoTemporada(producto, temporada, porcentaje);
    }

    public void aplicarDescuentoPermanente(String codigo, double porcentaje) throws ECommerceException {
        Producto producto = buscarPorCodigo(codigo);
        producto.aplicarDescuento(porcentaje);
        productoDAO.actualizar(producto);
    }

    public Categoria crearCategoria(String id, String nombre, String descripcion)
            throws ECommerceException {
        if (id == null || id.isBlank() || nombre == null || nombre.isBlank()) {
            throw new DatosInvalidosException("Id y nombre de categoría son obligatorios");
        }
        if (categoriaDAO.buscarPorId(id) != null) {
            throw new DatosInvalidosException("Ya existe la categoría " + id);
        }
        Categoria categoria = new Categoria(id, nombre, descripcion);
        categoriaDAO.guardar(categoria);
        return categoria;
    }

    public void eliminarCategoria(String id) throws ECommerceException {
        if (categoriaDAO.buscarPorId(id) == null) {
            throw new CategoriaNoEncontradaException("No existe la categoría " + id);
        }
        categoriaDAO.eliminar(id);
    }

    public Categoria buscarCategoria(String id) throws ECommerceException {
        Categoria categoria = categoriaDAO.buscarPorId(id);
        if (categoria == null) {
            throw new CategoriaNoEncontradaException("No existe la categoría " + id);
        }
        return categoria;
    }

    public List<Categoria> listarCategorias() { return categoriaDAO.obtenerTodos(); }

    public void asociarProductoCategoria(String codigo, String idCategoria) throws ECommerceException {
        Producto producto = buscarPorCodigo(codigo);
        producto.setCategoria(buscarCategoria(idCategoria));
        productoDAO.actualizar(producto);
    }

    public ServicioInventario getServicioInventario() { return servicioInventario; }
}
