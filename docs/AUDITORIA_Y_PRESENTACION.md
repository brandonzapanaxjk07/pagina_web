# JuegaYa — Auditoría funcional y guía de presentación

> Documento de apoyo para revisar el estado del proyecto, detectar lo que falta
> para un funcionamiento sólido y exponer el sistema ante un jurado o cliente.
>
> Fecha de revisión: 11/12/2026 · Versión revisada: `target/juegaya-0.0.1-SNAPSHOT.jar`
> (compilada el 10/12/2026, en ejecución en `http://localhost:8081`).

---

## 1. Resumen ejecutivo

JuegaYa es una aplicación web para Puno que conecta **canchas deportivas,
jugadores y partidos** de fútbol y vóley. Ya tiene implementado el flujo
principal completo:

- Registro e inicio de sesión con tres roles.
- Exploración de canchas con mapa (OpenStreetMap/Leaflet).
- Reservas por bloques de una hora, incluso horarios no consecutivos.
- Aceptación por parte del encargado y pago simulado.
- Boleta interna con IGV (18 %) incluido.
- Solicitudes de postergación/anulación con regla de 2 horas.
- Paneles integrados para encargado y administrador.
- Recomendaciones con estrellas y búsqueda de perfiles por ID.

**Veredicto:** el proyecto está **listo para una demostración académica**
(7,5/10). Todavía **no está listo para producción** por temas de concurrencia,
seguridad, pagos reales, notificaciones, pruebas automatizadas y operación.

Datos actuales de la base (`juega_ya`):

| Indicador | Valor |
|---|---:|
| Usuarios | 13 |
| Administradores | 1 |
| Encargados | 2 |
| Jugadores | 10 |
| Canchas | 5 |
| Registros de reserva | 26 (13 pagadas) |
| Boletas emitidas | 2 |
| Partidos | 2 |
| Recomendaciones | 2 |
| Solicitudes de cambio | 0 |

---

## 2. Inventario de documentos y archivos

### 2.1 Documentación y scripts

| Archivo | Para qué sirve | Observación |
|---|---|---|
| `README.md` | Guía de instalación, roles, endpoints y flujos | Muy completo; le faltan diagramas, capturas, plan de pruebas y guía de despliegue. |
| `juega_ya.sql` | Diseño inicial de la base | **Peligroso:** contiene `DROP DATABASE`; está desactualizado (no incluye roles, claves, boletas). |
| `datos_acceso.sql` | Asigna la contraseña demo `123456` | Solo actualiza filas con `SIN_CLAVE_EJEMPLO`. |
| `encargados.sql` | Agrega dueño, referencias y detalles a `cancha` | **No es idempotente:** si se ejecuta dos veces, falla el `ALTER TABLE`. |
| `pagos_boletas.sql` | Estados de pago, `id_grupo`, método de pago y tabla `boleta` | Tampoco es idempotente. |
| `roles_encargado_admin.sql` | Migra `ADMIN` a `ENCARGADO`, crea administrador y `solicitud_reserva` | Bien documentado; es la migración principal. |
| `recomendaciones.sql` | Tabla de recomendaciones con estrellas | Correcto. |
| `actividad.sql` | Historial de accesos | Correcto, pero el endpoint que lo consume no se usa en el frontend. |
| `ejecutar.ps1` / `ejecutar.bat` | Arranque local con JDK y Maven Wrapper | Útil para Windows; no hay equivalente Linux/macOS ni Docker. |
| `app.log`, `app.err.log`, `ejecutar.log` | Registros de ejecución | `app.log` está desactualizado y no hay rotación de logs. |

### 2.2 Código backend (`src/main/java/pe/edu/juegaya`)

