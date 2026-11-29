
package com.veranum.corereserva.service;

import com.veranum.corereserva.client.HabitacionClient;
import com.veranum.corereserva.client.UsuarioClient;
import com.veranum.corereserva.dto.HabitacionResponse;
import com.veranum.corereserva.dto.ReservaRequest;
import com.veranum.corereserva.dto.ReservaResponse;
import com.veranum.corereserva.exception.BusinessException;
import com.veranum.corereserva.exception.ResourceNotFoundException;
import com.veranum.corereserva.model.Reserva;
import com.veranum.corereserva.repository.ReservaRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import com.veranum.corereserva.event.ReservaEvent;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReservaService {

    private static final Logger log =
            LoggerFactory.getLogger(ReservaService.class);

    private final ReservaRepository reservaRepository;
    private final UsuarioClient usuarioClient;
    private final HabitacionClient habitacionClient;
    private final ApplicationEventPublisher eventPublisher;

    public ReservaService(
            ReservaRepository reservaRepository,
            UsuarioClient usuarioClient,
            HabitacionClient habitacionClient,
            ApplicationEventPublisher eventPublisher) {

        this.reservaRepository = reservaRepository;
        this.usuarioClient = usuarioClient;
        this.habitacionClient = habitacionClient;
        this.eventPublisher = eventPublisher;
    }



    @Transactional
    public ReservaResponse crearReserva(
            ReservaRequest request,
            String rutAutenticado,
            String rol) {


        validarAccesoReserva(
                request.getRutUsuario(),
                rutAutenticado,
                rol
        );

        log.info(
                "Iniciando reserva para usuario {}",
                request.getRutUsuario()
        );


        validarFechas(request);

        validarUsuario(request.getRutUsuario());


        HabitacionResponse habitacion =
                habitacionClient.obtenerHabitacion(
                        request.getHabitacionId()
                );

        validarHabitacion(habitacion);
        validarCapacidad(request, habitacion);


        long superpuestas =
                reservaRepository.contarReservasSuperpuestas(
                        request.getHabitacionId(),
                        request.getFechaIngreso(),
                        request.getFechaSalida()
                );

        if (superpuestas > 0) {

            throw new BusinessException(
                    "La habitación ya se encuentra reservada en las fechas seleccionadas"
            );
        }


        long noches = ChronoUnit.DAYS.between(
                request.getFechaIngreso(),
                request.getFechaSalida()
        );

        double total =
                noches * habitacion.getPrecioPorNoche();


        Reserva reserva = new Reserva();

        reserva.setRutUsuario(request.getRutUsuario());

        reserva.setHabitacionId(
                request.getHabitacionId()
        );

        reserva.setFechaIngreso(
                request.getFechaIngreso()
        );

        reserva.setFechaSalida(
                request.getFechaSalida()
        );

        reserva.setCantidadHuespedes(
                request.getCantidadHuespedes()
        );

        reserva.setCostoTotal(total);

        reserva.setEstado("CONFIRMADA");

        Reserva guardada =
                reservaRepository.save(reserva);

        log.info(
                "Reserva creada con ID {} y total ${}",
                guardada.getId(),
                total
        );

        eventPublisher.publishEvent(ReservaEvent.desde(guardada));

        return convertirResponse(guardada);
    }



    public List<ReservaResponse> obtenerTodas() {

        return reservaRepository.findAll()
                .stream()
                .map(this::convertirResponse)
                .toList();
    }


    public ReservaResponse obtenerPorId(
            Long id,
            String rutAutenticado,
            String rol) {

        Reserva reserva = buscarEntidad(id);


        validarAccesoReserva(
                reserva.getRutUsuario(),
                rutAutenticado,
                rol
        );

        return convertirResponse(reserva);
    }



    public List<ReservaResponse> obtenerPorRut(
            String rut,
            String rutAutenticado,
            String rol) {


        validarAccesoReserva(
                rut,
                rutAutenticado,
                rol
        );

        return reservaRepository
                .findByRutUsuario(rut)
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    public ReservaResponse actualizarReserva(
            Long id,
            ReservaRequest request) {

        Reserva reserva = buscarEntidad(id);


        if ("CANCELADA".equalsIgnoreCase(
                reserva.getEstado())) {

            throw new BusinessException(
                    "No se puede modificar una reserva cancelada"
            );
        }


        validarFechas(request);


        validarUsuario(request.getRutUsuario());

        // Consultar habitacion
        HabitacionResponse habitacion =
                habitacionClient.obtenerHabitacion(
                        request.getHabitacionId()
                );

        validarHabitacion(habitacion);
        validarCapacidad(request, habitacion);


        long superpuestas =
                reservaRepository
                        .contarReservasSuperpuestasExcluyendoId(
                                request.getHabitacionId(),
                                request.getFechaIngreso(),
                                request.getFechaSalida(),
                                id
                        );

        if (superpuestas > 0) {

            throw new BusinessException(
                    "La habitación ya posee una reserva para esas fechas"
            );
        }


        long noches = ChronoUnit.DAYS.between(
                request.getFechaIngreso(),
                request.getFechaSalida()
        );

        double total =
                noches * habitacion.getPrecioPorNoche();


        reserva.setRutUsuario(request.getRutUsuario());

        reserva.setHabitacionId(
                request.getHabitacionId()
        );

        reserva.setFechaIngreso(
                request.getFechaIngreso()
        );

        reserva.setFechaSalida(
                request.getFechaSalida()
        );

        reserva.setCantidadHuespedes(
                request.getCantidadHuespedes()
        );

        reserva.setCostoTotal(total);

        Reserva actualizada =
                reservaRepository.save(reserva);

        log.info(
                "Reserva {} actualizada correctamente",
                id
        );

        return convertirResponse(actualizada);
    }


    public ReservaResponse cancelarReserva(
            Long id,
            String rutAutenticado,
            String rol) {

        Reserva reserva = buscarEntidad(id);


        validarAccesoReserva(
                reserva.getRutUsuario(),
                rutAutenticado,
                rol
        );

        if ("CANCELADA".equalsIgnoreCase(
                reserva.getEstado())) {

            throw new BusinessException(
                    "La reserva ya se encuentra cancelada"
            );
        }

        reserva.setEstado("CANCELADA");

        return convertirResponse(
                reservaRepository.save(reserva)
        );
    }

    public void eliminarReserva(Long id) {

        Reserva reserva = buscarEntidad(id);

        reservaRepository.delete(reserva);

        log.info(
                "Reserva {} eliminada correctamente",
                id
        );
    }

    private void validarAccesoReserva(
            String rutReserva,
            String rutAutenticado,
            String rol) {

        // Comprobar identidad autenticada
        if (rutAutenticado == null
                || rutAutenticado.isBlank()) {

            throw new AccessDeniedException(
                    "No se pudo identificar al usuario autenticado"
            );
        }

        if ("ADMIN".equals(rol)
                || "RECEPCIONISTA".equals(rol)) {

            return;
        }

        if ("CLIENTE".equals(rol)
                && rutReserva != null
                && rutReserva.equalsIgnoreCase(
                        rutAutenticado)) {

            return;
        }

        throw new AccessDeniedException(
                "No tienes permisos para acceder a esta reserva"
        );
    }


    private Reserva buscarEntidad(Long id) {

        return reservaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Reserva no encontrada con ID: " + id
                        )
                );
    }

    private void validarUsuario(String rut) {

        boolean usuarioValido =
                usuarioClient.validarUsuarioParaReserva(rut);

        if (!usuarioValido) {

            throw new BusinessException(
                    "El usuario no está habilitado para realizar reservas"
            );
        }
    }

    private void validarFechas(
            ReservaRequest request) {

        if (!request.getFechaSalida()
                .isAfter(request.getFechaIngreso())) {

            throw new BusinessException(
                    "La fecha de salida debe ser posterior a la fecha de ingreso"
            );
        }
    }


    private void validarHabitacion(
            HabitacionResponse habitacion) {

        if ("MANTENIMIENTO".equalsIgnoreCase(
                habitacion.getEstado())) {

            throw new BusinessException(
                    "La habitación se encuentra en mantenimiento"
            );
        }
    }

    private void validarCapacidad(
            ReservaRequest request,
            HabitacionResponse habitacion) {

        int capacidadMax;

        if ("SIMPLE".equalsIgnoreCase(
                habitacion.getTipo())) {

            capacidadMax = 1;

        } else if ("DOBLE".equalsIgnoreCase(
                habitacion.getTipo())) {

            capacidadMax = 2;

        } else {

            capacidadMax = 4;
        }

        if (request.getCantidadHuespedes()
                > capacidadMax) {

            throw new BusinessException(
                    "La cantidad de huéspedes supera la capacidad máxima de la habitación: "
                            + capacidadMax
            );
        }
    }

    private ReservaResponse convertirResponse(
            Reserva reserva) {

        ReservaResponse response =
                new ReservaResponse();

        response.setId(reserva.getId());

        response.setRutUsuario(
                reserva.getRutUsuario()
        );

        response.setHabitacionId(
                reserva.getHabitacionId()
        );

        response.setFechaIngreso(
                reserva.getFechaIngreso()
        );

        response.setFechaSalida(
                reserva.getFechaSalida()
        );

        response.setCantidadHuespedes(
                reserva.getCantidadHuespedes()
        );

        response.setCostoTotal(
                reserva.getCostoTotal()
        );

        response.setEstado(
                reserva.getEstado()
        );

        return response;
    }
}
