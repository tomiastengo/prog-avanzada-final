package com.davinci.ecommerce.persistencia;

import com.davinci.ecommerce.persistencia.sqlite.*;

/** Fabrica concreta que persiste en SQLite mediante JDBC. */
public final class SQLiteDAOFactory extends DAOFactory {
    private static final UsuarioDAO USUARIOS = new SqliteUsuarioDAO();
    private static final ProductoDAO PRODUCTOS = new SqliteProductoDAO();
    private static final CategoriaDAO CATEGORIAS = new SqliteCategoriaDAO();
    private static final InventarioDAO INVENTARIOS = new SqliteInventarioDAO();
    private static final OrdenDAO ORDENES = new SqliteOrdenDAO();
    private static final ReclamoDAO RECLAMOS = new SqliteReclamoDAO();
    private static final EnvioDAO ENVIOS = new SqliteEnvioDAO();
    private static final DevolucionDAO DEVOLUCIONES = new SqliteDevolucionDAO();
    private static final CalificacionDAO CALIFICACIONES = new SqliteCalificacionDAO();
    private static final CarritoDAO CARRITOS = new SqliteCarritoDAO();
    private static final PagoDAO PAGOS = new SqlitePagoDAO();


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
