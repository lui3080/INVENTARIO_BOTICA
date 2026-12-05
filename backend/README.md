# Sistema de Botica - Backend

API REST desarrollada con Spring Boot 3.5.7, MySQL y Swagger/OpenAPI.

## Requisitos

- Java 17 o superior (probado con Java 21 y Java 27)
- MySQL 8.0 o superior
- Maven 3.9+ o el Maven Wrapper incluido en el proyecto (`mvnw` / `mvnw.cmd`)

## 1. Crear la base de datos

Con MySQL encendido, ejecute como administrador de MySQL:

```sql
CREATE DATABASE botica_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'luiggi'@'localhost' IDENTIFIED BY 'admin123';
GRANT ALL PRIVILEGES ON botica_db.* TO 'luiggi'@'localhost';
FLUSH PRIVILEGES;
```

También puede hacerlo desde la consola de MySQL:

```bash
mysql -u root -p
```

## 2. Configurar credenciales

El archivo `src/main/resources/application.properties` usa estos valores por defecto:

```
DB_URL=jdbc:mysql://localhost:3307/botica_db?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8
DB_USERNAME=luiggi
DB_PASSWORD=admin123
```

Si su usuario o clave son diferentes, ejecute el backend con variables de entorno:

```bash
DB_USERNAME=root DB_PASSWORD=tu_clave mvn spring-boot:run
```

En PowerShell:

```powershell
$env:DB_USERNAME="root"; $env:DB_PASSWORD="tu_clave"; .\mvnw.cmd spring-boot:run
```

O edite directamente `spring.datasource.username` y `spring.datasource.password`.

## 3. Ejecutar

```bash
mvn spring-boot:run
```

Con el Maven Wrapper incluido (no requiere Maven instalado):

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Al arrancar, **Flyway** aplica las migraciones de `src/main/resources/db/migration`:

- `V1__crear_tablas.sql`: crea `medicamentos` y `medicamentos_vencidos`.
- `V2__datos_iniciales.sql`: carga los datos de demostración.

Hibernate está configurado con `spring.jpa.hibernate.ddl-auto=validate`, por lo que solo valida el esquema. El historial queda en la tabla `flyway_schema_history`.

Backend: http://localhost:8080

Swagger UI: http://localhost:8080/swagger-ui.html

## 4. Endpoints principales

| Metodo | Ruta | Descripcion | Codigos |
|---|---|---|---|
| GET | /api/medicamentos?page=0&size=5&sort=id,asc | Lista paginada | 200 |
| GET | /api/medicamentos/lista | Lista completa para selectores | 200 |
| GET | /api/medicamentos/{id} | Busca por id | 200, 404 |
| POST | /api/medicamentos | Registra medicamento | 201, 400 |
| PUT | /api/medicamentos/{id} | Actualiza medicamento | 200, 400, 404 |
| DELETE | /api/medicamentos/{id} | Elimina medicamento | 204, 404 |
| GET | /api/medicamentos/buscar?nombre= | Busca por nombre | 200 |
| GET | /api/medicamentos/pagina/avanzada | Busqueda JPQL multicriterio | 200 |
| GET | /api/medicamentos/vencidos | Vencidos por fecha | 200 |
| GET | /api/medicamentos/stock-menor/{cantidad} | Stock bajo | 200 |
| GET | /api/vencidos?page=0&size=5 | Lista paginada de bajas | 200 |
| GET | /api/vencidos/{id} | Busca baja | 200, 404 |
| POST | /api/vencidos | Registra baja (transaccional) | 201, 400, 404 |
| PUT | /api/vencidos/{id} | Actualiza baja | 200, 400, 404 |
| DELETE | /api/vencidos/{id} | Anula baja y devuelve stock | 204, 404 |
| GET | /api/vencidos/reporte | Reporte por rango de fechas | 200, 400 |

## 5. Prueba de ROLLBACK

1. Consulte el stock de un medicamento vencido:

```bash
curl http://localhost:8080/api/medicamentos/5
```

2. Registre una baja con `simularError=true`:

```bash
curl -X POST http://localhost:8080/api/vencidos \
  -H "Content-Type: application/json" \
  -d '{
    "medicamentoId": 5,
    "cantidad": 2,
    "motivo": "Prueba de rollback",
    "responsable": "Q.F. María López",
    "observacion": "Demostracion academica",
    "simularError": true
  }'
```

3. Vuelva a consultar el stock. Debe ser el mismo y no debe existir una nueva baja.
