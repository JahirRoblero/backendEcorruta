package com.backend.ecorruta.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SolicitudIniciarRutaDTO(

                @NotBlank(message = "Selecciona la ruta") @Size(max = 60) String rutaNombre,

                @NotBlank(message = "Selecciona la unidad") @Size(max = 15) String placaVehiculo

) {
}
