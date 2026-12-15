# JuegaYa

Aplicacion web (Spring Boot + MySQL) para encontrar canchas deportivas,
jugadores y partidos de futbol y voley en Puno.

## Requisitos

- JDK 17 o superior (probado con Eclipse Temurin 21).
- MySQL 8 con la base de datos `juega_ya` en el puerto **3309**.
- No hace falta instalar Maven: el proyecto incluye el Maven Wrapper.

`ejecutar.ps1` busca Java en este orden: `JAVA_HOME`, un JDK portatil
dentro del proyecto (`jdk21`, `jdk-17`, etc.), los JDK de
`%USERPROFILE%\.jdks` y finalmente las instalaciones de `Program Files`.
Si necesitas forzar una version concreta, abre PowerShell y ejecuta:

```powershell
$env:JAVA_HOME = 'C:\ruta\a\tu\jdk'
.\ejecutar.ps1
```

## Como ejecutar

1. Verifica que el servicio de MySQL del puerto 3309 este iniciado.
2. Ejecuta cualquiera de estas opciones desde la carpeta del proyecto:

   ```powershell
   .\ejecutar.ps1
   ```

   o haz doble clic en `ejecutar.bat`.

   El script busca automaticamente un JDK 17 o superior y arranca la
   aplicacion con `mvnw.cmd spring-boot:run`.

3. Abre la interfaz web en:

   <http://localhost:8081>

   > Se usa el puerto **8081** porque el 8080 esta ocupado por otro
   > servicio en este equipo. Puedes cambiarlo en
   > `src/main/resources/application.properties`.

## Base de datos

La conexion se configura en `src/main/resources/application.properties`:

```properties
db.url=jdbc:mysql://localhost:3309/juega_ya?...
db.usuario=juega_app
db.clave=JuegaYa2026*
```

Tambien se puede sobrescribir sin tocar el archivo con las variables de
entorno `DB_URL`, `DB_USUARIO` y `DB_CLAVE`.

### Usuarios de prueba

Los jugadores de ejemplo tienen la contrasena **`123456`**.
Se puede iniciar sesion con el correo o con el celular registrado.
Por ejemplo:

- Celular: `951000001`
- Correo: `luis.mamani@mail.com`
- Contrasena: `123456`

Si los usuarios siguen con el valor `SIN_CLAVE_EJEMPLO`, ejecuta una vez
`datos_acceso.sql` en MySQL Workbench.

> El archivo `juega_ya.sql` es el diseno inicial y no incluye las ultimas
> columnas (`clave_hash`, `estado`, `rol`). No lo ejecutes sobre una base
> que ya tiene datos: empieza con `DROP DATABASE`.

## Areas de la plataforma

La interfaz mantiene una sola vista integrada y separa la experiencia en tres
areas segun el rol de la sesion:

- **Area publica**: visitantes sin cuenta. Pueden explorar canchas, el mapa
  y la clasificacion de jugadores. Las acciones privadas piden iniciar sesion.
- **Area de usuarios**: jugadores y encargados con sesion. Incluye partidos,
  reservas de canchas (publicas o privadas), union a partidos, busqueda de
  personas por nombre, amistades y el panel personal integrado en la misma
  pagina.
- **Area de administracion**: solo rol `ADMINISTRADOR`. Muestra el control de
  usuarios, partidos y el ranking de frecuencia de todas las canchas. No
  gestiona reservas ni canchas.

El encabezado indica el area activa y agrupa los botones en Publico, Usuarios
y Administracion. Al iniciar sesion se oculta el grupo publico; el jugador ve
Partidos, Reservar y Perfil, mientras que el encargado ve ademas
**Mi cancha** y el administrador ve **Administracion**. El buscador de
personas por nombre aparece en la parte superior de la pagina.

## Registro y roles

Existen exactamente tres roles:

- **JUGADOR**: se registra desde **Crear cuenta** y accede a partidos,
  reservas, boletas, busqueda de personas por nombre y amistades.
- **ENCARGADO**: se registra desde **Crear cuenta** indicando los datos de su
  cancha (nombre, direccion, referencias de ubicacion, detalles, superficie y
  precio por hora). La cancha queda vinculada mediante `cancha.id_encargado`.
  Solo puede administrar sus propias canchas, horarios, deportes y reservas.
