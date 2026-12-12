# Reservas de clases de artes marciales

## Descripción

Aplicación web en desarrollo para gestionar las reservas de clases de un gimnasio de artes marciales y deportes de combate.

Los usuarios podrán consultar las clases en un calendario semanal y reservar plazas después de autenticarse. El calendario permitirá consultar las semanas hasta el último día del mes actual.

Antes de guardar una reserva, la aplicación pedirá confirmación al usuario. Después mostrará si la reserva se ha realizado correctamente.

El gimnasio será responsable de dar de alta a los usuarios.

## Disciplinas

- Boxeo.
- Muay Thai.
- BJJ gi.
- BJJ no gi.
- MMA.

## Reglas de reserva previstas

- Cada clase tendrá una capacidad máxima de 30 usuarios.
- Todas las clases tendrán una duración de 90 minutos.
- Será necesario autenticarse para realizar una reserva.
- Podrá haber clases de distintas disciplinas al mismo tiempo.
- Un usuario podrá reservar varias clases el mismo día, siempre que sus horarios no se solapen.
- Una clase podrá empezar justo cuando termine otra que el usuario tenga reservada.
- Un usuario no podrá tener dos reservas para la misma clase.
- No se admitirán reservas cuando las 30 plazas estén ocupadas.
- El usuario podrá cancelar una reserva antes del inicio de la clase.
- Desde el instante de inicio, no se permitirá cancelar.
- Una cancelación liberará la plaza para otro usuario.

## Tecnologías

### Implementadas

- Java y Spring Boot para el servidor.
- Spring Data JPA e Hibernate para el acceso a los datos.
- PostgreSQL para almacenar disciplinas, sesiones, usuarios y reservas.
- Flyway para gestionar las migraciones de la base de datos.
- Spring Security para la autenticación, los permisos y la protección CSRF.
- BCrypt para generar y comprobar hashes de contraseñas.
- Jakarta Validation para validar las solicitudes de alta.
- H2 en memoria para las pruebas de integración.
- JUnit Jupiter, MockMvc y Spring Security Test para las pruebas automatizadas.
- Maven Wrapper para compilar, ejecutar pruebas y arrancar la aplicación.
- Git y GitHub para gestionar y publicar el historial del proyecto.

### Previstas

- React y TypeScript para la interfaz.

## Estado del proyecto

El servidor dispone de las siguientes rutas:

| Método | Ruta | Función | Acceso |
|---|---|---|---|
| GET | `/api/saludo` | Comprobación inicial del servidor. | Público. |
| GET | `/api/disciplinas` | Consulta de todas las disciplinas. | Público. |
| GET | `/api/disciplinas/{id}` | Consulta de una disciplina por identificador. | Público. |
| GET | `/api/clases` | Consulta de sesiones, con filtro opcional por fechas. | Público. |
| GET | `/api/auth/me` | Consulta de la identidad y los permisos de la petición. | Usuario autenticado o administrador. |
| GET | `/api/csrf` | Obtención del token CSRF. | Usuario autenticado o administrador. |
| POST | `/api/usuarios` | Alta de usuarios. | Administrador y token CSRF válido. |

Las disciplinas, las sesiones, los usuarios y las reservas se representan mediante entidades JPA. Flyway crea sus tablas en PostgreSQL.

Los controladores atienden las peticiones HTTP y delegan las operaciones en servicios. Los servicios reciben sus dependencias mediante inyección por constructor y utilizan repositorios para acceder a los datos.

Cada sesión contiene el identificador de su disciplina. Una clave foránea impide asociar una sesión a una disciplina inexistente.

El modelo de clases programadas establece una capacidad de 30 plazas y calcula la hora de finalización sumando 90 minutos al inicio. Estos valores no requieren columnas adicionales en la tabla.

Las sesiones se consultan ordenadas por fecha, hora de inicio e identificador. El filtro por fechas se ejecuta en la base de datos e incluye ambos extremos del intervalo.

El alta de usuarios valida los datos, normaliza el nombre y el correo, comprueba si el correo está registrado y genera el hash de la contraseña antes de guardar el usuario. La respuesta utiliza un DTO que no contiene contraseña ni hash.

La autenticación utiliza HTTP Basic y admite dos tipos de cuenta:

- Una cuenta administradora configurada en memoria mediante variables de entorno, con rol `ADMIN`.
- Usuarios del gimnasio almacenados en PostgreSQL, identificados por su correo y con rol `USER`.

Spring Security comprueba las contraseñas mediante BCrypt. Las cuentas de usuarios con `activo = false` se rechazan durante la autenticación.

El modelo de reservas relaciona un usuario con una sesión y registra su estado y el instante de creación. La base de datos impide duplicar la combinación de usuario y sesión y exige que ambos existan.

`ReservaRepository` permite guardar reservas, buscarlas por usuario y sesión y contarlas por sesión y estado. Estas operaciones se han comprobado mediante pruebas de integración con H2.

Existen 31 pruebas automatizadas. También se han comprobado manualmente las consultas, el alta protegida y la autenticación de un usuario con PostgreSQL, además de la creación de la tabla de reservas mediante Flyway.

