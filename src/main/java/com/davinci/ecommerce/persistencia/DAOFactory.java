package com.davinci.ecommerce.persistencia;

/** Abstract Factory: centraliza la creación de todos los DAOs del sistema. */
public abstract class DAOFactory {
    private static final DAOFactory INSTANCIA = new JsonDAOFactory();

    public static DAOFactory getInstance() { return INSTANCIA; }

    public abstract UsuarioDAO crearUsuarioDAO();

    public abstract ProductoDAO crearProductoDAO();

    public abstract CategoriaDAO crearCategoriaDAO();

    public abstract InventarioDAO crearInventarioDAO();

    public abstract OrdenDAO crearOrdenDAO();

    public abstract ReclamoDAO crearReclamoDAO();

    public abstract EnvioDAO crearEnvioDAO();

    public abstract DevolucionDAO crearDevolucionDAO();

    public abstract CalificacionDAO crearCalificacionDAO();

    public abstract CarritoDAO crearCarritoDAO();

    public abstract PagoDAO crearPagoDAO();
}
