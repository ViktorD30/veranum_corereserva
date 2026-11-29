
# Veranum Core Reserva

Microservicio REST encargado de la gestión de reservas del sistema hotelero **Veranum Core**.

Permite crear, consultar, actualizar, cancelar y eliminar reservas, aplicando reglas de negocio, autenticación JWT, autorización por roles (RBAC) y control de propiedad.

Se comunica mediante HTTP con los microservicios de usuarios y habitaciones. Cada microservicio administra su propia base de datos.

---

## 1. Estado del proyecto

| Componente | Estado |
|---|---|
| CRUD de reservas | COMPLETADO |
| MySQL | COMPLETADO |
| JPA / Hibernate | COMPLETADO |
| Validaciones | COMPLETADO |
| Reglas de negocio | COMPLETADO |
| Integración Reserva - Usuario | COMPLETADO |
| Integración Reserva - Habitación | COMPLETADO |
| Spring Security | COMPLETADO |
| Autenticación JWT | COMPLETADO |
| Autorización RBAC | COMPLETADO |
| Control de propiedad | COMPLETADO |
| Propagación JWT hacia Usuario | COMPLETADO |
| Pruebas funcionales Postman | COMPLETADO |
| Swagger / OpenAPI con JWT | COMPLETADO |
| Pruebas automatizadas | 18/18 APROBADAS |
| Maven clean install | BUILD SUCCESS |
| Generación del JAR | COMPLETADO |
| Ejecución del JAR | COMPLETADO |
| Verificación de persistencia | COMPLETADO |

Última verificación local: **29 de noviembre de 2026**.

Los resultados corresponden a los escenarios evaluados durante el desarrollo.

---

## 2. Tecnologías utilizadas

| Tecnología | Versión / Función |
|---|---|
| Java | 17.0.19 |
| Spring Boot | 4.1.1 |
| Spring Web MVC | API REST |
| Spring Data JPA | Persistencia |
| Hibernate ORM | 7.4.5.Final |
| Jakarta Bean Validation | Validación de datos |
| MySQL | 8.4.3 |
| MySQL Connector/J | Conexión JDBC |
| HikariCP | Pool de conexiones |
| Spring Security | 7.1.1 |
| OAuth2 Resource Server | Validación JWT |
| JWT | Autenticación mediante tokens |
| HS256 | Algoritmo de firma |
| NimbusJwtDecoder | Validación criptográfica |
| RestClient | Comunicación HTTP |
| Springdoc OpenAPI | 3.2.0 |
| Swagger UI | Documentación interactiva |
| JUnit Jupiter | 6.0.3 |
| Mockito | 5.23.0 |
| Spring Security Test | 7.1.1 |
| MockMvc | Pruebas de la capa web |
| Maven | Construcción del proyecto |
| Postman | Pruebas funcionales |
| HeidiSQL | Verificación de persistencia |
| Git / GitHub | Control de versiones |

---

## 3. Arquitectura del proyecto

El microservicio utiliza el patrón CSR:

- Controller.
- Service.
- Repository.

```text
Cliente HTTP / Postman / Swagger
               |
               v
       Spring Security
               |
               v
     ReservaController
               |
               v
       ReservaService
               |
               v
      ReservaRepository
               |
               v
             MySQL
```

### Responsabilidades

- Controller: recibe solicitudes HTTP, valida DTO y devuelve respuestas.
- Service: implementa las reglas de negocio y el control de propiedad.
- Repository: administra las consultas y la persistencia.
- DTO: transporta información entre las capas.
- Security: autentica y autoriza las solicitudes.

### Arquitectura entre microservicios

```mermaid
flowchart TD
    A[Postman / Swagger / Cliente] -->|Bearer JWT| B[Spring Security]
    B --> C[ReservaController]
    C --> D[ReservaService]
    D --> E[ReservaRepository]
    E --> F[(MySQL - veranum_reserva)]
    D -->|RestClient + JWT| G[Core Usuario - 8081]
    D -->|RestClient + JWT| H[Core Habitacion - 8083]
    I[Login Core Usuario] -->|Emision JWT| A
```

Reserva no accede directamente a las bases de datos de Usuario o Habitación.

Cada microservicio administra su propia información.

---

## 4. Ecosistema Veranum Core

| Microservicio | Puerto | Base de datos |
|---|---:|---|
| veranum_coreusuario | 8081 | veranum_usuario |
| veranum_corereserva | 8082 | veranum_reserva |
| veranum_corehabitacion | 8083 | veranum_habitacion |
| veranum_corepago | 8084 | veranum_pago |

Reserva funciona como un punto central del flujo hotelero, integrando al usuario con la habitación seleccionada.

La integración con Core Pago fue comprobada durante la etapa funcional anterior.

La incorporación y verificación de JWT documentada en esta etapa corresponde a Core Reserva y su integración con Core Usuario. La seguridad de Core Habitación y Core Pago debe completarse y verificarse por separado.

---

## 5. Estructura del proyecto

```text
veranum_corereserva/
├── .mvn/
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/veranum/corereserva/
    │   │       ├── VeranumCorereservaApplication.java
    │   │       ├── client/
    │   │       │   ├── UsuarioClient.java
    │   │       │   └── HabitacionClient.java
    │   │       ├── config/
    │   │       │   ├── JwtConfig.java
    │   │       │   ├── SecurityConfig.java
    │   │       │   ├── RestClientConfig.java
    │   │       │   └── OpenApiConfig.java
    │   │       ├── controller/
    │   │       │   └── ReservaController.java
    │   │       ├── dto/
    │   │       │   ├── ApiResponse.java
    │   │       │   ├── HabitacionResponse.java
    │   │       │   ├── ReservaRequest.java
    │   │       │   └── ReservaResponse.java
    │   │       ├── exception/
    │   │       │   ├── BusinessException.java
    │   │       │   ├── ResourceNotFoundException.java
    │   │       │   ├── MicroservicioException.java
    │   │       │   └── GlobalExceptionHandler.java
    │   │       ├── model/
    │   │       │   └── Reserva.java
    │   │       ├── repository/
    │   │       │   └── ReservaRepository.java
    │   │       └── service/
    │   │           └── ReservaService.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/
            └── com/veranum/corereserva/
                ├── VeranumCorereservaApplicationTests.java
                ├── config/
                │   ├── JwtConfigTest.java
                │   └── SecurityConfigTest.java
                └── service/
                    └── ReservaServiceTest.java
```

