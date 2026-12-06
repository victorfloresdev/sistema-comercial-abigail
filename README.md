# Sistema Web de Gestión de Inventario y Ventas — Comercial Abigail

Aplicación web desarrollada con **Java 21 LTS, Spring Boot 3.4, Thymeleaf, Bootstrap 5, Hibernate/JPA y PostgreSQL 16** siguiendo estrictamente los patrones **MVC** y **DAO** y los 8 Casos de Uso del Sistema (`CU01`–`CU08`).

## Requisitos Previos
- Java 21 LTS (`JDK 21`)
- PostgreSQL 16 (base de datos `bd_comercial_abigail`)
- Maven 3.9+

## Configuración de Base de Datos
1. Crear la base de datos en PostgreSQL:
   ```sql
   CREATE DATABASE bd_comercial_abigail;
   ```
2. Ejecutar el script [sql/schema_y_datos.sql](sql/schema_y_datos.sql) o permitir que Hibernate valide/cree las 9 tablas (`DDL_AUTO=update` por defecto).
3. Variables de entorno configurables para producción / AWS EC2:
   - `DB_URL` (por defecto `jdbc:postgresql://localhost:5432/bd_comercial_abigail`)
   - `DB_USER` (por defecto `postgres`)
   - `DB_PASS` (por defecto `admin123`)
   - `PORT` (por defecto `8080`)

## Usuarios Iniciales (DataInitializer)
- **Administrador:** `admin` / `admin123`
- **Vendedor:** `vendedor` / `vendedor123`
- **Cajero:** `cajero` / `cajero123`
- **Encargado de Almacén:** `almacen` / `almacen123`

## Ejecución de Pruebas Funcionales (`10` pruebas)
```bash
mvn test
```

## Ejecución de la Aplicación
```bash
mvn spring-boot:run
```
Luego abrir `http://localhost:8080/login`.
