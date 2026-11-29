package com.davinci.ecommerce.servicios;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.excepciones.DatosInvalidosException;
import com.davinci.ecommerce.persistencia.*;
import java.util.*;

/** Servicio de reportes de gestión del sistema. */
public class ServicioReportes {
    private final UsuarioDAO usuarioDAO;
    private final ProductoDAO productoDAO;
    private final OrdenDAO ordenDAO;
    private final ReclamoDAO reclamoDAO;
    private final EnvioDAO envioDAO;
    private final DevolucionDAO devolucionDAO;

    public ServicioReportes() {
        DAOFactory fabrica = DAOFactory.getInstance();
        this.usuarioDAO = fabrica.crearUsuarioDAO();
        this.productoDAO = fabrica.crearProductoDAO();
        this.ordenDAO = fabrica.crearOrdenDAO();
        this.reclamoDAO = fabrica.crearReclamoDAO();
        this.envioDAO = fabrica.crearEnvioDAO();
        this.devolucionDAO = fabrica.crearDevolucionDAO();
    }

    public List<String> listarTipos() {
        return List.of("resumen", "usuarios", "productos", "ordenes", "recaudacion",
                "postventa", "envios");
    }

    public Reporte generarReporte(String tipo) throws DatosInvalidosException {
        String clave = tipo == null ? "resumen" : tipo.toLowerCase(Locale.ROOT);
        StringBuilder contenido = new StringBuilder();
        String titulo;
        switch (clave) {
            case "resumen" -> {
                titulo = "Resumen general";
                contenido.append("Usuarios: ").append(cantidadTotalUsuarios()).append('\n')
                        .append("Clientes: ").append(cantidadClientes()).append('\n')
                        .append("Productos: ").append(cantidadProductos()).append('\n')
                        .append("Órdenes: ").append(ordenesGeneradas()).append('\n')
                        .append("Recaudación: $").append(String.format("%.2f", recaudacionTotal()))
                        .append('\n').append("Reclamos abiertos: ").append(reclamosAbiertos());
            }
            case "usuarios" -> {
                titulo = "Reporte de usuarios y clientes";
                contenido.append("Total usuarios: ").append(cantidadTotalUsuarios()).append('\n')
                        .append("Clientes: ").append(cantidadClientes()).append('\n')
                        .append("Clientes con más compras: ").append(clientesConMasCompras());
            }
            case "productos" -> {
                titulo = "Reporte de productos e inventario";
                contenido.append("Productos: ").append(cantidadProductos()).append('\n')
                        .append("Por categoría: ").append(productosPorCategoria()).append('\n')
                        .append("Sin stock: ").append(productosSinStock()).append('\n')
                        .append("Más vendidos: ").append(productosMasVendidos());
            }
            case "ordenes" -> {
                titulo = "Reporte de órdenes";
                contenido.append("Órdenes generadas: ").append(ordenesGeneradas()).append('\n')
                        .append("Por estado: ").append(ordenesPorEstado());
            }
            case "recaudacion" -> {
                titulo = "Reporte de recaudación";
                contenido.append("Total: $").append(String.format("%.2f", recaudacionTotal()))
                        .append('\n').append("Por método de pago: ").append(recaudacionPorMetodoPago());
            }
            case "postventa" -> {
                titulo = "Reporte de reclamos y devoluciones";
                contenido.append("Reclamos abiertos: ").append(reclamosAbiertos()).append('\n')
                        .append("Reclamos resueltos: ").append(reclamosResueltos()).append('\n')
                        .append("Devoluciones: ").append(devolucionDAO.obtenerTodos().size());
            }
            case "envios" -> {
                titulo = "Reporte de envíos";
                contenido.append("Pendientes: ").append(enviosPendientes()).append('\n')
                        .append("Entregados: ").append(enviosEntregados());
            }
            default -> throw new DatosInvalidosException("Tipo de reporte desconocido: " + tipo);
        }
        return new Reporte(titulo, java.time.LocalDate.now().toString(), contenido.toString());
    }