| Paquete | Archivos principales | Responsabilidad |
|---|---|---|
| `config` | `ConexionBD`, `SesionUtil` | Conexión JDBC y lectura de sesión/roles. |
| `controller` | `Auth`, `Cancha`, `Jugador`, `Reserva`, `Partido`, `Recomendacion`, `Actividad`, `Catalogo` | API REST: reciben HTTP, validan permisos y delegan. |
| `service` | `AuthService`, `ReservaService`, `PartidoService`, `JugadorService` | Reglas de negocio (reservas, pagos, cambios, roles). |
| `dao` | `JugadorDAO`, `CanchaDAO`, `ReservaDAO`, `BoletaDAO`, `PartidoDAO`, `InscripcionDAO`, `RecomendacionDAO`, `ActividadDAO`, `CatalogoDAO` | SQL con `PreparedStatement`. |
| `model` | `Jugador`, `Cancha`, `Reserva`, `Partido`, `PerfilJugador`, etc. | Objetos de dominio/DTO simples. |

### 2.3 Frontend (`src/main/resources/static`)

| Archivo | Responsabilidad |
|---|---|
| `index.html` | Toda la interfaz: secciones públicas, jugador, encargado y administrador; modales de login, registro, reserva, boleta y cambios. |
| `js/app.js` | Lógica de la vista única: sesión, llamadas `fetch`, renderizado, mapa, paneles y eventos. ~122 KB. |
| `css/estilos.css` | Estilos base, modo oscuro, responsive. |
| `panel.html` | Redirección a `/`; el panel ya está integrado en `index.html`. |
| `img/*` | Imágenes de fondo y deportes. |

### 2.4 Archivos que parecen sobrantes o a medio terminar

- Tablas `pago`, `metodo_pago` y `pago_notificacion`: existen en MySQL, pero
  **ningún código Java las usa**.
- `ActividadController` y `/api/actividad`: el frontend nunca los llama.
- `PartidoService.registrarPartido` y `POST /api/partidos`: no hay pantalla para
  crear partidos; solo se cambian estados desde administración.
- `JugadorService`: existencia mínima; la lógica está repartida entre
  controladores y DAOs.
- `panel.html`: se conserva solo por compatibilidad.

---

## 3. Qué falta para un buen funcionamiento

### 3.1 Bloqueantes (P0): corregir antes de presentar como “sistema terminado”

| ID | Hallazgo | Evidencia | Impacto | Solución recomendada |
|---|---|---|---|---|
| P0-1 | **La postergación no reprograma la reserva.** Se acepta la solicitud, pero la reserva queda en la misma fecha/hora. | `ReservaService.responderSolicitud` solo cambia el estado de la solicitud; `solicitud_reserva` no guarda fecha/hora propuesta. | El jugador cree que cambió su horario y no es cierto. | Agregar `fecha_propuesta`, `hora_inicio_propuesta`, `hora_fin_propuesta` (o crear un nuevo grupo) y actualizar `reserva` al aceptar. Validar disponibilidad. |
| P0-2 | **Un encargado puede cambiar el estado de los partidos.** | `PartidoController.cambiarEstado` usa `SesionUtil.esAdmin`, que es alias de `esEncargado`. Verificado: responde 400 de validación, no 403. | Rompe la separación de roles: el encargado tendría control global de partidos. | Usar `SesionUtil.esAdministrador(sesion)`. |
| P0-3 | ~~**`POST /api/jugadores` es público, sin validación y hoy siempre falla con 500.**~~ **Corregido el 11/12/2026.** | El endpoint ahora exige `ADMINISTRADOR`, usa `JugadorService` y el DAO valida campos. `Jugador.getClave()` pasó a `@JsonProperty(access = WRITE_ONLY)`, así que la clave se deserializa pero nunca se devuelve. Verificado: sin sesión responde 403; con admin, 201; correo/celular duplicado, 400 con mensaje claro. | — | — |
| P0-4 | **Doble reserva por concurrencia.** | Se consulta `haySolapamiento` y después se inserta; no hay restricción única ni bloqueo. | Dos usuarios pueden pagar el mismo horario si reservan a la vez. | Restricción única por cancha/fecha/hora (o tabla de slots), `SELECT ... FOR UPDATE` y manejo de conflictos. |
| P0-5 | **`Vencida` y `vence_en` no se usan.** | `insertarReserva` guarda `vence_en = ahora + 24 h`; ningún proceso lo lee ni marca `Vencida`. | Una solicitud pendiente bloquea el horario para siempre. | Tarea programada (`@Scheduled`) que venza solicitudes no pagadas y libere el bloque; avisar al jugador. |
| P0-6 | **No hay manejo global de errores:** entradas inválidas terminan en 500 con cuerpo genérico. | `IllegalArgumentException` en controladores/DAOs no tiene `@RestControllerAdvice`; se vio en `POST /api/jugadores`. | El frontend recibe mensajes inconsistentes y se filtran detalles internos en otros casos. | Agregar `@RestControllerAdvice` con handlers para 400/401/403/404/409/500 y un formato de error único. |
| P0-7 | **La sesión no revalida estado ni rol.** | `AuthService` valida `Activo` y rol solo al iniciar sesión; la sesión dura 8 h. | Un usuario suspendido o degradado conserva privilegios hasta cerrar sesión. | Interceptor/filtro que relea el usuario en cada request, o invalidar sesiones al cambiar rol/estado. |
| P0-8 | **No hay pruebas automatizadas.** | `src/test/java/pe/edu/juegaya` solo contiene `.gitkeep`. | Cada cambio puede romper reservas, pagos o permisos sin detectarse. | JUnit + MockMvc + Testcontainers (MySQL) para servicios y endpoints críticos. |
| P0-9 | **Credenciales de base en el repositorio.** | `application.properties` y valores por defecto en `ConexionBD` (`juega_app` / `JuegaYa2026*`). | Riesgo si el proyecto se publica o comparte. | Variables de entorno/secret manager, rotar la clave y no versionar el archivo. |

