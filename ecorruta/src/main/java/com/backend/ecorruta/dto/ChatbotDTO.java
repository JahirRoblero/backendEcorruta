package com.backend.ecorruta.dto;

import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class ChatbotDTO {
    private ChatbotDTO() {}

    public record MensajeAnterior(String rol, String texto) {}

    public record Solicitud(
            @NotBlank(message = "Escribe una pregunta")
            @Size(max = 600, message = "La pregunta no puede superar 600 caracteres")
            String mensaje,
            List<MensajeAnterior> historial) {}

    public record Respuesta(String respuesta) {}
}