---

## 6. Puerto y URL base

Puerto:

```text
8082
```

URL base:

```text
http://localhost:8082
```

Endpoint principal:

```text
http://localhost:8082/api/v1/reservas
```

---

## 7. Base de datos

Base utilizada:

```text
veranum_reserva
```

Crear la base de datos:

```sql
CREATE DATABASE IF NOT EXISTS veranum_reserva;
```

Hibernate administra automáticamente las tablas mediante:

```properties
spring.jpa.hibernate.ddl-auto=update
```

Esta configuración está destinada al entorno de desarrollo local.

---

## 8. Configuración de la aplicación

Archivo:

```text
src/main/resources/application.properties
```

Configuración:

```properties
spring.application.name=veranum_corereserva
server.port=8082

# BASE DE DATOS

spring.datasource.url=jdbc:mysql://localhost:3306/veranum_reserva?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true

spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA / HIBERNATE

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# COMUNICACION ENTRE MICROSERVICIOS

usuario.service.base-url=${USUARIO_SERVICE_BASE_URL:http://localhost:8081}

habitacion.service.base-url=${HABITACION_SERVICE_BASE_URL:http://localhost:8083}

# SWAGGER / OPENAPI

springdoc.api-docs.enabled=true
springdoc.swagger-ui.enabled=true
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.persistAuthorization=false

# SEGURIDAD JWT

jwt.secret=${JWT_SECRET}
```

---

## 9. Variables de entorno

| Variable | Valor predeterminado | Función |
|---|---|---|
| JWT_SECRET | Sin valor predeterminado | Clave compartida de JWT |
| DB_USER | root | Usuario MySQL |
| DB_PASSWORD | Vacío | Contraseña MySQL |
| USUARIO_SERVICE_BASE_URL | http://localhost:8081 | Dirección de Usuario |
| HABITACION_SERVICE_BASE_URL | http://localhost:8083 | Dirección de Habitación |

Los valores predeterminados de MySQL corresponden exclusivamente al entorno local.

### Recuperar JWT_SECRET en PowerShell

Si la clave ya se encuentra almacenada como variable de usuario de Windows:

```powershell
$env:JWT_SECRET = [Environment]::GetEnvironmentVariable("JWT_SECRET", "User")
```

Verificar su existencia:

```powershell
Test-Path Env:JWT_SECRET
```

Verificar su longitud sin mostrar la clave:

```powershell
[System.Text.Encoding]::UTF8.GetByteCount($env:JWT_SECRET)
```

Resultado obtenido en el entorno probado:

```text
True
44
```

La configuración exige una longitud mínima de 32 bytes UTF-8.

Core Reserva debe utilizar exactamente la misma clave configurada en Core Usuario.

No se debe generar una clave independiente para cada microservicio que utilice esta configuración HS256.

La clave real no debe almacenarse en GitHub, application.properties, README.md ni archivos públicos.

---

## 10. Seguridad y autenticación JWT

El microservicio utiliza Spring Security y OAuth2 Resource Server para validar tokens JWT emitidos por Core Usuario.

### Configuración JWT

| Elemento | Configuración |
|---|---|
| Algoritmo | HS256 |
| Emisor | veranum-coreusuario |
| Clave | JWT_SECRET |
| Longitud mínima | 32 bytes |
| Codificación | UTF-8 |
| Sesiones | STATELESS |
| CSRF | Deshabilitado |
| Vigencia habitual | 3600 segundos |

La vigencia del token se establece en Core Usuario.

### Claims utilizados

| Claim | Descripción |
|---|---|
| iss | Emisor del token |
| sub | RUT del usuario autenticado |
| rol | Rol del usuario |
| iat | Fecha de emisión |
| exp | Fecha de expiración |

### JwtConfig.java

Responsable de:

- Obtener la clave secreta.
- Verificar su longitud.
- Configurar NimbusJwtDecoder.
- Validar el algoritmo HS256.
- Validar la firma del JWT.
- Validar el emisor.
- Validar las marcas temporales.

### SecurityConfig.java

Responsable de:

- Configurar SecurityFilterChain.
- Establecer sesiones STATELESS.
- Configurar OAuth2 Resource Server.
- Convertir el claim rol en autoridades.
- Aplicar restricciones por roles.
- Gestionar respuestas HTTP 401 y 403.
- Denegar solicitudes no contempladas.

---

## 11. Flujo de autenticación

```mermaid
sequenceDiagram
    participant C as Cliente
    participant U as Core Usuario
    participant R as Core Reserva
    participant DB as MySQL

    C->>U: POST /api/v1/auth/login
    U-->>C: JWT firmado
    C->>R: GET /api/v1/reservas + Bearer JWT
    Note over R: Validar firma, emisor y expiracion
    Note over R: Comprobar rol
    R->>DB: Consultar reservas
    DB-->>R: Registros
    R-->>C: HTTP 200
```

Core Usuario autentica al usuario y emite el token.

Core Reserva valida el token localmente y autoriza el acceso según los permisos correspondientes.

---

## 12. Autorización RBAC

