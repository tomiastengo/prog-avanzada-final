package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class OperadorVentas extends Usuario {


public OperadorVentas() { super(); }

    public OperadorVentas(String id, String nombre, String apellido, String email, String password, String fechaAlta, Rol rol) {
        super(id, nombre, apellido, email, password, fechaAlta, EstadoUsuario.ACTIVO, rol);
    }
}