La creación y cancelación de reservas mediante la API, el control de plazas y solapamientos, la interfaz y el calendario semanal están pendientes de implementación.

## Organización del código

El código se agrupa por funcionalidad dentro de `com.borja.reservas`:

| Paquete | Contenido |
|---|---|
| `disciplina` | Entidad, controlador, servicio y repositorio de disciplinas. |
| `claseprogramada` | Entidad, controlador, servicio y repositorio de sesiones. |
| `usuario` | Entidad, repositorio, servicios de alta y autenticación, controlador, DTO y tratamiento de errores del alta. |
| `reserva` | Entidad `Reserva`, enum `EstadoReserva` y repositorio de reservas. |
| `seguridad` | Controladores de identidad y CSRF, y DTO de identidad autenticada. |
| `config` | Configuración de BCrypt, reglas de seguridad y búsqueda de cuentas para la autenticación. |

`BackendApplication` y `SaludoController` permanecen en el paquete principal.

Las pruebas siguen la misma organización por funcionalidad dentro de `backend/src/test/java`. `BackendApplicationTests` permanece en el paquete principal.

## Requisitos de desarrollo

- JDK que permita compilar para Java 21. El entorno comprobado utiliza JDK 24.
- PostgreSQL disponible para ejecutar la aplicación con el perfil `local`. El entorno comprobado utiliza PostgreSQL 18.7.
- Conexión a Internet durante la primera ejecución para descargar Maven y las dependencias.
- Puerto 8080 disponible para el servidor.
- Puerto 5432 disponible para PostgreSQL, según la configuración local incluida.

El repositorio incluye Maven Wrapper, por lo que no es necesario instalar Maven por separado.

Las pruebas utilizan H2 y credenciales ficticias del perfil `test`. No necesitan PostgreSQL ni las credenciales locales.

## Preparación de PostgreSQL

La configuración local utiliza:

| Elemento | Valor |
|---|---|
| Servidor | `localhost` |
| Puerto | `5432` |
| Base de datos | `reservas_artes_marciales` |
| Usuario de conexión | `reservas_app` |
| Esquema | `reservas` |

`reservas_app` es el usuario de PostgreSQL con el que se conecta el servidor. Los usuarios del gimnasio se almacenan como filas de `reservas.usuario`.

Estos pasos se realizan una sola vez en una instalación nueva.

### Crear el usuario de conexión

En pgAdmin, conectado como administrador:

1. Abrir **Login/Group Roles → Create → Login/Group Role**.
2. En **General**, introducir `reservas_app` como nombre.
3. En **Definition**, establecer una contraseña y guardarla.
4. En **Privileges**, activar **Can login?**.
5. Mantener desactivados los permisos de superusuario, creación de roles, creación de bases de datos, replicación y omisión de RLS.
6. Guardar el usuario.

### Crear la base de datos y el esquema

Desde el Query Tool de la base de datos `postgres`, ejecutar como administrador:

```sql
CREATE DATABASE reservas_artes_marciales;
```

Después, abrir un nuevo Query Tool sobre `reservas_artes_marciales` y ejecutar:

```sql
GRANT CONNECT ON DATABASE reservas_artes_marciales TO reservas_app;

CREATE SCHEMA reservas AUTHORIZATION reservas_app;
```

El usuario `reservas_app` será propietario del esquema y podrá crear los objetos necesarios para las migraciones.

Flyway crea las tablas y los datos iniciales al arrancar la aplicación.

## Configuración por perfiles

`application.properties` contiene la configuración común. Los archivos de cada perfil añaden la configuración del entorno correspondiente.

### Perfil local

El archivo `backend/src/main/resources/application-local.properties` contiene:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/reservas_artes_marciales
spring.datasource.username=reservas_app
spring.datasource.password=${DB_PASSWORD}

spring.jpa.properties.hibernate.default_schema=reservas
spring.jpa.hibernate.ddl-auto=none
spring.jpa.open-in-view=false

spring.flyway.default-schema=reservas
spring.flyway.schemas=reservas
spring.flyway.create-schemas=false

app.admin.username=${APP_ADMIN_USERNAME}
app.admin.password=${APP_ADMIN_PASSWORD}
```

Variables necesarias:

| Variable | Finalidad |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Debe valer `local` para utilizar esta configuración. |
| `DB_PASSWORD` | Contraseña de conexión de `reservas_app`. |
| `APP_ADMIN_USERNAME` | Nombre elegido para el administrador de la aplicación. |
| `APP_ADMIN_PASSWORD` | Contraseña elegida para esa cuenta administradora. |

Las credenciales del administrador de la aplicación son independientes de las de PostgreSQL.

Hibernate no crea ni modifica las tablas. Flyway aplica las migraciones pendientes sobre el esquema `reservas`, que debe existir antes del arranque.

### Perfil de pruebas

El archivo `backend/src/test/resources/application-test.properties` contiene:

```properties
spring.datasource.url=jdbc:h2:mem:reservas_test;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE
spring.datasource.username=sa
spring.datasource.password=

