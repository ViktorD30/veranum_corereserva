
package com.veranum.corereserva.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.client.JdkClientHttpRequestFactory;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.web.client.RestClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.util.Objects;

@Configuration
public class RestClientConfig {


    @Bean
    public RestClient.Builder restClientBuilder() {

        return RestClient.builder();
    }


    @Bean("usuarioRestClient")
    public RestClient usuarioRestClient(
            RestClient.Builder builder,
            @Value("${usuario.service.base-url}") String baseUrl) {

        return crearRestClient(builder, baseUrl);
    }


    @Bean("habitacionRestClient")
    public RestClient habitacionRestClient(
            RestClient.Builder builder,
            @Value("${habitacion.service.base-url}") String baseUrl) {

        return crearRestClient(builder, baseUrl);
    }

    private RestClient crearRestClient(
            RestClient.Builder builder,
            String baseUrl) {

        URI destinoAutorizado = URI.create(baseUrl);

        HttpClient httpClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();

        return builder.clone()

                .baseUrl(baseUrl)

                .requestFactory(
                        new JdkClientHttpRequestFactory(httpClient)
                )

                .requestInterceptor((request, body, execution) -> {

                    URI destino = request.getURI();


                    if (!Objects.equals(
                                destino.getScheme(),
                                destinoAutorizado.getScheme())
                            || !Objects.equals(
                                destino.getHost(),
                                destinoAutorizado.getHost())
                            || destino.getPort()
                                != destinoAutorizado.getPort()) {

                        throw new AccessDeniedException(
                                "Destino del microservicio no autorizado"
                        );
                    }

                    Authentication authentication =
                            SecurityContextHolder
                                    .getContext()
                                    .getAuthentication();

                    if (authentication instanceof JwtAuthenticationToken jwtAuthentication
                            && jwtAuthentication.isAuthenticated()) {

                        String token = jwtAuthentication
                                .getToken()
                                .getTokenValue();

                        request.getHeaders()
                                .setBearerAuth(token);

                    } else {

                        throw new AccessDeniedException(
                                "No existe un JWT autenticado para realizar la solicitud"
                        );
                    }

                    return execution.execute(
                            request,
                            body
                    );
                })

                .build();
    }
}