- **ADMINISTRADOR**: no puede autorregistrarse. Administra usuarios,
  contrasenas, bloqueos y partidos, y consulta la frecuencia de canchas.

Despues del registro o del login, la vista se actualiza en la **misma pestana**
y abre directamente la seccion que corresponde al rol. Ya no se redirige a
`/panel.html` ni se abre una pagina separada.

Cuentas de ejemplo (contrasena `123456`):

- Administrador: `admin@juegaya.com`
- Encargado: `encargado@juegaya.com` (canchas 1 a 4)
- Encargado: `manuel@mail.com` (cancha 6)
- Jugador: `luis.mamani@mail.com` o celular `951000001`

Si la base ya existia con el rol antiguo `ADMIN`, ejecuta una vez
`roles_encargado_admin.sql`. Ese script migra los encargados a `ENCARGADO`,
crea el usuario administrador, ajusta el `ENUM` de `jugador.rol` y agrega la
tabla `solicitud_reserva`.

Si la base ya existia sin las columnas de encargado, ejecuta una vez
`encargados.sql` para agregar `id_encargado`, `referencias` y `detalles` a
`cancha`.

Para habilitar las amistades, ejecuta una vez `amistades.sql`. Ese script crea
la tabla `amistad`, que guarda solicitudes pendientes, aceptadas y rechazadas
entre dos jugadores.

## Endpoints

| Metodo | Ruta                     | Descripcion                     |
|--------|--------------------------|---------------------------------|
| POST   | `/api/auth/login`        | Inicio de sesion                |
| POST   | `/api/auth/registro`     | Registro de jugador o encargado |
| GET    | `/api/auth/me`           | Sesion actual                   |
| GET    | `/api/canchas`           | Lista de canchas                |
| GET    | `/api/canchas/mias`      | Canchas del encargado autenticado |
| PUT    | `/api/canchas/{id}`      | Editar datos de la cancha (duenio o admin) |
| PUT    | `/api/canchas/{id}/horario` | Cambiar horario (duenio o admin) |
| PUT    | `/api/canchas/{id}/deportes` | Elegir Futbol / Voley (duenio o admin) |
| GET    | `/api/jugadores`         | Lista de jugadores              |
| GET    | `/api/jugadores/{id}`    | Jugador por ID (con sesion)     |
| GET    | `/api/jugadores/{id}/perfil` | Perfil publico por ID (con sesion) |
| POST   | `/api/jugadores`         | Alta de cuenta (solo administrador) |
| GET    | `/api/amistades/buscar?q=` | Buscar personas por nombre o correo |
| GET    | `/api/amistades`         | Mis amigos aceptados            |
| GET    | `/api/amistades/solicitudes` | Solicitudes recibidas y enviadas |
| POST   | `/api/amistades/{id}`    | Enviar solicitud de amistad     |
| PATCH  | `/api/amistades/{id}/aceptar` | Aceptar una solicitud      |
| PATCH  | `/api/amistades/{id}/rechazar` | Rechazar una solicitud    |
| DELETE | `/api/amistades/{id}`    | Quitar a un amigo               |
| GET    | `/api/partidos`          | Lista de partidos               |
| GET    | `/api/partidos/{id}`     | Partido por ID                  |
| POST   | `/api/partidos`          | Registro de partido             |
| GET    | `/api/catalogo/deportes` | Catalogo de deportes            |
| GET    | `/api/catalogo/puestos`  | Catalogo de puestos             |
| GET    | `/api/reservas`          | Mis reservas                    |
| POST   | `/api/reservas`          | Solicitar una cancha            |
| POST   | `/api/reservas/lote`     | Solicitar varios horarios       |
| DELETE | `/api/reservas/{id}`     | Cancelar una solicitud (solo si no fue pagada) |
| GET    | `/api/reservas/disponibilidad/{idCancha}?fecha=` | Horarios con estado (Disponible / Pendiente / Reservado) |
| GET    | `/api/reservas/grupo/{idGrupo}` | Bloques de una solicitud   |
| PATCH  | `/api/reservas/grupo/{idGrupo}/estado` | Aceptar (con metodo de pago) o rechazar (duenio) |
| POST   | `/api/reservas/grupo/{idGrupo}/pagar` | Registrar el pago y emitir boleta |
| POST   | `/api/reservas/grupo/{idGrupo}/solicitud` | Solicitar postergacion o anulacion (2 h antes) |
| GET    | `/api/reservas/solicitudes` | Cambios recibidos por el encargado |
| GET    | `/api/reservas/solicitudes/mias` | Cambios solicitados por el jugador |
| PATCH  | `/api/reservas/solicitudes/{id}/estado` | Aceptar/rechazar cambio (duenio) |
| GET    | `/api/reservas/boletas`  | Mis boletas                     |
| GET    | `/api/reservas/boletas/todas` | Boletas de las canchas (encargado) |
| GET    | `/api/reservas/boletas/{idGrupo}` | Boleta de una solicitud    |
| GET    | `/api/reservas/publicas` | Reservas abiertas para unirse   |
| POST   | `/api/reservas/{id}/unirse` | Unirse a una reserva publica |
| DELETE | `/api/reservas/{id}/unirse` | Salir de una reserva publica |
| GET    | `/api/reservas/{id}/jugadores` | Interesados con perfil y telefono |
| GET    | `/api/reservas/todas`    | Reservas de las canchas del encargado |
| GET    | `/api/reservas/frecuencia` | Ranking de canchas (solo administrador) |
| PATCH  | `/api/reservas/{id}/estado` | Aceptar/rechazar un bloque (compatibilidad) |
| GET    | `/api/jugadores/perfiles` | Clasificacion con habilidad y estrellas |
| GET    | `/api/jugadores/{id}/recomendaciones` | Recomendaciones del jugador |
| POST   | `/api/jugadores/{id}/recomendaciones` | Recomendar con estrellas (con sesion) |
| GET    | `/api/jugadores/gestion/lista` | Jugadores con rol y estado (admin) |
| PATCH  | `/api/jugadores/gestion/{id}` | Cambiar rol o estado (admin) |
| PATCH  | `/api/jugadores/gestion/{id}/clave` | Restablecer contrasena (admin) |
| PATCH  | `/api/partidos/{id}/estado` | Cambiar estado del partido (admin) |
| GET    | `/api/actividad`         | Panel personal del jugador      |

