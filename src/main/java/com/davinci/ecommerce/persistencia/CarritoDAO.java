package com.davinci.ecommerce.persistencia;

import com.davinci.ecommerce.dominio.entidades.Carrito;

public interface CarritoDAO extends DAO<Carrito> {
    Carrito buscarPorCliente(String idCliente);
}
