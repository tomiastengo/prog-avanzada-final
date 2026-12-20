package com.davinci.ecommerce.servicios;

import com.davinci.ecommerce.dominio.entidades.Usuario;
import com.davinci.ecommerce.dominio.enums.EstadoUsuario;
import com.davinci.ecommerce.excepciones.PermisoDenegadoException;

/** Servicio de autorización por rol. */
public class ServicioPermisos {
    public static final String USUARIOS = "USUARIOS";
    public static final String PRODUCTOS = "PRODUCTOS";
    public static final String CONSULTAR_PRODUCTOS = "CONSULTAR_PRODUCTOS";
    public static final String CARRITO = "CARRITO";
    public static final String COMPRAR = "COMPRAR";
    public static final String PEDIDOS = "PEDIDOS";
    public static final String ORDENES = "ORDENES";
    public static final String PAGOS = "PAGOS";
    public static final String ENVIOS = "ENVIOS";
    public static final String POSTVENTA = "POSTVENTA";
    public static final String REPORTES = "REPORTES";

    public boolean puede(Usuario usuario, String accion) {
        if (usuario == null || accion == null || accion.isBlank()) return false;
        if (usuario.getEstado() == EstadoUsuario.ACTIVO
                && usuario.tienePermiso("*")) return true;
        return usuario.tienePermiso(accion);
    }

    public void verificar(Usuario usuario, String accion) throws PermisoDenegadoException {
        if (!puede(usuario, accion)) {
            String nombre = usuario == null ? "invitado" : usuario.getNombre();
            throw new PermisoDenegadoException("El usuario " + nombre + " no puede ejecutar: " + accion);
        }
    }
}
