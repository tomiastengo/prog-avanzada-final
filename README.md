# Sistema de E-Commerce — Programación Avanzada 2026

Proyecto final de **Programación Avanzada** implementado en **Java 21**, sin Maven ni Gradle.
El sistema cubre autenticación por roles, catálogo, inventario, carrito, órdenes, pagos,
envíos, postventa, notificaciones y reportes, con persistencia entre ejecuciones.

## Ejecución

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out com.davinci.ecommerce.Main
```

Para usar otro directorio de datos:

```powershell
java "-Decommerce.data.dir=C:\ruta\a\datos" -cp out com.davinci.ecommerce.Main
```

### Usuarios de prueba (se crean automáticamente en el primer inicio)

| Email | Contraseña | Rol |
|---|---|---|
| `admin@davinci.com` | `admin123` | Administrador |
| `operador@davinci.com` | `oper123` | Operador de Ventas |
| `logistica@davinci.com` | `logi123` | Responsable de Logística |
| `cliente@davinci.com` | `cli123` | Cliente |

## Menú de consola (13 opciones)

1. Iniciar sesión / cambiar de usuario
2. Gestión de usuarios y roles
3. Gestión de productos y categorías
4. Gestión de inventario
5. Carrito de compras
6. Checkout (comprar con pago y envío)
7. Gestión de órdenes y estados
8. Pagos y reembolsos
9. Envíos y seguimiento
10. Postventa: reclamos, devoluciones y calificaciones
11. Reportes de gestión
12. Notificaciones
13. Salir

## Estructura

```
src/main/java/com/davinci/ecommerce/
├── dominio/
│   ├── entidades/      # Modelo de dominio
│   ├── enums/          # Estados y tipos
│   └── interfaces/     # 8 interfaces del sistema
├── persistencia/       # DAO, Abstract Factory, JsonDB, Configuración (Singleton)
│   └── json/           # DAOs concretos sobre JSON
├── util/               # Serializador JSON propio (sin dependencias)
├── servicios/          # Servicios de cada funcionalidad
├── control/            # CheckoutFacade (Facade)
├── presentacion/       # MenuPrincipal y datos iniciales
└── excepciones/        # 11 excepciones personalizadas
```

## Persistencia

Se implementó un serializador JSON propio (`util/Json.java`) basado en reflexión.
Cada entidad se guarda en `data/<nombre>.json` a través de `JsonDB` y `AbstractJsonDAO`.
El campo metadata `@class` conserva el tipo concreto en jerarquías (`Usuario`, `Producto`,
estrategias), y los campos `transient` evitan ciclos de serialización.
`DAOFactory.getInstance()` devuelve la fábrica JSON; `SQLiteDAOFactory` queda prevista
en el diagrama pero requiere un driver JDBC externo.

## Patrones aplicados

| Patrón | Aplicación |
|---|---|
| Strategy | `ProcesadorPago` (5 medios) y `EstrategiaEnvio` (4 tipos) |
| Decorator | `ProductoDecorator`, `DescuentoPorcentaje`, `DescuentoTemporada` |
| Observer | `Observador` / `NotificacionObserver` sobre cambios de estado |
| Builder | `OrdenBuilder` |
| Facade | `CheckoutFacade` |
| Abstract Factory | `DAOFactory` / `JsonDAOFactory` / `SQLiteDAOFactory` |
| Singleton | `Configuracion`, fábrica y DAOs |
| DAO | `DAO<T>` y sus especializaciones |

## Ramas por funcionalidad

Cada funcionalidad se desarrolló en su propia rama, se mergeó a `main` con `--no-ff`
y la rama se conservó como evidencia de los commits:

| Rama | Funcionalidad |
|---|---|
| `feature/01-estructura-modelo` | Estructura, enums, interfaces, excepciones y modelo |
| `feature/02-persistencia-dao` | Serialización JSON, DAO y Abstract Factory |
| `feature/03-usuarios-roles` | Usuarios, roles y permisos |
| `feature/04-productos-inventario` | Productos, categorías, descuentos e inventario |
| `feature/05-carrito-compras` | Carrito, órdenes y checkout |
| `feature/06-pagos-envios` | Pagos Strategy, envíos y seguimiento |
| `feature/07-postventa-reportes` | Reclamos, devoluciones, calificaciones y reportes |
| `feature/08-menu-integracion` | Menú, datos iniciales, README y prueba de integración |

## Prueba de integración

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem src/main/java, src/test/java -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java "-Decommerce.data.dir=data-test" -cp out com.davinci.ecommerce.PruebaIntegracion
```

Recorre login, catálogo, carrito, pago, envío, checkout, historial de estados,
notificaciones, postventa, reportes y persistencia entre instancias de servicios.
