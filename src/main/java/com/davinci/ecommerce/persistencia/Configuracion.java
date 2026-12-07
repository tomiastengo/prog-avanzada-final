package com.davinci.ecommerce.persistencia;

import java.nio.file.Path;

/** Singleton de configuracion de la base SQLite. */
public final class Configuracion {
    private static final Configuracion INSTANCIA = new Configuracion();

    private final String dataDir;
    private final String urlBaseDatos;

    private Configuracion() {
        this.dataDir = System.getProperty("ecommerce.data.dir", "data");
        this.urlBaseDatos = "jdbc:sqlite:" + Path.of(dataDir).resolve("ecommerce.db");
    }

    public static Configuracion getInstance() { return INSTANCIA; }

    public String getDataDir() { return dataDir; }

    public String getUrlBaseDatos() { return urlBaseDatos; }
}
