package com.veranum.corereserva.event;

import com.veranum.corereserva.model.Reserva;

public record ReservaEvent(
        String eventoId,
        String tipoEvento,
        Long reservaId,
        Long habitacionId,
        String fechaIngreso,
        String fechaSalida,
        Integer cantidadHuespedes,
        Double costoTotal,
        String estado,
        boolean prueba) {

    public static ReservaEvent desde(Reserva reserva) {

        return new ReservaEvent(
            "reserva-" + reserva.getId() + "-creada",
            "RESERVA_CREADA",
            reserva.getId(),
            reserva.getHabitacionId(),
            reserva.getFechaIngreso().toString(),
            reserva.getFechaSalida().toString(),
            reserva.getCantidadHuespedes(),
            reserva.getCostoTotal(),
            reserva.getEstado(),
            false
        );
    }
}
