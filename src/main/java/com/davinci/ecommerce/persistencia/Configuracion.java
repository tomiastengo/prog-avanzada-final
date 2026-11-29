package com.davinci.ecommerce.persistencia;

/** Singleton de configuración de persistencia. */
public final class Configuracion {
    private static final Configuracion INSTANCIA = new Configuracion();

    private final String urlBaseDatos;
    private final String formatoPersistencia;

    private Configuracion() {
        this.urlBaseDatos = System.getProperty("ecommerce.data.dir", "data");
        this.formatoPersistencia = System.getProperty("ecommerce.persistencia", "JSON").toUpperCase();
    }

    public static Configuracion getInstance() { return INSTANCIA; }

    public String getUrlBaseDatos() { return urlBaseDatos; }

    public String getFormatoPersistencia() { return formatoPersistencia; }
}
