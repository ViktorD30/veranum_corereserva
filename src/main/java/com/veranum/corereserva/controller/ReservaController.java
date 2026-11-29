
package com.veranum.corereserva.controller;

import com.veranum.corereserva.dto.ApiResponse;
import com.veranum.corereserva.dto.ReservaRequest;
import com.veranum.corereserva.dto.ReservaResponse;
import com.veranum.corereserva.service.ReservaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(
        name = "Gestión de Reservas",
        description = "Operaciones para crear, consultar, actualizar, cancelar y eliminar reservas"
)
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(
            ReservaService reservaService) {

        this.reservaService = reservaService;
    }


    @Operation(
            summary = "Crear una reserva",
            description = "Crea una nueva reserva validando usuario, habitación, "
                    + "fechas, capacidad y disponibilidad. "
                    + "ADMIN y RECEPCIONISTA pueden crear reservas para terceros. "
                    + "CLIENTE solo puede crear sus propias reservas."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Reserva creada correctamente"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos o regla de negocio incumplida"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token JWT ausente, inválido, expirado o rechazado por una dependencia"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Permisos insuficientes o intento de crear una reserva para otro usuario"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Usuario o habitación no encontrada"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "502",
                    description = "Respuesta incorrecta de un microservicio remoto"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "503",
                    description = "Microservicio de usuarios o habitaciones no disponible"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor"
            )
    })
    @PostMapping
    public ResponseEntity<ApiResponse<ReservaResponse>>
    crearReserva(
            @Valid @RequestBody ReservaRequest request,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        String rutAutenticado = jwt.getSubject();

        String rol = jwt.getClaimAsString("rol");

        ReservaResponse reserva =
                reservaService.crearReserva(
                        request,
                        rutAutenticado,
                        rol
                );

        return ResponseEntity.status(
                HttpStatus.CREATED
        ).body(
                new ApiResponse<>(
                        201,
                        "Reserva creada correctamente",
                        false,
                        reserva
                )
        );
    }


    @Operation(
            summary = "Listar todas las reservas",
            description = "Obtiene todas las reservas registradas en el sistema. "
                    + "Operación exclusiva de ADMIN y RECEPCIONISTA."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Reservas obtenidas correctamente"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token JWT ausente, inválido o expirado"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "El usuario no tiene permisos para listar todas las reservas"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor"
            )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<List<ReservaResponse>>>
    obtenerTodas() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Listado de reservas",
                        false,
                        reservaService.obtenerTodas()
                )
        );
    }


    @Operation(
            summary = "Buscar reserva por ID",
            description = "Obtiene una reserva específica utilizando su identificador. "
                    + "ADMIN y RECEPCIONISTA pueden consultar cualquier reserva. "
                    + "CLIENTE solo puede consultar sus propias reservas."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Reserva encontrada"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token JWT ausente, inválido o expirado"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "El usuario no tiene permisos para acceder a esta reserva"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Reserva no encontrada"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReservaResponse>>
    obtenerPorId(
            @PathVariable Long id,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        String rutAutenticado = jwt.getSubject();

        String rol = jwt.getClaimAsString("rol");

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Reserva encontrada",
                        false,
                        reservaService.obtenerPorId(
                                id,
                                rutAutenticado,
                                rol
                        )
                )
        );
    }


    @Operation(
            summary = "Buscar reservas por usuario",
            description = "Obtiene el historial de reservas asociado al RUT de un usuario. "
                    + "ADMIN y RECEPCIONISTA pueden consultar cualquier historial. "
                    + "CLIENTE solo puede consultar su propio historial."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Reservas del usuario obtenidas correctamente"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token JWT ausente, inválido o expirado"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "El usuario no tiene permisos para consultar este historial"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor"
            )
    })
    @GetMapping("/usuario/{rut}")
    public ResponseEntity<ApiResponse<List<ReservaResponse>>>
    obtenerPorRut(
            @PathVariable String rut,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        String rutAutenticado = jwt.getSubject();

        String rol = jwt.getClaimAsString("rol");

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Historial de reservas del usuario",
                        false,
                        reservaService.obtenerPorRut(
                                rut,
                                rutAutenticado,
                                rol
                        )
                )
        );
    }


    @Operation(
            summary = "Actualizar una reserva",
            description = "Actualiza los datos de una reserva validando nuevamente "
                    + "sus reglas de negocio, disponibilidad y costo total. "
                    + "Operación exclusiva de ADMIN y RECEPCIONISTA."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Reserva actualizada correctamente"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos, reserva cancelada o fechas superpuestas"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token JWT ausente, inválido, expirado o rechazado por una dependencia"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "El usuario no tiene permisos para actualizar reservas"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Reserva, usuario o habitación no encontrada"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "502",
                    description = "Respuesta incorrecta de un microservicio remoto"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "503",
                    description = "Microservicio de usuarios o habitaciones no disponible"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ReservaResponse>>
    actualizarReserva(
            @PathVariable Long id,
            @Valid @RequestBody ReservaRequest request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Reserva actualizada correctamente",
                        false,
                        reservaService.actualizarReserva(
                                id,
                                request
                        )
                )
        );
    }


    @Operation(
            summary = "Cancelar una reserva",
            description = "Cambia el estado de una reserva a CANCELADA. "
                    + "ADMIN y RECEPCIONISTA pueden cancelar cualquier reserva. "
                    + "CLIENTE solo puede cancelar sus propias reservas."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Reserva cancelada correctamente"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "La reserva no puede ser cancelada"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token JWT ausente, inválido o expirado"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "El usuario no tiene permisos para cancelar esta reserva"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Reserva no encontrada"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor"
            )
    })
    @PutMapping("/{id}/cancelar")
    public ResponseEntity<ApiResponse<ReservaResponse>>
    cancelarReserva(
            @PathVariable Long id,
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        String rutAutenticado = jwt.getSubject();

        String rol = jwt.getClaimAsString("rol");

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Reserva cancelada correctamente",
                        false,
                        reservaService.cancelarReserva(
                                id,
                                rutAutenticado,
                                rol
                        )
                )
        );
    }


    @Operation(
            summary = "Eliminar una reserva",
            description = "Elimina una reserva utilizando su identificador. "
                    + "Operación exclusiva del rol ADMIN."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Reserva eliminada correctamente"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Token JWT ausente, inválido o expirado"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "El usuario no tiene permisos para eliminar reservas"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Reserva no encontrada"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>>
    eliminarReserva(@PathVariable Long id) {

        reservaService.eliminarReserva(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Reserva eliminada correctamente",
                        false,
                        null
                )
        );
    }


    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>>
    manejarAccesoDenegado(
            AccessDeniedException exception) {

        return ResponseEntity.status(
                HttpStatus.FORBIDDEN
        ).body(
                new ApiResponse<>(
                        403,
                        exception.getMessage(),
                        true,
                        null
                )
        );
    }
}
