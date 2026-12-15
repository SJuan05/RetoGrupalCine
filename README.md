# 🎬 Reto2Cine · Productora Lumière

Aplicación web de gestión cinematográfica desarrollada como **reto grupal**. Permite administrar películas, géneros, actores, personajes, festivales y premios, así como las relaciones entre ellos, con importación desde CSV y generación de informes en PDF.

## 👥 Equipo

| Integrante | Módulo | Ruta base |
|---|---|---|
| **Aarón García** | Películas y géneros | `/aaron` |
| **Julio Peris** | Festivales y premios | `/julio` |
| **Manel Ortiz** | Actores y personajes | `/manel` |

## 🛠️ Tecnologías

- **Kotlin 2.3** sobre **Java 21**
- **Spring Boot 4.1** (Spring Web MVC, Spring JDBC)
- **Thymeleaf** para las vistas HTML
- **SQLite** (`sqlite-jdbc`) como base de datos embebida
- **kotlin-csv** para la importación de datos desde ficheros CSV
- **OpenPDF** para la generación de informes en PDF
- **Bootstrap 5** y Google Fonts en el front
- **Maven** (incluye Maven Wrapper)

## 🧱 Arquitectura

Cada módulo sigue una arquitectura por capas dentro de su propio paquete:

```
src/main/kotlin/com/example/reto2Cine/
├── Reto2CineApplication.kt
├── aaron/    (controller · model · repository · service)
├── julio/    (controller · model · repository · service)
└── manel/    (controller · model · repository · service)
```

- **controller**: endpoints MVC y gestión de formularios.
- **service**: lógica de negocio, importación CSV e informes PDF.
- **repository**: acceso a datos con JDBC.
- **model**: clases de datos que representan las tablas.

Recursos:

```
src/main/resources/
├── application.properties
├── data/            # schema.sql, cine.db y CSV de carga inicial
├── static/          # index.html (hub), css y fotos
└── templates/       # vistas Thymeleaf por módulo (aaron/, julio/, manel/)
```

## 🗄️ Modelo de datos

Seis tablas maestras y seis tablas intermedias N:M (internas de cada módulo y cruzadas entre módulos). El esquema completo está en [`src/main/resources/data/schema.sql`](src/main/resources/data/schema.sql).

**Tablas maestras**

| Tabla | Módulo | Campos principales |
|---|---|---|
| `peliculas` | Aarón | título, director, duración, puntuación |
| `generos` | Aarón | nombre (único), descripción |
| `actores` | Manel | nombre, nacionalidad, edad, foto, caché |
| `personajes` | Manel | nombre, rol, líneas de guion, foto, minutos en pantalla |
| `festivales` | Julio | nombre, ciudad, mes, edición, cartel, foto, dotación acumulada |
| `premios` | Julio | nombre, categoría, dotación, organizador, foto |

**Relaciones N:M**

| Tabla intermedia | Relaciona | Atributo propio | Tipo |
|---|---|---|---|
| `peliculas_generos` | Películas ↔ Géneros | `es_principal` | Interna (Aarón) |
| `peliculas_personajes` | Películas ↔ Personajes | `papel_actor` | Cruzada (Aarón–Manel) |
| `actores_personajes` | Actores ↔ Personajes | `anyo` | Interna (Manel) |
| `actores_premios` | Actores ↔ Premios | `cantidad` | Cruzada (Manel–Julio) |
| `festivales_premios` | Festivales ↔ Premios | `anio_concesion` | Interna (Julio) |
| `festivales_generos` | Festivales ↔ Géneros | `peso_programacion` | Cruzada (Julio–Aarón) |

Las claves foráneas están activas y usan `ON DELETE CASCADE`.

## ✨ Funcionalidades

- CRUD completo de todas las entidades y de las tablas intermedias (listar, crear, editar y eliminar).
- Vistas de detalle para películas, géneros, actores, personajes, festivales y premios.
- Importación masiva desde CSV (`/importar`, y `/reimportar` en el módulo de actores y personajes).
- Informes en PDF descargables desde los módulos de Aarón (`/aaron/informe-pdf`) y Manel (`/manel/informe-pdf`).
- Panel de inicio (hub) con acceso a cada módulo.

## ✅ Requisitos

- **JDK 21** o superior
- No hace falta instalar Maven: se usa el wrapper incluido (`mvnw` / `mvnw.cmd`)

## 🚀 Puesta en marcha

1. Clona el repositorio:

   ```bash
   git clone https://github.com/SJuan05/RetoGrupalCine.git
   cd RetoGrupalCine
   ```

2. Ejecuta la aplicación **desde la raíz del proyecto** (la ruta de la base de datos es relativa):

   ```bash
   # Linux / macOS
   ./mvnw spring-boot:run

   # Windows
   mvnw.cmd spring-boot:run
   ```

3. Abre el navegador en <http://localhost:8080>.

También puedes abrir el proyecto en IntelliJ IDEA y ejecutar `Reto2CineApplication`.

### ⚙️ Configuración

Definida en `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:sqlite:src/main/resources/data/cine.db?foreign_keys=on
spring.datasource.driver-class-name=org.sqlite.JDBC
spring.sql.init.mode=always
spring.sql.init.schema-locations=classpath:data/schema.sql
```

Al arrancar se ejecuta `schema.sql`, que crea las tablas si no existen.

## 🌐 Rutas principales

| Módulo | Rutas |
|---|---|
| Hub | `/` |
| Aarón | `/aaron`, `/aaron/peliculas`, `/aaron/generos`, `/aaron/peliculas-generos`, `/aaron/peliculas-personajes` |
| Julio | `/julio`, `/julio/festivales`, `/julio/premios`, `/julio/festivales-premios`, `/julio/festivales-generos` |
| Manel | `/manel`, `/actores`, `/personajes`, `/actores-personajes`, `/actores-premios` |

## 📂 Datos de ejemplo

Los CSV de carga inicial están en `src/main/resources/data/` (separador `;`): `peliculas`, `generos`, `actores`, `personajes`, `festivales`, `premios` y las seis tablas de relación. La base de datos `cine.db` se incluye ya creada.

## 🤝 Flujo de trabajo

Trabajo colaborativo con Git y GitHub, usando una rama por integrante y fusionando sobre la rama principal.

---

Proyecto realizado con fines académicos.