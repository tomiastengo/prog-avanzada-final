package com.davinci.ecommerce.persistencia.sqlite;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.persistencia.*;
import java.sql.*;
import java.util.*;

public class SqliteEnvioDAO implements EnvioDAO {
    private final Database db = Database.getInstance();

    @Override
    public void guardar(Envio e) {
        String sql = "INSERT OR REPLACE INTO envios(codigo_seguimiento,direccion,provincia,ciudad,codigo_postal,tipo,estado,costo,fecha_estimada) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getCodigoSeguimiento());
            ps.setString(2, e.getDireccion());
            ps.setString(3, e.getProvincia());
            ps.setString(4, e.getCiudad());
            ps.setString(5, e.getCodigoPostal());
            ps.setString(6, e.getTipo() == null ? null : e.getTipo().name());
            ps.setString(7, e.getEstado() == null ? null : e.getEstado().name());
            ps.setDouble(8, e.getCosto());
            ps.setString(9, e.getFechaEstimada());
            ps.executeUpdate();
            guardarHistorial(conn, e);
        } catch (SQLException ex) { throw new RuntimeException("Error guardando envio", ex); }
    }

    @Override
    public Envio buscarPorId(String id) { return buscarPorSeguimiento(id); }

    @Override
    public Envio buscarPorSeguimiento(String codigo) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM envios WHERE codigo_seguimiento=?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs, conn) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando envio", e); }
    }

    @Override
    public List<Envio> obtenerTodos() {
        List<Envio> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM envios"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs, conn));
        } catch (SQLException e) { throw new RuntimeException("Error listando envios", e); }
        return lista;
    }

    @Override public void actualizar(Envio entidad) { guardar(entidad); }

    @Override
    public void eliminar(String id) {
        try (Connection conn = db.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM cambios_envio WHERE envio_codigo=?")) { ps.setString(1, id); ps.executeUpdate(); }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM envios WHERE codigo_seguimiento=?")) { ps.setString(1, id); ps.executeUpdate(); }
        } catch (SQLException e) { throw new RuntimeException("Error eliminando envio", e); }
    }

    private Envio map(ResultSet rs, Connection conn) throws SQLException {
        Envio e = new Envio();
        e.setCodigoSeguimiento(rs.getString("codigo_seguimiento"));
        e.setDireccion(rs.getString("direccion"));
        e.setProvincia(rs.getString("provincia"));
        e.setCiudad(rs.getString("ciudad"));
        e.setCodigoPostal(rs.getString("codigo_postal"));
        String tipo = rs.getString("tipo"); e.setTipo(tipo == null ? null : TipoEnvio.valueOf(tipo));
        String estado = rs.getString("estado"); e.setEstado(estado == null ? null : EstadoEnvio.valueOf(estado));
        e.setCosto(rs.getDouble("costo"));
        e.setFechaEstimada(rs.getString("fecha_estimada"));
        e.setHistorial(cargarHistorial(conn, e.getCodigoSeguimiento()));
        return e;
    }

    private void guardarHistorial(Connection conn, Envio envio) throws SQLException {
        try (PreparedStatement del = conn.prepareStatement("DELETE FROM cambios_envio WHERE envio_codigo=?")) {
            del.setString(1, envio.getCodigoSeguimiento()); del.executeUpdate();
        }
        if (envio.getHistorial() == null) return;
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO cambios_envio(envio_codigo,estado_anterior,estado_nuevo,fecha,observacion) VALUES(?,?,?,?,?)")) {
            for (CambioEstado c : envio.getHistorial()) {
                ps.setString(1, envio.getCodigoSeguimiento());
                ps.setString(2, c.getEstadoAnterior());
                ps.setString(3, c.getEstadoNuevo());
                ps.setString(4, c.getFecha());
                ps.setString(5, c.getObservacion());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private List<CambioEstado> cargarHistorial(Connection conn, String codigo) throws SQLException {
        List<CambioEstado> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM cambios_envio WHERE envio_codigo=? ORDER BY id")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new CambioEstado(rs.getString("estado_anterior"), rs.getString("estado_nuevo"), rs.getString("fecha"), rs.getString("observacion")));
                }
            }
        }
        return lista;
    }
}
