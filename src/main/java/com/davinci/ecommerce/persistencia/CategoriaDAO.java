package com.davinci.ecommerce.persistencia;

import com.davinci.ecommerce.dominio.entidades.Categoria;
import java.util.List;

public interface CategoriaDAO extends DAO<Categoria> {

    Categoria buscarPorNombre(String nombre);
}
