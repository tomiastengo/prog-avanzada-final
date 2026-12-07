package com.davinci.ecommerce.persistencia.sqlite;

import com.davinci.ecommerce.dominio.entidades.Categoria;
import com.davinci.ecommerce.persistencia.CategoriaDAO;
import com.davinci.ecommerce.persistencia.Database;
import java.sql.*;
import java.util.*;

public class SqliteCategoriaDAO implements CategoriaDAO {
    private final Database db = Database.getInstance();

    @Override
    public void guardar(Categoria c) {
        String sql = "INSERT OR REPLACE INTO categorias(id,nombre,descripcion,activo) VALUES(?,?,?,?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getId());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getDescripcion());
            ps.setInt(4, c.getActivo() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Error guardando categoria", e); }
    }

    @Override
    public Categoria buscarPorId(String id) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM categorias WHERE id=?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando categoria", e); }
    }

    @Override
    public Categoria buscarPorNombre(String nombre) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM categorias WHERE nombre=?")) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando categoria por nombre", e); }
    }

    @Override
    public List<Categoria> obtenerTodos() {
        List<Categoria> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM categorias ORDER BY id"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException("Error listando categorias", e); }
        return lista;
    }

    @Override public void actualizar(Categoria entidad) { guardar(entidad); }

    @Override
    public void eliminar(String id) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM categorias WHERE id=?")) {
            ps.setString(1, id); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Error eliminando categoria", e); }
    }

    private Categoria map(ResultSet rs) throws SQLException {
        Categoria c = new Categoria();
        c.setId(rs.getString("id"));
        c.setNombre(rs.getString("nombre"));
        c.setDescripcion(rs.getString("descripcion"));
        c.setActivo(rs.getInt("activo") == 1);
        return c;
    }
}
