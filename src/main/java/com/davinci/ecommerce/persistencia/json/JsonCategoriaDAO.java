package com.davinci.ecommerce.persistencia.json;

import com.davinci.ecommerce.dominio.entidades.Categoria;
import com.davinci.ecommerce.persistencia.AbstractJsonDAO;
import com.davinci.ecommerce.persistencia.CategoriaDAO;
import java.util.Objects;

public final class JsonCategoriaDAO extends AbstractJsonDAO<Categoria> implements CategoriaDAO {
    public JsonCategoriaDAO() { super("categorias", Categoria.class); }
    @Override protected String idDe(Categoria entidad) { return entidad.getId(); }
    @Override public Categoria buscarPorNombre(String nombre) {
        return obtenerTodos().stream()
                .filter(c -> Objects.equals(c.getNombre(), nombre)).findFirst().orElse(null);
    }
}
