package com.davinci.ecommerce.servicios;

import com.davinci.ecommerce.dominio.entidades.*;
import java.util.*;

/** Roles y permisos iniciales del sistema, según los casos de uso. */
public final class RolesPorDefecto {
    public static final String CODIGO_ADMIN = "ADMIN";
    public static final String CODIGO_CLIENTE = "CLIENTE";
    public static final String CODIGO_OPERADOR = "OPERADOR";
    public static final String CODIGO_LOGISTICA = "LOGISTICA";

    private RolesPorDefecto() {}

    public static Map<String, Rol> crear() {
        Map<String, Rol> roles = new LinkedHashMap<>();
        roles.put(CODIGO_ADMIN, rol(CODIGO_ADMIN, "Administrador",
                "Acceso total a usuarios, productos, inventario y reportes",
                ServicioPermisos.USUARIOS, ServicioPermisos.PRODUCTOS, "*"));
        roles.put(CODIGO_CLIENTE, rol(CODIGO_CLIENTE, "Cliente",
                "Consulta de productos, carrito, compras y postventa",
                ServicioPermisos.CONSULTAR_PRODUCTOS, ServicioPermisos.CARRITO,
                ServicioPermisos.COMPRAR, ServicioPermisos.PEDIDOS, ServicioPermisos.POSTVENTA));
        roles.put(CODIGO_OPERADOR, rol(CODIGO_OPERADOR, "Operador de Ventas",
                "Administración de órdenes, pagos y reclamos",
                ServicioPermisos.CONSULTAR_PRODUCTOS, ServicioPermisos.ORDENES,
                ServicioPermisos.PAGOS, ServicioPermisos.POSTVENTA));
        roles.put(CODIGO_LOGISTICA, rol(CODIGO_LOGISTICA, "Responsable de Logística",
                "Gestión de envíos y estados de entrega",
                ServicioPermisos.ENVIOS, ServicioPermisos.PEDIDOS));
        return roles;
    }

    private static Rol rol(String codigo, String nombre, String descripcion, String... acciones) {
        Rol rol = new Rol(codigo, nombre, descripcion);
        for (String accion : acciones) {
            rol.agregarPermiso(new Permiso(accion, accion, "Sistema"));
        }
        return rol;
    }
}
