# Veranum Core Reserva

Microservicio encargado de la gestión de reservas del sistema hotelero **Veranum Core**.

Permite crear, consultar, actualizar, cancelar y eliminar reservas. Para aplicar sus reglas de negocio se comunica mediante HTTP con los microservicios de usuarios y habitaciones.

## Tecnologías utilizadas

- Java 17
- Spring Boot 4.1.1
- Spring Web
- Spring Data JPA
- Hibernate
- Bean Validation
- MySQL
- Maven
- RestClient
- Springdoc OpenAPI / Swagger UI
- Postman
- Git y GitHub

## Arquitectura

El microservicio utiliza una arquitectura por capas:

```text
controller
    ↓
service
    ↓
repository
    ↓
MySQL
```

Además se comunica con otros microservicios:

```text
                    ┌──────────────────────┐
                    │ veranum_coreusuario  │
                    │       :8081          │
                    └──────────▲───────────┘
                               │
                               │ HTTP
                               │
Postman → corereserva :8082 ───┤
                               │
                               │ HTTP
                               ▼
                    ┌──────────────────────┐
                    │corehabitacion :8083 │
                    └──────────────────────┘
```

Reserva no accede directamente a las bases de datos de Usuario o Habitación.

Cada microservicio mantiene su propia base de datos.

## Puerto

```text
8082
```

URL base:

```text
http://localhost:8082
```

## Base de datos

Base utilizada:

```text
veranum_reserva
```

