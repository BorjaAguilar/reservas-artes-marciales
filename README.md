# Reservas de clases de artes marciales

## Descripción

Aplicación web en desarrollo para gestionar las reservas de clases de un gimnasio de artes marciales y deportes de combate.

Los usuarios podrán iniciar sesión, consultar las clases en un calendario semanal y reservar plazas. El calendario permitirá consultar las semanas hasta el último día del mes actual.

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
- Será necesario iniciar sesión para realizar una reserva.
- Podrá haber clases de distintas disciplinas al mismo tiempo.
- Un usuario podrá reservar varias clases el mismo día, siempre que sus horarios no se solapen.
- Una clase podrá empezar justo cuando termine otra que el usuario tenga reservada.
- Un usuario no podrá reservar dos veces la misma clase.
- No se admitirán reservas cuando las 30 plazas estén ocupadas.
- El usuario podrá cancelar una reserva antes del inicio de la clase.
- Desde el instante de inicio, no se permitirá cancelar.
- Una cancelación liberará la plaza para otro usuario.

## Tecnologías

### Implementadas

- Java y Spring Boot para el servidor.
- Spring Data JPA e Hibernate para el acceso a los datos.
- PostgreSQL para almacenar disciplinas, sesiones y la estructura de usuarios.
- Flyway para gestionar las migraciones de la base de datos.
- H2 en memoria para las pruebas de integración.
- Maven Wrapper para compilar, ejecutar pruebas y arrancar la aplicación.
- JUnit Jupiter para las pruebas automatizadas.
- Git y GitHub para gestionar y publicar el historial del proyecto.

### Previstas

- React y TypeScript para la interfaz.

## Estado del proyecto

El servidor Spring Boot dispone de cuatro rutas:

| Método | Ruta | Función |
|---|---|---|
| GET | `/api/saludo` | Comprobación inicial del servidor. |
| GET | `/api/disciplinas` | Consulta de todas las disciplinas, ordenadas por identificador. |
| GET | `/api/disciplinas/{id}` | Consulta de una disciplina por su identificador. |
| GET | `/api/clases` | Consulta de clases programadas, con filtro opcional por fechas. |

Las disciplinas y las clases programadas se almacenan en las tablas `reservas.disciplina` y `reservas.clase_programada` de PostgreSQL.

Las clases `Disciplina` y `ClaseProgramada` están definidas como entidades JPA. Los repositorios `DisciplinaRepository` y `ClaseProgramadaRepository` proporcionan las operaciones de consulta.

Cada sesión contiene el identificador de su disciplina. Una clave foránea en la base de datos impide asociar una sesión a una disciplina inexistente.

Los controladores atienden las peticiones HTTP y delegan las consultas en servicios, que reciben mediante inyección por constructor. Los servicios utilizan los repositorios para acceder a la base de datos.

El modelo de clases programadas establece una capacidad de 30 plazas y calcula la hora de finalización sumando 90 minutos al inicio. Estos valores no requieren columnas adicionales en la tabla.

El listado de sesiones se ordena por fecha, hora de inicio e identificador, en orden ascendente.

El filtro de clases se realiza mediante una consulta al repositorio y admite un intervalo de fechas con ambos extremos incluidos. Se rechazan las peticiones con una sola fecha o con el intervalo invertido.

También están implementadas la tabla `reservas.usuario`, la entidad `Usuario` y el repositorio `UsuarioRepository`. Permiten guardar usuarios, buscarlos por correo y comprobar si un correo está registrado. Estas operaciones se han probado con H2; todavía no se exponen mediante endpoints.

Existen once pruebas automatizadas. La carga del contexto, las consultas de los servicios y las operaciones del repositorio de usuarios se comprueban con Spring Boot y H2. Las dos pruebas del modelo de clases programadas se ejecutan sin arrancar Spring.

Las consultas de disciplinas y clases programadas se han comprobado manualmente mediante los endpoints con PostgreSQL. La migración de usuarios también se ha aplicado y comprobado en PostgreSQL.

Las reservas, el alta de usuarios desde la aplicación, la autenticación y la interfaz están pendientes de implementación.

## Organización del código

El código se agrupa por funcionalidad dentro de `com.borja.reservas`:

| Paquete | Contenido |
|---|---|
| `disciplina` | Entidad, controlador, servicio y repositorio de disciplinas. |
| `claseprogramada` | Entidad, controlador, servicio y repositorio de sesiones. |
| `usuario` | Entidad y repositorio de usuarios. |

`BackendApplication` y `SaludoController` permanecen en el paquete principal.

