# Despliegue del Proyecto Botica en Internet
## Clever Cloud (MySQL) + Render (Docker) — guía adaptada de la semana 15

Esta guía reemplaza el caso "listado de alumnos" del laboratorio por **tu proyecto real**
(`backend` Spring Boot + `frontend` Angular + MySQL), usando tus cuentas de **Clever Cloud** y **Render**.

> ✅ Ya validado en esta PC antes de escribir la guía:
> - `ng build --configuration production` compila.
> - `mvn package` genera el JAR.
> - Con una base **vacía**, Flyway crea las tablas y carga los 10 medicamentos.
> - `GET /api/medicamentos` responde 200, `/medicamentos` y `/vencidos` abren la SPA,
>   `/api/inexistente` responde 404 y Swagger abre.

---

## 0. Qué cambia respecto al laboratorio

| Laboratorio (alumnos) | Tu proyecto (botica) |
|---|---|
| `GET /api/alumnos` | 16 endpoints entre `/api/medicamentos` y `/api/vencidos` |
| Tabla creada a mano con `init.sql` | **Flyway** crea tablas y carga datos (`db/migration/V1`, `V2`) |
| Una sola página | Angular con rutas reales `/medicamentos` y `/vencidos` |
| Java 21 / Spring Boot 4.1 | **Java 17** / Spring Boot 3.5.7 |
| Salida `dist/frontend/browser` | Salida `dist/botica-frontend/browser` |
| Proyecto en la raíz del repo | Local está en `proyecto_botica/`, en el repo va en la **raíz** |

La arquitectura final es la misma y es la correcta:

```
Navegador ──HTTPS──> Render (un solo contenedor)
                       └─ Tomcat: Angular estático + API REST
                             └─ JDBC con TLS ──> MySQL de Clever Cloud (remoto)
```

Un solo servicio, sin CORS y sin publicar MySQL.

---

## 1. Archivos que ya dejé preparados

