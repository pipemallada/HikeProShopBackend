# HikeShop — Backend (API REST)

API REST de la tienda **HikeShop** (trekking y montañismo). Entrega los productos, usuarios y
boletas al frontend en React, guarda todo en **MySQL** y protege las acciones con **JWT y roles**.

Desarrollado por **Luis Felipe Mallada** — DSY1104 Desarrollo Fullstack II, Evaluación Parcial 3.

- Frontend: https://github.com/pipemallada/HikeProShop
- Swagger (local): http://localhost:8080/swagger-ui.html
- **API publicada (AWS EC2):** http://54.156.24.65:8080/api/v1 · Swagger: http://54.156.24.65:8080/swagger-ui.html
- **Tienda publicada:** http://54.156.24.65

### Documentos de la entrega

| Documento | Archivo |
| --- | --- |
| Documentación de APIs | [docs/Documentacion_APIs_HikeShop.xlsx](docs/Documentacion_APIs_HikeShop.xlsx) |
| Documento de APIs e Integración (con capturas) | [docs/Documento_APIs_Integracion_HikeShop.docx](docs/Documento_APIs_Integracion_HikeShop.docx) |
| Colección Postman | [postman/HikeShop.postman_collection.json](postman/HikeShop.postman_collection.json) |
| Respaldo de la base de datos | [database/hikeshop.sql](database/hikeshop.sql) |
| Guía de despliegue en AWS EC2 | [DESPLIEGUE.md](DESPLIEGUE.md) |
| ERS y manual de usuario | En el repositorio del frontend, carpeta `docs/` |

## Tecnologías

| Uso | Herramienta |
| --- | --- |
| Lenguaje y framework | Java 17 + Spring Boot 3.5 |
| API REST | Spring Web, rutas versionadas `/api/v1/...` |
| Base de datos | MySQL 8 + Spring Data JPA (Hibernate) |
| Seguridad | Spring Security + JWT (HS256) + contraseñas con BCrypt |
| Documentación | Swagger / OpenAPI (springdoc) |
| Pruebas | JUnit 5 + MockMvc sobre H2 en memoria |
| Despliegue | Docker + Docker Compose (AWS EC2) |

## Arquitectura

```
React (navegador) ──HTTP + JSON──▶ Controller ──▶ Service ──▶ Repository ──▶ MySQL
                   Authorization:      │            │
                   Bearer <token>   valida datos  reglas de negocio
                                    (@Valid)      (stock, cupones, roles)
```

```
src/main/java/cl/hikeshop/
  model/        entidades JPA: Usuario, Categoria, Producto, Boleta, DetalleBoleta, Rol
  repository/   acceso a datos (JpaRepository)
  dto/          datos que llegan en las peticiones (con sus validaciones)
  service/      lógica de negocio: AuthService, TokenService, ProductoService, UsuarioService, BoletaService
  controller/   endpoints REST y manejo de errores ({ "mensaje": "..." })
  config/       seguridad (roles y CORS), Swagger y carga de datos iniciales
src/main/resources/
  application.properties   configuración (lee variables de entorno)
  datos-iniciales.json     catálogo con el que parte la tienda
database/hikeshop.sql      respaldo de la base de datos (estructura + datos)
docs/                      documentación de APIs (xlsx) y documento de integración (docx)
postman/                   colección Postman con todos los endpoints
```

### Modelo de datos

`USUARIO 1──N BOLETA 1──N DETALLE_BOLETA N──1 PRODUCTO N──1 CATEGORIA`

- **usuario**: run, nombre, apellidos, correo, clave (hash BCrypt), fecha de nacimiento, rol, activo, región, comuna, dirección.
- **categoria**: nombre, slug (para la URL), ícono, descripción.
- **producto**: código, nombre, categoría, tipo, descripción, precio, stock, stock crítico, imagen.
- **boleta**: usuario, fecha, subtotal, descuento, total, cupón.
- **detalle_boleta**: boleta, producto, cantidad, precio unitario (el del momento de la compra), subtotal.

### Reglas de negocio

- Correos permitidos: `@duoc.cl`, `@profesor.duoc.cl` y `@gmail.com`. Contraseña de 4 a 10 caracteres.
- RUN sin puntos ni guion, validado con el dígito verificador (módulo 11). RUN y correo no se repiten.
- El registro público siempre crea un **Cliente**. Solo el administrador asigna otros roles.
- Un usuario **desactivado** no puede iniciar sesión. El administrador no puede eliminarse, quitarse el rol ni desactivarse a sí mismo.
- La compra se calcula en el servidor: valida stock, lo descuenta, aplica el cupón y guarda la boleta en una transacción.
- No se eliminan productos que ya aparecen en boletas ni usuarios con compras (se desactivan).

### Roles

| Rol | Puede |
| --- | --- |
| ADMINISTRADOR | Todo: CRUD de productos y usuarios, ver boletas. |
| VENDEDOR | Ver productos (lista y detalle) y boletas (lista y detalle). |
| CLIENTE | Solo la tienda: ver productos y comprar. |

## Endpoints (`/api/v1`)

