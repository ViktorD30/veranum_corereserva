package com.veranum.corereserva.controller;

import com.veranum.corereserva.dto.ApiResponse;
import com.veranum.corereserva.dto.ReservaRequest;
import com.veranum.corereserva.dto.ReservaResponse;
import com.veranum.corereserva.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(name = "Gestión de Reservas",description = "Operaciones para crear, consultar, actualizar, cancelar y eliminar reservas")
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
        description = "Crea una nueva reserva validando usuario, habitación, fechas, capacidad y disponibilidad"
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
                responseCode = "404",
                description = "Usuario o habitación no encontrada"
        )
})

    @PostMapping
    public ResponseEntity<ApiResponse<ReservaResponse>>
    crearReserva(
            @Valid @RequestBody ReservaRequest request) {

        ReservaResponse reserva =
                reservaService.crearReserva(request);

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
        description = "Obtiene todas las reservas registradas en el sistema"
)
        @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Reservas obtenidas correctamente"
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
        description = "Obtiene una reserva específica utilizando su identificador"
)
        @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Reserva encontrada"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "404",
                description = "Reserva no encontrada"
        )
})


    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReservaResponse>>
    obtenerPorId(@PathVariable Long id) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Reserva encontrada",
                        false,
                        reservaService.obtenerPorId(id)
                )
        );
    }


        @Operation(
        summary = "Buscar reservas por usuario",
        description = "Obtiene el historial de reservas asociado al RUT de un usuario"
)
        @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Reservas del usuario obtenidas correctamente"
        )
})



    @GetMapping("/usuario/{rut}")
    public ResponseEntity<ApiResponse<List<ReservaResponse>>>
    obtenerPorRut(@PathVariable String rut) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Historial de reservas del usuario",
                        false,
                        reservaService.obtenerPorRut(rut)
                )
        );
    }

        @Operation(
        summary = "Actualizar una reserva",
        description = "Actualiza los datos de una reserva validando nuevamente sus reglas de negocio"
)
        @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Reserva actualizada correctamente"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "400",
                description = "Datos inválidos o regla de negocio incumplida"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "404",
                description = "Reserva no encontrada"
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
        description = "Cambia el estado de una reserva a CANCELADA"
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
                responseCode = "404",
                description = "Reserva no encontrada"
        )
})

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<ApiResponse<ReservaResponse>>
    cancelarReserva(@PathVariable Long id) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        200,
                        "Reserva cancelada correctamente",
                        false,
                        reservaService.cancelarReserva(id)
                )
        );
    }

        @Operation(
        summary = "Eliminar una reserva",
        description = "Elimina una reserva utilizando su identificador"
)
        @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "200",
                description = "Reserva eliminada correctamente"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
                responseCode = "404",
                description = "Reserva no encontrada"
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
}