En `C:\Users\Luiggi\.proyectos\INVENTARIO_BOTICA\proyecto_botica\`:

| Archivo | Para qué sirve |
|---|---|
| `Dockerfile` | Compila Angular + Spring Boot y arma la imagen para Render |
| `.dockerignore` | Evita subir `node_modules`, `dist`, `target`, `.env` al build |
| `.gitignore` | Evita subir secretos y artefactos a GitHub |
| `.env.example` | Plantilla de variables (no contiene secretos) |
| `render.yaml` | Blueprint **opcional** de Render |
| `backend/.../config/SpaWebConfig.java` | Hace que `/medicamentos` y `/vencidos` funcionen al recargar |
| `backend/.../exception/GlobalExceptionHandler.java` | Devuelve 404 real (antes un recurso faltante daba 500) |
| `backend/.../application.properties` | `0.0.0.0`, pool de 2 conexiones, logs SQL apagables |

> En el repositorio de GitHub el contenido de `proyecto_botica/` debe quedar **en la raíz**
> (junto a `.git`), no dentro de una carpeta `proyecto_botica/`. El Dockerfile espera
> `./backend` y `./frontend` en la raíz.

También generé un ZIP limpio (sin `node_modules`, `dist` ni `target`) para subirlo al Codespace:

```
C:\Users\Luiggi\.proyectos\INVENTARIO_BOTICA\proyecto_botica_deploy.zip
```

---

## 2. Fase A — Ordenar el repositorio y el Codespace

### 2.1 Comprobar que el Codespace tiene TU proyecto

En el terminal del Codespace:

```bash
cd /workspaces/INVENTARIO_BOTICA
pwd
grep -n "botica_db" backend/src/main/resources/application.properties
ls backend/src/main/resources/db/migration
ls frontend/src/app/components
```

Debes ver `V1__crear_tablas.sql`, `V2__datos_iniciales.sql` y las carpetas
`medicamentos` y `vencidos`. Si no aparecen, primero copia tu proyecto (paso 2.2).

### 2.2 Copiar los archivos nuevos al Codespace

Opción rápida (recomendada):

1. En VS Code del Codespace, arrastra `proyecto_botica_deploy.zip` al explorador
   (raíz `/workspaces/INVENTARIO_BOTICA`).
2. En el terminal:

```bash
cd /workspaces/INVENTARIO_BOTICA
unzip -o proyecto_botica_deploy.zip -d .
rm proyecto_botica_deploy.zip
rm -rf "base de datos"        # opcional: el dump ya no se usa, Flyway crea todo
ls -la
```

Debes ver `Dockerfile`, `.dockerignore`, `.gitignore`, `backend/` y `frontend/`.

> Si prefieres hacerlo a mano, el contenido exacto de los archivos está en el
> **Anexo** al final de esta guía.

### 2.3 Resolver el `git push` rechazado

En la captura se ve:

```
! [rejected] main -> main (non-fast-forward)
hint: use 'git pull' before pushing again
```

Pasa porque el repositorio remoto ya tiene commits (el proyecto del compañero) y tu
rama local no desciende de ellos. **No uses `git push --force` a ciegas.**

Primero guarda un respaldo y mira el estado:

```bash
cd /workspaces/INVENTARIO_BOTICA
git branch respaldo-local
git status -sb
git fetch origin
git log --oneline --graph --all -10
```

**Opción recomendada (reemplaza el contenido pero conserva el historial remoto):**

```bash
git add -A
git fetch origin
git reset --soft origin/main
git status
git commit -m "Proyecto Botica: version final para despliegue"
git push origin main
```

`reset --soft` **no borra tus archivos**: mueve tu rama encima del último commit del
remoto y deja todos tus cambios listos para confirmar. Es el resultado más limpio.

**Opción 2 (fusionar historiales):**

```bash
git pull origin main --allow-unrelated-histories
# si hay conflictos y quieres quedarte con TU version:
git checkout --ours -- .
git add -A
git commit -m "Unificar proyecto Botica"
git push origin main
```

Si algo sale mal, vuelves con `git reset --hard respaldo-local`.

### 2.4 Verificar que no se suban artefactos ni secretos

```bash
git ls-files | grep -E "(^|/)(node_modules|dist|target)/|^\.env$" || echo "OK: nada prohibido"
```

Si aparece algo, quítalo solo del índice (no del disco):

```bash
git rm -r --cached frontend/node_modules frontend/dist backend/target 2>/dev/null
git rm -r --cached backend/src/main/resources/static 2>/dev/null
git add -A
git commit -m "Excluir artefactos generados"
git push origin main
```

---

## 3. Fase B — Crear la base de datos en Clever Cloud

### 3.1 Crear el add-on

1. Entra a <https://console.clever-cloud.com>.
2. **Create → Add-on → MySQL**.
3. Elige:
   - **Plan:** `DEV` (gratuito, para pruebas).
   - **Versión:** **8.4** (no elijas 9.7; Flyway 11.7 avisa que solo probó hasta 8.x).
   - **Región:** Paris (la más cercana a Render Frankfurt).
   - **Nombre:** `botica-db`.
4. Crea el add-on y espera a que esté `Running`.

> Límites del plan DEV (2026): **10 MB de datos**, **5 conexiones**, sin backups ni SLA.
> Para 10–50 medicamentos sobra. No es un plan de producción.

### 3.2 Obtener los datos de conexión

Abre el add-on → **Information** (o **Configure**) y copia:

```
MYSQL_ADDON_HOST
MYSQL_ADDON_PORT
MYSQL_ADDON_DB
MYSQL_ADDON_USER
MYSQL_ADDON_PASSWORD
```

> **No uses `MYSQL_ADDON_URI` como `DB_URL`.** Empieza con `mysql://` y Spring necesita
> `jdbc:mysql://`. Además contiene la contraseña en texto plano.

### 3.3 NO importes `botica_db.sql`

La aplicación crea el esquema sola con **Flyway** al arrancar:

- `V1__crear_tablas.sql` → tablas e índices.
- `V2__datos_iniciales.sql` → 10 medicamentos y una baja de ejemplo.

Si importas el dump antes, la base queda "no vacía" y Flyway fallará al intentar crear
los índices que ya existen. Deja la base **vacía**. Si ya importaste algo, crea otro
add-on o borra las tablas (`medicamentos_vencidos`, `medicamentos`, `flyway_schema_history`).

---

## 4. Fase C — Probar la conexión remota desde el Codespace

Sirve para detectar errores de host/clave/TLS **antes** de gastar un despliegue en Render.

```bash
cd /workspaces/INVENTARIO_BOTICA
read -rp 'Host: '   DB_HOST
read -rp 'Puerto: ' DB_PORT
read -rp 'Base: '   DB_NAME
read -rp 'Usuario: ' DB_USER
```

Cada `read` se ejecuta por separado. Sin comillas ni espacios.

Prueba con el cliente MySQL (Docker ya está en Codespaces):

```bash
docker run --rm -it mysql:8.4 mysql \
  -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" \
  --ssl-mode=REQUIRED -p "$DB_NAME"
```

Escribe la contraseña cuando la pida (no se muestra). Dentro de `mysql>`:

```sql
SELECT DATABASE();
SELECT VERSION();
SHOW SESSION STATUS LIKE 'Ssl_cipher';
SHOW TABLES;
exit;
```

