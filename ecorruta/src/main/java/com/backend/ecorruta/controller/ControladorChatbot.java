package com.backend.ecorruta.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.backend.ecorruta.dto.ChatbotDTO;
import com.backend.ecorruta.service.ServicioChatbotGemini;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ControladorChatbot {
    private final ServicioChatbotGemini servicioChatbot;

    // La seguridad existente exige JWT para /api/chat/**.
    @PostMapping("/mensaje")
    public ChatbotDTO.Respuesta enviarMensaje(
            @Valid @RequestBody ChatbotDTO.Solicitud solicitud,
            Authentication autenticacion) {
        return new ChatbotDTO.Respuesta(
                servicioChatbot.responder(autenticacion.getName(), solicitud));
    }
}