### 3.2 Importantes (P1): necesarias para operar con confianza

**Seguridad y privacidad**

- `GET /api/jugadores` es público y devuelve correo y celular de los 13 usuarios
  (verificado). Debe exigir sesión y limitar campos, o eliminarse.
- No hay límite de intentos de login, bloqueo temporal ni captcha.
- No hay tokens CSRF. `SameSite=Lax` ayuda, pero no cubre todos los escenarios.
- `@CrossOrigin(origins = "*")` es innecesario si el frontend se sirve desde el
  mismo origen.
- El restablecimiento de contraseña devuelve la nueva clave en la respuesta y
  usa `123456` por defecto. En producción: no devolverla, forzar cambio y
  enviarla por un canal seguro.
- No existe “cambiar mi contraseña” ni edición del propio perfil.
- No hay verificación de correo/celular ni recuperación de cuenta.
- `jugador.celular` no es `UNIQUE`; el login por celular puede devolver la
  primera coincidencia si hay duplicados.
- Los mensajes de error de SQL se devuelven al usuario; pueden filtrar detalles
  internos.
- Falta auditoría de acciones administrativas (quién cambió un rol, una clave o
  un estado).

**Datos y consistencia**

- Sin restricciones `CHECK` para `hora_inicio < hora_fin`, `monto_total >= 0`,
  `cupo >= 1`.
- Sin restricción única para evitar solapamientos activos.
- `reserva` no tiene una política clara de borrado en cascada.
- Migraciones manuales y no idempotentes; conviene Flyway o Liquibase.
- Tablas muertas (`pago`, `metodo_pago`, `pago_notificacion`) y código muerto.
- Zona horaria: MySQL usa `America/Lima`, pero el JVM toma la zona del sistema.
  `LocalDate.now()` / `LocalTime.now()` pueden desviarse si el servidor está en
  UTC. Fijar `-Duser.timezone=America/Lima` o usar un `Clock` configurado.
- No hay respaldos automáticos ni política de retención.

**Arquitectura y operación**

- `DriverManager.getConnection()` por cada consulta: no hay pool (HikariCP).
  Es el cambio con mejor relación esfuerzo/beneficio para rendimiento.
- No hay `@RestControllerAdvice`; los errores se manejan controlador por
  controlador y a veces se devuelve 500 con HTML/JSON distinto.
