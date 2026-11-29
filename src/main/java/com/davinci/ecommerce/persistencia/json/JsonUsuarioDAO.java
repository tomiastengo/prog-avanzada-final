package com.davinci.ecommerce.persistencia.json;

import com.davinci.ecommerce.dominio.entidades.Usuario;
import com.davinci.ecommerce.persistencia.AbstractJsonDAO;
import com.davinci.ecommerce.persistencia.UsuarioDAO;
import java.util.Objects;

public final class JsonUsuarioDAO extends AbstractJsonDAO<Usuario> implements UsuarioDAO {
    public JsonUsuarioDAO() { super("usuarios", Usuario.class); }
    @Override protected String idDe(Usuario entidad) { return entidad.getId(); }
    @Override public Usuario buscarPorEmail(String email) {
        return obtenerTodos().stream()
                .filter(u -> Objects.equals(u.getEmail(), email)).findFirst().orElse(null);
    }
}
