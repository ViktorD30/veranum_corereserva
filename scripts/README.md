# Despliegue automatizado de Core Reserva

## Objetivo

Automatizar la compilacion, pruebas, construccion Docker,
publicacion en Amazon ECR y despliegue en Docker Swarm.

## Componentes

- Java 17 y Spring Boot.
- Maven, JUnit y Mockito.
- GitHub Actions.
- Amazon ECR.
- AWS Systems Manager.
- Docker Swarm.

## Instalacion en el Manager

    bash -n scripts/veranum-deploy-corereserva.sh

    sudo install -o root -g root -m 0755 \
      scripts/veranum-deploy-corereserva.sh \
      /usr/local/sbin/veranum-deploy-corereserva.sh

## Ejecucion

    sudo /usr/local/sbin/veranum-deploy-corereserva.sh \
      sha256:DIGEST_DE_LA_IMAGEN

El digest debe corresponder a una imagen publicada
en el repositorio ECR veranum-corereserva.

GitHub Actions ejecuta el script mediante AWS SSM.

## Validaciones

- Autenticacion en Amazon ECR.
- Identificacion de la imagen anterior.
- Actualizacion del servicio veranum-cloud_corereserva.
- Verificacion de replicas.
- Verificacion HTTP del puerto 8082.
- Recuperacion ante fallos de despliegue.

## Integracion entre servicios

Core Reserva conserva sus conexiones con Core Usuario,
Core Habitacion y la base de datos MySQL.

La comunicacion asincrona utiliza Amazon SQS,
AWS Lambda y Amazon S3.

Las credenciales y configuraciones sensibles deben
proporcionarse externamente.

## Pruebas automatizadas

- JwtConfigTest: 4 pruebas.
- SecurityConfigTest: 3 pruebas.
- ReservaEventPublisherTest: 2 pruebas.
- ReservaServiceTest: 10 pruebas.
- Contexto Spring Boot: 1 prueba.

Total validado localmente: 20 pruebas exitosas.

## Consideraciones

La estrategia stop-first puede provocar una interrupcion
temporal durante la actualizacion.

El rollback no recupera modificaciones en la base de datos.

El mecanismo de rollback nativo de Docker Swarm fue
validado previamente mediante un servicio aislado.

El pipeline de Core Reserva esta pendiente de validacion.

La referencia del stack YAML debe sincronizarse despues
de cada despliegue exitoso.