- No hay health checks, métricas ni logs estructurados (Actuator + SLF4J).
- La sesión vive en memoria: sirve para una instancia, no para varias.
- No hay Docker Compose, CI/CD ni perfiles (`dev`, `prod`).
- El acceso desde el celular depende de un túnel temporal de Cloudflare; para
  producción se necesita dominio, HTTPS y proxy inverso.
- El frontend carga Leaflet y Google Fonts desde CDN; sin internet se pierden
  mapa y tipografías.

**Producto y experiencia**

- El registro no captura deporte, nivel ni puesto, por lo que los usuarios
  nuevos aparecen “Sin perfil deportivo” en la clasificación. Se puede seguir
  jugando porque `InscripcionDAO.buscarPuesto` usa el primer puesto del deporte,
  pero la experiencia queda incompleta.
- El alta de encargado crea **una sola cancha** en coordenadas fijas de Puno;
  no hay selector de ubicación en el mapa ni opción de agregar más canchas.
- **Política de permisos por definir:** el administrador puede editar canchas y
  deportes por API (`CanchaController.actualizarCancha` y `/deportes`). El
  requisito dice que el encargado gestiona su cancha; hay que decidir si el
  administrador debe poder corregir canchas o si se le quita ese permiso.
  El código lo permite a propósito (comentario “El administrador actualiza…”),
  pero no está documentado en el README.
- No hay notificaciones (correo/WhatsApp) de aceptación, pago, cambio o
  recordatorio.
- El pago es simulado: no hay pasarela, comprobante de pago, conciliación ni
  reembolsos.
- La boleta es interna: no es un comprobante electrónico SUNAT, no se genera PDF
  ni se envía por correo.
- No hay bloqueo de fechas por feriado/mantenimiento, reservas recurrentes ni
  lista de espera.
- No hay paginación ni filtros en listas grandes (usuarios, reservas, boletas).
- La navegación por pestañas no se refleja en la URL: al recargar se pierde la
  sección y no hay enlaces directos.
- No hay favicon, meta descripción, Open Graph ni página 404.
- Faltan términos y condiciones, política de privacidad y consentimiento para
  datos personales (Ley 29733 en Perú).

### 3.3 Checklist rápido: demo vs. producción

| Capacidad | Demo | Producción |
|---|---|---|
| Login y 3 roles | ✅ | ✅ (más revalidación de sesión) |
| Reservas multi-bloque | ✅ | ⚠️ falta bloqueo anticoncurrencia |
| Pago | ✅ simulado | ❌ pasarela real |
| Boleta | ✅ interna con IGV | ❌ SUNAT/PDF/correo |
| Postergación | ⚠️ solo registra la solicitud | ❌ debe reprogramar de verdad |
| Vencimiento de solicitudes | ❌ | ❌ tarea programada |
| Notificaciones | ❌ | ❌ |
| Pruebas automatizadas | ❌ | ❌ |
| Auditoría y respaldos | ❌ | ❌ |
| Despliegue con HTTPS | ⚠️ túnel temporal | ❌ dominio/proxy |

---

## 4. Matriz de roles y permisos

| Acción | Público | JUGADOR | ENCARGADO | ADMINISTRADOR |
|---|:---:|:---:|:---:|:---:|
| Ver canchas, mapa y clasificación | ✅ | ✅ | ✅ | ✅ |
| Registrarse | ✅ | ✅ | ✅ | ❌ |
| Iniciar sesión | ✅ | ✅ | ✅ | ✅ |
| Reservar cancha | ❌ | ✅ | ✅ | ❌ |
| Unirse a reserva pública | ❌ | ✅ | ✅ | ❌ |
| Pagar y ver su boleta | ❌ | ✅ | ✅ | ❌ |
| Solicitar postergación/anulación | ❌ | ✅ | ✅ | ❌ |
| Ver todas las reservas de sus canchas | ❌ | ❌ | ✅ | ❌ |
| Aceptar/rechazar solicitudes | ❌ | ❌ | ✅ (solo sus canchas) | ❌ |
| Editar horario/deportes de su cancha | ❌ | ❌ | ✅ (solo sus canchas) | ✅ por API (definir política) |
| Ver frecuencia global | ❌ | ❌ | ❌ | ✅ |
| Gestionar usuarios/roles/claves | ❌ | ❌ | ❌ | ✅ |
| Cambiar estado de partidos | ❌ | ❌ | ⚠️ bug actual | ✅ |
| Buscar perfil por ID | ❌ | ✅ | ✅ | ✅ |