spring.flyway.default-schema=reservas
spring.flyway.schemas=reservas
spring.flyway.create-schemas=true

spring.jpa.properties.hibernate.default_schema=reservas
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false

app.admin.username=admin-test
app.admin.password=ClaveFicticiaSoloParaTests123!
```

Las pruebas que cargan Spring activan este perfil mediante `@ActiveProfiles("test")`.

Flyway crea el esquema y aplica las migraciones en H2. Después, Hibernate valida que las tablas sean compatibles con las entidades.

La base de datos es temporal y desaparece al finalizar el proceso de pruebas. Las credenciales de este perfil son ficticias y se utilizan exclusivamente para las pruebas.

## Migraciones de la base de datos

Las migraciones se encuentran en `backend/src/main/resources/db/migration`.

| Archivo | Función |
|---|---|
| `V1__crear_tabla_disciplinas.sql` | Crea `reservas.disciplina`. |
| `V2__insertar_disciplinas.sql` | Inserta las cinco disciplinas iniciales. |
| `V3__crear_tabla_clases_programadas.sql` | Crea `reservas.clase_programada` y su clave foránea hacia disciplinas. |
| `V4__insertar_clases_programadas.sql` | Establece el siguiente identificador en `101` e inserta tres sesiones de ejemplo. |
| `V5__crear_tabla_usuarios.sql` | Crea `reservas.usuario`, sin insertar usuarios iniciales. |
| `V6__crear_tabla_reservas.sql` | Crea `reservas.reserva`, sus claves foráneas y las restricciones de unicidad y estado. |

### Tabla de disciplinas

- `id`: clave primaria de tipo `BIGINT`, generada mediante una columna de identidad.
- `nombre`: texto obligatorio, único y con una longitud máxima de 100 caracteres.

### Tabla de clases programadas

- `id`: clave primaria de tipo `BIGINT`, generada mediante una columna de identidad.
- `disciplina_id`: identificador obligatorio de una disciplina existente.
- `fecha`: fecha obligatoria de la sesión.
- `hora_inicio`: hora obligatoria de inicio.

La restricción `fk_clase_programada_disciplina` relaciona `disciplina_id` con `reservas.disciplina.id`.

### Tabla de usuarios

- `id`: clave primaria de tipo `BIGINT`, generada mediante una columna de identidad.
- `nombre`: texto obligatorio, con una longitud máxima de 100 caracteres.
- `email`: texto obligatorio, único y con una longitud máxima de 254 caracteres.
- `password_hash`: campo obligatorio de hasta 255 caracteres para el hash de la contraseña.
- `activo`: indicador obligatorio, con valor predeterminado `true`.

### Tabla de reservas

- `id`: clave primaria de tipo `BIGINT`, generada mediante una columna de identidad.
- `usuario_id`: identificador obligatorio de un usuario existente.
- `clase_programada_id`: identificador obligatorio de una sesión existente.
- `estado`: texto obligatorio de hasta 10 caracteres, con valor predeterminado `ACTIVA`.
- `creada_en`: instante obligatorio de creación, almacenado como `TIMESTAMP WITH TIME ZONE`, con valor predeterminado `CURRENT_TIMESTAMP`.

La tabla contiene estas restricciones:

| Restricción | Función |
|---|---|
| `fk_reserva_usuario` | Relaciona `usuario_id` con `reservas.usuario.id`. |
| `fk_reserva_clase_programada` | Relaciona `clase_programada_id` con `reservas.clase_programada.id`. |
| `uq_reserva_usuario_clase` | Impide guardar más de una fila para la misma combinación de usuario y sesión. |
| `ck_reserva_estado` | Solo admite los estados `ACTIVA` y `CANCELADA`. |

La unicidad de usuario y sesión se aplica con independencia del estado. El diseño mantiene una sola fila por combinación; la futura cancelación o reactivación deberá actualizar esa fila.

V6 no inserta reservas iniciales.

### Datos iniciales e historial

Los datos iniciales incluyen cinco disciplinas y tres sesiones ficticias del 23 de noviembre de 2026. Las sesiones reciben los identificadores `101`, `102` y `103`.

Flyway registra las migraciones aplicadas en `reservas.flyway_schema_history`. En los siguientes arranques comprueba el historial y aplica las migraciones pendientes.

Las migraciones ya aplicadas deben conservarse. Los cambios posteriores se añaden mediante nuevos archivos de migración.

## Ejecución local en Windows

Antes de arrancar la aplicación, PostgreSQL debe estar en ejecución y la base de datos debe estar preparada.

Desde la raíz del repositorio, abrir PowerShell y ejecutar:

```powershell
cd backend

$env:SPRING_PROFILES_ACTIVE = "local"

$credencialesDb = Get-Credential -UserName "reservas_app" -Message "Introduce la contraseña de PostgreSQL"
$env:DB_PASSWORD = $credencialesDb.GetNetworkCredential().Password
Remove-Variable credencialesDb

$credencialesAdmin = Get-Credential -Message "Introduce las credenciales elegidas para el administrador de la aplicación"
$env:APP_ADMIN_USERNAME = $credencialesAdmin.UserName
$env:APP_ADMIN_PASSWORD = $credencialesAdmin.GetNetworkCredential().Password
Remove-Variable credencialesAdmin

