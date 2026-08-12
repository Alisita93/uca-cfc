# Guía de Swagger y Mapa del Sistema — UCA-CFC Connect

---

## 1. ¿Qué es Swagger?

Cuando escribiste los Controllers, Spring generó automáticamente una "descripción" de tu API
(qué endpoints existen, qué reciben, qué devuelven, qué errores pueden dar). **Swagger UI** es
una página web que lee esa descripción y te deja **probar cada endpoint desde el navegador**,
sin instalar Postman ni escribir una sola línea de `curl`. Es solo para desarrollo/pruebas —
no es parte de "el sistema" que usan tus usuarios finales (esos usan la interfaz visual).

Se genera solo, gratis, con la dependencia `springdoc-openapi` que ya tienes en el `pom.xml`.
La accedes en: **http://localhost:8080/swagger-ui.html**

---

## 2. Cómo usar el candado "Authorize"

1. Corre la app.
2. En Swagger UI, arriba a la derecha, verás un botón **Authorize** 🔒 (ahora que agregamos
   `OpenApiConfig.java`).
3. Necesitas un token primero: baja hasta la sección **auth-controller**, abre
   `POST /api/auth/login`, dale clic en **Try it out**, pon un email/password válidos (el de
   tu ADMIN, por ejemplo), y dale **Execute**.
4. En la respuesta (`Response body`) copia el valor de `"token"` — **solo el texto del token**,
   sin comillas.
5. Sube arriba, dale clic a **Authorize** 🔒, pega el token en el campo (Swagger ya agrega la
   palabra "Bearer" solo, no la escribas tú), dale **Authorize** y luego **Close**.
6. Listo — el candado ahora se ve "cerrado" y **todas** las llamadas que hagas desde Swagger
   incluirán tu token automáticamente. No tienes que repetir esto por cada endpoint.

Si el token expira (dura 24 horas) o cierras el navegador, repites este proceso.

---

## 3. Cómo probar el sistema completo con Swagger (flujo de punta a punta)

La idea es simular un día de trabajo real: crear catálogos, luego un curso, un cliente,
inscribirlo, reservar un espacio, y ver cómo choca la regla de negocio central.

1. **Login como ADMIN** (pasos de la sección 2).
2. **POST /api/categorias** → crea una categoría, ej. `{"nombre": "Tecnología", "descripcion": "Cursos de TI"}`. Anota el `id` que te devuelve.
3. **POST /api/modalidades** → `{"nombre": "PRESENCIAL", "requiereEspacioFisico": true}`. Anota el `id`.
4. **POST /api/docentes** → `{"nombre": "Ing. Juan Pérez", "especialidad": "Java"}`. Anota el `id`.
5. **POST /api/cursos** → usando los 3 ids anteriores:
   ```json
   {
     "nombre": "Java desde cero",
     "categoriaId": 1, "modalidadId": 1, "docenteId": 1,
     "cupoMaximo": 2,
     "fechaInicio": "2026-09-01", "fechaFin": "2026-10-01",
     "horaInicio": "18:00:00", "horaFin": "20:00:00",
     "costo": 150.00
   }
   ```
   **Importante:** `horaInicio`/`horaFin` van como **texto** `"HH:mm:ss"`, tal cual arriba. Si
   Swagger te muestra un ejemplo con `{"hour":0,"minute":0,...}`, ignóralo — era un bug de
   documentación (ya corregido con `@Schema`/`@JsonFormat` en los DTOs). Y recuerda: los ids
   (`categoriaId`, `modalidadId`, `docenteId`) deben ser los que **realmente** te devolvieron
   los pasos 2-4, no el `0` de ejemplo que pone Swagger por defecto.
6. **POST /api/clientes** → `{"duiNit": "12345678-9", "nombre": "María López", "correo": "maria@test.com"}`. Anota el `id`.
7. **POST /api/inscripciones** → `{"clienteId": 1, "cursoId": 1}` (deja `diplomadoId` fuera o en `null`).
   - Repite este paso con **otro cliente** hasta llegar a 2 inscritos (recuerda que pusiste `cupoMaximo: 2`).
   - Al 3er intento, debe darte **409 Conflict** con el mensaje de `CupoExcedidoException`. **Esto demuestra la regla de cupo funcionando.**
8. **POST /api/espacios** → `{"nombre": "Aula 101", "tipo": "AULA", "capacidad": 30, "precio": 25.00}`. Anota el `id`.
9. **POST /api/reservas-espacio** → reserva ese espacio en un horario:
   ```json
   {"espacioId": 1, "clienteId": 1, "fechaHoraInicio": "2026-09-05T09:00:00", "fechaHoraFin": "2026-09-05T11:00:00"}
   ```