| Método | Ruta | Acceso | Descripción |
| --- | --- | --- | --- |
| POST | `/auth/login` | Público | Inicia sesión: entrega `accessToken`, `refreshToken` y el usuario |
| POST | `/auth/registro` | Público | Registra un cliente |
| POST | `/auth/refresh` | Público | Renueva los tokens con el `refreshToken` |
| GET | `/productos` | Público | Lista productos |
| GET | `/productos/{id}` | Público | Detalle de un producto |
| POST | `/productos` | ADMINISTRADOR | Crea un producto |
| PUT | `/productos/{id}` | ADMINISTRADOR | Edita un producto |
| DELETE | `/productos/{id}` | ADMINISTRADOR | Elimina un producto |
| GET | `/categorias` | Público | Lista categorías |
| GET | `/usuarios` | ADMINISTRADOR | Lista usuarios |
| GET | `/usuarios/{id}` | ADMINISTRADOR | Detalle de un usuario |
| POST | `/usuarios` | ADMINISTRADOR | Crea un usuario con rol |
| PUT | `/usuarios/{id}` | ADMINISTRADOR | Edita datos, rol y estado (activo) |
| DELETE | `/usuarios/{id}` | ADMINISTRADOR | Elimina un usuario |
| POST | `/boletas` | Con sesión | Registra una compra |
| GET | `/boletas` | ADMINISTRADOR, VENDEDOR | Lista boletas |
| GET | `/boletas/{id}` | ADMINISTRADOR, VENDEDOR | Detalle de una boleta |
| GET | `/cupones/{codigo}` | Público | Valida un cupón de descuento |

Códigos de respuesta: `200` OK, `201` creado, `204` eliminado, `400` datos inválidos, `401` sin sesión o
token inválido, `403` sin permisos para ese rol, `404` no encontrado, `409` conflicto (duplicado o sin stock).

### Cómo funciona el JWT

1. `POST /auth/login` revisa el correo y la contraseña (BCrypt) y devuelve dos tokens firmados con `JWT_SECRET`:
   - **accessToken** (30 minutos): se envía en cada petición en el header `Authorization: Bearer <token>`.
   - **refreshToken** (7 días): solo sirve para pedir tokens nuevos en `/auth/refresh`.
2. Spring Security verifica la firma, la fecha de expiración y el tipo de token en cada petición.
   El rol va dentro del token (`"rol": "ADMINISTRADOR"`) y `SecurityConfig` decide qué rutas puede usar.
3. Cuando el accessToken vence, el frontend llama a `/auth/refresh` sin que el usuario lo note.
   Si el usuario fue desactivado, la renovación se rechaza.

## Cómo ejecutarlo en tu computador

Requisitos: **Java 17 o superior** y **MySQL** (XAMPP, MySQL Installer o Docker). No necesitas instalar Maven.

1. Enciende MySQL (en XAMPP: botón *Start* de MySQL).
2. Crea el archivo `.env` copiando `.env.example` y completa `DB_PASSWORD` (vacío en XAMPP) y `JWT_SECRET`.
3. Ejecuta:

   ```bash
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
   ```

   También puedes abrir la carpeta en IntelliJ y ejecutar `HikeShopApplication`.

La primera vez se crea sola la base `hikeshop`, sus tablas, el catálogo de 30 productos y los usuarios de prueba.
Si prefieres crearla a mano, importa `database/hikeshop.sql` en MySQL Workbench o phpMyAdmin.

- API: http://localhost:8080/api/v1/productos
- Swagger: http://localhost:8080/swagger-ui.html (botón **Authorize** → pega el `accessToken` del login)

### Pruebas

```bash
./mvnw test
```

13 pruebas de integración (`src/test/java/cl/hikeshop/ApiIntegracionTest.java`) que recorren la API completa
sobre H2 en memoria: login, registro, permisos por rol (401/403), CRUD de productos, cambio de rol y estado de
usuarios, compra con stock y cupón, renovación de tokens y Swagger.

### Postman

Importa `postman/HikeShop.postman_collection.json`. Ejecuta primero la carpeta **1. Autenticación**: los logins
guardan los tokens automáticamente y el resto de las peticiones los usan.

## Credenciales de prueba

| Rol | Correo | Contraseña |
| --- | --- | --- |
| Administrador | `pipemallada@duoc.cl` | `Hike2026` |
| Vendedor | `vendedor@duoc.cl` | `Vende2026` |
| Cliente | `cliente@gmail.com` | `Cliente26` |

Cupones: `MALADA33` (33%), `BLACKFRIDAY` (50%) y `XMAS2026` (44%).

## Variables de entorno

| Variable | Para qué | Valor por defecto |
| --- | --- | --- |
| `DB_URL` | Conexión JDBC a MySQL | `jdbc:mysql://localhost:3306/hikeshop?createDatabaseIfNotExist=true` |
| `DB_USER` | Usuario de MySQL | `root` |
| `DB_PASSWORD` | Contraseña de MySQL | vacío |
| `JWT_SECRET` | Clave para firmar los tokens (32+ caracteres) | clave temporal aleatoria |
| `CORS_ORIGINS` | URL del frontend permitida por CORS | `http://localhost:5173` |

Se leen del sistema o del archivo `.env` (no se sube a GitHub).

## Despliegue en AWS EC2

Ver [DESPLIEGUE.md](DESPLIEGUE.md): una instancia EC2 con Docker levanta MySQL, el backend y el frontend con un solo comando.
