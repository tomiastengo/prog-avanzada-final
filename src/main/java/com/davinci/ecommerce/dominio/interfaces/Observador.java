package com.davinci.ecommerce.dominio.interfaces;

import com.davinci.ecommerce.dominio.entidades.CambioEstado;

public interface Observador {
    void actualizar(CambioEstado cambio);
}
