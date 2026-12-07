package com.davinci.ecommerce.persistencia.sqlite;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.TipoMovimiento;
import com.davinci.ecommerce.persistencia.*;
import java.sql.*;
import java.util.*;

public class SqliteInventarioDAO implements InventarioDAO {
    private final Database db = Database.getInstance();

    @Override
    public void guardar(Inventario inv) {
        String sql = "INSERT OR REPLACE INTO inventarios(id,producto_codigo,stock_actual,stock_minimo) VALUES(?,?,?,?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, inv.getId());
            ps.setString(2, inv.getProducto() == null ? null : inv.getProducto().getCodigo());
            ps.setInt(3, inv.getStockActual());
            ps.setInt(4, inv.getStockMinimo());
            ps.executeUpdate();
            guardarMovimientos(conn, inv);
        } catch (SQLException e) { throw new RuntimeException("Error guardando inventario", e); }
    }

    @Override
    public Inventario buscarPorId(String id) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM inventarios WHERE id=?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs, conn) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando inventario", e); }
    }

    @Override
    public Inventario buscarPorProducto(String codigo) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM inventarios WHERE producto_codigo=?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs, conn) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando inventario por producto", e); }
    }

    @Override
    public List<Inventario> obtenerTodos() {
        List<Inventario> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM inventarios"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs, conn));
        } catch (SQLException e) { throw new RuntimeException("Error listando inventarios", e); }
        return lista;
    }

    @Override public void actualizar(Inventario entidad) { guardar(entidad); }

    @Override
    public void eliminar(String id) {
        try (Connection conn = db.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM movimientos_inventario WHERE inventario_id=?")) { ps.setString(1, id); ps.executeUpdate(); }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM inventarios WHERE id=?")) { ps.setString(1, id); ps.executeUpdate(); }
        } catch (SQLException e) { throw new RuntimeException("Error eliminando inventario", e); }
    }

    private Inventario map(ResultSet rs, Connection conn) throws SQLException {
        Inventario inv = new Inventario();
        inv.setId(rs.getString("id"));
        String codigo = rs.getString("producto_codigo");
        Producto p = codigo == null ? null : DAOFactory.getInstance().crearProductoDAO().buscarPorCodigo(codigo);
        inv.setProducto(p);
        inv.setStockActual(rs.getInt("stock_actual"));
        inv.setStockMinimo(rs.getInt("stock_minimo"));
        inv.setMovimientos(cargarMovimientos(conn, inv.getId()));
        return inv;
    }

    private void guardarMovimientos(Connection conn, Inventario inv) throws SQLException {
        try (PreparedStatement del = conn.prepareStatement("DELETE FROM movimientos_inventario WHERE inventario_id=?")) {
            del.setString(1, inv.getId()); del.executeUpdate();
        }
        if (inv.getMovimientos() == null) return;
        try (PreparedStatement ps = conn.prepareStatement("INSERT OR REPLACE INTO movimientos_inventario(id,inventario_id,tipo,cantidad,fecha,motivo,stock_resultante) VALUES(?,?,?,?,?,?,?)")) {
            for (MovimientoInventario m : inv.getMovimientos()) {
                ps.setString(1, m.getId());
                ps.setString(2, inv.getId());
                ps.setString(3, m.getTipo() == null ? null : m.getTipo().name());
                ps.setInt(4, m.getCantidad());
                ps.setString(5, m.getFecha());
                ps.setString(6, m.getMotivo());
                ps.setInt(7, m.getStockResultante());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private List<MovimientoInventario> cargarMovimientos(Connection conn, String inventarioId) throws SQLException {
        List<MovimientoInventario> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM movimientos_inventario WHERE inventario_id=? ORDER BY fecha")) {
            ps.setString(1, inventarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MovimientoInventario m = new MovimientoInventario();
                    m.setId(rs.getString("id"));
                    String tipo = rs.getString("tipo");
                    m.setTipo(tipo == null ? null : TipoMovimiento.valueOf(tipo));
                    m.setCantidad(rs.getInt("cantidad"));
                    m.setFecha(rs.getString("fecha"));
                    m.setMotivo(rs.getString("motivo"));
                    m.setStockResultante(rs.getInt("stock_resultante"));
                    lista.add(m);
                }
            }
        }
        return lista;
    }
}
