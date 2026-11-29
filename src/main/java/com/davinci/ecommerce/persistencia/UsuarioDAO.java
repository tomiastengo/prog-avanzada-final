package com.davinci.ecommerce.persistencia;

import com.davinci.ecommerce.dominio.entidades.Usuario;
import java.util.List;

public interface UsuarioDAO extends DAO<Usuario> {

    Usuario buscarPorEmail(String email);
}