RBAC corresponde a Role-Based Access Control o control de acceso basado en roles.

Roles implementados:

```text
ADMIN
RECEPCIONISTA
CLIENTE
```

Spring Security convierte el claim rol en autoridades:

```text
ADMIN          -> ROLE_ADMIN
RECEPCIONISTA  -> ROLE_RECEPCIONISTA
CLIENTE        -> ROLE_CLIENTE
```

### Matriz de permisos

| Operación | ADMIN | RECEPCIONISTA | CLIENTE |
|---|---|---|---|
| Listar todas las reservas | Sí | Sí | No |
| Buscar reserva por ID | Sí | Sí | Solo propias |
| Buscar reservas por RUT | Sí | Sí | Solo propias |
| Crear reserva | Sí | Sí | Solo propias |
| Actualizar reserva | Sí | Sí | No |
| Cancelar reserva | Sí | Sí | Solo propias |
| Eliminar reserva | Sí | No | No |

El acceso a Swagger UI y OpenAPI está permitido sin autenticación en la configuración actual.

---

## 13. Control de propiedad de reservas

El rol CLIENTE solo puede acceder a las reservas que le pertenecen.

El microservicio obtiene el RUT autenticado desde el claim sub del JWT.

Posteriormente, ReservaService compara dicho RUT con el propietario de la reserva.

Se comprueba la propiedad al:

- Crear reservas.
- Consultar una reserva por ID.
- Consultar reservas por RUT.
- Cancelar reservas.

Cuando un CLIENTE intenta acceder a una reserva ajena, se genera una AccessDeniedException.

Respuesta esperada:

```text
403 Forbidden
```

Mensaje:

```text
No tienes permisos para acceder a esta reserva
```

Los roles ADMIN y RECEPCIONISTA pueden realizar operaciones sobre reservas de otros usuarios, según los permisos definidos en SecurityConfig.

---

## 14. Comunicación entre microservicios

### UsuarioClient

Permite validar si un usuario está habilitado para realizar reservas.

Configuración:

```properties
usuario.service.base-url=${USUARIO_SERVICE_BASE_URL:http://localhost:8081}
```

Endpoint utilizado:

```http
GET /api/v1/usuarios/validar-reserva/{rut}
```

### HabitacionClient

Permite consultar la información de una habitación.

Configuración:

```properties
habitacion.service.base-url=${HABITACION_SERVICE_BASE_URL:http://localhost:8083}
```

Endpoint utilizado:

```http
GET /api/v1/habitaciones/{id}
```

### RestClientConfig

Configura los clientes REST utilizados por el microservicio.

El interceptor recupera la autenticación JWT desde SecurityContextHolder y propaga el token mediante la cabecera:

```http
Authorization: Bearer <JWT>
```

Además:

- Comprueba el esquema, host y puerto del destino.
- Deshabilita el seguimiento automático de redirecciones.
- Evita enviar el JWT a destinos distintos del configurado.
- Rechaza la propagación cuando no existe una autenticación JWT válida.

La propagación hacia Core Usuario fue comprobada durante las pruebas de creación de reservas.

---

## 15. Entidad Reserva

Tabla:

```text
reservas
```

| Campo Java | Columna MySQL | Tipo |
|---|---|---|
| id | id | Long |
| rutUsuario | rut_usuario | String |
| habitacionId | habitacion_id | Long |
| fechaIngreso | fecha_ingreso | LocalDate |
| fechaSalida | fecha_salida | LocalDate |
| cantidadHuespedes | cantidad_huespedes | Integer |
| costoTotal | costo_total | Double |
| estado | estado | String |

### Estados

```text
CONFIRMADA
CANCELADA
```

Una reserva válida se crea con estado CONFIRMADA.

La cancelación cambia el estado a CANCELADA sin eliminar físicamente el registro.

---

## 16. DTO

### ReservaRequest

Transporta los datos necesarios para crear o actualizar una reserva.

```json
{
  "rutUsuario": "12345678-9",
  "fechaIngreso": "2026-12-15",
  "fechaSalida": "2026-12-17",
  "habitacionId": 1,
  "cantidadHuespedes": 1
}
```

Las fechas son ilustrativas y deben actualizarse según la fecha de ejecución y disponibilidad.

### ReservaResponse

Transporta la información procesada de la reserva.

```json
{
  "id": 1,
  "rutUsuario": "12345678-9",
  "habitacionId": 1,
  "fechaIngreso": "2026-12-15",
  "fechaSalida": "2026-12-17",
  "cantidadHuespedes": 1,
  "costoTotal": 90000.0,
  "estado": "CONFIRMADA"
}
```

El ejemplo anterior representa una estructura de respuesta ilustrativa.

### ApiResponse

Establece una estructura estándar para las respuestas de la API.

### HabitacionResponse

Transporta la información obtenida desde Core Habitación.

---

## 17. Reglas de negocio

Antes de crear o actualizar una reserva se comprueba:

- Formato del RUT.
- Existencia y habilitación del usuario.
- Fecha de ingreso válida.
- Fecha de salida posterior al ingreso.
- Existencia de la habitación.
- Habitación que no se encuentre en mantenimiento.
- Cantidad válida de huéspedes.
- Capacidad máxima de la habitación.
- Disponibilidad para las fechas seleccionadas.
- Superposición con otras reservas.
- Cálculo automático del costo total.

La validación del formato de RUT mediante expresión regular no equivale a verificar matemáticamente su dígito verificador.

### Capacidad

| Tipo de habitación | Capacidad |
|---|---:|
| SIMPLE | 1 |
| DOBLE | 2 |
| FAMILIAR | 4 |

La lógica actual asigna capacidad 4 a las categorías distintas de SIMPLE y DOBLE.

### Superposición de fechas

ReservaRepository utiliza consultas JPQL para detectar reservas superpuestas.

