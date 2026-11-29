package com.davinci.ecommerce.presentacion;

import com.davinci.ecommerce.control.CheckoutFacade;
import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.excepciones.*;
import com.davinci.ecommerce.servicios.*;
import java.util.*;

/** Menú de consola con 13 opciones que expone todos los casos de uso del sistema. */
public class MenuPrincipal {
    private final Scanner lector = new Scanner(System.in);
    private final ServicioUsuarios servicioUsuarios = new ServicioUsuarios();
    private final ServicioPermisos servicioPermisos = new ServicioPermisos();
    private final ServicioProductos servicioProductos = new ServicioProductos();
    private final ServicioInventario servicioInventario = new ServicioInventario();
    private final ServicioCarrito servicioCarrito = new ServicioCarrito();
    private final ServicioOrdenes servicioOrdenes = new ServicioOrdenes();
    private final ServicioPagos servicioPagos = new ServicioPagos();
    private final ServicioEnvios servicioEnvios = new ServicioEnvios();
    private final ServicioPostVenta servicioPostVenta = new ServicioPostVenta();
    private final ServicioReportes servicioReportes = new ServicioReportes();
    private final ServicioNotificaciones servicioNotificaciones = new ServicioNotificaciones();
    private final CheckoutFacade checkoutFacade = new CheckoutFacade();
    private Usuario usuarioActual;

    public static void main(String[] args) {
        new MenuPrincipal().mostrarMenu();
    }