10. **Repite el paso 9 con un horario que se cruce** (ej. 10:00 a 12:00 del mismo día, mismo espacio). Debe darte **409 Conflict** con `EspacioOcupadoException`. **Esta es LA prueba que más debes mostrar en tu defensa** — es el requisito central del lineamiento.
11. **GET /api/agenda?desde=2026-09-01&hasta=2026-09-30** → deberías ver ahí también la reserva que sí se creó (demuestra que el módulo de Agenda está sincronizado con Espacios).
12. **POST /api/pagos** → registra un pago pendiente para la inscripción del paso 7:
    ```json
    {"tipoReferencia": "INSCRIPCION", "referenciaId": 1, "monto": 150.00, "metodo": "EFECTIVO"}
    ```
13. **PATCH /api/pagos/{id}/abonar** → `{"montoAbonado": 150.00}` → el `estado` debe pasar de `PENDIENTE` a `PAGADO` solo.

Con esto tocaste los 9 módulos y las 3 reglas de negocio más importantes del proyecto.

---

## 4. Cómo probar el sistema con la interfaz visual

1. Entra a **http://localhost:8080/**
2. Inicia sesión con tu ADMIN (o crea un CLIENTE de prueba en la pestaña "Crear cuenta")
3. El menú lateral cambia según el rol — como ADMIN ves los 9 módulos; si entras como un
   usuario CLIENTE, verás menos opciones (no "Usuarios", no "Pagos", por ejemplo)
4. Repite el mismo flujo del punto 3, pero haciendo clic: **Categorías → + Nuevo**, llenas el
   formulario, guardas, y así sucesivamente
5. Para probar el cruce de horario: crea dos reservas del mismo espacio con horarios
   cruzados — el formulario se cierra solo si funciona; si choca, te sale una alerta con el
   mensaje exacto del backend (`EspacioOcupadoException`)
6. Para Inscripciones/Cotizaciones/Solicitudes de catering, no hay botón "Editar" — usa el
   selector "Cambiar estado…" que aparece junto a cada fila

---

## 5. Arquitectura del sistema (las 4 capas)

Cada módulo (ej. "Clientes") sigue siempre el mismo patrón, capa por capa:

```
Controller  →  Service  →  Repository  →  MySQL
  (REST)      (negocio)     (JPA)
```

- **Controller** (`*Controller.java`): recibe la petición HTTP, valida el formato con `@Valid`,
  llama al Service, devuelve una respuesta. No tiene lógica de negocio.
- **Service** (`*Service.java` interfaz + `*ServiceImpl.java`): AQUÍ vive toda la lógica real
  — validaciones, cálculos, las reglas de negocio (cupo, cruces de horario, etc).
- **Repository** (`*Repository.java`): interfaces que Spring Data JPA convierte automáticamente
  en consultas SQL. Tú casi no escribes SQL — Spring lo genera del nombre del método.
- **Entity** (`*.java` en el paquete del módulo, sin sufijo): representa una tabla de MySQL.

Entre Controller y el mundo exterior hay **DTOs** (`*RequestDTO.java`, `*ResponseDTO.java`):
son la "forma" de los datos que entran y salen de la API — nunca se expone la Entity
directamente (por seguridad y para no mandar campos internos como el hash del password).

---

## 6. Mapa de archivos del backend

Todo vive bajo `src/main/java/edu/udb/ucacfc/`. Cada carpeta = un módulo, y adentro siempre
el mismo patrón (Entity, Repository, Service, ServiceImpl, Controller, DTOs).

| Carpeta | Qué contiene | Entidades |
|---|---|---|
| `shared/` | Cosas que usan TODOS los módulos: manejo de errores (`GlobalExceptionHandler`, `ErrorResponse`), seguridad (`SecurityConfig`), auditoría automática (`Auditable`), Swagger (`OpenApiConfig`) | — |
| `shared/exception/` | Las 5 excepciones de negocio propias del sistema | — |
| `seguridad/` | Login, JWT, usuarios y roles | `Usuario` |
| `cliente/` | Clientes del centro de formación | `Cliente` |
| `academico/` | Catálogos académicos y la oferta de cursos/diplomados | `Categoria`, `Modalidad`, `Docente`, `Curso`, `Diplomado` |
| `inscripcion/` | Inscripciones de clientes a cursos/diplomados | `Inscripcion` |
| `cotizacion/` | Cotizaciones de servicios | `Cotizacion` |
| `espacio/` | Espacios físicos y sus reservas | `Espacio`, `ReservaEspacio` |
| `catering/` | Servicios de catering y solicitudes | `ServicioCatering`, `SolicitudCatering` |
| `agenda/` | Vista centralizada de todo lo programado (evita cruces de horario) | `ActividadAgenda` |
| `pago/` | Pagos de cualquier módulo | `Pago` |

### Dentro de `seguridad/` (el más grande, por el JWT)

