package com.veranum.corereserva.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

import tools.jackson.databind.json.JsonMapper;

@Component
@ConditionalOnProperty(
    name = "veranum.aws.sqs.enabled",
    havingValue = "true"
)
public class ReservaEventPublisher {

    private static final Logger log =
        LoggerFactory.getLogger(ReservaEventPublisher.class);

    private final SqsClient sqsClient;
    private final String queueUrl;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public ReservaEventPublisher(
            SqsClient sqsClient,
            @Value("${veranum.aws.sqs.queue-url}") String queueUrl) {

        if (queueUrl == null || queueUrl.isBlank()) {
            throw new IllegalArgumentException(
                "AWS_SQS_QUEUE_URL no configurada"
            );
        }

        this.sqsClient = sqsClient;
        this.queueUrl = queueUrl;
    }

    @TransactionalEventListener(
        phase = TransactionPhase.AFTER_COMMIT
    )
    public void publicar(ReservaEvent evento) {

        try {

            String mensaje = jsonMapper.writeValueAsString(evento);

            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(mensaje)
                    .build();

            SendMessageResponse respuesta =
                    sqsClient.sendMessage(request);

            log.info(
                "Evento publicado en SQS: {} - MessageId: {}",
                evento.eventoId(),
                respuesta.messageId()
            );

        } catch (RuntimeException ex) {

            log.error(
                "Reserva confirmada, pero evento SQS no publicado: {} - {}",
                evento.eventoId(),
                ex.getClass().getSimpleName()
            );
        }
    }
}
