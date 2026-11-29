package com.davinci.ecommerce.dominio.interfaces;

public interface EstrategiaEnvio {
    double calcularCosto(double peso, double distancia);
    String getNombre();
}