Configuración:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/veranum_reserva?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:}
```

Hibernate administra las tablas mediante:

```properties
spring.jpa.hibernate.ddl-auto=update
```

## Comunicación entre microservicios

### Usuario

```properties
usuario.service.base-url=${USUARIO_SERVICE_BASE_URL:http://localhost:8081}
```

Reserva valida al usuario mediante:

```http
GET /api/v1/usuarios/validar-reserva/{rut}
```

### Habitación

```properties
habitacion.service.base-url=${HABITACION_SERVICE_BASE_URL:http://localhost:8083}
```

Reserva consulta la habitación mediante:

```http
GET /api/v1/habitaciones/{id}
```

## Entidad Reserva

La entidad principal contiene:

| Campo | Descripción |
|---|---|
| id | Identificador único |
| rutUsuario | RUT del usuario |
| habitacionId | ID de la habitación |
| fechaIngreso | Fecha de ingreso |
| fechaSalida | Fecha de salida |
| cantidadHuespedes | Número de huéspedes |
| costoTotal | Valor total calculado |
| estado | Estado de la reserva |

## Estados

Las reservas utilizan principalmente:

```text
CONFIRMADA
CANCELADA
```

## Reglas de negocio

Antes de crear una reserva se valida:

- Formato del RUT.
- Existencia y habilitación del usuario.
- Que el usuario pueda realizar reservas.
- Fecha de ingreso válida.
- Fecha de salida posterior al ingreso.
- Existencia de la habitación.
- Capacidad de huéspedes.
- Disponibilidad durante las fechas seleccionadas.
- Superposición con otras reservas.
- Cálculo automático del costo total.

El costo se calcula utilizando:

```text
cantidad de noches × precio de la habitación
```

Ejemplo:

```text
2 noches × $45.000 = $90.000
```

## Endpoints

### Crear reserva

```http
POST /api/v1/reservas
```

Ejemplo:

```json
{
  "rutUsuario": "12345678-9",
  "fechaIngreso": "2026-11-20",
  "fechaSalida": "2026-11-22",
  "habitacionId": 1,
  "cantidadHuespedes": 1
}
```

Respuesta esperada:

```text
201 Created
```

### Listar reservas

```http
GET /api/v1/reservas
```

### Buscar reserva por ID

```http
GET /api/v1/reservas/{id}
```

Ejemplo:

```http
GET /api/v1/reservas/1
```

### Buscar reservas por usuario

```http
GET /api/v1/reservas/usuario/{rut}
```

Ejemplo:

```http
GET /api/v1/reservas/usuario/12345678-9
```

### Actualizar reserva

```http
PUT /api/v1/reservas/{id}
```

### Cancelar reserva

```http
PUT /api/v1/reservas/{id}/cancelar
```

La reserva cambia su estado a:

```text
CANCELADA
```

### Eliminar reserva

```http
DELETE /api/v1/reservas/{id}
```

## Formato estándar de respuesta

Ejemplo exitoso:

```json
{
  "codigo": 200,
  "mensaje": "Reserva encontrada",
  "error": false,
  "data": {}
}
```

Ejemplo de error:

```json
{
  "codigo": 404,
  "mensaje": "Reserva no encontrada",
  "error": true,
  "data": null
}
```

## Swagger / OpenAPI

Swagger UI:

```text
http://localhost:8082/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8082/v3/api-docs
```

Swagger documenta los 7 endpoints:

```text
POST    /api/v1/reservas
GET     /api/v1/reservas
GET     /api/v1/reservas/{id}
GET     /api/v1/reservas/usuario/{rut}
PUT     /api/v1/reservas/{id}
PUT     /api/v1/reservas/{id}/cancelar
DELETE  /api/v1/reservas/{id}
```

## Pruebas realizadas

Se comprobaron funcionalmente:

| Prueba | Resultado |
|---|---|
| Crear reserva válida | 201 Created |
| Listar reservas | 200 OK |
| Integración Reserva → Usuario | Correcta |
| Integración Reserva → Habitación | Correcta |
| Cálculo de costo total | Correcto |
| Persistencia en MySQL | Correcta |
| Reserva utilizada desde corepago | Correcta |
| Swagger UI | Correcto |
| OpenAPI JSON | Correcto |

## Requisitos

- Java 17.
- MySQL.
- Maven Wrapper incluido.
- Base `veranum_reserva`.
- Usuario funcionando en puerto 8081.
- Habitación funcionando en puerto 8083 para crear o actualizar reservas.

## Crear base de datos

```sql
CREATE DATABASE veranum_reserva;
```

Las tablas son administradas automáticamente por Hibernate.

## Configurar Java 17

Comprobar:

```powershell
java -version
```

Si es necesario:

```powershell
$env:JAVA_HOME = "C:\Users\Usuario\.jdks\ms-17.0.19"
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
```

## Compilar

```powershell
.\mvnw.cmd clean compile
```

## Ejecutar pruebas

```powershell
.\mvnw.cmd test
```

## Generar JAR

```powershell
.\mvnw.cmd clean package
```

El JAR se genera en:

```text
target\veranum_corereserva-0.0.1-SNAPSHOT.jar
```

## Instalar con Maven

```powershell
.\mvnw.cmd install
```

## Ejecutar con Spring Boot

```powershell
.\mvnw.cmd spring-boot:run
```

## Ejecutar JAR

```powershell
java -jar .\target\veranum_corereserva-0.0.1-SNAPSHOT.jar
```

El servicio debe iniciar en:

```text
http://localhost:8082
```

## Clonar desde GitHub

```powershell
git clone https://github.com/ViktorD30/veranum_corereserva.git
cd veranum_corereserva
```

Luego:

```powershell
.\mvnw.cmd clean package
```

y:

```powershell
java -jar .\target\veranum_corereserva-0.0.1-SNAPSHOT.jar
```

## Estrategia Git

Ramas utilizadas:

```text
main
develop
feature/corereserva
```

Flujo:

```text
feature/corereserva
        ↓
develop
        ↓
main
```

## Relación con Veranum Core

```text
veranum_coreusuario      → 8081
veranum_corereserva      → 8082
veranum_corehabitacion   → 8083
veranum_corepago         → 8084
```

Reserva funciona como un punto central del flujo hotelero porque integra al usuario con la habitación y posteriormente puede ser utilizada por el microservicio de pagos.

## Estado

```text
CRUD de Reserva                  COMPLETADO
MySQL                            COMPLETADO
JPA / Hibernate                  COMPLETADO
Validaciones                     COMPLETADO
Reglas de negocio                COMPLETADO
Reserva → Usuario                COMPLETADO
Reserva → Habitación             COMPLETADO
Postman                          COMPLETADO
Swagger / OpenAPI                COMPLETADO
```

Proyecto desarrollado para el sistema **Veranum Core**.