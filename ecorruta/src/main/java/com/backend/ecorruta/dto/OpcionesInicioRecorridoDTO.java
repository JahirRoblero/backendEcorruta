package com.backend.ecorruta.dto;

import java.util.List;

public record OpcionesInicioRecorridoDTO(
                List<RutaOpcion> rutas,
                List<VehiculoOpcion> vehiculos) {

        public record RutaOpcion(
                        String nombre,
                        String descripcion,
                        List<String> colonias) {
        }

        public record VehiculoOpcion(
                        String placa,
                        String numeroEconomico,
                        String marca,
                        String modelo) {
        }
}
