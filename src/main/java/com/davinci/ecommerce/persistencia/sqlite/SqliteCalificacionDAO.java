package com.davinci.ecommerce.persistencia.sqlite;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.persistencia.*;
import java.sql.*;
import java.util.*;

public class SqliteCalificacionDAO implements CalificacionDAO {
    private final Database db = Database.getInstance();

    @Override
    public void guardar(Calificacion c) {
        String sql = "INSERT OR REPLACE INTO calificaciones(id,cliente_id,producto_codigo,puntaje,comentario,fecha) VALUES(?,?,?,?,?,?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getId());
            ps.setString(2, c.getCliente() == null ? null : c.getCliente().getId());
            ps.setString(3, c.getProducto() == null ? null : c.getProducto().getCodigo());
            ps.setInt(4, c.getPuntaje());
            ps.setString(5, c.getComentario());
            ps.setString(6, c.getFecha());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Error guardando calificacion", e); }
    }

    @Override
    public Calificacion buscarPorId(String id) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM calificaciones WHERE id=?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando calificacion", e); }
    }

    @Override
    public List<Calificacion> obtenerTodos() {
        List<Calificacion> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM calificaciones"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException("Error listando calificaciones", e); }
        return lista;
    }

    @Override public void actualizar(Calificacion entidad) { guardar(entidad); }

    @Override
    public void eliminar(String id) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM calificaciones WHERE id=?")) {
            ps.setString(1, id); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Error eliminando calificacion", e); }
    }

    private Calificacion map(ResultSet rs) throws SQLException {
        Calificacion c = new Calificacion();
        c.setId(rs.getString("id"));
        String clienteId = rs.getString("cliente_id");
        if (clienteId != null) {
            Usuario u = DAOFactory.getInstance().crearUsuarioDAO().buscarPorId(clienteId);
            if (u instanceof Cliente cli) c.setCliente(cli);
        }
        String codigo = rs.getString("producto_codigo");
        if (codigo != null) c.setProducto(DAOFactory.getInstance().crearProductoDAO().buscarPorCodigo(codigo));
        c.setPuntaje(rs.getInt("puntaje"));
        c.setComentario(rs.getString("comentario"));
        c.setFecha(rs.getString("fecha"));
        return c;
    }
}