---

## 5. Resumen para la presentación

### 5.1 Guion de 10 diapositivas

**Diapositiva 1 — Título**
- JuegaYa: canchas, jugadores y partidos en Puno.
- Spring Boot + MySQL + JavaScript + OpenStreetMap.
- Nombre del equipo y fecha.

**Diapositiva 2 — Problema**
- Reservar una cancha en Puno suele hacerse por llamadas, WhatsApp o
  conversaciones informales.
- No hay un lugar único para ver disponibilidad, precios y partidos abiertos.
- Los encargados pierden solicitudes y no tienen control de pagos.

**Diapositiva 3 — Solución**
- Una sola plataforma web con tres experiencias: público, jugador/encargado y
  administración.
- Reserva por horas, incluso bloques no consecutivos.
- Pago simulado con boleta interna e IGV.
- Paneles integrados en la misma página, sin saltar a otro sistema.

**Diapositiva 4 — Roles**
- **JUGADOR:** reserva, paga, se une a partidos, recomienda y busca perfiles.
- **ENCARGADO:** administra solo sus canchas, horarios, deportes, reservas y
  boletas.
- **ADMINISTRADOR:** usuarios, contraseñas, partidos y ranking de frecuencia.
- El administrador **no** reserva ni acepta reservas; el encargado **no** ve la
  frecuencia global.

**Diapositiva 5 — Arquitectura**
- Frontend: `index.html` + `app.js` + CSS + Leaflet.
- Backend: controladores REST → servicios → DAO con JDBC.
- Base de datos MySQL 8.
- Sesión con cookie `HttpOnly` y contraseñas con BCrypt.

**Diapositiva 6 — Flujo de reserva**
1. El jugador elige cancha, fecha y uno o varios horarios.
2. El sistema valida fecha, hora, superposición y precio.
3. Se crea un `id_grupo` y se guardan todos los bloques en una transacción.
4. El encargado acepta y define el método de pago.
5. El jugador paga y se emite una boleta por grupo.

**Diapositiva 7 — Pago, boleta y cambios**
- Precio de cancha con IGV incluido.
- `subtotal = total / 1.18`; `igv = total - subtotal`.
- Una boleta por `id_grupo`, número `B-000001`.
- Reserva pagada no se cancela directamente.
- Postergación/anulación solo con 2 horas de anticipación y aprobación del
  encargado.

**Diapositiva 8 — Paneles**
- Encargado: resumen, mis canchas, reservas, cambios y boletas.
- Administrador: resumen, frecuencia, usuarios y partidos.
- Todo dentro de la misma vista; el menú cambia según el rol.

**Diapositiva 9 — Demo en vivo**
- Ver sección 5.2.

**Diapositiva 10 — Estado y próximos pasos**
- Logros: flujo completo, roles separados, boleta con IGV, mapa y paneles.
- Pendientes: bloqueo anticoncurrencia, reprogramación real, vencimiento
  automático, pruebas, notificaciones y pasarela de pago.
- Conclusión: base sólida para un piloto; siguientes pasos claros.

### 5.2 Demo en vivo (6–8 minutos)

> Usa tres pestañas o ventanas de incógnito para no mezclar sesiones.

1. **Público (30 s):** abrir `/`, mostrar mapa, canchas, precios y clasificación.
2. **Jugador (2 min):**
   - Login `luis.mamani@mail.com` / `123456`.
   - Ir a **Reservar**, elegir cancha y fecha.
   - Seleccionar dos horarios no consecutivos; mostrar el total.
   - Enviar la solicitud.
3. **Encargado (1,5 min):**
   - Login `encargado@juegaya.com` / `123456`.
   - Mostrar que solo ve sus canchas.
   - Aceptar la solicitud y escribir el método de pago.
