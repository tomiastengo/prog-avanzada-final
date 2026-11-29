package com.davinci.ecommerce.presentacion;

import com.davinci.ecommerce.excepciones.ECommerceException;
import com.davinci.ecommerce.servicios.*;

/** Carga mínima de datos para que el sistema sea usable desde la primera ejecución. */
public final class DatosIniciales {
    private DatosIniciales() {}

    public static void cargar() throws ECommerceException {
        ServicioUsuarios usuarios = new ServicioUsuarios();
        if (usuarios.listar().isEmpty()) {
            usuarios.registrar("administrador", "U-ADMIN", "Ana", "Administradora",
                    "admin@davinci.com", "admin123", RolesPorDefecto.CODIGO_ADMIN);
            usuarios.registrar("operador", "U-OPER", "Luis", "Operador",
                    "operador@davinci.com", "oper123", RolesPorDefecto.CODIGO_OPERADOR);
            usuarios.registrar("logistica", "U-LOGI", "Marta", "Logística",
                    "logistica@davinci.com", "logi123", RolesPorDefecto.CODIGO_LOGISTICA);
            usuarios.registrar("cliente", "U-CLI", "Camila", "Cliente",
                    "cliente@davinci.com", "cli123", RolesPorDefecto.CODIGO_CLIENTE);
        }

        ServicioProductos productos = new ServicioProductos();
        if (productos.listarCategorias().isEmpty()) {
            productos.crearCategoria("CAT-1", "Tecnología", "Computación y electrónica");
            productos.crearCategoria("CAT-2", "Hogar", "Artículos para el hogar");
            productos.crearCategoria("CAT-3", "Deportes", "Actividad física");
        }
        if (productos.listar().isEmpty()) {
            productos.registrar("P-1", "Laptop GX", "Notebook 16 GB", 1500, "CAT-1",
                    10, 2.2, "fisico", "40x30x5 cm", 0);
            productos.registrar("P-2", "Cafetera", "Cafetera automática", 250, "CAT-2",
                    5, 3.5, "fisico", "25x20x30 cm", 0);
            productos.registrar("P-3", "Curso Java", "Acceso digital permanente", 100, "CAT-1",
                    99, 0, "digital", "https://ejemplo.com/curso-java", 450);
            productos.registrar("P-4", "Pelota", "Pelota de fútbol", 80, "CAT-3",
                    20, 0.4, "fisico", "22x22x22 cm", 0);
            productos.registrar("P-5", "Importador", "Teclado importado", 300, "CAT-1",
                    8, 0.8, "importado", "China", 15);
        }
    }
}