Las pruebas siguen la misma organización por funcionalidad dentro de `backend/src/test/java`. `BackendApplicationTests` permanece en el paquete principal.

## Requisitos de desarrollo

- JDK que permita compilar para Java 21. El entorno comprobado utiliza JDK 24.
- PostgreSQL disponible para ejecutar la aplicación con el perfil `local`. El entorno comprobado utiliza PostgreSQL 18.7.
- Conexión a Internet durante la primera ejecución para descargar Maven y las dependencias.
- Puerto 8080 disponible para arrancar el servidor.
- Puerto 5432 disponible para PostgreSQL, según la configuración local incluida.

El repositorio incluye Maven Wrapper, por lo que no es necesario instalar Maven por separado.

Las pruebas automatizadas utilizan H2 en memoria y no requieren una instancia de PostgreSQL.

## Preparación de PostgreSQL

La configuración local utiliza:

| Elemento | Valor |
|---|---|
| Servidor | `localhost` |
| Puerto | `5432` |
| Base de datos | `reservas_artes_marciales` |
| Usuario de conexión de la aplicación | `reservas_app` |
| Esquema | `reservas` |

`reservas_app` es el usuario de PostgreSQL con el que se conecta el servidor. Los usuarios del gimnasio se almacenarán como filas de la tabla `reservas.usuario`.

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

Desde el Query Tool de la base de datos `postgres`, conectado como administrador, ejecutar:

```sql
CREATE DATABASE reservas_artes_marciales;
```

Después, abrir un nuevo Query Tool sobre `reservas_artes_marciales` y ejecutar:

```sql
GRANT CONNECT ON DATABASE reservas_artes_marciales TO reservas_app;

CREATE SCHEMA reservas AUTHORIZATION reservas_app;
```

El usuario `reservas_app` será propietario del esquema y podrá crear los objetos necesarios para las migraciones.

Las tablas y los datos iniciales se crean mediante Flyway al arrancar la aplicación.

## Configuración por perfiles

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
```

La contraseña se obtiene de la variable de entorno `DB_PASSWORD`.

Hibernate no crea ni modifica las tablas con esta configuración. Flyway aplica las migraciones pendientes sobre el esquema `reservas`, que debe existir antes del arranque.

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
```

Las pruebas que cargan Spring activan este perfil mediante `@ActiveProfiles("test")`.

Flyway crea el esquema y aplica las migraciones en H2. Después, Hibernate valida que las tablas sean compatibles con las entidades.

Esta base de datos es temporal y sus datos desaparecen al finalizar el proceso de pruebas.

## Migraciones de la base de datos

Las migraciones se encuentran en `backend/src/main/resources/db/migration`.

| Archivo | Función |
|---|---|
| `V1__crear_tabla_disciplinas.sql` | Crea la tabla `reservas.disciplina`. |
| `V2__insertar_disciplinas.sql` | Inserta las cinco disciplinas iniciales. |
| `V3__crear_tabla_clases_programadas.sql` | Crea la tabla `reservas.clase_programada` y su clave foránea hacia disciplinas. |
| `V4__insertar_clases_programadas.sql` | Establece el siguiente identificador en `101` e inserta las tres sesiones de ejemplo. |
| `V5__crear_tabla_usuarios.sql` | Crea la tabla `reservas.usuario`, sin insertar usuarios iniciales. |

La tabla de disciplinas dispone de:

- `id`: clave primaria de tipo `BIGINT`, generada mediante una columna de identidad.
- `nombre`: texto obligatorio, único y con una longitud máxima de 100 caracteres.

La tabla de clases programadas dispone de:

- `id`: clave primaria de tipo `BIGINT`, generada mediante una columna de identidad.
- `disciplina_id`: identificador obligatorio de una disciplina existente.
- `fecha`: fecha obligatoria de la sesión.
- `hora_inicio`: hora obligatoria de inicio.

La restricción `fk_clase_programada_disciplina` relaciona `disciplina_id` con `reservas.disciplina.id`.

La tabla de usuarios dispone de:

- `id`: clave primaria de tipo `BIGINT`, generada mediante una columna de identidad.
- `nombre`: texto obligatorio, con una longitud máxima de 100 caracteres.
- `email`: texto obligatorio, único y con una longitud máxima de 254 caracteres.
- `password_hash`: campo obligatorio de hasta 255 caracteres destinado al hash de la contraseña.
- `activo`: indicador obligatorio, con valor predeterminado `true`.

