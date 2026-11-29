
package com.veranum.corereserva.client;

import com.veranum.corereserva.dto.ApiResponse;
import com.veranum.corereserva.dto.HabitacionResponse;
import com.veranum.corereserva.exception.BusinessException;
import com.veranum.corereserva.exception.MicroservicioException;
import com.veranum.corereserva.exception.ResourceNotFoundException;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.stereotype.Component;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;

@Component
public class HabitacionClient {

    private final RestClient restClient;

    public HabitacionClient(
            @Qualifier("habitacionRestClient")
            RestClient restClient) {

        this.restClient = restClient;
    }

    public HabitacionResponse obtenerHabitacion(Long id) {

        try {

            ResponseEntity<ApiResponse<HabitacionResponse>> response =
                    restClient.get()

                            .uri(
                                    "/api/v1/habitaciones/{id}",
                                    id
                            )

                            .retrieve()

                            .toEntity(
                                    new ParameterizedTypeReference<ApiResponse<HabitacionResponse>>() {
                                    }
                            );

            ApiResponse<HabitacionResponse> respuesta =
                    response.getBody();


            if (!response.getStatusCode().is2xxSuccessful()
                    || respuesta == null
                    || respuesta.isError()
                    || respuesta.getData() == null) {

                throw new MicroservicioException(
                        HttpStatus.BAD_GATEWAY,
                        "Respuesta inválida del microservicio de habitaciones"
                );
            }

            return respuesta.getData();

        } catch (RestClientResponseException ex) {

            int status = ex.getStatusCode().value();

            switch (status) {

                case 400:
                    throw new BusinessException(
                            "La solicitud de habitación contiene datos inválidos"
                    );

                case 401:
                    throw new MicroservicioException(
                            HttpStatus.UNAUTHORIZED,
                            "El microservicio de habitaciones rechazó el token JWT"
                    );

                case 403:
                    throw new MicroservicioException(
                            HttpStatus.FORBIDDEN,
                            "No tienes permisos para consultar esta habitación"
                    );

                case 404:
                    throw new ResourceNotFoundException(
                            "La habitación solicitada no existe"
                    );

                case 503:
                    throw new MicroservicioException(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            "El microservicio de habitaciones no está disponible"
                    );

                default:
                    throw new MicroservicioException(
                            HttpStatus.BAD_GATEWAY,
                            "Error en la respuesta del microservicio de habitaciones"
                    );
            }


        } catch (ResourceAccessException ex) {

            throw new MicroservicioException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No fue posible comunicarse con el microservicio de habitaciones"
            );


        } catch (RestClientException ex) {

            throw new MicroservicioException(
                    HttpStatus.BAD_GATEWAY,
                    "No fue posible procesar la respuesta del microservicio de habitaciones"
            );
        }
    }
}