Esperado:
- `Ssl_cipher` con un valor (sesión cifrada).
- `SHOW TABLES` **vacío** (Flyway todavía no corrió).

Si falla:
- `ERROR 1045` → usuario o clave incorrectos.
- `ERROR 2003 / timeout` → host/puerto incorrectos o el add-on no está `Running`.
- `SSL connection error` → usa `--ssl-mode=REQUIRED` (no `VERIFY_IDENTITY` con el
  certificado autofirmado del plan DEV).

### Sobre TLS

El plan DEV de Clever Cloud usa un certificado autofirmado. Por eso la URL JDBC lleva:

```
sslMode=REQUIRED
```

Eso **cifra** la conexión, pero no verifica la identidad del servidor. Para producción
real se necesitaría una CA válida y `sslMode=VERIFY_IDENTITY`. Para el laboratorio con
datos ficticios es aceptable; anótalo como limitación.

---

## 5. Fase D — Publicar el código en GitHub

```bash
cd /workspaces/INVENTARIO_BOTICA
git add -A
git status --short
git commit -m "Preparar despliegue Docker + Render"
git push origin main
```

Verifica en GitHub que en la **raíz** del repositorio están:

```
Dockerfile
.dockerignore
.gitignore
backend/
frontend/
```

Abre el último commit y confirma que `Dockerfile` aparece.

Opcional (si hay Docker en el Codespace y tiempo): probar el build completo antes de Render.

```bash
docker build -t botica:local .
```

---

## 6. Fase E — Desplegar en Render

1. Entra a <https://dashboard.render.com> e inicia sesión con GitHub.
2. **New → Web Service** y autoriza el repositorio `lui3080/INVENTARIO_BOTICA`.
3. Completa el formulario:

| Campo | Valor |
|---|---|
| Name | `botica-upn` (o el que esté libre) |
| Branch | `main` |
| Language / Runtime | **Docker** |
| Root Directory | *(vacío)* |
| Dockerfile Path | `./Dockerfile` |
| Docker Command | *(vacío)* |
| Instance Type | **Free** (512 MB) |
| Region | **Frankfurt** (cerca de Paris) |
| Health Check Path | `/` |

> No elijas *Static Site*: el backend Java debe ejecutarse.
> No pongas `PORT` a mano: Render lo inyecta.

### 6.1 Variables de entorno (exactas)

En **Environment → Add Environment Variable**:

| KEY | VALUE |
|---|---|
| `DB_URL` | `jdbc:mysql://TU_HOST:TU_PUERTO/TU_BASE?sslMode=REQUIRED&allowPublicKeyRetrieval=true&characterEncoding=UTF-8` |
| `DB_USERNAME` | tu `MYSQL_ADDON_USER` |
| `DB_PASSWORD` | tu `MYSQL_ADDON_PASSWORD` |
| `DB_POOL_SIZE` | `2` |
| `JPA_SHOW_SQL` | `false` |

> ⚠️ El nombre es **`DB_USERNAME`**, no `DB_USER` (así lo lee tu `application.properties`).
> ⚠️ `DB_URL` debe empezar por `jdbc:mysql://`.
> ⚠️ Nunca subas estos valores a GitHub.

### 6.2 Primer despliegue

Pulsa **Create Web Service** y observa **Logs / Events**:

1. `npm ci` y `ng build` (etapa Angular).
2. `mvn clean package` (etapa Spring Boot).
3. En el arranque: `Migrating schema ... to version "1 - crear tablas"`,
   `version "2 - datos iniciales"`, `Successfully applied 2 migrations`.
4. `Tomcat started on port ...` y `Started BoticaApplication`.
5. Estado **Live**.

El primer despliegue tarda varios minutos (dependencias de Maven y npm).

---

## 7. Fase F — Verificación

Cuando esté **Live**, abre la URL `https://TU-SERVICIO.onrender.com`:

| Prueba | Resultado esperado |
|---|---|
| `/` | Interfaz de la botica con la tabla de medicamentos |
| `/medicamentos` (recargar con F5) | Sigue funcionando (SPA) |
| `/vencidos` (recargar con F5) | Sigue funcionando (SPA) |
| `/api/medicamentos?page=0&size=5` | JSON con `totalElements: 10` |
| `/api/vencidos?page=0&size=5` | JSON con la baja de ejemplo |
| `/swagger-ui.html` | Swagger UI |
| Consola del navegador | Sin errores de CORS (todo es mismo origen) |

Desde el Codespace o tu PC:

```bash
curl -fsS "https://TU-SERVICIO.onrender.com/api/medicamentos?page=0&size=2"
curl -I "https://TU-SERVICIO.onrender.com/"
curl -I "https://TU-SERVICIO.onrender.com/vencidos"   # debe ser 200, no 404
```

> El plan Free **duerme a los 15 minutos sin tráfico**. La primera visita puede tardar
> ~1 minuto en despertar. Es normal; no uses pings artificiales.

### 7.1 Demostrar que usa la base remota

1. En la interfaz de Render, registra un medicamento nuevo.
2. En Clever Cloud abre **phpMyAdmin** del add-on y ejecuta:

```sql
SELECT id, codigo, nombre FROM medicamentos ORDER BY id DESC LIMIT 3;
```

El registro nuevo debe aparecer. Eso demuestra que Render escribe en Clever Cloud y no
en una base local.

### 7.2 Despliegue automático (evidencia del laboratorio)

1. En Render: **Settings → Auto-Deploy → On Commit**.
2. Cambia un texto visible (por ejemplo el título en `frontend/src/app/app.html`).
3. `git add -A && git commit -m "Demo auto-deploy" && git push`.
4. En Render debe aparecer un nuevo deploy sin tocar nada más.
5. Al terminar **Live**, recarga y verifica el cambio.

---

## 8. Problemas frecuentes y solución

| Síntoma en Render / GitHub | Causa | Solución |
|---|---|---|
| `push rejected (non-fast-forward)` | Ramas divergentes | Fase 2.3 (`reset --soft origin/main`) |
| `refusing to merge unrelated histories` | Sin ancestro común | `git pull origin main --allow-unrelated-histories` |
| `npm ci ... package.json and package-lock.json are not in sync` | Lock desactualizado | En `frontend`: `npm install`, commit `package-lock.json` |
| `COPY ... dist/botica-frontend/browser: not found` | Cambió el nombre del proyecto Angular | Revisa `dist/` y ajusta el `COPY` del Dockerfile |
| `Unsupported Database: MySQL 9.x` | Versión no probada por Flyway | Crea el add-on con **8.4** |
| Flyway: esquema no vacío / `Duplicate key name` | Importaste el dump antes | Base nueva o borra las tablas |
| `Access denied for user ...` (1045) | Clave/usuario incorrectos | Copia de nuevo `MYSQL_ADDON_USER/PASSWORD` |
| `Communications link failure` | Host/puerto mal o add-on dormido | Verifica en Clever Cloud y prueba la Fase C |
| `PKIX path building failed` / `SSLHandshakeException` | Intentaste `VERIFY_IDENTITY` con certificado autofirmado | Usa `sslMode=REQUIRED` |
| `Public Key Retrieval is not allowed` | Falta parámetro | Agrega `allowPublicKeyRetrieval=true` |
| Render: `no open ports detected` / 502 | No escucha en `0.0.0.0` o ignora `PORT` | Ya está resuelto en `application.properties`; revisa el commit |
| Contenedor reinicia solo / exit 137 | Falta de memoria (plan Free 512 MB) | Baja `MaxRAMPercentage` a 50 o sube de plan |
| F5 en `/vencidos` da 404 | No se copió la SPA o falta `SpaWebConfig` | `curl -I /vencidos` debe dar 200; revisa el commit |
| Tabla vacía | Flyway no corrió o miras otra base | Logs de Render y `flyway_schema_history` en phpMyAdmin |
| `Too many connections` | Pool grande para 5 conexiones | `DB_POOL_SIZE=2` |
| Swagger intenta llamar a `localhost` | Falta `forward-headers-strategy` | Ya está configurado; revisa el commit |

---

## 9. Checklist final (para tus evidencias)

- [ ] Repositorio en GitHub con `Dockerfile` en la raíz.
- [ ] Add-on MySQL **DEV 8.4** creado en Clever Cloud.
- [ ] `SELECT VERSION()` y `Ssl_cipher` capturados (sin mostrar la clave).
- [ ] Render **Live** con los 5 logs: npm, mvn, Flyway V1, Flyway V2, Tomcat.
- [ ] URL HTTPS abierta desde el celular (sin el Codespace encendido).
- [ ] `GET /api/medicamentos` con los 10 registros.
- [ ] Recarga de `/vencidos` sin 404.
- [ ] Registro creado en Render visible en phpMyAdmin de Clever Cloud.
- [ ] Commit del auto-deploy y captura del evento en Render.
- [ ] Codespace **detenido** al terminar (github.com/codespaces → Stop).

---

## 10. Costos y advertencias

- **Render Free:** 512 MB, 750 horas/mes, duerme a los 15 min, sin disco persistente.
  Alcanza para la demo, no para producción.