```text
fechaIngresoExistente < nuevaFechaSalida
AND
fechaSalidaExistente > nuevaFechaIngreso
```

Las reservas CANCELADAS no se consideran en esta comprobación.

Durante una actualización se excluye la propia reserva de la consulta de superposiciones.

### Cálculo del costo

```text
Cantidad de noches × precio por noche
```

Ejemplo:

```text
2 noches × $45.000 = $90.000
```

El cálculo utiliza ChronoUnit.DAYS para determinar la cantidad de noches.

### Restricciones adicionales

- No se permite modificar una reserva cancelada.
- No se permite cancelar nuevamente una reserva ya cancelada.
- Un CLIENTE no puede crear una reserva para otro usuario.
- Solo ADMIN puede eliminar físicamente una reserva.

---

## 18. Endpoints REST

Todos los endpoints de reservas requieren autenticación JWT.

| Método | Endpoint | Código exitoso |
|---|---|---:|
| POST | /api/v1/reservas | 201 |
| GET | /api/v1/reservas | 200 |
| GET | /api/v1/reservas/{id} | 200 |
| GET | /api/v1/reservas/usuario/{rut} | 200 |
| PUT | /api/v1/reservas/{id} | 200 |
| PUT | /api/v1/reservas/{id}/cancelar | 200 |
| DELETE | /api/v1/reservas/{id} | 200 |

### Crear reserva

```http
POST /api/v1/reservas
Authorization: Bearer <JWT>
Content-Type: application/json
```

```json
{
  "rutUsuario": "12345678-9",
  "fechaIngreso": "2026-12-15",
  "fechaSalida": "2026-12-17",
  "habitacionId": 1,
  "cantidadHuespedes": 1
}
```

Resultado esperado:

```text
201 Created
```

### Listar todas las reservas

```http
GET /api/v1/reservas
```

Permitido para ADMIN y RECEPCIONISTA.

### Buscar reserva por ID

```http
GET /api/v1/reservas/1
```

### Buscar reservas por usuario

```http
GET /api/v1/reservas/usuario/12345678-9
```

### Actualizar reserva

```http
PUT /api/v1/reservas/1
```

Permitido para ADMIN y RECEPCIONISTA.

Utiliza el formato de ReservaRequest.

### Cancelar reserva

```http
PUT /api/v1/reservas/1/cancelar
```

La reserva cambia su estado a CANCELADA.

### Eliminar reserva

```http
DELETE /api/v1/reservas/1
```

Exclusivo del rol ADMIN.

Antes de eliminar físicamente una reserva se deben comprobar los posibles pagos asociados.

La validación automática de referencias distribuidas con Core Pago es una mejora pendiente.

---

## 19. Formato estándar de respuesta

### Respuesta exitosa

```json
{
  "codigo": 200,
  "mensaje": "Listado de reservas",
  "error": false,
  "data": []
}
```

### Solicitud sin JWT

```json
{
  "codigo": 401,
  "mensaje": "Token ausente, invalido o expirado",
  "error": true,
  "data": null
}
```

### Usuario sin permisos

```json
{
  "codigo": 403,
  "mensaje": "No tienes permisos para realizar esta operacion",
  "error": true,
  "data": null
}
```

### Acceso a una reserva ajena

```json
{
  "codigo": 403,
  "mensaje": "No tienes permisos para acceder a esta reserva",
  "error": true,
  "data": null
}
```

---

## 20. Manejo de excepciones

El proyecto utiliza excepciones personalizadas y manejadores de errores.

### BusinessException

Gestiona errores relacionados con las reglas de negocio.

### ResourceNotFoundException

Gestiona recursos no encontrados.

### MicroservicioException

Gestiona problemas de comunicación y respuestas de los microservicios dependientes.

### GlobalExceptionHandler

Centraliza el tratamiento de excepciones de la aplicación.

### AuthenticationEntryPoint

Gestiona errores de autenticación.

### AccessDeniedHandler

Gestiona errores de autorización.

### Códigos HTTP

| Código | Descripción |
|---|---|
| 200 OK | Operación exitosa |
| 201 Created | Reserva creada |
| 400 Bad Request | Validación o regla de negocio incumplida |
| 401 Unauthorized | Autenticación ausente o inválida |
| 403 Forbidden | Permisos insuficientes |
| 404 Not Found | Recurso no encontrado |
| 500 Internal Server Error | Error interno |
| 502 Bad Gateway | Respuesta inesperada de una dependencia |
| 503 Service Unavailable | Microservicio dependiente no disponible |

---

## 21. Swagger / OpenAPI

Swagger UI:

```text
http://localhost:8082/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8082/v3/api-docs
```

Swagger documenta los siete endpoints de reservas.

OpenApiConfig configura:

```text
SecurityScheme: bearerAuth
Type: HTTP
Scheme: bearer
BearerFormat: JWT
```

### Autenticarse en Swagger

1. Obtener un JWT desde Core Usuario.
2. Abrir Swagger UI.
3. Presionar Authorize.
4. Pegar únicamente el JWT, sin el prefijo Bearer.
5. Confirmar la autorización.
6. Seleccionar el endpoint correspondiente.
7. Presionar Try it out.
8. Ejecutar la solicitud.
9. Verificar el código HTTP.

Cerrar la autorización después de finalizar las pruebas.

No compartir capturas que contengan el token JWT en las solicitudes Curl.

---

## 22. Pruebas mediante Postman

### Obtener JWT

```http
POST http://localhost:8081/api/v1/auth/login
Content-Type: application/json
```

Cuerpo de ejemplo:

```json
{
  "rut": "11111111-1",
  "password": "<CONTRASENA_DE_PRUEBA>"
}
```

Obtener el token desde:

```text
data.token
```

