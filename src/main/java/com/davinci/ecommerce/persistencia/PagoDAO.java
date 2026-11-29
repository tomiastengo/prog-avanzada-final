package com.davinci.ecommerce.persistencia;

import com.davinci.ecommerce.dominio.entidades.Pago;

public interface PagoDAO extends DAO<Pago> {
    Pago buscarPorTransaccion(String transaccion);
}
