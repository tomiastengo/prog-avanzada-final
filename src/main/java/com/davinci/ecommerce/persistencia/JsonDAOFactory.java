package com.davinci.ecommerce.persistencia;

import com.davinci.ecommerce.persistencia.json.*;

/** Fábrica concreta que persiste en archivos JSON. */
public final class JsonDAOFactory extends DAOFactory {
    private static final UsuarioDAO USUARIOS = new JsonUsuarioDAO();
    private static final ProductoDAO PRODUCTOS = new JsonProductoDAO();
    private static final CategoriaDAO CATEGORIAS = new JsonCategoriaDAO();
    private static final InventarioDAO INVENTARIOS = new JsonInventarioDAO();
    private static final OrdenDAO ORDENES = new JsonOrdenDAO();
    private static final ReclamoDAO RECLAMOS = new JsonReclamoDAO();
    private static final EnvioDAO ENVIOS = new JsonEnvioDAO();
    private static final DevolucionDAO DEVOLUCIONES = new JsonDevolucionDAO();
    private static final CalificacionDAO CALIFICACIONES = new JsonCalificacionDAO();
    private static final CarritoDAO CARRITOS = new JsonCarritoDAO();
    private static final PagoDAO PAGOS = new JsonPagoDAO();

    @Override public UsuarioDAO crearUsuarioDAO() { return USUARIOS; }
    @Override public ProductoDAO crearProductoDAO() { return PRODUCTOS; }
    @Override public CategoriaDAO crearCategoriaDAO() { return CATEGORIAS; }
    @Override public InventarioDAO crearInventarioDAO() { return INVENTARIOS; }
    @Override public OrdenDAO crearOrdenDAO() { return ORDENES; }
    @Override public ReclamoDAO crearReclamoDAO() { return RECLAMOS; }
    @Override public EnvioDAO crearEnvioDAO() { return ENVIOS; }
    @Override public DevolucionDAO crearDevolucionDAO() { return DEVOLUCIONES; }
    @Override public CalificacionDAO crearCalificacionDAO() { return CALIFICACIONES; }
    @Override public CarritoDAO crearCarritoDAO() { return CARRITOS; }
    @Override public PagoDAO crearPagoDAO() { return PAGOS; }
}