Ejemplo de login:

```json
POST /api/auth/login
{ "correo": "luis.mamani@mail.com", "clave": "123456" }
```

El campo `correo` tambien acepta el celular registrado, por ejemplo
`{ "correo": "951000001", "clave": "123456" }`.

## Recomendaciones entre jugadores

En la seccion **Jugadores** cada perfil muestra su calificacion promedio en
estrellas y cuantas recomendaciones tiene. Un jugador con sesion puede pulsar
**Recomendar** en el perfil de otro jugador, elegir de 1 a 5 estrellas y dejar
un comentario. Cada jugador puede tener una sola recomendacion por autor: si
vuelve a opinar, se actualiza la anterior.

La tabla `recomendacion_jugador` se crea con `recomendaciones.sql`.

## Busqueda de personas y amistades

Con la sesion iniciada aparece un buscador de personas en la **parte superior**
de la pagina. La busqueda acepta nombres, apellidos, nombre completo o correo,
y muestra personas activas distintas al usuario actual.

El boton **Perfil** del encabezado abre tres opciones:

- **Mi perfil**: datos, habilidad, puntos, deportes, puesto y recomendaciones.
- **Amigos**: lista de amistades aceptadas, con opcion de quitar.
- **Solicitudes**: solicitudes recibidas (aceptar o rechazar) y enviadas
  (pendientes de respuesta).

Para agregar a alguien se pulsa **Agregar amigo** en el resultado de busqueda.
Si la otra persona ya habia enviado una solicitud, se acepta automaticamente.
La tabla `amistad` se crea con `amistades.sql` y guarda una fila por vinculo
con estado `Pendiente`, `Aceptada` o `Rechazada`.

El **administrador** no ve el buscador de personas ni las pestanas **Amigos** y
**Solicitudes**. En su lugar, su **Perfil** muestra la lista de **encargados por
cancha**, con el nombre y el contacto de la persona que administra cada cancha.
Ese encargado de cancha es distinto del organizador de un partido.

## Reservas por bloques y boleta

En **Reservar**, el jugador elige una cancha y una fecha. La grilla muestra
cada hora con su estado y color:

- **Disponible**: se puede seleccionar.
- **Pendiente**: otro jugador ya solicitó ese bloque.
- **Reservado**: el bloque ya fue pagado y confirmado.

El jugador puede seleccionar **uno o varios horarios, incluso no seguidos**
(por ejemplo 10:00–11:00 y 13:00–14:00). El resumen muestra las horas elegidas
y el total estimado; el botón **Solicitar Reserva** envía todos los bloques en
una sola solicitud.

Todos los bloques de una solicitud comparten un `id_grupo`. El encargado ve la
solicitud agrupada y, al pulsarla, **Aceptar** le pide el **método de pago**
que verá el jugador. La solicitud queda en estado `Aceptada` y el jugador ve un
aviso con el método de pago y el botón **Realizar Pago**.

Al pagar, todos los bloques pasan a `Pagada` y se emite una **boleta** con
número correlativo `B-000001`, horas, subtotal, **IGV (18%)** y total. El
precio de la cancha ya incluye IGV, por lo que:

- `subtotal = total / 1.18`
- `igv = total - subtotal`

La boleta se guarda en la tabla `boleta` (una por `id_grupo`) y se muestra en
un recuadro flotante con estilo de comprobante. Pueden verla el jugador y el
encargado de la cancha.

Una reserva **pagada no se puede cancelar directamente**. El jugador solo
puede enviar una **solicitud de postergacion o anulacion** desde el boton
correspondiente, disponible unicamente cuando faltan **al menos 2 horas**
para el inicio del bloque mas proximo. La solicitud queda en la tabla
`solicitud_reserva` y el encargado de la cancha la acepta o rechaza. Si se
acepta una anulacion, los bloques pasan a `Cancelada`.

Si la base ya existia, ejecuta una vez `pagos_boletas.sql` para agregar
`reserva.id_grupo`, `reserva.metodo_pago`, el estado `Aceptada` y la tabla
`boleta`. Para roles y solicitudes de cambio ejecuta `roles_encargado_admin.sql`.

## Panel integrado por rol

El panel ya no es una pagina aparte: se abre en la misma vista, dentro de la
seccion **Mi cancha** (encargado) o **Administracion** (administrador).

**Jugador** (`JUGADOR`) ve en **Reservar**:

- Datos de sus reservas agrupadas por solicitud, con fecha, horario, cancha,
  estado y botones **Realizar Pago** o **Ver boleta**.
- Avisos de solicitudes **Aceptadas** con el metodo de pago indicado por el
  encargado.
- Boleta flotante con IGV y total.
- **Mis solicitudes de cambio** con el estado de cada postergacion o
  anulacion y la respuesta del encargado.
- **Mi perfil**, **Amigos** y **Solicitudes** en la seccion **Perfil**.

**Encargado** (`ENCARGADO`) ve en **Mi cancha**:

- Resumen de sus canchas, solicitudes pendientes, reservas pagadas, cambios
  por revisar y boletas emitidas.
- **Mis canchas**: edicion de datos y seleccion de los deportes admitidos
  (**Futbol** y/o **Voley**), ademas del horario de atencion.
- **Reservas**: aceptar (eligiendo metodo de pago) o rechazar solicitudes
  agrupadas, solo de sus propias canchas.
- **Cambios**: aceptar o rechazar postergaciones y anulaciones.
- **Boletas**: comprobantes emitidos en sus canchas.
- No puede ver la lista de usuarios, cambiar roles, restablecer contrasenas
  ni consultar la frecuencia global.

**Administrador** (`ADMINISTRADOR`) ve en **Administracion**:

- Resumen con canchas, usuarios, reservas registradas, solicitudes de cambio
  y partidos abiertos.
- **Frecuencia**: ranking de todas las canchas por reservas y solicitudes de
  cambio, con barras comparativas.
- **Usuarios**: cambiar entre `JUGADOR` y `ENCARGADO`, bloquear/desbloquear
  cuentas y restablecer contrasenas.
- **Partidos**: marcarlos como jugados, cancelarlos o reabrirlos.
- No puede solicitar reservas, aceptar reservas ni administrar reservas.

El historial de accesos se guarda en la tabla `acceso_jugador`. Si la tabla
no existe, ejecuta una vez el archivo `actividad.sql`.
