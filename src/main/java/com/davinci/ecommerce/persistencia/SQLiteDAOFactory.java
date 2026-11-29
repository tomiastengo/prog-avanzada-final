package com.davinci.ecommerce.persistencia;

/**
 * Implementación alternativa prevista en el diagrama. Requiere un driver JDBC
 * SQLite (dependencia externa), por lo que en esta entrega sin gestor de build
 * se utiliza {@link JsonDAOFactory} como persistencia activa.
 */
public final class SQLiteDAOFactory extends DAOFactory {
    private static final String MENSAJE =
            "SQLiteDAOFactory requiere el driver JDBC; usar DAOFactory.getInstance() (JSON)";

    private UnsupportedOperationException noDisponible() {
        return new UnsupportedOperationException(MENSAJE);
    }

    @Override public UsuarioDAO crearUsuarioDAO() { throw noDisponible(); }
    @Override public ProductoDAO crearProductoDAO() { throw noDisponible(); }
    @Override public CategoriaDAO crearCategoriaDAO() { throw noDisponible(); }
    @Override public InventarioDAO crearInventarioDAO() { throw noDisponible(); }
    @Override public OrdenDAO crearOrdenDAO() { throw noDisponible(); }
    @Override public ReclamoDAO crearReclamoDAO() { throw noDisponible(); }
    @Override public EnvioDAO crearEnvioDAO() { throw noDisponible(); }
    @Override public DevolucionDAO crearDevolucionDAO() { throw noDisponible(); }
    @Override public CalificacionDAO crearCalificacionDAO() { throw noDisponible(); }
    @Override public CarritoDAO crearCarritoDAO() { throw noDisponible(); }
    @Override public PagoDAO crearPagoDAO() { throw noDisponible(); }
}
