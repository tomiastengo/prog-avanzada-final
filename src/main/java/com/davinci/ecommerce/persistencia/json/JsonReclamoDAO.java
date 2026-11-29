package com.davinci.ecommerce.persistencia.json;

import com.davinci.ecommerce.dominio.entidades.Reclamo;
import com.davinci.ecommerce.persistencia.AbstractJsonDAO;
import com.davinci.ecommerce.persistencia.ReclamoDAO;
import java.util.Objects;

public final class JsonReclamoDAO extends AbstractJsonDAO<Reclamo> implements ReclamoDAO {
    public JsonReclamoDAO() { super("reclamos", Reclamo.class); }
    @Override protected String idDe(Reclamo entidad) { return entidad.getNumero(); }
    @Override public Reclamo buscarPorNumero(String numero) { return buscarPorId(numero); }
}
