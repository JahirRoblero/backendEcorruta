package com.backend.ecorruta.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.ecorruta.dto.AutenticacionDTO;
import com.backend.ecorruta.service.ServicioRestablecerContrasena;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/recuperacion")
@RequiredArgsConstructor
public class ControllerRecuperacion {

        private final ServicioRestablecerContrasena servicioRestablecerContrasena;

        @PostMapping("/actualizar-contrasena")
        public String actualizarContrasena(
                        @Valid @RequestBody AutenticacionDTO.SolicitudRestablecerContrasena datos) {

                return servicioRestablecerContrasena.actualizarContrasena(
                                datos.nuevaContrasena(), datos.token());
        }
}
