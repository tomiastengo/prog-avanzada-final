# Sistema de E-Commerce - Programacion Avanzada 2026

Proyecto final de **Programacion Avanzada** en **Java 21**.
Implementa un e-commerce de consola con usuarios/roles, catalogo, inventario, carrito,
ordenes, pagos, envios, postventa, notificaciones y reportes.

## Persistencia

Los datos persisten en **SQLite** usando JDBC (`org.xerial:sqlite-jdbc`).
La base se crea automaticamente en `data/ecommerce.db` al iniciar la aplicacion.

- `persistencia/Database.java`: conexion JDBC y creacion de tablas.
- `persistencia/DAOFactory.java` / `SQLiteDAOFactory.java`: Abstract Factory.
- `persistencia/sqlite/*DAO.java`: DAOs concretos con SQL.

## Requisitos

- JDK 21
- No hace falta instalar Maven: el proyecto incluye el **Maven Wrapper** (`mvnw` / `mvnw.cmd`).
- La dependencia de SQLite se declara en `pom.xml` y Maven la descarga automaticamente.

## Compilar y ejecutar

Windows (PowerShell / CMD):

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd exec:java
```

Linux / macOS:

```bash
./mvnw clean package
./mvnw exec:java
```

Para usar otro directorio de datos, empaquetar con las dependencias y ejecutar con Java:

```powershell
.\mvnw.cmd package dependency:copy-dependencies
java "-Decommerce.data.dir=C:\ruta\a\datos" -cp "target/classes;target/dependency/*" com.davinci.ecommerce.Main
```

## Usuarios de prueba (se crean en el primer inicio)

| Email | Contrasena | Rol |
|---|---|---|
| `admin@davinci.com` | `admin123` | Administrador |
| `operador@davinci.com` | `oper123` | Operador de Ventas |
| `logistica@davinci.com` | `logi123` | Responsable de Logistica |
| `cliente@davinci.com` | `cli123` | Cliente |

## Menu (13 opciones)

1. Iniciar sesion / cambiar de usuario
2. Gestion de usuarios y roles
3. Gestion de productos y categorias
4. Gestion de inventario
5. Carrito de compras
6. Checkout (comprar con pago y envio)
7. Gestion de ordenes y estados
8. Pagos y reembolsos
9. Envios y seguimiento
10. Postventa: reclamos, devoluciones y calificaciones
11. Reportes de gestion
12. Notificaciones
13. Salir

## Patrones aplicados

- **Strategy**: `ProcesadorPago` (5 medios) y `EstrategiaEnvio` (4 tipos).
- **Decorator**: descuentos sobre productos.
- **Observer**: notificaciones por cambios de estado de orden.
- **Builder**: `OrdenBuilder`.
- **Facade**: `CheckoutFacade`.
- **Abstract Factory**: `DAOFactory` / `SQLiteDAOFactory`.
- **Singleton**: `Configuracion`, `Database`, `DAOFactory`.
- **DAO**: una interfaz por entidad + implementaciones SQLite.

## Prueba de integracion

```powershell
.\mvnw.cmd test-compile dependency:copy-dependencies
java "-Decommerce.data.dir=data-test" -cp "target/classes;target/test-classes;target/dependency/*" com.davinci.ecommerce.PruebaIntegracion
```

La prueba crea la base en `data-test/` y valida el flujo completo (usuarios, catalogo,
carrito, checkout, pago, envio, postventa y reportes).

## Notas

- La carpeta `lib/` es solo para dependencias locales y esta ignorada por Git.
- `data/` y `data-test/` tambien estan ignoradas: son datos generados en ejecucion.