- **Clever Cloud DEV:** 10 MB, 5 conexiones, sin backups ni SLA. Si la clave se filtra,
  créalo de nuevo (no hay botón de rotación simple en DEV).
- **Seguridad TLS:** `sslMode=REQUIRED` cifra pero no autentica el servidor. Es una
  excepción académica; para producción usa una CA válida + `VERIFY_IDENTITY`.
- **Secretos:** solo en Render → Environment. Nunca en Git, Dockerfile ni capturas.
- Si más adelante agregas autenticación JWT, rutas protegidas o un frontend separado,
  tendrás que revisar CORS, cookies y el enrutamiento; no lo copies sin adaptar.

---

# Anexo — Contenido de los archivos nuevos

## `Dockerfile`

```dockerfile
# syntax=docker/dockerfile:1
FROM node:22-bookworm-slim AS frontend-build
WORKDIR /build
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npx ng build --configuration production

FROM maven:3.9-eclipse-temurin-17 AS backend-build
WORKDIR /build
COPY backend/ ./
COPY --from=frontend-build /build/dist/botica-frontend/browser/ ./src/main/resources/static/
RUN mvn -B -DskipTests clean package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=backend-build /build/target/botica-backend-0.0.1-SNAPSHOT.jar app.jar
ENV JAVA_OPTS="-XX:MaxRAMPercentage=55 -XX:+ExitOnOutOfMemoryError"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
```

## `.dockerignore`

```
.git
.gitignore
.gitattributes
.env
.env.*
**/.env
**/.env.*
**/node_modules
**/dist
**/.angular
**/target
**/*.log
.vscode
.idea
*.md
backend/src/main/resources/static
```

## `.gitignore` (raíz del repo)

```
.env
.env.*
**/.env
**/.env.*
frontend/node_modules/
frontend/dist/
frontend/.angular/
frontend/.vscode/
backend/target/
backend/src/main/resources/static/
*.log
.DS_Store
Thumbs.db
.idea/
*.iml
```

## `SpaWebConfig.java`

Ruta: `backend/src/main/java/com/upn/botica/config/SpaWebConfig.java`

```java
package com.upn.botica.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

@Configuration
public class SpaWebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        Resource solicitado = location.createRelative(resourcePath);
                        if (solicitado.exists() && solicitado.isReadable()) {
                            return solicitado;
                        }
                        if (resourcePath.startsWith("api/")
                                || resourcePath.startsWith("v3/")
                                || resourcePath.startsWith("swagger-ui")
                                || resourcePath.startsWith("webjars/")) {
                            return null;
                        }
                        return new ClassPathResource("/static/index.html");
                    }
                });
    }
}
```

## `GlobalExceptionHandler.java` (agregar)

En `backend/src/main/java/com/upn/botica/exception/GlobalExceptionHandler.java`:

```java
import org.springframework.web.servlet.resource.NoResourceFoundException;

// ... dentro de la clase:

@ExceptionHandler(NoResourceFoundException.class)
public ResponseEntity<Map<String, Object>> manejarRecursoNoEncontrado(
        NoResourceFoundException ex,
        HttpServletRequest request) {

    Map<String, Object> cuerpo = new LinkedHashMap<>();
    cuerpo.put("timestamp", LocalDateTime.now());
    cuerpo.put("estado", HttpStatus.NOT_FOUND.value());
    cuerpo.put("mensaje", "Recurso no encontrado");
    cuerpo.put("ruta", request.getRequestURI());

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(cuerpo);
}
```

## `application.properties` (cambios)

```properties
spring.jpa.show-sql=${JPA_SHOW_SQL:false}

spring.datasource.hikari.maximum-pool-size=${DB_POOL_SIZE:2}
spring.datasource.hikari.minimum-idle=0
spring.datasource.hikari.connection-timeout=20000
spring.datasource.hikari.idle-timeout=30000

server.address=0.0.0.0
server.port=${PORT:8080}
server.compression.enabled=true
server.forward-headers-strategy=framework
```

## `render.yaml` (opcional)

Si en Render eliges **New → Blueprint**, usa este archivo. Si creas el Web Service a mano,
Render lo ignora.

```yaml
services:
  - type: web
    name: botica-upn
    runtime: docker
    plan: free
    region: frankfurt
    branch: main
    dockerfilePath: ./Dockerfile
    healthCheckPath: /
    autoDeploy: true
    envVars:
      - key: DB_URL
        sync: false
      - key: DB_USERNAME
        sync: false
      - key: DB_PASSWORD
        sync: false
      - key: DB_POOL_SIZE
        value: "2"
      - key: JPA_SHOW_SQL
        value: "false"
```
