
package com.veranum.corereserva.service;

import com.veranum.corereserva.client.HabitacionClient;
import com.veranum.corereserva.client.UsuarioClient;
import com.veranum.corereserva.dto.HabitacionResponse;
import com.veranum.corereserva.dto.ReservaRequest;
import com.veranum.corereserva.dto.ReservaResponse;
import com.veranum.corereserva.exception.BusinessException;
import com.veranum.corereserva.model.Reserva;
import com.veranum.corereserva.repository.ReservaRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private UsuarioClient usuarioClient;

    @Mock
    private HabitacionClient habitacionClient;

    @Mock
    private org.springframework.context.ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private ReservaService reservaService;

    private static final String RUT_CLIENTE = "12345678-9";
    private static final String RUT_OTRO_CLIENTE = "98765432-5";
    private static final String RUT_ADMIN = "11111111-1";

    private ReservaRequest request;
    private Reserva reserva;
    private HabitacionResponse habitacion;

    private LocalDate fechaIngreso;
    private LocalDate fechaSalida;

    @BeforeEach
    void setUp() {

        fechaIngreso = LocalDate.now().plusDays(10);
        fechaSalida = fechaIngreso.plusDays(2);


        request = new ReservaRequest();
        request.setRutUsuario(RUT_CLIENTE);
        request.setHabitacionId(1L);
        request.setFechaIngreso(fechaIngreso);
        request.setFechaSalida(fechaSalida);
        request.setCantidadHuespedes(1);

        habitacion = new HabitacionResponse();
        habitacion.setId(1L);
        habitacion.setNumero("101");
        habitacion.setTipo("SIMPLE");
        habitacion.setPrecioPorNoche(45000.0);
        habitacion.setEstado("DISPONIBLE");


        reserva = new Reserva();
        reserva.setId(1L);
        reserva.setRutUsuario(RUT_CLIENTE);
        reserva.setHabitacionId(1L);
        reserva.setFechaIngreso(fechaIngreso);
        reserva.setFechaSalida(fechaSalida);
        reserva.setCantidadHuespedes(1);
        reserva.setCostoTotal(90000.0);
        reserva.setEstado("CONFIRMADA");
    }

    @Test
    @DisplayName("Crear reserva válida correctamente")
    void crearReservaValida() {


        when(usuarioClient.validarUsuarioParaReserva(RUT_CLIENTE))
                .thenReturn(true);

        when(habitacionClient.obtenerHabitacion(1L))
                .thenReturn(habitacion);

        when(reservaRepository.contarReservasSuperpuestas(
                1L, fechaIngreso, fechaSalida))
                .thenReturn(0L);

        when(reservaRepository.save(any(Reserva.class)))
                .thenAnswer(invocation -> {

                    Reserva guardada = invocation.getArgument(0);
                    guardada.setId(1L);

                    return guardada;
                });

        ReservaResponse resultado =
                reservaService.crearReserva(
                        request,
                        RUT_CLIENTE,
                        "CLIENTE"
                );


        verify(eventPublisher).publishEvent(any(com.veranum.corereserva.event.ReservaEvent.class));

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals(RUT_CLIENTE, resultado.getRutUsuario());
        assertEquals("CONFIRMADA", resultado.getEstado());
        assertEquals(90000.0, resultado.getCostoTotal(), 0.01);
        assertEquals(fechaIngreso, resultado.getFechaIngreso());
        assertEquals(fechaSalida, resultado.getFechaSalida());

        verify(reservaRepository, times(1))
                .save(any(Reserva.class));
    }

    @Test
    @DisplayName("Rechazar reserva de usuario no habilitado")
    void crearReservaUsuarioNoHabilitado() {

        // Arrange
        when(usuarioClient.validarUsuarioParaReserva(RUT_CLIENTE))
                .thenReturn(false);


        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> reservaService.crearReserva(
                        request,
                        RUT_CLIENTE,
                        "CLIENTE"
                )
        );


        assertEquals(
                "El usuario no está habilitado para realizar reservas",
                exception.getMessage()
        );

        verifyNoInteractions(habitacionClient);

        verify(reservaRepository, never())
                .save(any(Reserva.class));
    }



    @Test
    @DisplayName("Rechazar reserva con fecha de salida incorrecta")
    void crearReservaFechasIncorrectas() {


        request.setFechaSalida(fechaIngreso);


        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> reservaService.crearReserva(
                        request,
                        RUT_CLIENTE,
                        "CLIENTE"
                )
        );


        assertEquals(
                "La fecha de salida debe ser posterior a la fecha de ingreso",
                exception.getMessage()
        );

        verifyNoInteractions(
                usuarioClient,
                habitacionClient,
                reservaRepository
        );
    }

    @Test
    @DisplayName("Rechazar reserva con fechas superpuestas")
    void crearReservaFechasSuperpuestas() {

        when(usuarioClient.validarUsuarioParaReserva(RUT_CLIENTE))
                .thenReturn(true);

        when(habitacionClient.obtenerHabitacion(1L))
                .thenReturn(habitacion);

        when(reservaRepository.contarReservasSuperpuestas(
                1L, fechaIngreso, fechaSalida))
                .thenReturn(1L);


        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> reservaService.crearReserva(
                        request,
                        RUT_CLIENTE,
                        "CLIENTE"
                )
        );


        assertEquals(
                "La habitación ya se encuentra reservada en las fechas seleccionadas",
                exception.getMessage()
        );

        verify(reservaRepository, never())
                .save(any(Reserva.class));
    }


    @Test
    @DisplayName("Rechazar creación de reserva para otro usuario")
    void clienteNoPuedeCrearReservaAjena() {


        request.setRutUsuario(RUT_OTRO_CLIENTE);


        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> reservaService.crearReserva(
                        request,
                        RUT_CLIENTE,
                        "CLIENTE"
                )
        );

        assertEquals(
                "No tienes permisos para acceder a esta reserva",
                exception.getMessage()
        );

        verifyNoInteractions(
                usuarioClient,
                habitacionClient,
                reservaRepository
        );
    }


    @Test
    @DisplayName("Permitir consulta de reserva propia al CLIENTE")
    void clientePuedeConsultarReservaPropia() {

        // Arrange
        when(reservaRepository.findById(1L))
                .thenReturn(Optional.of(reserva));


        ReservaResponse resultado =
                reservaService.obtenerPorId(
                        1L,
                        RUT_CLIENTE,
                        "CLIENTE"
                );


        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals(RUT_CLIENTE, resultado.getRutUsuario());
        assertEquals("CONFIRMADA", resultado.getEstado());

        verify(reservaRepository, times(1))
                .findById(1L);
    }


    @Test
    @DisplayName("Rechazar consulta de reserva ajena al CLIENTE")
    void clienteNoPuedeConsultarReservaAjena() {


        reserva.setRutUsuario(RUT_OTRO_CLIENTE);

        when(reservaRepository.findById(1L))
                .thenReturn(Optional.of(reserva));

        AccessDeniedException exception = assertThrows(
                AccessDeniedException.class,
                () -> reservaService.obtenerPorId(
                        1L,
                        RUT_CLIENTE,
                        "CLIENTE"
                )
        );

        assertEquals(
                "No tienes permisos para acceder a esta reserva",
                exception.getMessage()
        );

        verify(reservaRepository, times(1))
                .findById(1L);
    }

    @Test
    @DisplayName("Permitir al ADMIN consultar reservas de otros usuarios")
    void adminPuedeConsultarReservaDeOtroUsuario() {


        when(reservaRepository.findById(1L))
                .thenReturn(Optional.of(reserva));

        ReservaResponse resultado =
                reservaService.obtenerPorId(
                        1L,
                        RUT_ADMIN,
                        "ADMIN"
                );

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals(RUT_CLIENTE, resultado.getRutUsuario());
        assertEquals("CONFIRMADA", resultado.getEstado());

        verify(reservaRepository, times(1))
                .findById(1L);
    }


    @Test
    @DisplayName("Actualizar reserva y recalcular costo correctamente")
    void actualizarReservaSinConflicto() {

        LocalDate nuevaFechaSalida =
                fechaIngreso.plusDays(3);

        request.setFechaSalida(nuevaFechaSalida);

        when(reservaRepository.findById(1L))
                .thenReturn(Optional.of(reserva));

        when(usuarioClient.validarUsuarioParaReserva(RUT_CLIENTE))
                .thenReturn(true);

        when(habitacionClient.obtenerHabitacion(1L))
                .thenReturn(habitacion);

        when(reservaRepository.contarReservasSuperpuestasExcluyendoId(
                1L,
                fechaIngreso,
                nuevaFechaSalida,
                1L
        )).thenReturn(0L);

        when(reservaRepository.save(any(Reserva.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ReservaResponse resultado =
                reservaService.actualizarReserva(
                        1L,
                        request
                );

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals(nuevaFechaSalida, resultado.getFechaSalida());
        assertEquals(135000.0, resultado.getCostoTotal(), 0.01);
        assertEquals("CONFIRMADA", resultado.getEstado());

        verify(reservaRepository, times(1))
                .contarReservasSuperpuestasExcluyendoId(
                        1L,
                        fechaIngreso,
                        nuevaFechaSalida,
                        1L
                );

        verify(reservaRepository, times(1))
                .save(reserva);
    }

    @Test
    @DisplayName("Permitir al CLIENTE cancelar su propia reserva")
    void clientePuedeCancelarReservaPropia() {


        when(reservaRepository.findById(1L))
                .thenReturn(Optional.of(reserva));

        when(reservaRepository.save(any(Reserva.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        ReservaResponse resultado =
                reservaService.cancelarReserva(
                        1L,
                        RUT_CLIENTE,
                        "CLIENTE"
                );

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals(RUT_CLIENTE, resultado.getRutUsuario());
        assertEquals("CANCELADA", resultado.getEstado());
        assertEquals("CANCELADA", reserva.getEstado());

        verify(reservaRepository, times(1))
                .save(reserva);
    }
}
