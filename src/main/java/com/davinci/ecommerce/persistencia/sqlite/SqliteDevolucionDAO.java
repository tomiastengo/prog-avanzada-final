package com.davinci.ecommerce.persistencia.sqlite;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.EstadoDevolucion;
import com.davinci.ecommerce.persistencia.*;
import java.sql.*;
import java.util.*;

public class SqliteDevolucionDAO implements DevolucionDAO {
    private final Database db = Database.getInstance();

    @Override
    public void guardar(Devolucion d) {
        String sql = "INSERT OR REPLACE INTO devoluciones(id,cliente_id,producto_codigo,motivo,fecha,estado) VALUES(?,?,?,?,?,?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getId());
            ps.setString(2, d.getCliente() == null ? null : d.getCliente().getId());
            ps.setString(3, d.getProducto() == null ? null : d.getProducto().getCodigo());
            ps.setString(4, d.getMotivo());
            ps.setString(5, d.getFecha());
            ps.setString(6, d.getEstado() == null ? null : d.getEstado().name());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Error guardando devolucion", e); }
    }

    @Override
    public Devolucion buscarPorId(String id) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM devoluciones WHERE id=?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando devolucion", e); }
    }

    @Override
    public List<Devolucion> obtenerTodos() {
        List<Devolucion> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM devoluciones"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException("Error listando devoluciones", e); }
        return lista;
    }

    @Override public void actualizar(Devolucion entidad) { guardar(entidad); }

    @Override
    public void eliminar(String id) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM devoluciones WHERE id=?")) {
            ps.setString(1, id); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Error eliminando devolucion", e); }
    }

    private Devolucion map(ResultSet rs) throws SQLException {
        Devolucion d = new Devolucion();
        d.setId(rs.getString("id"));
        String clienteId = rs.getString("cliente_id");
        if (clienteId != null) {
            Usuario u = DAOFactory.getInstance().crearUsuarioDAO().buscarPorId(clienteId);
            if (u instanceof Cliente c) d.setCliente(c);
        }
        String codigo = rs.getString("producto_codigo");
        if (codigo != null) d.setProducto(DAOFactory.getInstance().crearProductoDAO().buscarPorCodigo(codigo));
        d.setMotivo(rs.getString("motivo"));
        d.setFecha(rs.getString("fecha"));
        String estado = rs.getString("estado");
        d.setEstado(estado == null ? null : EstadoDevolucion.valueOf(estado));
        return d;
    }
}