.\mvnw.cmd spring-boot:run
```

La cuenta administradora se crea en memoria al arrancar. No es necesario crearla en pgAdmin.

Las variables definidas con `$env:` estarán disponibles para la aplicación que se arranque desde esa terminal.

Cuando aparezca `Started BackendApplication`, abrir:

[Comprobar el servidor](http://localhost:8080/api/saludo)

La respuesta esperada es:

```text
Servidor de reservas de clases de artes marciales en funcionamiento
```

La raíz `/` no dispone de un endpoint propio. Las peticiones que no coinciden con las reglas de acceso configuradas se bloquean.

Para detener el servidor, pulsar **Ctrl + C**. Si Windows solicita confirmar la finalización del trabajo por lotes, aceptar.

Después pueden retirarse las variables de esa terminal:

```powershell
Remove-Item Env:DB_PASSWORD
Remove-Item Env:APP_ADMIN_USERNAME
Remove-Item Env:APP_ADMIN_PASSWORD
Remove-Item Env:SPRING_PROFILES_ACTIVE
```

## Seguridad y autenticación

### Búsqueda de cuentas

`AdminConfig` registra un único `UserDetailsService` que resuelve las cuentas de esta forma:

1. Comprueba si el identificador corresponde a la cuenta administradora en memoria.
2. Si no corresponde, delega la búsqueda por correo en `UsuarioAutenticacionService`.

La cuenta administradora:

- Obtiene sus credenciales de la configuración del perfil activo.
- Tiene el rol `ADMIN`.
- Se crea de nuevo al arrancar la aplicación.
- No se almacena como fila de `reservas.usuario`.

Para los usuarios del gimnasio, `UsuarioAutenticacionService` normaliza el correo, consulta `UsuarioRepository` y construye un `UserDetails` con el hash guardado, el rol `USER` y el estado de la cuenta.

Spring Security comprueba la contraseña mediante el `PasswordEncoder` BCrypt definido en `PasswordConfig`. Un usuario inactivo se rechaza durante la autenticación.

### Acceso a las rutas

`SecurityConfig` establece estas reglas:

- Las consultas de saludo, disciplinas y sesiones son públicas.
- `/api/auth/me` y `/api/csrf` requieren autenticación.
- El alta de usuarios requiere el rol `ADMIN`.
- Las demás peticiones se bloquean.
- El procesamiento interno de errores se permite mediante `DispatcherType.ERROR`.

La autenticación utiliza HTTP Basic. Los ejemplos HTTP de este documento están destinados al desarrollo en `localhost`; un despliegue deberá utilizar HTTPS.

La protección CSRF permanece activa. Las peticiones de alta necesitan un token válido y la cookie de la sesión con la que se obtuvo.

### Consultar la identidad autenticada

La ruta:

```text
GET /api/auth/me
```

devuelve HTTP `200` con el identificador y las autoridades del usuario autenticado.

Ejemplo de un usuario del gimnasio:

```json
{
  "identificador": "alta.prueba@example.com",
  "permisos": [
    "ROLE_USER",
    "FACTOR_PASSWORD"
  ]
}
```

`ROLE_USER` identifica el rol del usuario. `FACTOR_PASSWORD` indica que se ha autenticado mediante contraseña y lo incorpora Spring Security.

La respuesta del administrador incluye `ROLE_ADMIN`. La lista de autoridades no debe interpretarse por su posición.

El DTO `UsuarioAutenticadoResponse` no incluye contraseña ni hash.

Una petición sin credenciales a esta ruta devuelve HTTP `401 Unauthorized`. Las credenciales incorrectas también se rechazan.

Esta ruta consulta la identidad de la petición. La interfaz de inicio de sesión sigue pendiente.

### Comprobación manual de la autenticación

Es necesario disponer de un usuario activo creado previamente mediante el alta.

En otra ventana de PowerShell:

```powershell
$credencialesUsuario = Get-Credential -Message "Introduce el correo y la contraseña de un usuario del gimnasio"

$autorizacionUsuario = [Convert]::ToBase64String(
    [Text.Encoding]::UTF8.GetBytes(
        $credencialesUsuario.UserName + ":" +
        $credencialesUsuario.GetNetworkCredential().Password
    )
)

$cabecerasUsuario = @{
    Authorization = "Basic $autorizacionUsuario"
}

$identidad = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/me" -Method Get -Headers $cabecerasUsuario

$identidad | ConvertTo-Json
```

El resultado debe mostrar el correo del usuario y `ROLE_USER` entre sus autoridades.

Para obtener su token CSRF y conservar la sesión:

```powershell
$csrfUsuario = Invoke-RestMethod -Uri "http://localhost:8080/api/csrf" -Method Get -Headers $cabecerasUsuario -SessionVariable sesionUsuario

