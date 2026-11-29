package com.davinci.ecommerce.persistencia.json;

import com.davinci.ecommerce.dominio.entidades.Calificacion;
import com.davinci.ecommerce.persistencia.AbstractJsonDAO;
import com.davinci.ecommerce.persistencia.CalificacionDAO;
import java.util.Objects;

public final class JsonCalificacionDAO extends AbstractJsonDAO<Calificacion> implements CalificacionDAO {
    public JsonCalificacionDAO() { super("calificacions", Calificacion.class); }
    @Override protected String idDe(Calificacion entidad) { return entidad.getId(); }
}