En Postman seleccionar:

```text
Authorization
    Type: Bearer Token
    Token: <JWT>
```

### Casos funcionales comprobados

| Prueba | Resultado |
|---|---|
| Solicitud sin JWT | 401 |
| JWT malformado | 401 |
| JWT expirado | 401 |
| ADMIN lista reservas | 200 |
| CLIENTE lista todas las reservas | 403 |
| CLIENTE consulta reserva propia | 200 |
| CLIENTE consulta reserva ajena | 403 |
| CLIENTE consulta historial propio | 200 |
| CLIENTE consulta historial ajeno | 403 |
| CLIENTE crea reserva propia | 201 |
| CLIENTE intenta crear reserva ajena | 403 |
| CLIENTE intenta actualizar reserva | 403 |
| CLIENTE intenta cancelar reserva ajena | 403 |
| CLIENTE cancela reserva propia | 200 |
| ADMIN crea reserva | 201 |
| ADMIN actualiza reserva | 200 |
| Actualización con superposición | 400 |
| RECEPCIONISTA lista reservas | 200 |
| RECEPCIONISTA intenta eliminar reserva | 403 |
| ADMIN elimina reserva | 200 |

---

## 23. Indisponibilidad y recuperación

Se realizaron pruebas de comunicación ante la detención temporal de los microservicios dependientes.

### Core Habitación no disponible

Resultado obtenido al intentar crear una reserva:

```text
503 Service Unavailable
```

No se insertó una nueva reserva durante el caso evaluado.

Después de recuperar Core Habitación, la creación volvió a funcionar correctamente.

### Core Usuario no disponible

Resultado obtenido al intentar crear una reserva:

```text
503 Service Unavailable
```

No se insertó una nueva reserva durante el caso evaluado.

El listado de reservas continuó funcionando con un JWT válido porque la validación criptográfica se realiza localmente.

Después de recuperar Core Usuario, la creación volvió a funcionar correctamente.

Estas comprobaciones no implican la implementación de circuit breakers, reintentos automáticos ni tolerancia frente a todos los tipos de fallos.

---

## 24. Pruebas automatizadas

El proyecto utiliza:

- JUnit Jupiter.
- Mockito.
- MockMvc.
- Spring Security Test.
- Maven Surefire.

Se implementaron y ejecutaron un total de 18 pruebas.

### 24.1. ReservaServiceTest.java

Pruebas unitarias de lógica de negocio.

| N.º | Caso de prueba | Resultado |
|---:|---|---|
| 1 | Crear reserva válida | APROBADO |
| 2 | Rechazar usuario no habilitado | APROBADO |
| 3 | Rechazar fechas incorrectas | APROBADO |
| 4 | Rechazar fechas superpuestas | APROBADO |
| 5 | Rechazar creación de reserva ajena | APROBADO |
| 6 | CLIENTE consulta reserva propia | APROBADO |
| 7 | Rechazar consulta de reserva ajena | APROBADO |
| 8 | ADMIN consulta reserva de otro usuario | APROBADO |
| 9 | Actualizar reserva y recalcular costo | APROBADO |
| 10 | CLIENTE cancela reserva propia | APROBADO |

Total:

```text
Tests run: 10
Failures: 0
Errors: 0
Skipped: 0
```

Se utilizan mocks para:

```text
ReservaRepository
UsuarioClient
HabitacionClient
```

Estas pruebas no realizan operaciones reales sobre MySQL.

### 24.2. JwtConfigTest.java

Pruebas de validación criptográfica JWT.

| N.º | Caso de prueba | Resultado |
|---:|---|---|
| 1 | Aceptar JWT válido | APROBADO |
| 2 | Rechazar firma incorrecta | APROBADO |
| 3 | Rechazar JWT expirado | APROBADO |
| 4 | Rechazar emisor incorrecto | APROBADO |

Total:

```text
Tests run: 4
Failures: 0
Errors: 0
Skipped: 0
```

Las pruebas utilizan JwtConfig y NimbusJwtDecoder reales, con claves ficticias destinadas exclusivamente a pruebas.

### 24.3. SecurityConfigTest.java

Pruebas de integración de la capa web y seguridad.

| N.º | Caso | HTTP | Resultado |
|---:|---|---:|---|
| 1 | Solicitud sin JWT | 401 | APROBADO |
| 2 | Solicitud con JWT ADMIN | 200 | APROBADO |
| 3 | Solicitud con JWT CLIENTE | 403 | APROBADO |

Total:

```text
Tests run: 3
Failures: 0
Errors: 0
Skipped: 0
```

Se utilizan:

```text
@WebMvcTest
@Import
@MockitoBean
MockMvc
SecurityConfig
JwtConfig
```

Las pruebas utilizan JWT firmados con una clave ficticia para comprobar la validación y la conversión real de roles.

ReservaService se encuentra simulado mediante Mockito.

### 24.4. VeranumCorereservaApplicationTests.java

Prueba de carga del contexto completo.

```java
@Test
void contextLoads() {
}
```

Resultado:

```text
Tests run: 1
Failures: 0
Errors: 0
Skipped: 0
```

Verifica la inicialización del contexto de Spring Boot.

Con la configuración actual requiere MySQL y JWT_SECRET.

### 24.5. Consolidado final

| Clase | Pruebas | Fallos | Errores | Omitidas |
|---|---:|---:|---:|---:|
| ReservaServiceTest | 10 | 0 | 0 | 0 |
| JwtConfigTest | 4 | 0 | 0 | 0 |
| SecurityConfigTest | 3 | 0 | 0 | 0 |
| VeranumCorereservaApplicationTests | 1 | 0 | 0 | 0 |
| TOTAL | 18 | 0 | 0 | 0 |