Los datos iniciales incluyen cinco disciplinas y tres sesiones ficticias del 23 de noviembre de 2026. Las sesiones reciben los identificadores `101`, `102` y `103`.

Flyway registra las migraciones aplicadas en `reservas.flyway_schema_history`. En los siguientes arranques comprueba el historial y aplica las migraciones pendientes.

Las migraciones ya aplicadas deben conservarse. Los cambios posteriores en la estructura o los datos se añaden mediante nuevos archivos de migración.

## Ejecución local en Windows

Antes de arrancar la aplicación, PostgreSQL debe estar en ejecución y la base de datos debe estar preparada.

Desde la raíz del repositorio, abrir PowerShell y ejecutar:

```powershell
cd backend

$env:SPRING_PROFILES_ACTIVE = "local"
$credenciales = Get-Credential -UserName "reservas_app" -Message "Introduce la contraseña de reservas_app"
$env:DB_PASSWORD = $credenciales.GetNetworkCredential().Password
Remove-Variable credenciales

.\mvnw.cmd spring-boot:run
```

En el cuadro de credenciales, introducir la contraseña del usuario `reservas_app`.

Las variables definidas con `$env:` estarán disponibles para la aplicación que se arranque desde esa terminal.

Cuando aparezca el mensaje `Started BackendApplication`, abrir esta dirección en el navegador:

[Comprobar el servidor](http://localhost:8080/api/saludo)

La respuesta esperada es:

```text
Servidor de reservas de clases de artes marciales en funcionamiento
```

La ruta raíz `/` no tiene una respuesta definida y devuelve HTTP 404.

Para detener el servidor, pulsar **Ctrl + C** en la terminal. Si Windows solicita confirmar la finalización del trabajo por lotes, aceptar.

Después de detenerlo, se pueden retirar las variables de esa terminal:

```powershell
Remove-Item Env:DB_PASSWORD
Remove-Item Env:SPRING_PROFILES_ACTIVE
```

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

Cada elemento contiene:

- `id`: identificador numérico de la disciplina.
- `nombre`: nombre de la disciplina.

La consulta obtiene los datos de PostgreSQL a través de `DisciplinaRepository` y los devuelve ordenados por `id`.

Los identificadores iniciales se generan al ejecutar la migración de inserción sobre la tabla vacía.

### Consultar una disciplina por identificador

Realizar una petición GET a `/api/disciplinas/{id}`, sustituyendo `{id}` por el identificador deseado.

Por ejemplo:

[Consultar Boxeo](http://localhost:8080/api/disciplinas/1)

La respuesta esperada devuelve HTTP `200 OK`, con tipo de contenido `application/json`:

```json
{
  "id": 1,
  "nombre": "Boxeo"
}
```

Si el identificador numérico no corresponde a ninguna disciplina, como en `/api/disciplinas/999`, la respuesta devuelve HTTP `404 Not Found`, sin cuerpo.

### Comprobación manual en PowerShell

Con el servidor en ejecución, abrir otra terminal y ejecutar:

```powershell
$respuesta = Invoke-WebRequest -Uri "http://localhost:8080/api/disciplinas" -UseBasicParsing
$respuesta.StatusCode
$respuesta.Headers["Content-Type"]
$respuesta.Content
```

Los resultados esperados con los datos iniciales son:

- Estado HTTP: `200`.
- Tipo de contenido: `application/json`.
- Contenido: un array de cinco objetos con las propiedades `id` y `nombre`, ordenados por identificador.

Para comprobar las consultas individuales, utilizar los siguientes casos:

| Petición | Resultado esperado |
|---|---|
| `GET /api/disciplinas/1` | HTTP `200`, con el objeto de Boxeo. |
| `GET /api/disciplinas/5` | HTTP `200`, con el objeto de MMA. |
| `GET /api/disciplinas/999` | HTTP `404`, sin cuerpo. |

### Comprobación en PostgreSQL

Desde el Query Tool de pgAdmin, conectado a `reservas_artes_marciales`, ejecutar:

```sql
SELECT id, nombre
FROM reservas.disciplina
ORDER BY id;
```

## Consulta de clases programadas

### Listar todas las sesiones

Con el servidor en ejecución, realizar una petición GET sin parámetros a:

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
- `disciplinaId`: identificador de la disciplina que se practica.
- `fecha`: fecha de la sesión en formato `AAAA-MM-DD`.
- `horaInicio`: hora de inicio.
- `capacidad`: aforo máximo de 30 plazas.
- `horaFin`: hora calculada sumando 90 minutos al inicio.

La consulta obtiene las sesiones de PostgreSQL mediante `ClaseProgramadaRepository`. Tanto el listado completo como el filtrado se ordenan por fecha, hora de inicio e identificador.

Las sesiones 101 y 102 corresponden a disciplinas distintas y comparten horario. La sesión 103 empieza cuando terminan las anteriores.

Los datos iniciales son ficticios y sus fechas están fijadas en la migración V4.

La capacidad indica el aforo máximo; todavía no se gestionan reservas ni se calculan plazas disponibles.

### Filtrar por fechas

La ruta `/api/clases` acepta los parámetros opcionales `desde` y `hasta`, con formato `AAAA-MM-DD`.

Si se utiliza el filtro, deben proporcionarse ambas fechas. Los dos extremos del intervalo están incluidos y se permite que coincidan.

El servicio comprueba que el intervalo sea válido y utiliza el método `findByFechaBetween` del repositorio para consultar las sesiones comprendidas entre ambas fechas.

Ejemplo:

[Consultar clases del 23 al 29 de noviembre](http://localhost:8080/api/clases?desde=2026-11-23&hasta=2026-11-29)

| Parámetros | Resultado esperado con los datos iniciales |
|---|---|
| Sin parámetros | HTTP `200` con todas las sesiones. |
| `desde=2026-11-23&hasta=2026-11-23` | HTTP `200` con las tres sesiones de ese día. |
| `desde=2026-11-24&hasta=2026-11-30` | HTTP `200` con una lista vacía: `[]`. |
| Solo `desde` | HTTP `400`, sin cuerpo. |
| Solo `hasta` | HTTP `400`, sin cuerpo. |
| `desde` posterior a `hasta` | HTTP `400`, sin cuerpo. |

Los ejemplos utilizan las sesiones ficticias fijadas para el 23 de noviembre de 2026.

La consulta permite seleccionar un intervalo de fechas. Todavía no aplica la restricción de navegación hasta el final del mes actual.

### Comprobación en PostgreSQL

Desde el Query Tool de pgAdmin, conectado a `reservas_artes_marciales`, ejecutar:

```sql
SELECT id, disciplina_id, fecha, hora_inicio
FROM reservas.clase_programada
ORDER BY fecha, hora_inicio, id;
```

Con los datos iniciales deben aparecer las tres sesiones documentadas.

Para consultar las sesiones junto con el nombre de su disciplina:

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

## Modelo y repositorio de usuarios

La entidad `Usuario`, situada en el paquete `com.borja.reservas.usuario`, representa las filas de `reservas.usuario`.

Su constructor público recibe el nombre, el correo y un hash de contraseña ya calculado. El identificador se genera en la base de datos y el atributo `activo` comienza en `true`.

La entidad no calcula hashes ni implementa la comprobación de contraseñas.

`UsuarioRepository` extiende `JpaRepository<Usuario, Long>` y dispone de las operaciones heredadas de persistencia y de estas consultas:

| Método | Función |
|---|---|
| `findByEmail(String email)` | Busca un usuario por correo y devuelve un `Optional<Usuario>`. |
| `existsByEmail(String email)` | Indica si existe un usuario con ese correo. |

La restricción `UNIQUE` de la tabla garantiza que no se guarden valores de correo duplicados.

Todavía no existen endpoints de usuarios, un servicio de alta ni un mecanismo de autenticación. La generación de hashes y el uso de `activo` para permitir o impedir el acceso se implementarán con esas funcionalidades.

### Comprobación de la tabla en PostgreSQL

Desde el Query Tool de pgAdmin, conectado a `reservas_artes_marciales`, ejecutar:

```sql
SELECT id, nombre, email, activo
FROM reservas.usuario
ORDER BY id;
```

La migración V5 crea la tabla sin insertar usuarios, por lo que una instalación nueva devuelve cero filas.

## Comprobación del historial de migraciones

Desde el Query Tool de la base de datos `reservas_artes_marciales`, ejecutar:

```sql
SELECT version, description, success
FROM reservas.flyway_schema_history
ORDER BY installed_rank;
```

Las migraciones de las versiones `1`, `2`, `3`, `4` y `5` deben aparecer con `success = true`.

## Pruebas

Las clases de pruebas se encuentran en `backend/src/test/java`. La configuración del perfil `test` está en `backend/src/test/resources/application-test.properties`.

Desde la carpeta `backend`, ejecutar:

```powershell
.\mvnw.cmd test
```

Para eliminar los resultados compilados anteriores y ejecutar las pruebas desde una compilación limpia:

```powershell
.\mvnw.cmd clean test
```

Las pruebas que necesitan base de datos utilizan H2 en memoria. No requieren PostgreSQL ni la variable `DB_PASSWORD`.

Actualmente se ejecutan once pruebas:

| Clase | Comprobación |
|---|---|
| `BackendApplicationTests` | El contexto de Spring Boot carga correctamente con el perfil `test`. |
| `DisciplinaServiceTests` | Buscar el identificador `5` devuelve la disciplina MMA con sus datos esperados. |
| `DisciplinaServiceTests` | Buscar el identificador `999` devuelve un resultado vacío. |
| `ClaseProgramadaTests` | Una sesión que empieza a las 19:45 termina a las 21:15, sin modificar su hora de inicio. |
| `ClaseProgramadaTests` | La capacidad de una sesión es de 30 plazas. |
| `ClaseProgramadaServiceTests` | Incluye las tres sesiones cuando ambas fechas del intervalo coinciden con su día. |
| `ClaseProgramadaServiceTests` | Devuelve una lista vacía cuando no hay sesiones en el intervalo. |
| `ClaseProgramadaServiceTests` | Lanza `IllegalArgumentException` cuando la fecha inicial es posterior a la final. |
| `UsuarioRepositoryTests` | Guarda un usuario, lo busca por correo y comprueba su identificador, nombre, correo y estado activo. |
| `UsuarioRepositoryTests` | Devuelve un resultado vacío cuando el correo no existe. |
| `UsuarioRepositoryTests` | Comprueba la existencia de un correo registrado y de otro sin registrar. |

`BackendApplicationTests`, `DisciplinaServiceTests`, `ClaseProgramadaServiceTests` y `UsuarioRepositoryTests` cargan el contexto de Spring Boot con el perfil `test`.

Flyway aplica las cinco migraciones sobre H2. Las pruebas de consultas de los servicios utilizan los repositorios JPA y los datos iniciales de las migraciones.

`UsuarioRepositoryTests` crea sus propios usuarios de prueba. Utiliza `@Transactional` para deshacer los cambios de cada prueba al terminar. El valor ficticio utilizado como hash sirve para comprobar el almacenamiento; no valida autenticación ni generación de hashes.

`ClaseProgramadaTests` comprueba el comportamiento del modelo directamente, sin arrancar Spring.

La última ejecución comprobada terminó con:

```text
Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Las pruebas con H2 no comprueban todas las particularidades de PostgreSQL.

Con PostgreSQL se han comprobado manualmente:

- El listado de disciplinas, la consulta de MMA y la respuesta HTTP `404` para un identificador inexistente.
- El listado de clases programadas y el filtro de fechas con resultados.
- La lista vacía para un intervalo sin sesiones.
- La respuesta HTTP `400` para un intervalo invertido o una petición con una sola fecha.
- La aplicación de la migración V5 y la existencia de la tabla de usuarios vacía.

Todavía no se comprueban automáticamente los estados HTTP, la serialización JSON ni las reglas de reserva.

## Importación y ejecución en IntelliJ IDEA

Abrir la carpeta `backend` como proyecto Maven y esperar a que termine la importación de las dependencias.

En el entorno comprobado, la importación mediante Maven Wrapper produjo el error `No implementation for ArtifactHandlerManager was bound`. Se resolvió seleccionando:

**Settings → Build, Execution, Deployment → Build Tools → Maven → Maven home path → Bundled (Maven 3)**

Después del cambio, ejecutar **Reload All Maven Projects** desde el panel Maven. También debe recargarse Maven cuando se modifiquen las dependencias del archivo `pom.xml`.

Este ajuste afecta a la integración de Maven con IntelliJ. El wrapper del proyecto, configurado con Maven 3.10.1, se ha utilizado correctamente desde PowerShell para compilar, ejecutar las pruebas y arrancar el servidor.

Para ejecutar `BackendApplication` desde IntelliJ:

1. Abrir **Run → Edit Configurations**.
2. Seleccionar la configuración de `BackendApplication`.
3. Añadir estas variables en **Environment variables**:

| Nombre | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `local` |
| `DB_PASSWORD` | La contraseña del usuario PostgreSQL `reservas_app`. |

Guardar la configuración y ejecutar `BackendApplication`.

La contraseña debe mantenerse en la configuración local del entorno y no incluirse en archivos publicados en el repositorio.

## Documentación

- [Reglas y ejemplos de reserva](docs/reglas-reserva.md).
- [Modelo de datos inicial](docs/modelo-datos.md).
