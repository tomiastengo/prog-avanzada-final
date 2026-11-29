package com.davinci.ecommerce.persistencia.json;

import com.davinci.ecommerce.dominio.entidades.Envio;
import com.davinci.ecommerce.persistencia.AbstractJsonDAO;
import com.davinci.ecommerce.persistencia.EnvioDAO;
import java.util.Objects;

public final class JsonEnvioDAO extends AbstractJsonDAO<Envio> implements EnvioDAO {
    public JsonEnvioDAO() { super("envios", Envio.class); }
    @Override protected String idDe(Envio entidad) { return entidad.getCodigoSeguimiento(); }
    @Override public Envio buscarPorSeguimiento(String codigo) { return buscarPorId(codigo); }
}
