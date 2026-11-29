package com.davinci.ecommerce.persistencia.json;

import com.davinci.ecommerce.dominio.entidades.Orden;
import com.davinci.ecommerce.persistencia.AbstractJsonDAO;
import com.davinci.ecommerce.persistencia.OrdenDAO;
import java.util.Objects;

public final class JsonOrdenDAO extends AbstractJsonDAO<Orden> implements OrdenDAO {
    public JsonOrdenDAO() { super("ordens", Orden.class); }
    @Override protected String idDe(Orden entidad) { return entidad.getNumero(); }
    @Override public Orden buscarPorNumero(String numero) { return buscarPorId(numero); }
}
