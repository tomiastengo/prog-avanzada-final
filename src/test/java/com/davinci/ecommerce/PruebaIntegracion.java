package com.davinci.ecommerce;

import com.davinci.ecommerce.control.CheckoutFacade;
import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.presentacion.DatosIniciales;
import com.davinci.ecommerce.servicios.*;
import java.util.Map;

/** Prueba de integración sin frameworks: recorre el flujo completo de compra. */
public class PruebaIntegracion {
    public static void main(String[] args) throws Exception {
        System.setProperty("ecommerce.data.dir", args.length > 0 ? args[0] : "data-test");

        DatosIniciales.cargar();
        ServicioUsuarios usuarios = new ServicioUsuarios();
        Usuario cliente = usuarios.login("cliente@davinci.com", "cli123");
        check(cliente instanceof Cliente, "login de cliente");

        ServicioProductos productos = new ServicioProductos();
        check(productos.listar().size() >= 5, "productos iniciales");
        check(productos.aplicarDescuento("P-1", 10, "verano").calcularPrecioFinal() == 1350,
                "decorator de descuento");

        ServicioCarrito carrito = new ServicioCarrito();
        carrito.agregar(cliente.getId(), "P-1", 1);
        check(carrito.calcularTotal(cliente.getId()) == 1500, "total del carrito");

        ServicioPagos pagos = new ServicioPagos();
        Pago pago = pagos.crear("tarjeta_credito", carrito.calcularTotal(cliente.getId()),
                Map.of("numeroTarjeta", "4111111111111111", "vencimiento", "12/29", "cvv", "123"));
        check(pago.getEstado() == EstadoPago.APROBADO, "pago aprobado");

        ServicioEnvios envios = new ServicioEnvios();
        Envio envio = envios.crear("Av. Siempre Viva 123", "Buenos Aires", "CABA", "1420",
                TipoEnvio.ESTANDAR, 2.2, 10, Map.of("dias", "3", "tarifa", "2500"));
        check(envio.getCosto() > 0, "costo de envío");

        CheckoutFacade checkout = new CheckoutFacade();
        Orden orden = checkout.checkout(cliente.getId(), pago, envio);
        check(orden.getTotal() == 1500, "total de la orden");
        check(orden.getEstado() == EstadoOrden.CREADA, "estado inicial de la orden");
        check(carrito.obtener(cliente.getId()).getItems().isEmpty(), "carrito vaciado");

        ServicioOrdenes ordenes = new ServicioOrdenes();
        ordenes.cambiarEstado(orden.getNumero(), EstadoOrden.PAGADA);
        check(ordenes.buscarPorNumero(orden.getNumero()).getHistorial().size() >= 2, "historial de orden");

        envios.actualizarEstado(envio.getCodigoSeguimiento(), EstadoEnvio.DESPACHADO);
        envios.actualizarEstado(envio.getCodigoSeguimiento(), EstadoEnvio.ENTREGADO);
        check(envios.consultar(envio.getCodigoSeguimiento()).getEstado() == EstadoEnvio.ENTREGADO,
                "seguimiento de envío");

        ServicioNotificaciones notificaciones = new ServicioNotificaciones();
        notificaciones.adjuntar(orden.getNumero(), cliente.getEmail());
        notificaciones.notificar(orden.getNumero());
        check(notificaciones.enviadas(cliente.getEmail()).size() == 1, "observer de notificaciones");

        ServicioPostVenta postventa = new ServicioPostVenta();
        Reclamo reclamo = postventa.generarReclamo(cliente.getId(), orden.getNumero(), "Producto dañado");
        postventa.resolver(reclamo.getNumero());
        check(postventa.buscarReclamo(reclamo.getNumero()).getEstado() == EstadoReclamo.RESUELTO,
                "reclamo resuelto y persistido");
        postventa.calificar(cliente.getId(), "P-1", 5, "Excelente producto");
        check(postventa.promedioCalificaciones("P-1") == 5, "calificación");

        ServicioReportes reportes = new ServicioReportes();
        check(reportes.cantidadTotalUsuarios() == 4, "cantidad de usuarios");
        check(reportes.cantidadProductos() >= 5, "cantidad de productos");
        check(reportes.ordenesGeneradas() >= 1, "cantidad de órdenes");
        check(reportes.recaudacionTotal() >= 1500, "recaudación");
        check(reportes.generarReporte("resumen").getContenido().contains("Usuarios"), "reporte resumen");

        // Persistencia entre instancias: los DAOs vuelven a leer del JSON en cada consulta.
        check(new ServicioUsuarios().listar().size() == 4, "persistencia de usuarios");
        check(new ServicioOrdenes().listar().size() >= 1, "persistencia de órdenes");

        System.out.println("PRUEBA DE INTEGRACIÓN OK");
    }

    private static void check(boolean condicion, String descripcion) {
        if (!condicion) throw new AssertionError("Falló: " + descripcion);
        System.out.println("OK - " + descripcion);
    }
}
