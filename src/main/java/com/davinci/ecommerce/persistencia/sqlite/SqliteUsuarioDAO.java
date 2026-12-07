package com.davinci.ecommerce.persistencia.sqlite;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.EstadoUsuario;
import com.davinci.ecommerce.persistencia.Database;
import com.davinci.ecommerce.persistencia.UsuarioDAO;
import java.sql.*;
import java.util.*;

public class SqliteUsuarioDAO implements UsuarioDAO {
    private final Database db = Database.getInstance();

    @Override
    public void guardar(Usuario u) {
        String sql = "INSERT OR REPLACE INTO usuarios(id,tipo,nombre,apellido,email,password,fecha_alta,estado,rol_codigo,rol_nombre,rol_descripcion,rol_activo) VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getId());
            ps.setString(2, tipo(u));
            ps.setString(3, u.getNombre());
            ps.setString(4, u.getApellido());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getPassword());
            ps.setString(7, u.getFechaAlta());
            ps.setString(8, u.getEstado() == null ? null : u.getEstado().name());
            Rol r = u.getRol();
            ps.setString(9, r == null ? null : r.getCodigo());
            ps.setString(10, r == null ? null : r.getNombre());
            ps.setString(11, r == null ? null : r.getDescripcion());
            ps.setInt(12, r != null && r.getActivo() ? 1 : 0);
            ps.executeUpdate();
            guardarPermisos(c, r);
        } catch (SQLException e) {
            throw new RuntimeException("Error guardando usuario", e);
        }
    }

    @Override
    public Usuario buscarPorId(String id) {
        String sql = "SELECT * FROM usuarios WHERE id = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs, c);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error buscando usuario", e);
        }
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        String sql = "SELECT * FROM usuarios WHERE email = ?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs, c);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error buscando usuario por email", e);
        }
    }

    @Override
    public List<Usuario> obtenerTodos() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY id";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs, c));
        } catch (SQLException e) {
            throw new RuntimeException("Error listando usuarios", e);
        }
        return lista;
    }

    @Override
    public void actualizar(Usuario entidad) { guardar(entidad); }

    @Override
    public void eliminar(String id) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM usuarios WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error eliminando usuario", e);
        }
    }

    private Usuario map(ResultSet rs, Connection c) throws SQLException {
        String tipo = rs.getString("tipo");
        Usuario u;
        switch (tipo == null ? "" : tipo) {
            case "CLIENTE": u = new Cliente(); break;
            case "ADMINISTRADOR": u = new Administrador(); break;
            case "OPERADOR": u = new OperadorVentas(); break;
            case "LOGISTICA": u = new ResponsableLogistica(); break;
            default: u = new Cliente(); break;
        }
        u.setId(rs.getString("id"));
        u.setNombre(rs.getString("nombre"));
        u.setApellido(rs.getString("apellido"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setFechaAlta(rs.getString("fecha_alta"));
        String estado = rs.getString("estado");
        u.setEstado(estado == null ? EstadoUsuario.ACTIVO : EstadoUsuario.valueOf(estado));
        String rolCodigo = rs.getString("rol_codigo");
        if (rolCodigo != null) {
            Rol rol = new Rol(rolCodigo, rs.getString("rol_nombre"), rs.getString("rol_descripcion"));
            rol.setActivo(rs.getInt("rol_activo") == 1);
            rol.setPermisos(cargarPermisos(c, rolCodigo));
            u.setRol(rol);
        }
        return u;
    }

    private void guardarPermisos(Connection c, Rol rol) throws SQLException {
        if (rol == null || rol.getCodigo() == null) return;
        try (PreparedStatement del = c.prepareStatement("DELETE FROM permisos_rol WHERE rol_codigo = ?")) {
            del.setString(1, rol.getCodigo());
            del.executeUpdate();
        }
        if (rol.getPermisos() == null) return;
        try (PreparedStatement ps = c.prepareStatement("INSERT OR REPLACE INTO permisos_rol(rol_codigo,permiso_codigo,descripcion,modulo) VALUES(?,?,?,?)")) {
            for (Permiso p : rol.getPermisos()) {
                ps.setString(1, rol.getCodigo());
                ps.setString(2, p.getCodigo());
                ps.setString(3, p.getDescripcion());
                ps.setString(4, p.getModulo());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private Set<Permiso> cargarPermisos(Connection c, String rolCodigo) throws SQLException {
        Set<Permiso> permisos = new HashSet<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM permisos_rol WHERE rol_codigo = ?")) {
            ps.setString(1, rolCodigo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    permisos.add(new Permiso(rs.getString("permiso_codigo"), rs.getString("descripcion"), rs.getString("modulo")));
                }
            }
        }
        return permisos;
    }

    private String tipo(Usuario u) {
        if (u instanceof Cliente) return "CLIENTE";
        if (u instanceof Administrador) return "ADMINISTRADOR";
        if (u instanceof OperadorVentas) return "OPERADOR";
        if (u instanceof ResponsableLogistica) return "LOGISTICA";
        return "CLIENTE";
    }
}