    public void mostrarMenu() {
        try {
            DatosIniciales.cargar();
        } catch (ECommerceException e) {
            System.out.println("Aviso al cargar datos iniciales: " + e.getMessage());
        }
        System.out.println("=== E-COMMERCE DAVINCI ===");
        System.out.println("Usuarios de prueba: admin@davinci.com/admin123 | cliente@davinci.com/cli123");
        System.out.println("                    operador@davinci.com/oper123 | logistica@davinci.com/logi123");

        while (true) {
            imprimirMenu();
            System.out.print("Seleccione una opción (1-13): ");
            int opcion = leerEntero();
            if (opcion == 13) { salir(); return; }
            if (opcion < 1 || opcion > 13) {
                System.out.println("Opción inválida.");
                continue;
            }
            try {
                ejecutarOpcion(opcion);
            } catch (ECommerceException e) {
                System.out.println("ERROR [" + e.getCodigo() + "]: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("ERROR inesperado: " + e.getMessage());
            }
            pausa();
        }
    }

    private void imprimirMenu() {
        System.out.println("\n---------- MENÚ PRINCIPAL ----------");
        System.out.println("1.  Iniciar sesión / cambiar de usuario");
        System.out.println("2.  Gestión de usuarios y roles");
        System.out.println("3.  Gestión de productos y categorías");
        System.out.println("4.  Gestión de inventario");
        System.out.println("5.  Carrito de compras");
        System.out.println("6.  Checkout (comprar con pago y envío)");
        System.out.println("7.  Gestión de órdenes y estados");
        System.out.println("8.  Pagos y reembolsos");
        System.out.println("9.  Envíos y seguimiento");
        System.out.println("10. Postventa: reclamos, devoluciones y calificaciones");
        System.out.println("11. Reportes de gestión");
        System.out.println("12. Notificaciones");
        System.out.println("13. Salir");
        System.out.println("Usuario actual: " + (usuarioActual == null ? "invitado" : usuarioActual.mostrarInformacion()));
    }

    public void ejecutarOpcion(int opcion) throws ECommerceException {
        switch (opcion) {
            case 1 -> login();
            case 2 -> menuUsuarios();
            case 3 -> menuProductos();
            case 4 -> menuInventario();
            case 5 -> menuCarrito();
            case 6 -> checkout();
            case 7 -> menuOrdenes();
            case 8 -> menuPagos();
            case 9 -> menuEnvios();
            case 10 -> menuPostVenta();
            case 11 -> menuReportes();
            case 12 -> menuNotificaciones();
            case 13 -> salir();
            default -> throw new DatosInvalidosException("Opción desconocida: " + opcion);
        }
    }

    public void salir() {
        System.out.println("Cerrando el sistema. ¡Hasta pronto!");
        lector.close();
    }

    // ---------------------- 1. LOGIN ----------------------
    private void login() throws ECommerceException {
        System.out.print("Email: ");
        String email = lector.nextLine().trim();
        System.out.print("Contraseña: ");
        String password = lector.nextLine().trim();
        usuarioActual = servicioUsuarios.login(email, password);
        System.out.println("Bienvenido/a: " + usuarioActual.mostrarInformacion());
    }

    // ---------------------- 2. USUARIOS Y ROLES ----------------------
    private void menuUsuarios() throws ECommerceException {
        verificar(ServicioPermisos.USUARIOS);
        while (true) {
            System.out.println("\n-- Usuarios y roles --");
            System.out.println("1) Listar  2) Registrar  3) Modificar  4) Activar/desactivar  5) Eliminar");
            System.out.println("6) Roles  7) Crear rol  8) Agregar permiso  9) Asignar rol  0) Volver");
            switch (leerEntero()) {
                case 1 -> servicioUsuarios.listar().forEach(u -> System.out.println(u.mostrarInformacion()));
                case 2 -> {
                    System.out.print("Tipo (cliente/administrador/operador/logistica): ");
                    String tipo = lector.nextLine().trim();
                    System.out.print("Id (vacío = automático): ");
                    String id = lector.nextLine().trim();
                    System.out.print("Nombre: ");
                    String nombre = lector.nextLine().trim();
                    System.out.print("Apellido: ");
                    String apellido = lector.nextLine().trim();
                    System.out.print("Email: ");
                    String email = lector.nextLine().trim();
                    System.out.print("Contraseña: ");
                    String password = lector.nextLine().trim();
                    System.out.print("Rol (ADMIN/CLIENTE/OPERADOR/LOGISTICA): ");
                    String rol = lector.nextLine().trim();
                    System.out.println("Registrado: " + servicioUsuarios.registrar(
                            tipo, id, nombre, apellido, email, password, rol).mostrarInformacion());
                }
                case 3 -> {
                    String id = pedir("Id del usuario: ");
                    servicioUsuarios.modificar(id, pedir("Nombre: "), pedir("Apellido: "), pedir("Email: "));
                    System.out.println("Usuario modificado.");
                }
                case 4 -> {
                    String id = pedir("Id del usuario: ");
                    if (pedir("(a)ctivar o (d)esactivar: ").equalsIgnoreCase("a")) {
                        servicioUsuarios.activar(id);
                    } else {
                        servicioUsuarios.desactivar(id);
                    }
                    System.out.println("Estado actualizado.");
                }
                case 5 -> {
                    servicioUsuarios.eliminar(pedir("Id del usuario: "));
                    System.out.println("Usuario eliminado.");
                }
                case 6 -> servicioUsuarios.listarRoles().forEach(r -> System.out.println(
                        r.getCodigo() + " | " + r.getNombre() + " | permisos: "
                                + r.getPermisos().stream().map(Permiso::getCodigo).toList()));
                case 7 -> {
                    Rol rol = servicioUsuarios.crearRol(pedir("Código: "), pedir("Nombre: "), pedir("Descripción: "));
                    System.out.println("Rol creado: " + rol.getNombre());
                }
                case 8 -> {
                    servicioUsuarios.agregarPermiso(pedir("Código del rol: "), pedir("Acción: "));
                    System.out.println("Permiso agregado.");
                }
                case 9 -> {
                    servicioUsuarios.asignarRol(pedir("Id del usuario: "), pedir("Código del rol: "));
                    System.out.println("Rol asignado.");
                }
                case 0 -> { return; }
                default -> System.out.println("Opción inválida.");
            }
            pausa();
        }
    }

    // ---------------------- 3. PRODUCTOS ----------------------
    private void menuProductos() throws ECommerceException {
        while (true) {
            System.out.println("\n-- Productos y categorías --");
            System.out.println("1) Listar  2) Buscar  3) Registrar  4) Modificar  5) Eliminar");
            System.out.println("6) Categorías  7) Nueva categoría  8) Descuento temporal  9) Descuento permanente  0) Volver");
            switch (leerEntero()) {
                case 1 -> {
                    verificar(ServicioPermisos.CONSULTAR_PRODUCTOS);
                    servicioProductos.listar().forEach(p -> System.out.println(
                            p.mostrarInformacion() + " | final: $" + String.format("%.2f", p.calcularPrecioFinal())));
                }
                case 2 -> {
                    verificar(ServicioPermisos.CONSULTAR_PRODUCTOS);
                    servicioProductos.buscarPorNombre(pedir("Texto a buscar: "))
                            .forEach(p -> System.out.println(p.mostrarInformacion()));
                }
                case 3 -> {
                    verificar(ServicioPermisos.PRODUCTOS);
                    Producto p = servicioProductos.registrar(
                            pedir("Código: "), pedir("Nombre: "), pedir("Descripción: "),
                            leerDouble("Precio: "), pedir("Id categoría: "), leerEntero("Stock: "),
                            leerDouble("Peso: "), pedir("Tipo (fisico/digital/importado): "),
                            pedir("Dato extra (dimensiones/url/país): "), leerDouble("Valor extra: "));
                    System.out.println("Producto registrado: " + p.mostrarInformacion());
                }
                case 4 -> {
                    verificar(ServicioPermisos.PRODUCTOS);
                    String codigo = pedir("Código: ");
                    servicioProductos.modificar(codigo, pedir("Nombre: "), pedir("Descripción: "),
                            leerDouble("Precio: "), pedir("Id categoría: "), leerDouble("Peso: "));
                    System.out.println("Producto modificado.");
                }
                case 5 -> {
                    verificar(ServicioPermisos.PRODUCTOS);
                    servicioProductos.eliminar(pedir("Código: "));
                    System.out.println("Producto eliminado.");
                }
                case 6 -> {
                    verificar(ServicioPermisos.CONSULTAR_PRODUCTOS);
                    servicioProductos.listarCategorias().forEach(c ->
                            System.out.println(c.getId() + " | " + c.getNombre() + " | " + c.getDescripcion()));
                }
                case 7 -> {
                    verificar(ServicioPermisos.PRODUCTOS);
                    servicioProductos.crearCategoria(pedir("Id: "), pedir("Nombre: "), pedir("Descripción: "));
                    System.out.println("Categoría creada.");
                }
                case 8 -> {
                    verificar(ServicioPermisos.PRODUCTOS);
                    Producto p = servicioProductos.aplicarDescuento(pedir("Código: "),
                            leerDouble("Porcentaje: "), pedir("Temporada (vacío = none): "));
                    System.out.println("Precio con descuento: $"
                            + String.format("%.2f", p.calcularPrecioFinal()));
                }
                case 9 -> {
                    verificar(ServicioPermisos.PRODUCTOS);
                    servicioProductos.aplicarDescuentoPermanente(pedir("Código: "), leerDouble("Porcentaje: "));
                    System.out.println("Descuento aplicado al precio base.");
                }
                case 0 -> { return; }
                default -> System.out.println("Opción inválida.");
            }
            pausa();
        }
    }

    // ---------------------- 4. INVENTARIO ----------------------
    private void menuInventario() throws ECommerceException {
        while (true) {
            System.out.println("\n-- Inventario --");
            System.out.println("1) Consultar stock  2) Ingresar  3) Egresar  4) Ajustar  5) Historial  6) Listar  0) Volver");
            int opcion = leerEntero();
            if (opcion == 2 || opcion == 3 || opcion == 4) verificar(ServicioPermisos.PRODUCTOS);
            else if (opcion != 0) verificar(ServicioPermisos.CONSULTAR_PRODUCTOS);
            String codigo;
            switch (opcion) {
                case 1 -> System.out.println("Stock: " + servicioInventario.consultarStock(pedir("Código: ")));
                case 2 -> {
                    codigo = pedir("Código: ");
                    servicioInventario.ingresarStock(codigo, leerEntero("Cantidad: "), pedir("Motivo: "));
                    System.out.println("Stock actualizado.");
                }
                case 3 -> {
                    codigo = pedir("Código: ");
                    servicioInventario.egresarStock(codigo, leerEntero("Cantidad: "), pedir("Motivo: "));
                    System.out.println("Stock actualizado.");
                }
                case 4 -> {
                    codigo = pedir("Código: ");
                    servicioInventario.ajustarStock(codigo, leerEntero("Nuevo stock: "), pedir("Motivo: "));
                    System.out.println("Stock ajustado.");
                }
                case 5 -> servicioInventario.historial(pedir("Código: ")).forEach(m ->
                        System.out.println(m.getFecha() + " | " + m.getTipo() + " | "
                                + m.getCantidad() + " | " + m.getMotivo() + " | resultante: "
                                + m.getStockResultante()));
                case 6 -> servicioInventario.listar().forEach(i -> System.out.println(
                        i.getProducto().getCodigo() + " | " + i.getProducto().getNombre()
                                + " | stock: " + i.getStockActual() + " | mínimo: " + i.getStockMinimo()));
                case 0 -> { return; }
                default -> System.out.println("Opción inválida.");
            }
            pausa();
        }
    }

    // ---------------------- 5. CARRITO ----------------------
    private void menuCarrito() throws ECommerceException {
        verificar(ServicioPermisos.CARRITO);
        String idCliente = idClienteActual();
        while (true) {
            System.out.println("\n-- Carrito --");
            System.out.println("1) Ver  2) Agregar  3) Modificar cantidad  4) Eliminar  5) Vaciar  0) Volver");
            switch (leerEntero()) {
                case 1 -> System.out.println(servicioCarrito.visualizar(idCliente));
                case 2 -> {
                    servicioCarrito.agregar(idCliente, pedir("Código del producto: "), leerEntero("Cantidad: "));
                    System.out.println("Producto agregado. Total: $"
                            + String.format("%.2f", servicioCarrito.calcularTotal(idCliente)));
                }
                case 3 -> {
                    servicioCarrito.modificarCantidad(idCliente, pedir("Código: "), leerEntero("Nueva cantidad: "));
                    System.out.println("Cantidad modificada.");
                }
                case 4 -> {
                    servicioCarrito.eliminar(idCliente, pedir("Código: "));
                    System.out.println("Producto eliminado del carrito.");
                }
                case 5 -> {
                    servicioCarrito.vaciar(idCliente);
                    System.out.println("Carrito vaciado.");
                }
                case 0 -> { return; }
                default -> System.out.println("Opción inválida.");
            }
            pausa();
        }
    }

    // ---------------------- 6. CHECKOUT ----------------------
    private void checkout() throws ECommerceException {
        verificar(ServicioPermisos.COMPRAR);
        String idCliente = idClienteActual();
        System.out.println("\n-- Checkout --");
        System.out.println(servicioCarrito.visualizar(idCliente));

        System.out.println("Medios de pago: tarjeta_credito | tarjeta_debito | transferencia | billetera | contra_entrega");
        String metodo = pedir("Medio de pago: ");
        Map<String, String> datosPago = new HashMap<>();
        switch (metodo.toLowerCase(Locale.ROOT).replace("_", "")) {
            case "tarjetacredito", "credito", "tc", "tarjetadebito", "debito", "td" -> {
                datosPago.put("numeroTarjeta", pedir("Número de tarjeta: "));
                datosPago.put("vencimiento", pedir("Vencimiento (MM/YY): "));
                datosPago.put("cvv", pedir("CVV: "));
            }
            case "transferencia", "transferenciabancaria" -> {
                datosPago.put("cbu", pedir("CBU (vacío = usar alias): "));
                datosPago.put("alias", pedir("Alias: "));
            }
            case "billetera", "billeteravirtual", "wallet" -> {
                datosPago.put("proveedor", pedir("Proveedor: "));
                datosPago.put("emailCuenta", pedir("Email de la cuenta: "));
            }
            case "contraentrega", "efectivo" ->
                    datosPago.put("montoMaximo", String.valueOf(leerDouble("Monto máximo: ")));
            default -> throw new DatosInvalidosException("Medio de pago desconocido: " + metodo);
        }
        Pago pago = servicioPagos.crear(metodo, servicioCarrito.calcularTotal(idCliente), datosPago);
        System.out.println("Pago aprobado: " + pago.mostrarInformacion());

        System.out.println("Tipos de envío: RETIRO_SUCURSAL | ESTANDAR | EXPRESS | INTERNACIONAL");
        TipoEnvio tipo = TipoEnvio.valueOf(pedir("Tipo de envío: ").toUpperCase(Locale.ROOT));
        Map<String, String> datosEnvio = new HashMap<>();
        if (tipo == TipoEnvio.RETIRO_SUCURSAL) datosEnvio.put("sucursal", pedir("Sucursal: "));
        if (tipo == TipoEnvio.INTERNACIONAL) datosEnvio.put("pais", pedir("País destino: "));
        datosEnvio.put("dias", String.valueOf(leerEntero("Días estimados: ")));
        Envio envio = servicioEnvios.crear(pedir("Dirección: "), pedir("Provincia: "),
                pedir("Ciudad: "), pedir("Código postal: "), tipo, leerDouble("Peso total (kg): "),
                leerDouble("Distancia (km): "), datosEnvio);

        Orden orden = checkoutFacade.checkout(idCliente, pago, envio);
        servicioNotificaciones.adjuntar(orden.getNumero(), usuarioActual.getEmail());
        System.out.println("Orden generada:\n" + orden.generarReporte());
    }

    // ---------------------- 7. ÓRDENES ----------------------
    private void menuOrdenes() throws ECommerceException {
        boolean administrar = servicioPermisos.puede(usuarioActual, ServicioPermisos.ORDENES);
        if (!administrar) verificar(ServicioPermisos.PEDIDOS);
        while (true) {
            System.out.println("\n-- Órdenes --");
            System.out.println("1) Listar  2) Buscar  3) Cambiar estado  4) Cancelar  5) Confirmar pago  6) Reporte  0) Volver");
            switch (leerEntero()) {
                case 1 -> {
                    List<Orden> ordenes = administrar ? servicioOrdenes.listar()
                            : servicioOrdenes.listarPorCliente(usuarioActual.getId());
                    ordenes.forEach(o -> System.out.println(o.getNumero() + " | " + o.getEstado()
                            + " | $" + String.format("%.2f", o.getTotal()) + " | " + o.getFecha()));
                }
                case 2 -> System.out.println(servicioOrdenes.generarReporte(pedir("Número de orden: ")));
                case 3 -> {
                    verificar(ServicioPermisos.ORDENES);
                    String numero = pedir("Número de orden: ");
                    System.out.println("Estados: " + Arrays.toString(EstadoOrden.values()));
                    EstadoOrden estado = EstadoOrden.valueOf(pedir("Nuevo estado: ").toUpperCase(Locale.ROOT));
                    servicioOrdenes.cambiarEstado(numero, estado);
                    servicioNotificaciones.notificar(numero);
                    System.out.println("Estado actualizado.");
                }
                case 4 -> {
                    verificar(ServicioPermisos.ORDENES);
                    String numero = pedir("Número de orden: ");
                    servicioOrdenes.cancelar(numero);
                    servicioNotificaciones.notificar(numero);
                    System.out.println("Orden cancelada.");
                }
                case 5 -> {
                    verificar(ServicioPermisos.PAGOS);
                    System.out.println(servicioOrdenes.confirmar(pedir("Número de orden: "))
                            ? "Orden confirmada como pagada." : "El pago no está aprobado.");
                }
                case 6 -> System.out.println(servicioOrdenes.generarReporte(pedir("Número de orden: ")));
                case 0 -> { return; }
                default -> System.out.println("Opción inválida.");
            }
            pausa();
        }
    }

    // ---------------------- 8. PAGOS ----------------------
    private void menuPagos() throws ECommerceException {
        verificar(ServicioPermisos.PAGOS);
        while (true) {
            System.out.println("\n-- Pagos --");
            System.out.println("1) Listar  2) Reembolsar  3) Recaudación por método  0) Volver");
            switch (leerEntero()) {
                case 1 -> servicioPagos.listar().forEach(p -> System.out.println(p.mostrarInformacion()));
                case 2 -> System.out.println(servicioPagos.reembolsar(pedir("Id del pago: "))
                        ? "Reembolso realizado." : "El pago no se puede reembolsar.");
                case 3 -> servicioPagos.recaudacionPorMetodo().forEach((m, monto) ->
                        System.out.println(m + ": $" + String.format("%.2f", monto)));
                case 0 -> { return; }
                default -> System.out.println("Opción inválida.");
            }
            pausa();
        }
    }

    // ---------------------- 9. ENVÍOS ----------------------
    private void menuEnvios() throws ECommerceException {
        while (true) {
            System.out.println("\n-- Envíos y seguimiento --");
            System.out.println("1) Listar  2) Consultar  3) Actualizar estado  4) Historial  5) Fecha estimada  6) Por orden  7) Calcular costo  0) Volver");
            int opcion = leerEntero();
            if (opcion == 3) verificar(ServicioPermisos.ENVIOS);
            else if (opcion != 0) verificar(ServicioPermisos.PEDIDOS);
            switch (opcion) {
                case 1 -> servicioEnvios.listar().forEach(e -> System.out.println(e.mostrarInformacion()
                        + " | Estimada: " + e.getFechaEstimada()));
                case 2 -> System.out.println(servicioEnvios.consultar(pedir("Código de seguimiento: "))
                        .mostrarInformacion());
                case 3 -> {
                    System.out.println("Estados: " + Arrays.toString(EstadoEnvio.values()));
                    String codigo = pedir("Código de seguimiento: ");
                    servicioEnvios.actualizarEstado(codigo,
                            EstadoEnvio.valueOf(pedir("Nuevo estado: ").toUpperCase(Locale.ROOT)));
                    System.out.println("Estado de entrega actualizado.");
                }
                case 4 -> servicioEnvios.historial(pedir("Código de seguimiento: ")).forEach(c ->
                        System.out.println(c.getFecha() + " | " + c.getEstadoAnterior() + " -> "
                                + c.getEstadoNuevo() + " | " + c.getObservacion()));
                case 5 -> System.out.println("Fecha estimada: "
                        + servicioEnvios.fechaEstimada(pedir("Código de seguimiento: ")));
                case 6 -> {
                    Envio envio = servicioEnvios.buscarPorOrden(pedir("Número de orden: "));
                    System.out.println(envio == null ? "La orden no tiene envío." : envio.mostrarInformacion());
                }
                case 7 -> {
                    System.out.println("Tipos: " + Arrays.toString(TipoEnvio.values()));
                    TipoEnvio tipo = TipoEnvio.valueOf(pedir("Tipo: ").toUpperCase(Locale.ROOT));
                    Map<String, String> datos = new HashMap<>();
                    datos.put("tarifa", String.valueOf(leerDouble("Tarifa base: ")));
                    System.out.println("Costo: $" + String.format("%.2f",
                            servicioEnvios.calcularCosto(tipo, leerDouble("Peso: "),
                                    leerDouble("Distancia: "), datos)));
                }
                case 0 -> { return; }
                default -> System.out.println("Opción inválida.");
            }
            pausa();
        }
    }

    // ---------------------- 10. POSTVENTA ----------------------
    private void menuPostVenta() throws ECommerceException {
        verificar(ServicioPermisos.POSTVENTA);
        while (true) {
            System.out.println("\n-- Postventa --");
            System.out.println("1) Generar reclamo  2) Listar reclamos  3) Estado de reclamo");
            System.out.println("4) Solicitar devolución  5) Listar devoluciones  6) Gestionar devolución");
            System.out.println("7) Calificar producto  8) Ver valoraciones  0) Volver");
            switch (leerEntero()) {
                case 1 -> {
                    String id = pedir("Id del cliente: ");
                    System.out.println("Reclamo generado: " + servicioPostVenta.generarReclamo(id,
                            pedir("Número de orden: "), pedir("Motivo: ")).getNumero());
                }
                case 2 -> servicioPostVenta.listarReclamos().forEach(r -> System.out.println(
                        r.getNumero() + " | " + r.getEstado() + " | " + r.getMotivo()));
                case 3 -> {
                    String numero = pedir("Número de reclamo: ");
                    System.out.println("Estados: " + Arrays.toString(EstadoReclamo.values()));
                    switch (pedir("Nuevo estado: ").toUpperCase(Locale.ROOT)) {
                        case "EN_REVISION" -> servicioPostVenta.enRevision(numero);
                        case "RESUELTO" -> servicioPostVenta.resolver(numero);
                        case "RECHAZADO" -> servicioPostVenta.rechazar(numero);
                        default -> servicioPostVenta.abrirReclamo(numero);
                    }
                    System.out.println("Reclamo actualizado.");
                }
                case 4 -> System.out.println("Devolución solicitada: " + servicioPostVenta
                        .solicitarDevolucion(pedir("Id del cliente: "), pedir("Código del producto: "),
                                pedir("Motivo: ")).getId());
                case 5 -> servicioPostVenta.listarDevoluciones().forEach(d -> System.out.println(
                        d.getId() + " | " + d.getProducto().getNombre() + " | " + d.getEstado()));
                case 6 -> {
                    String id = pedir("Id de la devolución: ");
                    switch (pedir("(a)probar / (r)echazar / (c)ompletar: ").toLowerCase(Locale.ROOT)) {
                        case "a" -> servicioPostVenta.aprobarDevolucion(id);
                        case "r" -> servicioPostVenta.rechazarDevolucion(id);
                        default -> servicioPostVenta.completarDevolucion(id);
                    }
                    System.out.println("Devolución actualizada.");
                }
                case 7 -> {
                    String id = pedir("Id del cliente: ");
                    String codigo = pedir("Código del producto: ");
                    servicioPostVenta.calificar(id, codigo, leerEntero("Puntaje (1-5): "), pedir("Comentario: "));
                    System.out.println("Promedio: " + String.format("%.2f",
                            servicioPostVenta.promedioCalificaciones(codigo)));
                }
                case 8 -> servicioPostVenta.listarCalificaciones(pedir("Código del producto: "))
                        .forEach(c -> System.out.println(c.getPuntaje() + " | " + c.getComentario()));
                case 0 -> { return; }
                default -> System.out.println("Opción inválida.");
            }
            pausa();
        }
    }

    // ---------------------- 11. REPORTES ----------------------
    private void menuReportes() throws ECommerceException {
        verificar(ServicioPermisos.REPORTES);
        System.out.println("Tipos disponibles: " + servicioReportes.listarTipos());
        System.out.println(servicioReportes.generarReporte(pedir("Tipo de reporte: ")).mostrarInformacion());
    }

    // ---------------------- 12. NOTIFICACIONES ----------------------
    private void menuNotificaciones() throws ECommerceException {
        System.out.println("\n-- Notificaciones --");
        System.out.println("1) Adjuntar observador  2) Ver enviadas  3) Notificar estado  0) Volver");
        switch (leerEntero()) {
            case 1 -> {
                servicioNotificaciones.adjuntar(pedir("Número de orden: "), pedir("Email: "));
                System.out.println("Observador registrado.");
            }
            case 2 -> servicioNotificaciones.enviadas(pedir("Email: ")).forEach(n ->
                    System.out.println(n.getFecha() + " | " + n.getContenido()));
            case 3 -> servicioNotificaciones.notificar(pedir("Número de orden: "));
            case 0 -> { return; }
            default -> System.out.println("Opción inválida.");
        }
    }

    // ---------------------- AUXILIARES ----------------------
    private void verificar(String accion) throws PermisoDenegadoException {
        servicioPermisos.verificar(usuarioActual, accion);
    }

    private String idClienteActual() throws DatosInvalidosException {
        if (!(usuarioActual instanceof Cliente)) {
            throw new DatosInvalidosException("Esta operación requiere iniciar sesión como cliente");
        }
        return usuarioActual.getId();
    }

    private String pedir(String mensaje) {
        System.out.print(mensaje);
        return lector.nextLine().trim();
    }

    private int leerEntero() {
        while (true) {
            try {
                return Integer.parseInt(pedir("Número: "));
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número entero válido.");
            }
        }
    }

    private int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(pedir(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número entero válido.");
            }
        }
    }

    private double leerDouble(String mensaje) {
        while (true) {
            try {
                return Double.parseDouble(pedir(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número decimal válido.");
            }
        }
    }

    private void pausa() {
        System.out.print("Presione Enter para continuar...");
        lector.nextLine();
    }
}
