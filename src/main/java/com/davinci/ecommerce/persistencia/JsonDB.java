package com.davinci.ecommerce.persistencia;

import com.davinci.ecommerce.util.Json;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Base de datos documental simple: un archivo JSON por entidad. */
public final class JsonDB {
    private final Path directorio;

    public JsonDB() { this(Configuracion.getInstance().getUrlBaseDatos()); }

    public JsonDB(String directorio) { this.directorio = Paths.get(directorio); }

    public synchronized <T> List<T> leer(String nombre, Class<T> tipo) {
        Path archivo = ruta(nombre);
        if (!Files.exists(archivo)) return new ArrayList<>();
        try {
            String contenido = Files.readString(archivo, StandardCharsets.UTF_8);
            if (contenido.isBlank()) return new ArrayList<>();
            return Json.fromJsonLista(contenido, tipo);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + archivo, e);
        }
    }

    public synchronized void escribir(String nombre, Collection<?> entidades) {
        try {
            Files.createDirectories(directorio);
            Path archivo = ruta(nombre);
            Path temporal = Files.createTempFile(directorio, nombre, ".tmp");
            Files.writeString(temporal, Json.toJson(entidades), StandardCharsets.UTF_8);
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo escribir " + nombre, e);
        }
    }

    public Path getDirectorio() { return directorio; }

    private Path ruta(String nombre) { return directorio.resolve(nombre + ".json"); }
}
