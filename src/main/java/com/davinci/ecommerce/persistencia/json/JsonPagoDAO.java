package com.davinci.ecommerce.persistencia.json;

import com.davinci.ecommerce.dominio.entidades.Pago;
import com.davinci.ecommerce.persistencia.AbstractJsonDAO;
import com.davinci.ecommerce.persistencia.PagoDAO;
import java.util.Objects;

public final class JsonPagoDAO extends AbstractJsonDAO<Pago> implements PagoDAO {
    public JsonPagoDAO() { super("pagos", Pago.class); }
    @Override protected String idDe(Pago entidad) { return entidad.getId(); }
    @Override public Pago buscarPorTransaccion(String transaccion) {
        return obtenerTodos().stream()
                .filter(p -> Objects.equals(p.getTransaccionId(), transaccion))
                .findFirst().orElse(null);
    }
}
