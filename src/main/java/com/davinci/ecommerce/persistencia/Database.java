package com.davinci.ecommerce.persistencia;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;

/**
 * Conexion centralizada a SQLite. Crea la base y las tablas si no existen.
 */
public final class Database {
    private static final Database INSTANCIA = new Database();

    private Database() {
        try {
            Files.createDirectories(Path.of(Configuracion.getInstance().getDataDir()));
        } catch (Exception e) {
            throw new RuntimeException("No se pudo crear el directorio de datos", e);
        }
        crearTablas();
    }

    public static Database getInstance() { return INSTANCIA; }

    public Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(Configuracion.getInstance().getUrlBaseDatos());
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    private void crearTablas() {
        String[] ddl = new String[] {
            "CREATE TABLE IF NOT EXISTS usuarios (" +
                "id TEXT PRIMARY KEY, tipo TEXT NOT NULL, nombre TEXT, apellido TEXT, email TEXT UNIQUE, " +
                "password TEXT, fecha_alta TEXT, estado TEXT, rol_codigo TEXT, rol_nombre TEXT, " +
                "rol_descripcion TEXT, rol_activo INTEGER DEFAULT 1)",
            "CREATE TABLE IF NOT EXISTS permisos_rol (" +
                "rol_codigo TEXT NOT NULL, permiso_codigo TEXT NOT NULL, descripcion TEXT, modulo TEXT, " +
                "PRIMARY KEY (rol_codigo, permiso_codigo))",
            "CREATE TABLE IF NOT EXISTS categorias (" +
                "id TEXT PRIMARY KEY, nombre TEXT, descripcion TEXT, activo INTEGER DEFAULT 1)",
            "CREATE TABLE IF NOT EXISTS productos (" +
                "codigo TEXT PRIMARY KEY, tipo TEXT NOT NULL, nombre TEXT, descripcion TEXT, precio REAL, " +
                "categoria_id TEXT, stock INTEGER, peso REAL, estado TEXT, dimensiones TEXT, " +
                "requiere_envio INTEGER, url_descarga TEXT, tamano_mb REAL, pais_origen TEXT, arancel REAL)",
            "CREATE TABLE IF NOT EXISTS inventarios (" +
                "id TEXT PRIMARY KEY, producto_codigo TEXT, stock_actual INTEGER, stock_minimo INTEGER)",
            "CREATE TABLE IF NOT EXISTS movimientos_inventario (" +
                "id TEXT PRIMARY KEY, inventario_id TEXT, tipo TEXT, cantidad INTEGER, fecha TEXT, motivo TEXT, stock_resultante INTEGER)",
            "CREATE TABLE IF NOT EXISTS carritos (" +
                "id TEXT PRIMARY KEY, cliente_id TEXT, activo INTEGER DEFAULT 1)",
            "CREATE TABLE IF NOT EXISTS items_carrito (" +
                "carrito_id TEXT NOT NULL, producto_codigo TEXT NOT NULL, cantidad INTEGER, precio_unitario REAL, subtotal REAL, " +
                "PRIMARY KEY (carrito_id, producto_codigo))",
            "CREATE TABLE IF NOT EXISTS pagos (" +
                "id TEXT PRIMARY KEY, monto REAL, fecha TEXT, estado TEXT, transaccion_id TEXT, metodo TEXT)",
            "CREATE TABLE IF NOT EXISTS envios (" +
                "codigo_seguimiento TEXT PRIMARY KEY, direccion TEXT, provincia TEXT, ciudad TEXT, codigo_postal TEXT, " +
                "tipo TEXT, estado TEXT, costo REAL, fecha_estimada TEXT)",
            "CREATE TABLE IF NOT EXISTS cambios_envio (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, envio_codigo TEXT, estado_anterior TEXT, estado_nuevo TEXT, fecha TEXT, observacion TEXT)",
            "CREATE TABLE IF NOT EXISTS ordenes (" +
                "numero TEXT PRIMARY KEY, cliente_id TEXT, fecha TEXT, total REAL, estado TEXT, pago_id TEXT, envio_codigo TEXT)",
            "CREATE TABLE IF NOT EXISTS items_orden (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, orden_numero TEXT, producto_codigo TEXT, cantidad INTEGER, precio_unitario REAL, subtotal REAL)",
            "CREATE TABLE IF NOT EXISTS cambios_orden (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, orden_numero TEXT, estado_anterior TEXT, estado_nuevo TEXT, fecha TEXT, observacion TEXT)",
            "CREATE TABLE IF NOT EXISTS reclamos (" +
                "numero TEXT PRIMARY KEY, cliente_id TEXT, orden_numero TEXT, motivo TEXT, descripcion TEXT, fecha TEXT, estado TEXT)",
            "CREATE TABLE IF NOT EXISTS devoluciones (" +
                "id TEXT PRIMARY KEY, cliente_id TEXT, producto_codigo TEXT, motivo TEXT, fecha TEXT, estado TEXT)",
            "CREATE TABLE IF NOT EXISTS calificaciones (" +
                "id TEXT PRIMARY KEY, cliente_id TEXT, producto_codigo TEXT, puntaje INTEGER, comentario TEXT, fecha TEXT)"
        };
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            for (String sql : ddl) {
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo inicializar la base SQLite", e);
        }
    }
}
