package com.davinci.ecommerce.persistencia.json;

import com.davinci.ecommerce.dominio.entidades.Devolucion;
import com.davinci.ecommerce.persistencia.AbstractJsonDAO;
import com.davinci.ecommerce.persistencia.DevolucionDAO;
import java.util.Objects;

public final class JsonDevolucionDAO extends AbstractJsonDAO<Devolucion> implements DevolucionDAO {
    public JsonDevolucionDAO() { super("devolucions", Devolucion.class); }
    @Override protected String idDe(Devolucion entidad) { return entidad.getId(); }
}