```text
[INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Resultado: 100% de las pruebas implementadas aprobadas.

Este porcentaje no representa cobertura total del código fuente ni una evaluación exhaustiva de seguridad.

---

## 25. Ejecutar pruebas automatizadas

### Pruebas de ReservaService

```powershell
.\mvnw.cmd test "-Dtest=ReservaServiceTest"
```

### Pruebas JWT

```powershell
.\mvnw.cmd test "-Dtest=JwtConfigTest"
```

### Pruebas de seguridad HTTP

```powershell
.\mvnw.cmd test "-Dtest=SecurityConfigTest"
```

### Ejecutar todas las pruebas

```powershell
.\mvnw.cmd test
```

Para ejecutar contextLoads se requiere una base de datos accesible y una clave JWT configurada.

Hibernate puede actualizar el esquema durante la inicialización, por lo que deben utilizarse bases de datos de desarrollo o pruebas.

### Informes de pruebas

```text
target/surefire-reports/
```

Maven Surefire genera informes de resultados en formato TXT y XML.

Revisar los informes antes de compartirlos para evitar publicar información sensible del entorno.

---

## 26. Requisitos de ejecución

- Java 17.
- MySQL.
- Maven Wrapper incluido.
- Base de datos veranum_reserva.
- Variable JWT_SECRET configurada.
- Core Usuario disponible en el puerto 8081 para autenticación y validación de usuarios.
- Core Habitación disponible en el puerto 8083 para las operaciones que requieren consultar habitaciones.

### Verificar Java

```powershell
java -version
```

### Verificar Maven

```powershell
.\mvnw.cmd -version
```

### Configurar Java si es necesario

Adaptar la ruta al JDK instalado:

```powershell
$env:JAVA_HOME = "C:\ruta\a\jdk-17"
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
```

### Verificar conectividad

```powershell
Test-NetConnection localhost -Port 3306
Test-NetConnection localhost -Port 8081
Test-NetConnection localhost -Port 8083
```

---

## 27. Compilación mediante Maven

Antes de ejecutar clean, detener cualquier instancia de Core Reserva que esté utilizando archivos de la carpeta target.

### Compilar

```powershell
.\mvnw.cmd clean compile
```

### Generar JAR

```powershell
.\mvnw.cmd clean package
```

### Ciclo completo

```powershell
.\mvnw.cmd clean install
```

Este comando realiza:

```text
clean
  ↓
compile
  ↓
test
  ↓
package
  ↓
verify
  ↓
install
```

### Resultado comprobado

```text
Archivos fuente compilados: 19
Archivos de pruebas compilados: 4
Pruebas ejecutadas: 18
Fallos: 0
Errores: 0
Omitidas: 0
BUILD SUCCESS
```

Fecha de ejecución:

```text
29-11-2026
14:39:52
UTC-3
```

Tiempo total:

```text
29,298 segundos
```

---

## 28. Artefacto JAR

Ubicación:

```text
target/veranum_corereserva-0.0.1-SNAPSHOT.jar
```

Archivos generados:

| Archivo | Tamaño informado |
|---|---:|
| veranum_corereserva-0.0.1-SNAPSHOT.jar | 61,91 MB |
| veranum_corereserva-0.0.1-SNAPSHOT.jar.original | 0,04 MB |

El archivo JAR principal contiene las dependencias empaquetadas de Spring Boot.

El archivo .jar.original corresponde al artefacto anterior al reempaquetado.

### Verificar existencia

```powershell
Test-Path .\target\veranum_corereserva-0.0.1-SNAPSHOT.jar
```

Resultado:

```text
True
```

---

## 29. Ejecutar el microservicio

Cargar JWT_SECRET antes de iniciar el servicio.

### Mediante Spring Boot

```powershell
.\mvnw.cmd spring-boot:run
```

### Mediante archivo JAR

```powershell
java -jar .\target\veranum_corereserva-0.0.1-SNAPSHOT.jar
```

Utilizar solo uno de los métodos de ejecución para evitar conflictos en el puerto 8082.

### Resultado comprobado

```text
Spring Boot 4.1.1
Java 17.0.19

HikariPool-1 - Start completed.

Tomcat started on port 8082 (http)

Started VeranumCorereservaApplication in 12.959 seconds
```

### Verificar puerto

Desde una segunda terminal:

```powershell
Test-NetConnection localhost -Port 8082
```

Resultado esperado:

```text
TcpTestSucceeded : True
```

---

## 30. Verificación funcional del JAR

### Solicitud sin JWT

```powershell
curl.exe -i http://localhost:8082/api/v1/reservas
```

Resultado comprobado:

```text
HTTP/1.1 401
```

```json
{
  "codigo": 401,
  "mensaje": "Token ausente, invalido o expirado",
  "error": true,
  "data": null
}
```

### Generar JWT ADMIN mediante PowerShell

```powershell
$credencial = Get-Credential `
    -UserName "11111111-1" `
    -Message "Ingrese la contraseña del ADMIN"

$tokenAdmin = $null
$respuesta = $null

try {

    $body = @{
        rut = $credencial.UserName
        password = $credencial.GetNetworkCredential().Password
    } | ConvertTo-Json

    $respuesta = Invoke-RestMethod `
        -Uri "http://localhost:8081/api/v1/auth/login" `
        -Method Post `
        -ContentType "application/json" `
        -Body $body `
        -ErrorAction Stop

    $tokenAdmin = $respuesta.data.token

    if (-not $tokenAdmin) {
        throw "No se pudo obtener el JWT"
    }

    $respuesta.data |
        Select-Object rut, rol, tipo, expiraEn

} finally {

    Remove-Variable body, credencial, respuesta `
        -ErrorAction SilentlyContinue
}
```

### Consultar reservas autenticadas

En la misma terminal:

```powershell
$respuestaReservas = Invoke-RestMethod `
    -Uri "http://localhost:8082/api/v1/reservas" `
    -Method Get `
    -Headers @{
        Authorization = "Bearer $tokenAdmin"
    } `
    -ErrorAction Stop