    public int cantidadTotalUsuarios() { return usuarioDAO.obtenerTodos().size(); }

    public int cantidadClientes() {
        return (int) usuarioDAO.obtenerTodos().stream().filter(u -> u instanceof Cliente).count();
    }

    public int cantidadProductos() { return productoDAO.obtenerTodos().size(); }

    public Map<String, Integer> productosPorCategoria() {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        for (Producto producto : productoDAO.obtenerTodos()) {
            String categoria = producto.getCategoria() == null ? "Sin categoría"
                    : producto.getCategoria().getNombre();
            conteo.merge(categoria, 1, Integer::sum);
        }
        return conteo;
    }

    public List<Producto> productosSinStock() {
        return productoDAO.obtenerTodos().stream()
                .filter(p -> p.getStock() <= 0 || p.getEstado() == EstadoProducto.SIN_STOCK)
                .toList();
    }

    public List<Producto> productosMasVendidos() {
        Map<String, Integer> ventas = new LinkedHashMap<>();
        for (Orden orden : ordenDAO.obtenerTodos()) {
            for (ItemOrden item : orden.getItems()) {
                String codigo = item.getProducto().getCodigo();
                ventas.merge(codigo, item.getCantidad(), Integer::sum);
            }
        }
        return ventas.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .map(e -> productoDAO.buscarPorCodigo(e.getKey()))
                .filter(Objects::nonNull).toList();
    }

    public int ordenesGeneradas() { return ordenDAO.obtenerTodos().size(); }

    public Map<String, Integer> ordenesPorEstado() {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        for (Orden orden : ordenDAO.obtenerTodos()) {
            String estado = orden.getEstado() == null ? "-" : orden.getEstado().name();
            conteo.merge(estado, 1, Integer::sum);
        }
        return conteo;
    }

    public double recaudacionTotal() {
        return ordenDAO.obtenerTodos().stream()
                .filter(o -> o.getEstado() != EstadoOrden.CANCELADA)
                .filter(o -> o.getPago() != null && o.getPago().getEstado() == EstadoPago.APROBADO)
                .mapToDouble(Orden::getTotal).sum();
    }

    public Map<String, Double> recaudacionPorMetodoPago() {
        Map<String, Double> resultado = new LinkedHashMap<>();
        for (Orden orden : ordenDAO.obtenerTodos()) {
            if (orden.getPago() != null && orden.getPago().getEstado() == EstadoPago.APROBADO) {
                resultado.merge(orden.getPago().getMetodo(), orden.getTotal(), Double::sum);
            }
        }
        return resultado;
    }

    public List<Cliente> clientesConMasCompras() {
        Map<String, Integer> compras = new LinkedHashMap<>();
        for (Orden orden : ordenDAO.obtenerTodos()) {
            if (orden.getCliente() == null) continue;
            compras.merge(orden.getCliente().getId(), 1, Integer::sum);
        }
        return compras.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .map(e -> usuarioDAO.buscarPorId(e.getKey()))
                .filter(Cliente.class::isInstance).map(Cliente.class::cast).toList();
    }

    public int reclamosAbiertos() {
        return (int) reclamoDAO.obtenerTodos().stream()
                .filter(r -> r.getEstado() == EstadoReclamo.ABIERTO
                        || r.getEstado() == EstadoReclamo.EN_REVISION).count();
    }

    public int reclamosResueltos() {
        return (int) reclamoDAO.obtenerTodos().stream()
                .filter(r -> r.getEstado() == EstadoReclamo.RESUELTO).count();
    }

    public int enviosPendientes() {
        return (int) envioDAO.obtenerTodos().stream()
                .filter(e -> e.getEstado() != EstadoEnvio.ENTREGADO
                        && e.getEstado() != EstadoEnvio.CANCELADO).count();
    }

    public int enviosEntregados() {
        return (int) envioDAO.obtenerTodos().stream()
                .filter(e -> e.getEstado() == EstadoEnvio.ENTREGADO).count();
    }
}
