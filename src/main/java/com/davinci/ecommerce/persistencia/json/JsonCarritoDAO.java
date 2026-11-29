package com.davinci.ecommerce.persistencia.json;

import com.davinci.ecommerce.dominio.entidades.Carrito;
import com.davinci.ecommerce.persistencia.AbstractJsonDAO;
import com.davinci.ecommerce.persistencia.CarritoDAO;
import java.util.Objects;

public final class JsonCarritoDAO extends AbstractJsonDAO<Carrito> implements CarritoDAO {
    public JsonCarritoDAO() { super("carritos", Carrito.class); }
    @Override protected String idDe(Carrito entidad) { return entidad.getId(); }
    @Override public Carrito buscarPorCliente(String idCliente) {
        return obtenerTodos().stream()
                .filter(c -> c.getCliente() != null
                        && Objects.equals(c.getCliente().getId(), idCliente) && c.getActivo())
                .findFirst().orElse(null);
    }
}
