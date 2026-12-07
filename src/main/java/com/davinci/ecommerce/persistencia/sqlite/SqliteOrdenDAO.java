package com.davinci.ecommerce.persistencia.sqlite;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.EstadoOrden;
import com.davinci.ecommerce.persistencia.*;
import java.sql.*;
import java.util.*;

public class SqliteOrdenDAO implements OrdenDAO {
    private final Database db = Database.getInstance();

    @Override
    public void guardar(Orden o) {
        String sql = "INSERT OR REPLACE INTO ordenes(numero,cliente_id,fecha,total,estado,pago_id,envio_codigo) VALUES(?,?,?,?,?,?,?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, o.getNumero());
            ps.setString(2, o.getCliente() == null ? null : o.getCliente().getId());
            ps.setString(3, o.getFecha());
            ps.setDouble(4, o.getTotal());
            ps.setString(5, o.getEstado() == null ? null : o.getEstado().name());
            ps.setString(6, o.getPago() == null ? null : o.getPago().getId());
            ps.setString(7, o.getEnvio() == null ? null : o.getEnvio().getCodigoSeguimiento());
            ps.executeUpdate();
            guardarItems(conn, o);
            guardarHistorial(conn, o);
        } catch (SQLException e) { throw new RuntimeException("Error guardando orden", e); }
    }

    @Override
    public Orden buscarPorId(String id) { return buscarPorNumero(id); }

    @Override
    public Orden buscarPorNumero(String numero) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM ordenes WHERE numero=?")) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs, conn) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando orden", e); }
    }

    @Override
    public List<Orden> obtenerTodos() {
        List<Orden> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM ordenes ORDER BY fecha"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs, conn));
        } catch (SQLException e) { throw new RuntimeException("Error listando ordenes", e); }
        return lista;
    }

    @Override public void actualizar(Orden entidad) { guardar(entidad); }

    @Override
    public void eliminar(String id) {
        try (Connection conn = db.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM items_orden WHERE orden_numero=?")) { ps.setString(1, id); ps.executeUpdate(); }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM cambios_orden WHERE orden_numero=?")) { ps.setString(1, id); ps.executeUpdate(); }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM ordenes WHERE numero=?")) { ps.setString(1, id); ps.executeUpdate(); }
        } catch (SQLException e) { throw new RuntimeException("Error eliminando orden", e); }
    }

    private Orden map(ResultSet rs, Connection conn) throws SQLException {
        Orden o = new Orden();
        o.setNumero(rs.getString("numero"));
        String clienteId = rs.getString("cliente_id");
        if (clienteId != null) {
            Usuario u = DAOFactory.getInstance().crearUsuarioDAO().buscarPorId(clienteId);
            if (u instanceof Cliente c) o.setCliente(c);
        }
        o.setFecha(rs.getString("fecha"));
        o.setTotal(rs.getDouble("total"));
        String estado = rs.getString("estado");
        o.setEstado(estado == null ? null : EstadoOrden.valueOf(estado));
        String pagoId = rs.getString("pago_id");
        if (pagoId != null) o.setPago(DAOFactory.getInstance().crearPagoDAO().buscarPorId(pagoId));
        String envioCodigo = rs.getString("envio_codigo");
        if (envioCodigo != null) o.setEnvio(DAOFactory.getInstance().crearEnvioDAO().buscarPorSeguimiento(envioCodigo));
        o.setItems(cargarItems(conn, o.getNumero()));
        o.setHistorial(cargarHistorial(conn, o.getNumero()));
        return o;
    }

    private void guardarItems(Connection conn, Orden o) throws SQLException {
        try (PreparedStatement del = conn.prepareStatement("DELETE FROM items_orden WHERE orden_numero=?")) { del.setString(1, o.getNumero()); del.executeUpdate(); }
        if (o.getItems() == null) return;
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO items_orden(orden_numero,producto_codigo,cantidad,precio_unitario,subtotal) VALUES(?,?,?,?,?)")) {
            for (ItemOrden item : o.getItems()) {
                ps.setString(1, o.getNumero());
                ps.setString(2, item.getProducto() == null ? null : item.getProducto().getCodigo());
                ps.setInt(3, item.getCantidad());
                ps.setDouble(4, item.getPrecioUnitario());
                ps.setDouble(5, item.getSubtotal());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private List<ItemOrden> cargarItems(Connection conn, String numero) throws SQLException {
        List<ItemOrden> items = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM items_orden WHERE orden_numero=?")) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ItemOrden item = new ItemOrden();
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

    private void guardarHistorial(Connection conn, Orden o) throws SQLException {
        try (PreparedStatement del = conn.prepareStatement("DELETE FROM cambios_orden WHERE orden_numero=?")) { del.setString(1, o.getNumero()); del.executeUpdate(); }
        if (o.getHistorial() == null) return;
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO cambios_orden(orden_numero,estado_anterior,estado_nuevo,fecha,observacion) VALUES(?,?,?,?,?)")) {
            for (CambioEstado c : o.getHistorial()) {
                ps.setString(1, o.getNumero());
                ps.setString(2, c.getEstadoAnterior());
                ps.setString(3, c.getEstadoNuevo());
                ps.setString(4, c.getFecha());
                ps.setString(5, c.getObservacion());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private List<CambioEstado> cargarHistorial(Connection conn, String numero) throws SQLException {
        List<CambioEstado> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM cambios_orden WHERE orden_numero=? ORDER BY id")) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(new CambioEstado(rs.getString("estado_anterior"), rs.getString("estado_nuevo"), rs.getString("fecha"), rs.getString("observacion")));
            }
        }
        return lista;
    }
}
