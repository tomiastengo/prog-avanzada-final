package com.davinci.ecommerce.persistencia;

import java.util.List;

public interface DAO<T> {
    void guardar(T entidad);
    T buscarPorId(String id);
    List<T> obtenerTodos();
    void actualizar(T entidad);
    void eliminar(String id);
}