$respuestaReservas |
    Select-Object codigo, mensaje, error

@($respuestaReservas.data).Count
```

Resultado comprobado:

```text
codigo: 200
mensaje: Listado de reservas
error: false
cantidad de registros: 6
```

La cantidad corresponde al momento de la verificación y puede cambiar según las reservas almacenadas.

Eliminar las variables temporales al finalizar:

```powershell
Remove-Variable tokenAdmin, respuestaReservas `
    -ErrorAction SilentlyContinue
```

---

## 31. Verificación de persistencia

Consulta ejecutada mediante HeidiSQL:

```sql
USE veranum_reserva;

SELECT
    id,
    rut_usuario,
    habitacion_id,
    fecha_ingreso,
    fecha_salida,
    cantidad_huespedes,
    costo_total,
    estado
FROM reservas
ORDER BY id;
```

Resultado comprobado después de las pruebas y de la ejecución del JAR:

| ID | Habitación | Costo total | Estado |
|---:|---:|---:|---|
| 1 | 1 | 90000 | CONFIRMADA |
| 2 | 4 | 190000 | CONFIRMADA |
| 3 | 1 | 90000 | CANCELADA |
| 4 | 1 | 135000 | CONFIRMADA |
| 6 | 1 | 90000 | CONFIRMADA |
| 7 | 1 | 90000 | CONFIRMADA |

```text
Total de registros: 6
Confirmadas: 5
Canceladas: 1
```

Se comprobó la coincidencia entre los registros devueltos por la API y los almacenados en MySQL.

---

## 32. Evidencias de funcionamiento

| Evidencia | Resultado |
|---|---|
| Compilación limpia | Correcta |
| Pruebas unitarias | 10/10 |
| Validación JWT | 4/4 |
| Autorización HTTP | 3/3 |
| Carga de contexto | 1/1 |
| Total de pruebas | 18/18 |
| Maven clean install | BUILD SUCCESS |
| Generación del JAR | Correcta |
| Ejecución del JAR | Correcta |
| Conexión MySQL | Correcta |
| Puerto 8082 | Disponible |
| GET sin JWT | 401 |
| GET con JWT ADMIN | 200 |
| Persistencia | 6 registros coincidentes |
| Swagger con autenticación | Correcto |

Las capturas de Postman, Swagger, PowerShell y HeidiSQL pueden incorporarse posteriormente como evidencias gráficas, ocultando cualquier credencial o token.

---

## 33. Clonar desde GitHub

Repositorio:

```text
https://github.com/ViktorD30/veranum_corereserva
```

Clonar:

```powershell
git clone https://github.com/ViktorD30/veranum_corereserva.git
cd veranum_corereserva
```

Seleccionar la rama que contenga la implementación JWT.

Configurar:

- Java 17.
- Base de datos.
- Variables de entorno.
- Microservicios dependientes.

Ejecutar:

```powershell
.\mvnw.cmd clean install
```

Posteriormente:

```powershell
java -jar .\target\veranum_corereserva-0.0.1-SNAPSHOT.jar
```

---

## 34. Estrategia Git

Ramas utilizadas durante el desarrollo:

```text
main
develop
feature/corereserva
feature/jwt-security
```

### Responsabilidades

| Rama | Función |
|---|---|
| main | Versión estable |
| develop | Integración de funcionalidades |
| feature/corereserva | Desarrollo funcional anterior |
| feature/jwt-security | Implementación JWT y seguridad |

### Flujo previsto de integración

```text
feature/jwt-security
        ↓
     develop
        ↓
       main
```

Antes de realizar commit y push se deben revisar los archivos modificados y comprobar que no existan credenciales reales en el repositorio.

---

## 35. Protección de información sensible

No publicar:

- JWT_SECRET real.
- Tokens JWT.
- Contraseñas.
- Hashes de contraseñas de usuarios reales.
- Archivos .env privados.
- Archivos temporales que contengan credenciales.
- Capturas con tokens visibles.
- Logs sensibles.
- Artefactos generados en target.

Las claves ficticias utilizadas en JwtConfigTest y SecurityConfigTest son exclusivas de pruebas automatizadas.

No deben utilizarse como claves reales de los microservicios.

---

## 36. Consideraciones y mejoras futuras

La implementación actual corresponde a un entorno de desarrollo y evaluación local.

Para un despliegue productivo se recomienda considerar:

- HTTPS para la comunicación entre microservicios.
- Gestión centralizada y rotación de claves.
- Firma JWT asimétrica.
- Revocación de tokens.
- Validación de audiencia JWT.
- Credenciales de base de datos con permisos limitados.
- Migraciones controladas de esquemas.
- Circuit breakers y tiempos de espera HTTP.
- Pruebas de concurrencia de reservas.
- Control de integridad distribuida entre Reserva y Pago.
- Medición de cobertura de código.
- Bases de datos aisladas para pruebas.
- Evaluación de BigDecimal para importes monetarios.
- Revisión de spring.jpa.open-in-view.
- Seguridad JWT en los microservicios restantes.

La validación local de JWT no comprueba en cada solicitud si el usuario sigue habilitado. Un token previamente emitido puede continuar siendo válido hasta su expiración.

La comprobación actual de fechas tampoco garantiza por sí sola la ausencia de reservas duplicadas ante solicitudes concurrentes.

---

## 37. Conclusión

Veranum Core Reserva implementa la gestión de reservas mediante una arquitectura por capas, persistencia MySQL y comunicación HTTP entre microservicios.

Se incorporó seguridad mediante Spring Security, JWT, autorización por roles y control de propiedad de reservas.

