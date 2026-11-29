package com.davinci.ecommerce.persistencia.json;

import com.davinci.ecommerce.dominio.entidades.Inventario;
import com.davinci.ecommerce.persistencia.AbstractJsonDAO;
import com.davinci.ecommerce.persistencia.InventarioDAO;
import java.util.Objects;

public final class JsonInventarioDAO extends AbstractJsonDAO<Inventario> implements InventarioDAO {
    public JsonInventarioDAO() { super("inventarios", Inventario.class); }
    @Override protected String idDe(Inventario entidad) { return entidad.getId(); }
    @Override public Inventario buscarPorProducto(String codigo) {
        return obtenerTodos().stream()
                .filter(i -> i.getProducto() != null
                        && Objects.equals(i.getProducto().getCodigo(), codigo))
                .findFirst().orElse(null);
    }
}
