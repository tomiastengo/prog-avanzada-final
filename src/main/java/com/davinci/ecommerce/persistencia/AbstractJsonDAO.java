package com.davinci.ecommerce.persistencia;

import java.util.*;

/** Implementación base de DAO sobre archivos JSON. */
public abstract class AbstractJsonDAO<T> implements DAO<T> {
    protected final JsonDB db;
    protected final String archivo;
    protected final Class<T> tipo;

    protected AbstractJsonDAO(String archivo, Class<T> tipo) {
        this.db = new JsonDB();
        this.archivo = archivo;
        this.tipo = tipo;
    }

    /** Devuelve el identificador persistible de la entidad. */
    protected abstract String idDe(T entidad);

    @Override
    public synchronized void guardar(T entidad) {
        Objects.requireNonNull(entidad, "La entidad no puede ser nula");
        List<T> todos = obtenerTodos();
        String id = idDe(entidad);
        todos.removeIf(existente -> Objects.equals(idDe(existente), id));
        todos.add(entidad);
        db.escribir(archivo, todos);
    }

    @Override
    public synchronized T buscarPorId(String id) {
        return obtenerTodos().stream()
                .filter(entidad -> Objects.equals(idDe(entidad), id))
                .findFirst().orElse(null);
    }

    @Override
    public synchronized List<T> obtenerTodos() {
        return new ArrayList<>(db.leer(archivo, tipo));
    }

    @Override
    public synchronized void actualizar(T entidad) { guardar(entidad); }

    @Override
    public synchronized void eliminar(String id) {
        List<T> todos = obtenerTodos();
        if (todos.removeIf(entidad -> Objects.equals(idDe(entidad), id))) {
            db.escribir(archivo, todos);
        }
    }

    protected synchronized List<T> buscar(String campo, java.util.function.Predicate<T> condicion) {
        return obtenerTodos().stream().filter(condicion).toList();
    }
}
