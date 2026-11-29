package com.davinci.ecommerce.persistencia.json;

import com.davinci.ecommerce.dominio.entidades.Producto;
import com.davinci.ecommerce.persistencia.AbstractJsonDAO;
import com.davinci.ecommerce.persistencia.ProductoDAO;
import java.util.Objects;

public final class JsonProductoDAO extends AbstractJsonDAO<Producto> implements ProductoDAO {
    public JsonProductoDAO() { super("productos", Producto.class); }
    @Override protected String idDe(Producto entidad) { return entidad.getCodigo(); }
    @Override public Producto buscarPorCodigo(String codigo) { return buscarPorId(codigo); }
}
