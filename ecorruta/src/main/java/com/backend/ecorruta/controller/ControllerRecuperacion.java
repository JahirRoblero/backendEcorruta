package com.backend.ecorruta.controller;

import org.springframework.web.bind.annotation.*;

import com.backend.ecorruta.dto.RecuperacionDTO;
import com.backend.ecorruta.service.ServicioRestablecerContrasena;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/recuperacion")
@RequiredArgsConstructor
public class ControllerRecuperacion {

    private final ServicioRestablecerContrasena servicioRestablecerContrasena;

    @PostMapping("/actualizar-contrasena")
    public String actualizarContrasena(
            @RequestBody RecuperacionDTO datos) {

        return servicioRestablecerContrasena.actualizarContrasena(
            datos.nuevaContrasena(),
            datos.token()
        );
    }
}