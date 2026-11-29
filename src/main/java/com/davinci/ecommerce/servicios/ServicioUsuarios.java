package com.davinci.ecommerce.servicios;

import com.davinci.ecommerce.dominio.entidades.*;
import com.davinci.ecommerce.dominio.enums.EstadoUsuario;
import com.davinci.ecommerce.excepciones.*;
import com.davinci.ecommerce.persistencia.*;
import java.util.*;

/** Servicio de altas, bajas, modificaciones y consultas de usuarios y roles. */
public class ServicioUsuarios {
    private final UsuarioDAO usuarioDAO;
    private final Map<String, Rol> roles;

    public ServicioUsuarios() {
        this(DAOFactory.getInstance().crearUsuarioDAO());
    }

    public ServicioUsuarios(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
        this.roles = RolesPorDefecto.crear();
    }

    public Usuario registrar(String tipo, String id, String nombre, String apellido,
                             String email, String password, String codigoRol)
            throws ECommerceException {
        if (nombre == null || nombre.isBlank() || apellido == null || apellido.isBlank()) {
            throw new DatosInvalidosException("Nombre y apellido son obligatorios");
        }
        validarEmail(email);
        if (password == null || password.isBlank()) {
            throw new DatosInvalidosException("La contraseña es obligatoria");
        }
        if (usuarioDAO.buscarPorEmail(email) != null) {
            throw new DatosInvalidosException("El email ya está registrado: " + email);
        }
        Rol rol = roles.get(codigoRol == null ? RolesPorDefecto.CODIGO_CLIENTE : codigoRol.toUpperCase());
        if (rol == null) throw new DatosInvalidosException("Rol desconocido: " + codigoRol);

        String identificador = (id == null || id.isBlank())
                ? "U" + (usuarioDAO.obtenerTodos().size() + 1) : id;
        if (usuarioDAO.buscarPorId(identificador) != null) {
            throw new DatosInvalidosException("El id ya existe: " + identificador);
        }
        String alta = java.time.LocalDate.now().toString();
        Usuario usuario = switch (tipo.toLowerCase(Locale.ROOT)) {
            case "cliente" -> new Cliente(identificador, nombre, apellido, email, password, alta, rol);
            case "administrador" -> new Administrador(identificador, nombre, apellido, email, password, alta, rol);
            case "operador" -> new OperadorVentas(identificador, nombre, apellido, email, password, alta, rol);
            case "logistica" -> new ResponsableLogistica(identificador, nombre, apellido, email, password, alta, rol);
            default -> throw new DatosInvalidosException("Tipo de usuario desconocido: " + tipo);
        };
        usuarioDAO.guardar(usuario);
        return usuario;
    }

    public void modificar(String id, String nombre, String apellido, String email)
            throws ECommerceException {
        Usuario usuario = buscarPorId(id);
        validarEmail(email);
        Usuario otro = usuarioDAO.buscarPorEmail(email);
        if (otro != null && !otro.getId().equals(id)) {
            throw new DatosInvalidosException("El email ya pertenece a otro usuario");
        }
        usuario.setNombre(nombre);
        usuario.setApellido(apellido);
        usuario.setEmail(email);
        usuarioDAO.actualizar(usuario);
    }

    public void eliminar(String id) throws ECommerceException {
        if (usuarioDAO.buscarPorId(id) == null) {
            throw new UsuarioNoEncontradoException("No existe el usuario " + id);
        }
        usuarioDAO.eliminar(id);
    }

    public Usuario buscarPorId(String id) throws ECommerceException {
        Usuario usuario = usuarioDAO.buscarPorId(id);
        if (usuario == null) throw new UsuarioNoEncontradoException("No existe el usuario " + id);
        return usuario;
    }

    public Usuario buscarPorEmail(String email) throws ECommerceException {
        Usuario usuario = usuarioDAO.buscarPorEmail(email);
        if (usuario == null) throw new UsuarioNoEncontradoException("No existe el usuario " + email);
        return usuario;
    }

    public List<Usuario> listar() { return usuarioDAO.obtenerTodos(); }

    public List<Usuario> listarClientes() {
        return listar().stream().filter(u -> u instanceof Cliente).toList();
    }

    public void activar(String id) throws ECommerceException {
        Usuario usuario = buscarPorId(id);
        usuario.activar();
        usuarioDAO.actualizar(usuario);
    }

    public void desactivar(String id) throws ECommerceException {
        Usuario usuario = buscarPorId(id);
        usuario.desactivar();
        usuarioDAO.actualizar(usuario);
    }

    public void asignarRol(String id, String codigoRol) throws ECommerceException {
        Rol rol = roles.get(codigoRol.toUpperCase(Locale.ROOT));
        if (rol == null) throw new DatosInvalidosException("Rol desconocido: " + codigoRol);
        Usuario usuario = buscarPorId(id);
        usuario.setRol(rol);
        usuarioDAO.actualizar(usuario);
    }

    public Usuario login(String email, String password) throws ECommerceException {
        Usuario usuario = usuarioDAO.buscarPorEmail(email);
        if (usuario == null || !usuario.validarCredenciales(email, password)) {
            throw new DatosInvalidosException("Credenciales inválidas o usuario inactivo");
        }
        return usuario;
    }

    public List<Rol> listarRoles() { return new ArrayList<>(roles.values()); }

    public Rol crearRol(String codigo, String nombre, String descripcion) throws ECommerceException {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()) {
            throw new DatosInvalidosException("Código y nombre del rol son obligatorios");
        }
        if (roles.containsKey(codigo.toUpperCase(Locale.ROOT))) {
            throw new DatosInvalidosException("El rol ya existe: " + codigo);
        }
        Rol rol = new Rol(codigo.toUpperCase(Locale.ROOT), nombre, descripcion);
        roles.put(rol.getCodigo(), rol);
        return rol;
    }

    public void agregarPermiso(String codigoRol, String accion) throws ECommerceException {
        Rol rol = roles.get(codigoRol.toUpperCase(Locale.ROOT));
        if (rol == null) throw new DatosInvalidosException("Rol desconocido: " + codigoRol);
        rol.agregarPermiso(new Permiso(accion.toUpperCase(Locale.ROOT), accion, "Sistema"));
    }

    public Map<String, Rol> getRoles() { return roles; }

    private void validarEmail(String email) throws DatosInvalidosException {
        if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new DatosInvalidosException("Email inválido: " + email);
        }
    }
}
