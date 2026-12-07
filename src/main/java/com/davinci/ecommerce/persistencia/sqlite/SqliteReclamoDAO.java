package com.davinci.ecommerce.persistencia.sqlite;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.EstadoReclamo;
import com.davinci.ecommerce.persistencia.*;
import java.sql.*;
import java.util.*;

public class SqliteReclamoDAO implements ReclamoDAO {
    private final Database db = Database.getInstance();

    @Override
    public void guardar(Reclamo r) {
        String sql = "INSERT OR REPLACE INTO reclamos(numero,cliente_id,orden_numero,motivo,descripcion,fecha,estado) VALUES(?,?,?,?,?,?,?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getNumero());
            ps.setString(2, r.getCliente() == null ? null : r.getCliente().getId());
            ps.setString(3, r.getOrden() == null ? null : r.getOrden().getNumero());
            ps.setString(4, r.getMotivo());
            ps.setString(5, r.getDescripcion());
            ps.setString(6, r.getFecha());
            ps.setString(7, r.getEstado() == null ? null : r.getEstado().name());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Error guardando reclamo", e); }
    }

    @Override public Reclamo buscarPorId(String id) { return buscarPorNumero(id); }

    @Override
    public Reclamo buscarPorNumero(String numero) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM reclamos WHERE numero=?")) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando reclamo", e); }
    }

    @Override
    public List<Reclamo> obtenerTodos() {
        List<Reclamo> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM reclamos"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException("Error listando reclamos", e); }
        return lista;
    }

    @Override public void actualizar(Reclamo entidad) { guardar(entidad); }

    @Override
    public void eliminar(String id) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM reclamos WHERE numero=?")) {
            ps.setString(1, id); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Error eliminando reclamo", e); }
    }

    private Reclamo map(ResultSet rs) throws SQLException {
        Reclamo r = new Reclamo();
        r.setNumero(rs.getString("numero"));
        String clienteId = rs.getString("cliente_id");
        if (clienteId != null) {
            Usuario u = DAOFactory.getInstance().crearUsuarioDAO().buscarPorId(clienteId);
            if (u instanceof Cliente c) r.setCliente(c);
        }
        String ordenNum = rs.getString("orden_numero");
        if (ordenNum != null) r.setOrden(DAOFactory.getInstance().crearOrdenDAO().buscarPorNumero(ordenNum));
        r.setMotivo(rs.getString("motivo"));
        r.setDescripcion(rs.getString("descripcion"));
        r.setFecha(rs.getString("fecha"));
        String estado = rs.getString("estado");
        r.setEstado(estado == null ? null : EstadoReclamo.valueOf(estado));
        return r;
    }
}
