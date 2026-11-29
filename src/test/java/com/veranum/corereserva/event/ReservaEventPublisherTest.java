package com.veranum.corereserva.event;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;
import software.amazon.awssdk.services.sqs.model.SqsException;

import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReservaEventPublisherTest {

    private final SqsClient sqsClient = mock(SqsClient.class);

    private final String queueUrl =
        "https://sqs.us-east-1.amazonaws.com/000000000000/prueba";

    private final ReservaEventPublisher publisher =
        new ReservaEventPublisher(sqsClient, queueUrl);

    private ReservaEvent evento() {

        return new ReservaEvent(
            "reserva-99-creada",
            "RESERVA_CREADA",
            99L,
            1L,
            "2027-01-10",
            "2027-01-12",
            1,
            90000.0,
            "CONFIRMADA",
            false
        );
    }

    @Test
    void publicarEventoCorrectamente() {

        when(sqsClient.sendMessage(any(SendMessageRequest.class)))
            .thenReturn(
                SendMessageResponse.builder()
                    .messageId("mensaje-prueba")
                    .build()
            );

        publisher.publicar(evento());

        ArgumentCaptor<SendMessageRequest> captor =
            ArgumentCaptor.forClass(SendMessageRequest.class);

        verify(sqsClient).sendMessage(captor.capture());

        SendMessageRequest request = captor.getValue();

        assertEquals(queueUrl, request.queueUrl());

        var json = JsonMapper.builder().build()
            .readTree(request.messageBody());

        assertEquals(
            "RESERVA_CREADA",
            json.get("tipoEvento").asString()
        );

        assertEquals(99L, json.get("reservaId").asLong());
        assertEquals(90000.0, json.get("costoTotal").asDouble());

        assertFalse(json.has("rutUsuario"));
        assertFalse(json.has("token"));
        assertFalse(json.has("password"));
    }

    @Test
    void manejarErrorDePublicacion() {

        when(sqsClient.sendMessage(any(SendMessageRequest.class)))
            .thenThrow(
                SqsException.builder()
                    .message("Error simulado")
                    .build()
            );

        assertDoesNotThrow(
            () -> publisher.publicar(evento())
        );
    }
}
