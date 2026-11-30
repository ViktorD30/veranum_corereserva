package com.veranum.corereserva;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:veranum_reserva_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.sql.init.mode=never",
    "spring.jpa.defer-datasource-initialization=false",
    "jwt.secret=0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
    "jwt.expiration-seconds=3600",
    "usuario.service.base-url=http://localhost:8081",
    "habitacion.service.base-url=http://localhost:8083",
    "veranum.aws.sqs.enabled=false",
    "veranum.aws.sqs.region=us-east-1",
    "veranum.aws.sqs.queue-url="
})
class VeranumCorereservaApplicationTests {

    @Test
    void contextLoads() {
    }

}