| Archivo | Qué hace |
|---|---|
| `Usuario.java` | Entidad + implementa `UserDetails` de Spring Security directamente |
| `Rol.java` | Enum: ADMIN, RECEPCIONISTA, CLIENTE, CONTABILIDAD |
| `UsuarioRepository.java` | Acceso a la tabla `usuarios` |
| `UsuarioService.java` / `UsuarioServiceImpl.java` | Lógica: registrar (hashea password), buscar, actualizar, desactivar |
| `UsuarioDetailsServiceImpl.java` | Le dice a Spring Security cómo buscar un usuario por email |
| `JwtService.java` | Genera y valida los tokens JWT |
| `JwtAuthenticationFilter.java` | Intercepta cada request y revisa el token |
| `JwtAuthenticationEntryPoint.java` | Responde 401 en JSON cuando falta/falla el token |
| `JwtAccessDeniedHandler.java` | Responde 403 en JSON cuando el rol no alcanza |
| `AuthController.java` | `/api/auth/login` y `/api/auth/registro` (únicos endpoints públicos) |
| `UsuarioController.java` | CRUD de usuarios, solo ADMIN |
| `*RequestDTO.java` / `*ResponseDTO.java` | Formas de entrada/salida de datos |

### `shared/` en detalle

| Archivo | Qué hace |
|---|---|
| `SecurityConfig.java` | **El más importante para tu defensa** — define qué rol puede acceder a qué ruta |
| `GlobalExceptionHandler.java` | Convierte cada excepción de negocio en el código HTTP correcto (404, 409, 400, 401) |
| `ErrorResponse.java` | La forma estándar de TODOS los errores que devuelve la API |
| `Auditable.java` | Agrega `fechaCreacion`/`fechaActualizacion` automáticas a cualquier entidad |
| `PasswordEncoderConfig.java` | El bean que hashea contraseñas con BCrypt |
| `OpenApiConfig.java` | Configuración de Swagger (el candado que acabamos de arreglar) |

---

## 7. Mapa de archivos del frontend

Todo vive bajo `src/main/resources/static/` — Spring Boot lo sirve solo, sin configuración
extra.

| Archivo | Qué hace |
|---|---|
| `index.html` | Pantalla de login + auto-registro |
| `app.html` | El "shell" de la app: sidebar + barra superior + área de contenido (vacía, se llena con JS) |
| `css/theme.css` | Todo el diseño visual (colores institucionales, tarjetas, tablas, modal) |
| `js/api.js` | Un solo lugar que agrega el token JWT a cada petición `fetch` y traduce errores |
| `js/login.js` | Lógica del formulario de login/registro (solo se usa en `index.html`) |
| `js/config.js` | **El corazón del frontend**: define los 15 módulos (campos, columnas, roles, endpoints) |
| `js/crud.js` | El motor genérico que lee `config.js` y dibuja tablas/formularios para cualquier módulo |
| `js/app.js` | Arma el menú lateral según el rol del usuario, conecta los clics a `crud.js` |

**Por qué está hecho así:** en vez de escribir 15 pantallas casi idénticas a mano, se separó
"qué debe mostrar cada módulo" (`config.js`, datos) de "cómo se dibuja y se comporta"
(`crud.js`, lógica). Si tu equipo necesita agregar un módulo nuevo, es agregar un objeto en
`config.js` — no escribir HTML nuevo.

---

## 8. Qué probablemente te pregunten en la defensa (y cómo responder)

- **"¿Por qué separaste Controller, Service y Repository?"** → Cada capa tiene una sola
  responsabilidad (principio de responsabilidad única). El Controller no sabe de SQL, el
  Repository no sabe de reglas de negocio. Facilita probar cada capa por separado (por eso
  Mockito puede simular el Repository al probar el Service).
- **"¿Cómo evitas que se crucen los horarios?"** → Muestra `ReservaEspacioServiceImpl.reservar()`
  y `AgendaServiceImpl.registrarActividad()`: antes de guardar, se consulta si ya existe algo
  en ese rango de tiempo para ese espacio (`findSolapadas` / `findSolapadasPorEspacio`), usando
  una condición clásica de solapamiento de intervalos.
- **"¿Cómo protegiste las contraseñas?"** → BCrypt (`PasswordEncoderConfig`), nunca texto
  plano, y `UsuarioResponseDTO` nunca expone ni siquiera el hash.
- **"¿Qué pasa si alguien manda datos inválidos?"** → `@Valid` + Bean Validation en los DTOs,
  capturado por `GlobalExceptionHandler`, responde 400 con el detalle exacto de qué campo falló.
- **"¿Cómo decidiste qué rol puede hacer qué?"** → `SecurityConfig.java`, una matriz centralizada
  por ruta y método HTTP — señala que el auto-registro público SIEMPRE crea CLIENTE (principio
  de mínimo privilegio), nunca deja que alguien se auto-asigne ADMIN.
- **"Muéstrame una prueba unitaria"** → Abre `ReservaEspacioServiceImplTest.java`, explica que
  se mockean los Repository (no toca MySQL real) y se verifica que la excepción correcta se
  lance en el caso de cruce de horario.
