package com.davinci.ecommerce.persistencia;

import com.davinci.ecommerce.dominio.entidades.Inventario;
import java.util.List;

public interface InventarioDAO extends DAO<Inventario> {

    Inventario buscarPorProducto(String codigo);
}