4. **Jugador (1,5 min):**
   - Ver el aviso de pago, pulsar **Realizar Pago**.
   - Mostrar la boleta: horas, subtotal, IGV y total.
5. **Cambio (1 min):**
   - Solicitar anulación (si faltan más de 2 horas).
   - Volver al encargado y aceptar; mostrar que la reserva pasa a `Cancelada`.
6. **Administrador (1,5 min):**
   - Login `admin@juegaya.com` / `123456`.
   - Mostrar frecuencia, usuarios y cambio de rol/estado.
   - Mostrar que no puede reservar ni aceptar reservas.
7. **Cierre (30 s):** resumir arquitectura y pendientes.

**Frases clave para la demo:**
- “El encargado solo ve sus canchas: la seguridad se valida en el backend, no
  solo en la interfaz.”
- “Los bloques no tienen que ser consecutivos: se agrupan con un `id_grupo`.”
- “La boleta calcula el IGV a partir del precio final, porque el precio de la
  cancha ya lo incluye.”
- “Una reserva pagada no se borra: se pide un cambio y el encargado decide.”

### 5.3 Preguntas probables del jurado

| Pregunta | Respuesta sugerida |
|---|---|
| ¿Por qué usaron JDBC y no JPA? | Para tener control explícito del SQL y demostrar el diseño relacional. JPA sería una mejora futura para reducir código. |
| ¿Cómo evitan que dos personas reserven la misma hora? | Hoy se valida antes de insertar; para producción falta una restricción única o bloqueo transaccional. Es uno de los pendientes priorizados. |
| ¿El pago es real? | No, es simulado para la demo. La arquitectura ya separa el estado `Aceptada` de `Pagada`, lo que facilita conectar una pasarela. |
| ¿La boleta sirve para SUNAT? | No, es un comprobante interno. Para SUNAT se necesita facturación electrónica con un OSE. |
| ¿Cómo protegen las contraseñas? | Se guardan con BCrypt; nunca en texto plano. La sesión usa cookie `HttpOnly` y `SameSite=Lax`. |
| ¿Qué pasa si el administrador suspende a alguien? | Hoy la sesión abierta sigue hasta 8 h; el siguiente paso es revalidar el estado en cada request. |
| ¿Cómo se reparten los roles? | Tres roles cerrados; el administrador no se autorregistra y el encargado solo administra sus canchas. |
| ¿Qué fue lo más difícil? | La coherencia entre grupos de reserva, estados de pago y permisos por cancha. |
| ¿Qué mejorarían primero? | Bloqueo anticoncurrencia, reprogramación real y pruebas automatizadas. |

---

## 6. Explicación del código

### 6.1 Arquitectura general

```
Navegador (index.html + app.js + CSS + Leaflet)
        │  fetch JSON (cookie de sesión)
        ▼
Controladores REST (@RestController)
        │  validan rol/permisos y reciben JSON
        ▼
Servicios (@Service)
        │  reglas de negocio: reservas, pagos, cambios, roles
        ▼
DAOs (@Repository)
        │  SQL con PreparedStatement
        ▼
MySQL 8 (juega_ya)
```

- **No hay JPA/Hibernate:** el acceso es JDBC directo.
- **Sesión:** `HttpSession` guarda un `Map` con `id_jugador`, nombres, correo,
  rol e `id_cancha`.
- **Contraseñas:** `BCryptPasswordEncoder` en `AuthService` y `JugadorDAO`.
- **Frontend:** una sola página con un objeto `estado` que guarda los datos y
  funciones `draw...` que vuelven a renderizar cada sección.

### 6.2 Flujo de inicio de sesión

1. `app.js` envía `POST /api/auth/login` con correo/celular y clave.
2. `AuthController.iniciarSesion` valida campos y llama a `AuthService`.
3. `AuthService` busca al usuario con `JugadorDAO.buscarPorCorreo`
   (`WHERE correo = ? OR celular = ?`).
4. Verifica `estado = Activo` y `BCrypt.matches(clave, clave_hash)`.
5. Devuelve un `Map` sin `clave_hash` y lo guarda en la sesión.
6. `ActividadDAO.registrarAcceso` agrega una fila en `acceso_jugador`.
7. El frontend llama a `/api/auth/me` al cargar para restaurar la sesión.

