package com.davinci.ecommerce.persistencia;

import com.davinci.ecommerce.dominio.entidades.Orden;
import java.util.List;

public interface OrdenDAO extends DAO<Orden> {

    Orden buscarPorNumero(String numero);
}