$csrfUsuario.headerName
[string]::IsNullOrWhiteSpace($csrfUsuario.token)
```

El resultado esperado es:

```text
X-CSRF-TOKEN
False
```

El usuario puede obtener su token, pero sigue sin tener permiso para dar de alta a otras personas. Un intento de alta con sus credenciales y un token válido devuelve HTTP `403 Forbidden`.

## Consulta de disciplinas

### Listar todas las disciplinas

Con el servidor en ejecución, realizar una petición GET a:

[Consultar disciplinas](http://localhost:8080/api/disciplinas)

La respuesta esperada con los datos iniciales devuelve HTTP `200 OK`, con tipo de contenido `application/json`:

```json
[
  {"id": 1, "nombre": "Boxeo"},
  {"id": 2, "nombre": "Muay Thai"},
  {"id": 3, "nombre": "BJJ gi"},
  {"id": 4, "nombre": "BJJ no gi"},
  {"id": 5, "nombre": "MMA"}
]
```

Cada elemento contiene un identificador numérico `id` y un `nombre`.

La consulta utiliza `DisciplinaRepository` y devuelve los datos ordenados por `id`. Los identificadores iniciales se generan al ejecutar la migración de inserción sobre la tabla vacía.

### Consultar una disciplina por identificador

Realizar una petición GET a `/api/disciplinas/{id}`.

[Consultar Boxeo](http://localhost:8080/api/disciplinas/1)

La respuesta esperada devuelve HTTP `200 OK`:

```json
{
  "id": 1,
  "nombre": "Boxeo"
}
```

Si el identificador numérico no corresponde a ninguna disciplina, como en `/api/disciplinas/999`, devuelve HTTP `404 Not Found`, sin cuerpo.

### Comprobación manual

En PowerShell:

```powershell
$respuesta = Invoke-WebRequest -Uri "http://localhost:8080/api/disciplinas" -UseBasicParsing
$respuesta.StatusCode
$respuesta.Headers["Content-Type"]
$respuesta.Content
```

Resultados esperados:

- HTTP `200`.
- Tipo de contenido `application/json`.
- Array de cinco disciplinas ordenadas por identificador.

| Petición | Resultado esperado |
|---|---|
| `GET /api/disciplinas/1` | HTTP `200`, con Boxeo. |
| `GET /api/disciplinas/5` | HTTP `200`, con MMA. |
| `GET /api/disciplinas/999` | HTTP `404`, sin cuerpo. |

En el Query Tool de pgAdmin, conectado a `reservas_artes_marciales`:

```sql
SELECT id, nombre
FROM reservas.disciplina
ORDER BY id;
```

## Consulta de clases programadas

### Listar todas las sesiones

[Consultar clases programadas](http://localhost:8080/api/clases)

La respuesta esperada con los datos iniciales devuelve HTTP `200 OK`, con tipo de contenido `application/json`:

```json
[
  {
    "id": 101,
    "disciplinaId": 1,
    "fecha": "2026-11-23",
    "horaInicio": "18:00:00",
    "capacidad": 30,
    "horaFin": "19:30:00"
  },
  {
    "id": 102,
    "disciplinaId": 2,
    "fecha": "2026-11-23",
    "horaInicio": "18:00:00",
    "capacidad": 30,
    "horaFin": "19:30:00"
  },
  {
    "id": 103,
    "disciplinaId": 3,
    "fecha": "2026-11-23",
    "horaInicio": "19:30:00",
    "capacidad": 30,
    "horaFin": "21:00:00"
  }
]
```

Cada objeto contiene:

- `id`: identificador de la sesión.
- `disciplinaId`: identificador de la disciplina.
- `fecha`: día de la sesión, en formato `AAAA-MM-DD`.
- `horaInicio`: hora de inicio.
- `capacidad`: aforo máximo de 30 plazas.
- `horaFin`: hora calculada sumando 90 minutos al inicio.

La consulta utiliza `ClaseProgramadaRepository`. Tanto el listado completo como el filtrado se ordenan por fecha, hora de inicio e identificador.

Las sesiones 101 y 102 comparten horario y corresponden a disciplinas distintas. La sesión 103 empieza cuando terminan las anteriores.

Los datos iniciales son ficticios y sus fechas están fijadas en V4. La API todavía no permite realizar reservas ni consultar plazas disponibles.

### Filtrar por fechas

`/api/clases` acepta los parámetros opcionales `desde` y `hasta`, con formato `AAAA-MM-DD`.

Si se utiliza el filtro, deben proporcionarse ambas fechas. Ambos extremos están incluidos y se permite que coincidan.

El servicio comprueba el intervalo y utiliza `findByFechaBetween` para consultar la base de datos.

[Consultar clases del 23 al 29 de noviembre](http://localhost:8080/api/clases?desde=2026-11-23&hasta=2026-11-29)

| Parámetros | Resultado esperado con los datos iniciales |
|---|---|
| Sin parámetros | HTTP `200`, con todas las sesiones. |
| `desde=2026-11-23&hasta=2026-11-23` | HTTP `200`, con las tres sesiones. |
| `desde=2026-11-24&hasta=2026-11-30` | HTTP `200`, con `[]`. |
| Solo `desde` | HTTP `400`, sin cuerpo. |
| Solo `hasta` | HTTP `400`, sin cuerpo. |
| `desde` posterior a `hasta` | HTTP `400`, sin cuerpo. |

La restricción de navegación hasta el final del mes actual está pendiente.

### Comprobación en PostgreSQL

```sql
SELECT id, disciplina_id, fecha, hora_inicio
FROM reservas.clase_programada
ORDER BY fecha, hora_inicio, id;
```

Para incluir el nombre de la disciplina:

```sql
SELECT
    c.id,
    d.nombre AS disciplina,
    c.fecha,
    c.hora_inicio
