package com.backend.ecorruta.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;


public record UbicacionRespuestaDTO(
                boolean guardada,
                Integer numeroMuestra,
                BigDecimal latitud,
                BigDecimal longitud,
                OffsetDateTime fechaHora) {
}
