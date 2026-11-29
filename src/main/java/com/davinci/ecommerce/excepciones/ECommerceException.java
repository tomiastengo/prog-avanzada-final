package com.davinci.ecommerce.excepciones;

public class ECommerceException extends Exception {
    public ECommerceException(String mensaje) { super(mensaje); }

    public String getCodigo() { return getClass().getSimpleName().toUpperCase(); }
}
