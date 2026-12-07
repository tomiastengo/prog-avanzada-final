package com.davinci.ecommerce.persistencia.sqlite;

import com.davinci.ecommerce.dominio.entidades.Pago;
import com.davinci.ecommerce.dominio.enums.EstadoPago;
import com.davinci.ecommerce.persistencia.*;
import java.sql.*;
import java.util.*;

public class SqlitePagoDAO implements PagoDAO {
    private final Database db = Database.getInstance();

    @Override
    public void guardar(Pago p) {
        String sql = "INSERT OR REPLACE INTO pagos(id,monto,fecha,estado,transaccion_id,metodo) VALUES(?,?,?,?,?,?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setDouble(2, p.getMonto());
            ps.setString(3, p.getFecha());
            ps.setString(4, p.getEstado() == null ? null : p.getEstado().name());
            ps.setString(5, p.getTransaccionId());
            ps.setString(6, p.getMetodo());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Error guardando pago", e); }
    }

    @Override
    public Pago buscarPorId(String id) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM pagos WHERE id=?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando pago", e); }
    }

    @Override
    public Pago buscarPorTransaccion(String transaccion) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM pagos WHERE transaccion_id=?")) {
            ps.setString(1, transaccion);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando pago por transaccion", e); }
    }

    @Override
    public List<Pago> obtenerTodos() {
        List<Pago> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM pagos"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException("Error listando pagos", e); }
        return lista;
    }

    @Override public void actualizar(Pago entidad) { guardar(entidad); }

    @Override
    public void eliminar(String id) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM pagos WHERE id=?")) {
            ps.setString(1, id); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Error eliminando pago", e); }
    }

    private Pago map(ResultSet rs) throws SQLException {
        Pago p = new Pago();
        p.setId(rs.getString("id"));
        p.setMonto(rs.getDouble("monto"));
        p.setFecha(rs.getString("fecha"));
        String estado = rs.getString("estado");
        p.setEstado(estado == null ? EstadoPago.PENDIENTE : EstadoPago.valueOf(estado));
        p.setTransaccionId(rs.getString("transaccion_id"));
        p.setMetodo(rs.getString("metodo"));
        return p;
    }
}