FROM reservas.clase_programada c
JOIN reservas.disciplina d ON d.id = c.disciplina_id
ORDER BY c.fecha, c.hora_inicio, c.id;
```

## Alta de usuarios

### Modelo, servicio y DTO

`UsuarioRepository` extiende `JpaRepository<Usuario, Long>` e incluye:

| Método | Función |
|---|---|
| `findByEmail(String email)` | Busca un usuario y devuelve un `Optional<Usuario>`. |
| `existsByEmail(String email)` | Comprueba si un correo está registrado. |

`UsuarioService.crearUsuario` realiza el alta dentro de una transacción:

1. Comprueba los campos obligatorios y las longitudes.
2. Elimina espacios de los extremos del nombre y del correo.
3. Convierte el correo a minúsculas.
4. Comprueba si el correo normalizado está registrado.
5. Genera el hash BCrypt de la contraseña.
6. Guarda el usuario con estado activo.

La restricción `UNIQUE` de la tabla garantiza la unicidad del correo almacenado.

`CrearUsuarioRequest` representa los datos de entrada y utiliza anotaciones de validación. `UsuarioResponse` contiene únicamente `id`, `nombre`, `email` y `activo`.

La contraseña debe tener al menos 8 caracteres y no superar los 72 bytes en UTF-8. El servicio conserva su contenido exactamente como se recibe.

### Petición y respuesta

El alta se realiza mediante:

```text
POST /api/usuarios
Content-Type: application/json
```

Ejemplo de cuerpo con datos ficticios:

```json
{
  "nombre": "Usuario de prueba",
  "email": "alta.prueba@example.com",
  "password": "ClaveFicticia123!"
}
```

La petición requiere credenciales de administrador, token CSRF y la cookie de sesión correspondiente.

Si se crea correctamente, devuelve HTTP `201 Created`:

```json
{
  "id": 1,
  "nombre": "Usuario de prueba",
  "email": "alta.prueba@example.com",
  "activo": true
}
```

El identificador depende de los registros creados previamente. La respuesta no contiene contraseña ni hash.

El usuario creado puede autenticarse por correo y contraseña mientras esté activo.

### Errores del alta

`UsuarioExceptionHandler` trata las excepciones del controlador de usuarios.

| Situación | Respuesta |
|---|---|
| Correo ya detectado como registrado por el servicio | HTTP `409 Conflict`. |
| Datos inválidos según el DTO o el servicio | HTTP `400 Bad Request`. |
| Petición anónima con token CSRF válido | HTTP `401 Unauthorized`. |
| Usuario autenticado sin rol `ADMIN`, con token válido | HTTP `403 Forbidden`. |
| Token CSRF ausente o inválido | HTTP `403 Forbidden`. |

Ejemplo de correo duplicado:

```json
{
  "mensaje": "Ya existe un usuario con ese correo"
}
```

Ejemplo de validación del DTO:

```json
{
  "mensaje": "Revisa los campos obligatorios, el formato del correo y las longitudes"
}
```

### Comprobación manual en PowerShell

Con el servidor en ejecución, abrir otra ventana de PowerShell.

Introducir las credenciales del administrador:

```powershell
$credencialesAdmin = Get-Credential -Message "Introduce las credenciales del administrador de la aplicación"

$autorizacion = [Convert]::ToBase64String(
    [Text.Encoding]::UTF8.GetBytes(
        $credencialesAdmin.UserName + ":" +
        $credencialesAdmin.GetNetworkCredential().Password
    )
)

$cabecerasAdmin = @{
    Authorization = "Basic $autorizacion"
}
```

Obtener el token y guardar la sesión:

```powershell
$csrf = Invoke-RestMethod -Uri "http://localhost:8080/api/csrf" -Method Get -Headers $cabecerasAdmin -SessionVariable sesionAdmin
```

Preparar las cabeceras y los datos:

```powershell
$cabecerasAlta = @{
    Authorization = $cabecerasAdmin.Authorization
}

$cabecerasAlta[$csrf.headerName] = $csrf.token

$datosUsuario = @{
    nombre = "Usuario de prueba"
    email = "alta.prueba@example.com"
    password = "ClaveFicticia123!"
} | ConvertTo-Json
```

Enviar el alta:

```powershell
$respuestaAlta = Invoke-WebRequest -Uri "http://localhost:8080/api/usuarios" -Method Post -Headers $cabecerasAlta -WebSession $sesionAdmin -ContentType "application/json; charset=utf-8" -Body ([Text.Encoding]::UTF8.GetBytes($datosUsuario)) -UseBasicParsing

