
package com.veranum.corereserva.config;

import com.veranum.corereserva.controller.ReservaController;
import com.veranum.corereserva.service.ReservaService;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;

import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.SecretKey;

import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas automatizadas de autenticación JWT
 * y autorización HTTP del microservicio de reservas.
 *
 * Utiliza la configuración real de Spring Security,
 * tokens firmados con una clave ficticia y un
 * ReservaService simulado mediante Mockito.
 *
 * No requiere conexiones reales a MySQL
 * ni a otros microservicios.
 */
@WebMvcTest(
        controllers = ReservaController.class,
        properties = {
                "jwt.secret=CLAVE_FICTICIA_SOLO_PARA_TESTS_1234567890"
        }
)
@Import({
        SecurityConfig.class,
        JwtConfig.class
})
class SecurityConfigTest {

    // =====================================================
    // COMPONENTES DE PRUEBA
    // =====================================================

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SecretKey secretKey;

    @MockitoBean
    private ReservaService reservaService;

    // =====================================================
    // DATOS EXCLUSIVOS PARA PRUEBAS
    // =====================================================

    private static final String ENDPOINT =
            "/api/v1/reservas";

    private static final String ISSUER =
            "veranum-coreusuario";

    private static final String RUT_ADMIN =
            "11111111-1";

    private static final String RUT_CLIENTE =
            "12345678-9";

    // =====================================================
    // PRUEBA 1: SOLICITUD SIN JWT
    // =====================================================

    @Test
    @DisplayName("Rechazar listado de reservas sin JWT")
    void rechazarSolicitudSinJwt() throws Exception {

        // Act y Assert
        mockMvc.perform(
                        get(ENDPOINT)
                                .accept(MediaType.APPLICATION_JSON)
                )

                .andExpect(status().isUnauthorized())

                .andExpect(
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_JSON
                        )
                )

                .andExpect(
                        jsonPath("$.codigo").value(401)
                )

                .andExpect(
                        jsonPath("$.mensaje").value(
                                "Token ausente, invalido o expirado"
                        )
                )

                .andExpect(
                        jsonPath("$.error").value(true)
                );

        // El servicio no debe ejecutarse.
        verifyNoInteractions(reservaService);
    }

    // =====================================================
    // PRUEBA 2: ADMIN AUTORIZADO
    // =====================================================

    @Test
    @DisplayName("Permitir al ADMIN listar todas las reservas")
    void permitirListadoReservasAdmin() throws Exception {

        // Arrange
        String token = crearToken(
                RUT_ADMIN,
                "ADMIN"
        );

        when(reservaService.obtenerTodas())
                .thenReturn(List.of());

        // Act y Assert
        mockMvc.perform(
                        get(ENDPOINT)

                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token
                                )

                                .accept(MediaType.APPLICATION_JSON)
                )

                .andExpect(status().isOk())

                .andExpect(
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_JSON
                        )
                )

                .andExpect(
                        jsonPath("$.codigo").value(200)
                )

                .andExpect(
                        jsonPath("$.mensaje").value(
                                "Listado de reservas"
                        )
                )

                .andExpect(
                        jsonPath("$.error").value(false)
                )

                .andExpect(
                        jsonPath("$.data").isArray()
                )

                .andExpect(
                        jsonPath("$.data").isEmpty()
                );

        // El servicio debe ejecutarse una sola vez.
        verify(reservaService, times(1))
                .obtenerTodas();
    }

    // =====================================================
    // PRUEBA 3: CLIENTE SIN PERMISOS
    // =====================================================

    @Test
    @DisplayName("Rechazar listado general de reservas al CLIENTE")
    void rechazarListadoReservasCliente() throws Exception {

        // Arrange
        String token = crearToken(
                RUT_CLIENTE,
                "CLIENTE"
        );

        // Act y Assert
        mockMvc.perform(
                        get(ENDPOINT)

                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        "Bearer " + token
                                )

                                .accept(MediaType.APPLICATION_JSON)
                )

                .andExpect(status().isForbidden())

                .andExpect(
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_JSON
                        )
                )

                .andExpect(
                        jsonPath("$.codigo").value(403)
                )

                .andExpect(
                        jsonPath("$.mensaje").value(
                                "No tienes permisos para realizar esta operacion"
                        )
                )

                .andExpect(
                        jsonPath("$.error").value(true)
                );

        // Spring Security debe impedir
        // que se ejecute el servicio.
        verifyNoInteractions(reservaService);
    }

    // =====================================================
    // MÉTODO AUXILIAR PARA GENERAR JWT DE PRUEBA
    // =====================================================

    private String crearToken(
            String rut,
            String rol
    ) throws JOSEException {

        Instant ahora = Instant.now();

        JWTClaimsSet claims =
                new JWTClaimsSet.Builder()

                        .issuer(ISSUER)

                        .subject(rut)

                        .claim("rol", rol)

                        .issueTime(
                                Date.from(ahora)
                        )

                        .expirationTime(
                                Date.from(
                                        ahora.plusSeconds(3600)
                                )
                        )

                        .build();

        SignedJWT signedJWT = new SignedJWT(
                new JWSHeader(JWSAlgorithm.HS256),
                claims
        );

        signedJWT.sign(
                new MACSigner(
                        secretKey.getEncoded()
                )
        );

        return signedJWT.serialize();
    }
}
