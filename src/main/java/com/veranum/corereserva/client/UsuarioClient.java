
package com.veranum.corereserva.client;

import com.veranum.corereserva.dto.ApiResponse;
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
public class UsuarioClient {

    private final RestClient restClient;

    public UsuarioClient(
            @Qualifier("usuarioRestClient")
            RestClient restClient) {

        this.restClient = restClient;
    }


    public boolean validarUsuarioParaReserva(String rut) {

        try {

            ResponseEntity<ApiResponse<Boolean>> response =
                    restClient.get()

                            .uri(
                                    "/api/v1/usuarios/validar-reserva/{rut}",
                                    rut
                            )

                            .retrieve()

                            .toEntity(
                                    new ParameterizedTypeReference<ApiResponse<Boolean>>() {
                                    }
                            );

            ApiResponse<Boolean> respuesta =
                    response.getBody();

            // Validar la respuesta del microservicio
            if (!response.getStatusCode().is2xxSuccessful()
                    || respuesta == null
                    || respuesta.isError()
                    || respuesta.getData() == null) {

                throw new MicroservicioException(
                        HttpStatus.BAD_GATEWAY,
                        "Respuesta inválida del microservicio de usuarios"
                );
            }

            return Boolean.TRUE.equals(
                    respuesta.getData()
            );


        } catch (RestClientResponseException ex) {

            int status = ex.getStatusCode().value();

            switch (status) {

                case 400:
                    throw new BusinessException(
                            "El usuario no está habilitado para realizar reservas"
                    );

                case 401:
                    throw new MicroservicioException(
                            HttpStatus.UNAUTHORIZED,
                            "El microservicio de usuarios rechazó el token JWT"
                    );

                case 403:
                    throw new MicroservicioException(
                            HttpStatus.FORBIDDEN,
                            "No tienes permisos para validar este usuario"
                    );

                case 404:
                    throw new ResourceNotFoundException(
                            "El usuario solicitado no existe"
                    );

                case 503:
                    throw new MicroservicioException(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            "El microservicio de usuarios no está disponible"
                    );

                default:
                    throw new MicroservicioException(
                            HttpStatus.BAD_GATEWAY,
                            "Error en la respuesta del microservicio de usuarios"
                    );
            }

        } catch (ResourceAccessException ex) {

            throw new MicroservicioException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "No fue posible comunicarse con el microservicio de usuarios"
            );


        } catch (RestClientException ex) {

            throw new MicroservicioException(
                    HttpStatus.BAD_GATEWAY,
                    "No fue posible procesar la respuesta del microservicio de usuarios"
            );
        }
    }
}