El funcionamiento se comprobó mediante pruebas manuales, Swagger, Postman, JUnit, Mockito, MockMvc y verificaciones directas en MySQL.

Resultado final:

```text
IMPLEMENTACION JWT          COMPLETADA
AUTORIZACION RBAC           COMPLETADA
CONTROL DE PROPIEDAD        COMPLETADO
PRUEBAS AUTOMATIZADAS       18/18
MAVEN CLEAN INSTALL         BUILD SUCCESS
EJECUCION JAR               CORRECTA
PERSISTENCIA MYSQL          VERIFICADA
```

Proyecto desarrollado para el sistema hotelero **Veranum Core**.

---

# Integración asíncrona con AWS - EP3

## Objetivo

Generar comprobantes digitales de reservas mediante una arquitectura
orientada a eventos, utilizando Amazon SQS, AWS Lambda y Amazon S3.

## Arquitectura

```text
Cliente / Postman
        |
        v
Core Reserva - Spring Boot / JWT
        |
        v
Persistencia MySQL
        |
        v
ReservaEventPublisher - AWS SDK Java
        |
        v
Amazon SQS
        |
        v
AWS Lambda - Python
        |
        +----> Amazon S3
        |
        +----> Amazon CloudWatch
```

## Servicios AWS

| Servicio | Recurso |
|---|---|
| Amazon SQS | veranum-reservas-queue |
| AWS Lambda | veranum-procesar-reserva |
| Amazon S3 | veranum-comprobantes-ep3 |
| CloudWatch | /aws/lambda/veranum-procesar-reserva |
| Región | us-east-1 |

## Productor de eventos

Core Reserva utiliza AWS SDK for Java 2.x para publicar mensajes.

La clase ReservaEvent representa el evento RESERVA_CREADA.

ReservaEventPublisher publica el evento después de confirmar
la transacción de persistencia mediante TransactionalEventListener
con TransactionPhase.AFTER_COMMIT.

## Configuración externa

| Variable | Propósito |
|---|---|
| AWS_PROFILE | Perfil local de credenciales AWS |
| AWS_REGION | Región de los recursos |
| AWS_SQS_ENABLED | Habilita la integración SQS |
| AWS_SQS_QUEUE_URL | URL de la cola |
| JWT_SECRET | Clave compartida para validación JWT |

Las credenciales temporales de AWS Academy deben mantenerse fuera
del repositorio. En infraestructura AWS se puede utilizar un rol
de instancia autorizado.

## Ejecutar con SQS habilitado

```powershell
$env:JWT_SECRET = [Environment]::GetEnvironmentVariable("JWT_SECRET", "User")
$env:AWS_PROFILE = "veranum-ep3"
$env:AWS_REGION = "us-east-1"
$env:AWS_SQS_ENABLED = "true"
$env:AWS_SQS_QUEUE_URL = Read-Host "URL de Amazon SQS"

java -jar .\target\veranum_corereserva-0.0.1-SNAPSHOT.jar
```

## Mensaje publicado en SQS

```json
{
    "eventoId": "reserva-8-creada",
    "tipoEvento": "RESERVA_CREADA",
    "reservaId": 8,
    "habitacionId": 1,
    "fechaIngreso": "2026-12-28",
    "fechaSalida": "2026-12-30",
    "cantidadHuespedes": 1,
    "costoTotal": 90000,
    "estado": "CONFIRMADA",
    "prueba": false
}
```

Los eventos no contienen contraseñas, JWT, RUT ni credenciales AWS.

## Función serverless

El código fuente se encuentra en:

```text
serverless/lambda_function.py
```

Los parámetros de referencia del entorno AWS se encuentran en:

```text
serverless/config.json
```

Este archivo JSON documenta la configuración y no constituye por sí
solo una plantilla de infraestructura desplegable.

Lambda recibe mensajes desde SQS, genera un comprobante JSON,
lo almacena en S3 y registra el resultado en CloudWatch.

## Resultado de la integración

| Verificación | Resultado |
|---|---|
| Solicitud autenticada desde Postman | HTTP 201 Created |
| Reserva registrada | ID 8 |
| Estado | CONFIRMADA |
| Persistencia MySQL | Correcta |
| Publicación SQS desde Java | Correcta |
| Ejecución automática Lambda | Correcta |
| Almacenamiento S3 | Correcto |
| Registros CloudWatch | Correctos |

Comprobante generado:

```text
comprobantes/reserva-8-creada.json
```

## Pruebas automatizadas

| Clase | Pruebas aprobadas |
|---|---:|
| JwtConfigTest | 4 |
| SecurityConfigTest | 3 |
| ReservaServiceTest | 10 |
| ReservaEventPublisherTest | 2 |
| VeranumCorereservaApplicationTests | 1 |
| Total | 20 |

```text
Tests run: 20
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS
```

Las pruebas del productor utilizan Mockito y no requieren publicar
mensajes reales en AWS.

## Limitaciones

La publicación en SQS se realiza después del commit de MySQL.
El envío es síncrono, mientras que el procesamiento mediante
Lambda es asíncrono.

Si falla la publicación, la reserva permanece almacenada y el error
se registra en los logs. Una futura implementación de Transactional
Outbox permitiría recuperar eventos pendientes de publicación.

La cola Standard admite entregas duplicadas. El comprobante utiliza
una clave estable basada en el identificador del evento para evitar
generar archivos con nombres diferentes ante un reprocesamiento.

## Indicadores de evaluación relacionados

- IE10: implementación de función serverless.
- IE11: creación y utilización de una cola cloud.
- IE13: integración de la función con servicios AWS.
- IE14: comunicación entre productor y consumidor.
- IE15: evidencia de integración de extremo a extremo del flujo de reservas.
