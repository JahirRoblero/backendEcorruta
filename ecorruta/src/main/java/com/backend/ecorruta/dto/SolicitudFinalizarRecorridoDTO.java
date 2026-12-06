package com.backend.ecorruta.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SolicitudFinalizarRecorridoDTO(

                @NotNull(message = "Indica si el recorrido se completó") Boolean completado,

                @Size(max = 1000, message = "Las observaciones no pueden superar los 1000 caracteres") String observaciones

) {
}