$respuestaAlta.StatusCode
$respuestaAlta.Content
```

El resultado esperado es HTTP `201` y los datos públicos del usuario. Esta petición inserta un usuario en PostgreSQL. Repetirla con el mismo correo devuelve HTTP `409`.

Todos estos comandos deben ejecutarse en la misma ventana. Si se cierra PowerShell o se reinicia la aplicación, se debe obtener de nuevo el token y la sesión.

Al probar la ausencia de CSRF, utilizar una sesión nueva y cabeceras que solo contengan la autorización. Una sesión reutilizada puede conservar cabeceras de peticiones anteriores.

### Comprobación en PostgreSQL

```sql
SELECT id, nombre, email, activo
FROM reservas.usuario
ORDER BY id;
```

V5 no inserta usuarios iniciales. Los usuarios aparecen al realizar altas desde la aplicación.

## Modelo de reservas

### Entidad y estados

`Reserva` representa una reserva asociada a un usuario y una sesión. Contiene:

| Atributo | Tipo Java | Finalidad |
|---|---|---|
| `id` | `Long` | Identificador generado por la base de datos. |
| `usuarioId` | `long` | Identificador del usuario. |
| `claseProgramadaId` | `long` | Identificador de la sesión. |
| `estado` | `EstadoReserva` | Estado de la reserva. |
| `creadaEn` | `Instant` | Instante de creación. |

El enum `EstadoReserva` define los valores `ACTIVA` y `CANCELADA`.

Una nueva instancia se crea con estado `ACTIVA`. Su constructor recibe el identificador del usuario, el identificador de la sesión y el instante de creación.

El estado se almacena como texto mediante `@Enumerated(EnumType.STRING)` y `@JdbcTypeCode(SqlTypes.VARCHAR)`, de acuerdo con la columna `VARCHAR(10)` de la migración.

`creadaEn` se mapea con `updatable = false` para excluirlo de las actualizaciones generadas por JPA.

### Repositorio

`ReservaRepository` extiende `JpaRepository<Reserva, Long>` e incluye:

| Método | Función |
|---|---|
| `findByUsuarioIdAndClaseProgramadaId(long usuarioId, long claseProgramadaId)` | Busca una reserva por usuario y sesión y devuelve un `Optional<Reserva>`. |
| `countByClaseProgramadaIdAndEstado(long claseProgramadaId, EstadoReserva estado)` | Cuenta las reservas de una sesión que tienen el estado indicado. |

El repositorio permite contar reservas activas, pero todavía no existe un servicio que utilice ese resultado para controlar el aforo.

### Alcance actual

La entidad, el repositorio y las restricciones de la tabla permiten almacenar reservas y evitar filas duplicadas para el mismo usuario y sesión.

Quedan pendientes:

- El servicio y los endpoints para crear, consultar y cancelar reservas.
- La asociación de cada operación con el usuario autenticado.
- El control del límite de 30 plazas.
- La detección de solapamientos entre las reservas activas del usuario.
- La comprobación de fechas y horarios para reservar y cancelar.
- La actualización del estado al cancelar o reactivar una reserva.
- El tratamiento de peticiones simultáneas para mantener el aforo y las reglas de reserva.

### Comprobación en PostgreSQL

```sql
SELECT id, usuario_id, clase_programada_id, estado, creada_en
FROM reservas.reserva
ORDER BY id;
```

Tras aplicar V6 en una instalación sin reservas, la consulta devuelve la estructura de la tabla y ninguna fila.

Las reservas creadas durante las pruebas se almacenan en H2 y no aparecen en PostgreSQL.

## Comprobación del historial de migraciones

Desde el Query Tool de `reservas_artes_marciales`:

```sql
SELECT version, description, success
FROM reservas.flyway_schema_history
ORDER BY installed_rank;
```

Las versiones `1`, `2`, `3`, `4`, `5` y `6` deben aparecer con `success = true`.

## Pruebas

Las pruebas se encuentran en `backend/src/test/java`. Su configuración está en `backend/src/test/resources/application-test.properties`.

Desde `backend`:

```powershell
.\mvnw.cmd test
```

Para ejecutar desde una compilación limpia:

```powershell
.\mvnw.cmd clean test
```

El proyecto utiliza `spring-boot-starter-security-test` para integrar las pruebas de seguridad con MockMvc en Spring Boot 4.

Actualmente se ejecutan 31 pruebas:

| Clase | Número | Comprobaciones |
|---|---:|---|
| `BackendApplicationTests` | 1 | Carga del contexto con el perfil `test`. |
| `DisciplinaServiceTests` | 2 | Búsqueda de MMA por identificador y resultado vacío para un identificador inexistente. |
| `ClaseProgramadaTests` | 2 | Duración de 90 minutos sin alterar el inicio y capacidad de 30 plazas. |
| `ClaseProgramadaServiceTests` | 3 | Intervalo inclusivo, intervalo sin sesiones e intervalo invertido. |
| `UsuarioRepositoryTests` | 3 | Persistencia, búsqueda por correo y comprobación de existencia. |
| `UsuarioServiceTests` | 4 | Normalización y hash BCrypt, correo duplicado, contraseña corta y contraseña superior a 72 bytes. |
| `UsuarioControllerTests` | 6 | Alta válida, ausencia de CSRF, rol insuficiente, correo inválido, correo duplicado y falta de autenticación. |
| `UsuarioAutenticacionTests` | 3 | Autenticación de un usuario activo, rechazo de contraseña incorrecta y rechazo de usuario inactivo. |
| `AutenticacionControllerTests` | 4 | Identidad del usuario mediante HTTP Basic, contraseña incorrecta, ausencia de credenciales y acceso del administrador. |
| `ReservaRepositoryTests` | 3 | Persistencia y recuperación por usuario y sesión, rechazo de duplicados y recuento por sesión y estado. |

Flyway aplica las seis migraciones sobre H2. Las pruebas de persistencia utilizan los repositorios JPA.

Las pruebas de usuarios y reservas crean sus propios datos y utilizan `@Transactional` para deshacer los cambios al terminar. Las contraseñas son ficticias.

`UsuarioControllerTests` utiliza MockMvc para comprobar estados HTTP y contenido JSON. `@WithMockUser` simula usuarios para las pruebas de permisos; no verifica sus contraseñas. Las peticiones que requieren un token válido utilizan `.with(csrf())`.

Las pruebas del servicio de alta verifican que el hash almacenado es diferente de la contraseña original, que acepta la contraseña correcta y que rechaza otra distinta.

`UsuarioAutenticacionTests` utiliza el `AuthenticationManager` real para comprobar credenciales y estado de cuenta.

`AutenticacionControllerTests` envía credenciales mediante `.with(httpBasic(...))`, sin simular el usuario con `@WithMockUser`, y comprueba la identidad devuelta por el endpoint.

`ReservaRepositoryTests` guarda una reserva, vacía el contexto de persistencia y vuelve a consultarla para comprobar sus datos. También verifica la restricción de unicidad y los recuentos por sesión y estado.

`ClaseProgramadaTests` comprueba el modelo directamente, sin arrancar Spring.

La última ejecución comprobada terminó con:

```text
Tests run: 31, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Las pruebas con H2 no comprueban todas las particularidades de PostgreSQL.

