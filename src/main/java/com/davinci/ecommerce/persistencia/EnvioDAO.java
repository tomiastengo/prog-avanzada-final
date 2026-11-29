package com.davinci.ecommerce.persistencia;

import com.davinci.ecommerce.dominio.entidades.Envio;
import java.util.List;

public interface EnvioDAO extends DAO<Envio> {

    Envio buscarPorSeguimiento(String codigo);
}