### 6.3 Flujo de reserva multi-bloque

1. `prepararReservas` y `cargarDisponibilidad` consultan
   `GET /api/reservas/disponibilidad/{idCancha}?fecha=...`.
2. `ReservaDAO.disponibilidad` genera bloques de una hora entre apertura y
   cierre, y los marca como `Disponible`, `Pendiente` o `Reservado`.
3. El jugador selecciona horarios y `app.js` envía `POST /api/reservas/lote`.
4. `ReservaService.solicitarLote`:
   - valida cancha, fecha, hora, apertura/cierre y horas completas;
   - rechaza superposiciones entre los bloques elegidos;
   - consulta `haySolapamiento` contra reservas activas y partidos;
   - calcula `monto_total = precio_hora × horas`;
   - genera un `UUID` como `id_grupo`;
   - crea todos los bloques con estado `Pendiente de pago`.
5. `ReservaDAO.crearLote` abre una transacción, inserta cada fila en `reserva`
   y registra al organizador en `reserva_jugador`.

### 6.4 Aceptación, pago y boleta

- **Aceptar:** `PATCH /api/reservas/grupo/{idGrupo}/estado`.
  `ReservaService.responderGrupo` verifica que el grupo pertenezca al encargado
  (`grupoPerteneceA`) y cambia todos los bloques a `Aceptada`, guardando el
  método de pago.
- **Pagar:** `POST /api/reservas/grupo/{idGrupo}/pagar`.
  Solo el dueño del grupo puede pagar; todos los bloques deben estar
  `Aceptada`. Se actualizan a `Pagada` y `BoletaDAO.crearParaGrupo` emite la
  boleta.
- **Boleta:** una por `id_grupo`.
  - `total` = suma de `monto_total`;
  - `subtotal = total / 1.18`;
  - `igv = total - subtotal`;
  - número correlativo `B-000001`.
- **Cambios:** `solicitud_reserva` guarda tipo (`POSTERGACION`/`ANULACION`),
  motivo, estado y respuesta. Se exige que la reserva esté pagada, que falte
  más de 2 horas y que no exista otra solicitud pendiente para el grupo.

### 6.5 Panel del encargado

- `GET /api/canchas/mias` lista solo las canchas con
  `cancha.id_encargado = id` de la sesión.
- `GET /api/reservas/todas` y `GET /api/reservas/boletas/todas` filtran por
  dueño de la cancha.
- `PUT /api/canchas/{id}/horario` y `/deportes` verifican propiedad antes de
  actualizar.
- `PATCH /api/reservas/solicitudes/{id}/estado` verifica que el encargado sea
  dueño de la cancha de la solicitud.

### 6.6 Panel del administrador

- `GET /api/jugadores/gestion/lista` y `PATCH /api/jugadores/gestion/{id}`
  permiten cambiar entre `JUGADOR` y `ENCARGADO`, y entre `Activo` y
  `Suspendido`. No se puede modificar al propio administrador ni a otra cuenta
  `ADMINISTRADOR`.
- `PATCH /api/jugadores/gestion/{id}/clave` restablece la contraseña.
- `GET /api/reservas/frecuencia` calcula reservas, pagadas, pendientes,
  aceptadas y solicitudes por cancha.
- `PATCH /api/partidos/{id}/estado` cambia el estado del partido (hoy con el bug
  de rol descrito en P0-2).

### 6.7 Base de datos: tablas principales

