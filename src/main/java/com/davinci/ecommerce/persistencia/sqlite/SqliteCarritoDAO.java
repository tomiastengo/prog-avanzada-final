package com.davinci.ecommerce.persistencia.sqlite;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.persistencia.*;
import java.sql.*;
import java.util.*;

public class SqliteCarritoDAO implements CarritoDAO {
    private final Database db = Database.getInstance();

    @Override
    public void guardar(Carrito carrito) {
        String sql = "INSERT OR REPLACE INTO carritos(id,cliente_id,activo) VALUES(?,?,?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, carrito.getId());
            ps.setString(2, carrito.getCliente() == null ? null : carrito.getCliente().getId());
            ps.setInt(3, carrito.getActivo() ? 1 : 0);
            ps.executeUpdate();
            guardarItems(conn, carrito);
        } catch (SQLException e) { throw new RuntimeException("Error guardando carrito", e); }
    }

    @Override
    public Carrito buscarPorId(String id) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM carritos WHERE id=?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs, conn) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando carrito", e); }
    }

    @Override
    public Carrito buscarPorCliente(String idCliente) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM carritos WHERE cliente_id=? AND activo=1 LIMIT 1")) {
            ps.setString(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs, conn) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando carrito por cliente", e); }
    }

    @Override
    public List<Carrito> obtenerTodos() {
        List<Carrito> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM carritos"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs, conn));
        } catch (SQLException e) { throw new RuntimeException("Error listando carritos", e); }
        return lista;
    }

    @Override public void actualizar(Carrito entidad) { guardar(entidad); }

    @Override
    public void eliminar(String id) {
        try (Connection conn = db.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM items_carrito WHERE carrito_id=?")) { ps.setString(1, id); ps.executeUpdate(); }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM carritos WHERE id=?")) { ps.setString(1, id); ps.executeUpdate(); }
        } catch (SQLException e) { throw new RuntimeException("Error eliminando carrito", e); }
    }

    private Carrito map(ResultSet rs, Connection conn) throws SQLException {
        Carrito c = new Carrito();
        c.setId(rs.getString("id"));
        String clienteId = rs.getString("cliente_id");
        if (clienteId != null) {
            Usuario u = DAOFactory.getInstance().crearUsuarioDAO().buscarPorId(clienteId);
            if (u instanceof Cliente cliente) c.setCliente(cliente);
        }
        c.setActivo(rs.getInt("activo") == 1);
        c.setItems(cargarItems(conn, c.getId()));
        return c;
    }

    private void guardarItems(Connection conn, Carrito carrito) throws SQLException {
        try (PreparedStatement del = conn.prepareStatement("DELETE FROM items_carrito WHERE carrito_id=?")) {
            del.setString(1, carrito.getId()); del.executeUpdate();
        }
        if (carrito.getItems() == null) return;
        try (PreparedStatement ps = conn.prepareStatement("INSERT OR REPLACE INTO items_carrito(carrito_id,producto_codigo,cantidad,precio_unitario,subtotal) VALUES(?,?,?,?,?)")) {
            for (ItemCarrito item : carrito.getItems()) {
                ps.setString(1, carrito.getId());
                ps.setString(2, item.getProducto() == null ? null : item.getProducto().getCodigo());
                ps.setInt(3, item.getCantidad());
                ps.setDouble(4, item.getPrecioUnitario());
                ps.setDouble(5, item.getSubtotal());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private List<ItemCarrito> cargarItems(Connection conn, String carritoId) throws SQLException {
        List<ItemCarrito> items = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM items_carrito WHERE carrito_id=?")) {
            ps.setString(1, carritoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ItemCarrito item = new ItemCarrito();
                    String codigo = rs.getString("producto_codigo");
                    Producto p = codigo == null ? null : DAOFactory.getInstance().crearProductoDAO().buscarPorCodigo(codigo);
                    item.setProducto(p);
                    item.setCantidad(rs.getInt("cantidad"));
                    item.setPrecioUnitario(rs.getDouble("precio_unitario"));
                    item.setSubtotal(rs.getDouble("subtotal"));
                    if (item.getProducto() != null) items.add(item);
                }
            }
        }
        return items;
    }
}
