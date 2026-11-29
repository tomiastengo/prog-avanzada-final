package com.davinci.ecommerce.persistencia;

import com.davinci.ecommerce.dominio.entidades.Producto;
import java.util.List;

public interface ProductoDAO extends DAO<Producto> {

    Producto buscarPorCodigo(String codigo);
}