| Tabla | Rol |
|---|---|
| `jugador` | Cuentas, rol, estado y `clave_hash`. |
| `cancha` | Canchas, dueño (`id_encargado`), ubicación, precio y horario. |
| `cancha_deporte` | Deportes admitidos por cancha (`Fútbol`, `Vóley`). |
| `deporte`, `nivel`, `puesto` | Catálogos. |
| `perfil_jugador` | Deporte, nivel y puesto de cada jugador (solo datos demo). |
| `partido`, `inscripcion` | Partidos y jugadores inscritos. |
| `reserva`, `reserva_jugador` | Bloques de reserva y participantes. |
| `boleta` | Comprobante interno con subtotal, IGV y total. |
| `solicitud_reserva` | Postergaciones y anulaciones. |
| `recomendacion_jugador` | Estrellas y comentarios entre jugadores. |
| `acceso_jugador` | Historial de inicios de sesión. |
| `pago`, `metodo_pago`, `pago_notificacion` | **Sin uso actual.** |

### 6.8 Frontend: cómo está organizado `app.js`

- **Estado global:** un objeto `estado` con usuario, canchas, reservas,
  perfiles, frecuencia, boletas, filtros y selección.
- **`api(ruta, opciones)`:** wrapper de `fetch` que agrega credenciales, parsea
  JSON y lanza errores con el mensaje del backend.
- **`draw...`:** funciones que reconstruyen el HTML de cada sección (canchas,
  jugadores, partidos, reservas, paneles).
- **`escapar(texto)`:** escapa `& < > " '` antes de insertar datos en HTML.
  Se usa en la mayoría de los renderizados, pero conviene auditarlo en cada
  plantilla.
- **Sesión y roles:** `drawAuth`, `cargarSesion`, `esAdministrador`,
  `esEncargado`, `tienePanel`.
- **Mapa:** `initMapa`, `drawMapa` y `seleccionarCancha` con Leaflet y
  OpenStreetMap.
- **Eventos:** `conectarEventos` centraliza clics, formularios y modales.

### 6.9 Seguridad implementada (lo positivo)

- Todas las consultas usan `PreparedStatement`: mitiga inyección SQL.
- Contraseñas con BCrypt; `getClave()` tiene `@JsonIgnore`.
- Cookie de sesión `HttpOnly` y `SameSite=Lax`.
- Verificación de propiedad en canchas, reservas, boletas y solicitudes.
- El administrador no puede autorregistrarse ni reservar.
- El encargado no puede ver frecuencia global ni gestionar usuarios.

### 6.10 Deuda técnica visible

- Conexión nueva por consulta (sin pool).
- Controladores con lógica de negocio y validaciones mezcladas.
- Respuestas con `Map<String,Object>` en lugar de DTOs tipados.
- Manejo de errores repetido y con fuga de mensajes SQL.
- Código y tablas sin uso.
- Frontend monolítico de 122 KB sin módulos ni framework.
- Sin pruebas, sin CI y sin migraciones automáticas.

---

## 7. Plan de acción sugerido

### Fase 1 — Antes de la presentación (1–2 días)
1. Corregir P0-2 (rol en partidos) y P0-3 (endpoint público).
2. Documentar en la demo que la postergación “registra la solicitud”; evitar
   mostrar una reprogramación que no ocurre.
3. Probar el flujo completo con las tres cuentas y dejar datos de demo limpios.
4. Preparar la demo con tres sesiones separadas.

### Fase 2 — Robustez (1 semana)
1. Bloqueo anticoncurrencia y vencimiento automático.
2. Reprogramación real de postergaciones.
3. Pool de conexiones y manejo global de errores.
4. Pruebas de `ReservaService`, `AuthService` y endpoints críticos.
5. Restringir PII y revalidar sesión.

### Fase 3 — Producción (2–4 semanas)
1. Pasarela de pago, PDF y facturación electrónica.
2. Notificaciones por correo/WhatsApp.
3. Auditoría, respaldos, monitoreo y despliegue con HTTPS.
4. Migraciones automáticas y perfiles de entorno.
5. Términos, privacidad y consentimiento de datos.

---

## 8. Cierre

JuegaYa ya demuestra lo más valioso: **un flujo completo de negocio con tres
roles reales, reservas multi-bloque, pagos y boleta**. Lo que falta no es
“maquillaje”: son temas concretos de concurrencia, seguridad, operación y
producto. Si se corrigen los P0 y se explican con honestidad los pendientes, la
presentación puede verse muy sólida: no solo muestra pantallas, muestra criterio
de ingeniería.
