# MiniStore - Sistema de gestión de tienda

Aplicación de escritorio Java Swing que consulta y modifica productos y clientes
en MySQL. El acceso sigue el flujo Vista → Controlador → Repositorio → MySQL.

## Requisitos

- JDK 25 o posterior.
- MySQL 8.
- NetBeans 29 (opcional). Apache Ant se necesita para compilar desde terminal;
  NetBeans ya integra Ant.
- El conector MySQL ya incluido en `lib/`.

## Preparar MySQL

1. Inicia MySQL y abre `Minitienda.sql` desde la carpeta raíz del repositorio.
   Ejecútalo en MySQL Workbench con un usuario que pueda crear tablas y vistas.
   El script crea `ministore`, las tablas y datos de demostración; se puede
   ejecutar de nuevo sin duplicar esos datos. También añade `productos.codigo`
   a bases de datos existentes y genera códigos para los productos previos.
2. Configura la conexión para tu instalación. La aplicación lee:
   - `MINISTORE_DB_URL` (opcional; por defecto conecta a
     `jdbc:mysql://localhost:3306/ministore`).
   - `MINISTORE_DB_USER` (opcional; por defecto `root`).
   - `MINISTORE_DB_PASSWORD` (opcional; por defecto está vacío).

   Define estas variables en las variables de entorno de Windows antes de abrir
   NetBeans. No guardes tu contraseña en el código ni en Git. La URL puede
   cambiarse si MySQL está en otro host, puerto o esquema.
3. Abre esta carpeta como proyecto NetBeans y ejecuta `ministore.MiniStore`.
   Para compilar desde la terminal, ejecuta `ant clean jar` en esta carpeta.

Las cuentas de demostración creadas por el script son `admin` y `vendedor`;
ambas aceptan `admin123`. Cambia o elimina estas cuentas en una instalación
real. Las contraseñas se guardan como SHA-256, igual que las verifica el login.

## Pruebas

- Ejecuta `ministore.pruebas.PruebaConexion` para validar conexión y lectura.
- Ejecuta `ministore.pruebas.PruebaIntegracionRepositorio` para comprobar login
  y operaciones de crear, consultar, actualizar y desactivar productos y
  clientes. Esta última crea registros de prueba inactivos; ejecútala en una
  base local de desarrollo.

## Estado

Productos, clientes, categorías y login usan repositorios MySQL. Los módulos de
ventas, usuarios, reportes y configuración que aparecen como pendientes en la
interfaz siguen fuera del alcance de esta versión.