También se ha comprobado manualmente con PostgreSQL:

- Las consultas de disciplinas y sesiones.
- El filtrado de fechas y sus respuestas para intervalos vacíos o inválidos.
- La obtención del token CSRF como administrador.
- El alta de un usuario con HTTP `201`, sin contraseña ni hash en la respuesta.
- El correo duplicado con HTTP `409`.
- El correo inválido con HTTP `400`.
- La solicitud de token sin credenciales con HTTP `401`.
- El alta sin token CSRF con HTTP `403`.
- La autenticación de un usuario del gimnasio y la consulta de su identidad con `ROLE_USER`.
- La obtención de un token CSRF por ese usuario.
- El rechazo con HTTP `403` de su intento de dar de alta a otra persona, aun utilizando credenciales y token válidos.
- La aplicación de V6 y la existencia de la tabla de reservas vacía.

La prevención de filas duplicadas para el mismo usuario y sesión ya se comprueba mediante pruebas. Los límites de plazas, los solapamientos y las reglas de creación y cancelación siguen pendientes de implementación y pruebas.

## Importación y ejecución en IntelliJ IDEA

Abrir `backend` como proyecto Maven y esperar a que termine la importación.

En el entorno comprobado, la importación mediante Maven Wrapper produjo el error `No implementation for ArtifactHandlerManager was bound`. Se resolvió seleccionando:

**Settings → Build, Execution, Deployment → Build Tools → Maven → Maven home path → Bundled (Maven 3)**

Después, ejecutar **Reload All Maven Projects** desde el panel Maven. También debe recargarse Maven al modificar las dependencias de `pom.xml`.

Este ajuste afecta a la integración con IntelliJ. El wrapper del proyecto, configurado con Maven 3.10.1, se ha utilizado desde PowerShell para compilar, ejecutar pruebas y arrancar el servidor.

Para ejecutar desde IntelliJ:

1. Abrir **Run → Edit Configurations**.
2. Seleccionar `BackendApplication`.
3. Añadir estas variables en **Environment variables**:

| Nombre | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `local` |
| `DB_PASSWORD` | Contraseña de `reservas_app`. |
| `APP_ADMIN_USERNAME` | Nombre elegido para el administrador de la aplicación. |
| `APP_ADMIN_PASSWORD` | Contraseña elegida para esa cuenta. |

Guardar la configuración y ejecutar `BackendApplication`.

La consola debe indicar que el perfil `local` está activo. Los cambios de variables de entorno requieren reiniciar la aplicación.

Las credenciales reales deben mantenerse en el entorno local y fuera de los archivos publicados. Mantener desmarcada la opción **Store as project file** en la configuración de ejecución.

## Documentación

- [Reglas y ejemplos de reserva](docs/reglas-reserva.md).
- [Modelo de datos inicial](docs/modelo-datos.md).
