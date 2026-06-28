# EasyStock - Sistema de Gestión de Inventario

Sistema de gestión de stock para comercios minoristas desarrollado en Java.
TP4 - Seminario de Práctica - Licenciatura en Informática
Daiana Noemí Villanueva

## Tecnologías
- Java 11 o superior
- MySQL 8.0 (opcional)
- JDBC (mysql-connector-j)

## Patrones de diseño
- Singleton: ConexionDB (conexión única a MySQL)
- DAO: ProductoDAO y MovimientoDAO (acceso a datos separado de la lógica de negocio)

## Estructura del proyecto
src/
  easystock/
    Main.java
    model/         EntidadBase, Producto, ProductoEspecial, MovimientoStock
    dao/           IRepositorio.java
    dao/impl/      ProductoDAO.java, MovimientoDAO.java
    pattern/       ConexionDB.java
    service/       InventarioServicio.java
    exception/     EasyStockException.java, StockInsuficienteException.java
    archivo/       GestorArchivos.java
    util/          Consola.java
sql/
  easystockdb.sql

## Cómo ejecutar

### Sin MySQL
El sistema opera automáticamente con datos en memoria si no hay base de datos disponible.
1. Compilar y ejecutar Main.java desde Eclipse o por consola.

### Con MySQL
1. Ejecutar el script sql/easystockdb.sql en MySQL Workbench.
2. Agregar el driver mysql-connector-j.jar al Build Path del proyecto.
3. Verificar usuario y contraseña en ConexionDB.java (por defecto: root/root).
4. Ejecutar Main.java.
