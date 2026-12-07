package com.davinci.ecommerce.persistencia.sqlite;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.EstadoProducto;
import com.davinci.ecommerce.persistencia.*;
import java.sql.*;
import java.util.*;

public class SqliteProductoDAO implements ProductoDAO {
    private final Database db = Database.getInstance();

    @Override
    public void guardar(Producto p) {
        String sql = "INSERT OR REPLACE INTO productos(codigo,tipo,nombre,descripcion,precio,categoria_id,stock,peso,estado,dimensiones,requiere_envio,url_descarga,tamano_mb,pais_origen,arancel) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, tipo(p));
            ps.setString(3, p.getNombre());
            ps.setString(4, p.getDescripcion());
            ps.setDouble(5, p.getPrecio());
            ps.setString(6, p.getCategoria() == null ? null : p.getCategoria().getId());
            ps.setInt(7, p.getStock());
            ps.setDouble(8, p.getPeso());
            ps.setString(9, p.getEstado() == null ? null : p.getEstado().name());
            if (p instanceof ProductoFisico pf) {
                ps.setString(10, pf.getDimensiones());
                ps.setInt(11, pf.getRequiereEnvio() ? 1 : 0);
                ps.setNull(12, Types.VARCHAR); ps.setNull(13, Types.REAL); ps.setNull(14, Types.VARCHAR); ps.setNull(15, Types.REAL);
            } else if (p instanceof ProductoDigital pd) {
                ps.setNull(10, Types.VARCHAR); ps.setNull(11, Types.INTEGER);
                ps.setString(12, pd.getUrlDescarga()); ps.setDouble(13, pd.getTamanoMB());
                ps.setNull(14, Types.VARCHAR); ps.setNull(15, Types.REAL);
            } else if (p instanceof ProductoImportado pi) {
                ps.setNull(10, Types.VARCHAR); ps.setNull(11, Types.INTEGER); ps.setNull(12, Types.VARCHAR); ps.setNull(13, Types.REAL);
                ps.setString(14, pi.getPaisOrigen()); ps.setDouble(15, pi.getArancel());
            } else {
                ps.setNull(10, Types.VARCHAR); ps.setNull(11, Types.INTEGER); ps.setNull(12, Types.VARCHAR); ps.setNull(13, Types.REAL); ps.setNull(14, Types.VARCHAR); ps.setNull(15, Types.REAL);
            }
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Error guardando producto", e); }
    }

    @Override
    public Producto buscarPorId(String id) { return buscarPorCodigo(id); }

    @Override
    public Producto buscarPorCodigo(String codigo) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM productos WHERE codigo=?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new RuntimeException("Error buscando producto", e); }
    }

    @Override
    public List<Producto> obtenerTodos() {
        List<Producto> lista = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM productos ORDER BY codigo"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        } catch (SQLException e) { throw new RuntimeException("Error listando productos", e); }
        return lista;
    }

    @Override public void actualizar(Producto entidad) { guardar(entidad); }

    @Override
    public void eliminar(String id) {
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM productos WHERE codigo=?")) {
            ps.setString(1, id); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Error eliminando producto", e); }
    }

    private Producto map(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        Producto p;
        if ("FISICO".equals(tipo)) {
            ProductoFisico pf = new ProductoFisico();
            pf.setDimensiones(rs.getString("dimensiones"));
            pf.setRequiereEnvio(rs.getInt("requiere_envio") == 1);
            p = pf;
        } else if ("DIGITAL".equals(tipo)) {
            ProductoDigital pd = new ProductoDigital();
            pd.setUrlDescarga(rs.getString("url_descarga"));
            pd.setTamanoMB(rs.getDouble("tamano_mb"));
            p = pd;
        } else if ("IMPORTADO".equals(tipo)) {
            ProductoImportado pi = new ProductoImportado();
            pi.setPaisOrigen(rs.getString("pais_origen"));
            pi.setArancel(rs.getDouble("arancel"));
            p = pi;
        } else {
            p = new ProductoFisico();
        }
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecio(rs.getDouble("precio"));
        String catId = rs.getString("categoria_id");
        if (catId != null) {
            Categoria c = DAOFactory.getInstance().crearCategoriaDAO().buscarPorId(catId);
            if (c == null) { c = new Categoria(); c.setId(catId); }
            p.setCategoria(c);
        }
        p.setStock(rs.getInt("stock"));
        p.setPeso(rs.getDouble("peso"));
        String estado = rs.getString("estado");
        p.setEstado(estado == null ? EstadoProducto.ACTIVO : EstadoProducto.valueOf(estado));
        return p;
    }

    private String tipo(Producto p) {
        if (p instanceof ProductoFisico) return "FISICO";
        if (p instanceof ProductoDigital) return "DIGITAL";
        if (p instanceof ProductoImportado) return "IMPORTADO";
        return "FISICO";
    }
}
