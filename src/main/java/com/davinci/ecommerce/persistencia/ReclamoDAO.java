package com.davinci.ecommerce.persistencia;

import com.davinci.ecommerce.dominio.entidades.Reclamo;
import java.util.List;

public interface ReclamoDAO extends DAO<Reclamo> {

    Reclamo buscarPorNumero(String numero);
}
