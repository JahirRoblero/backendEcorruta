package com.backend.ecorruta.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.backend.ecorruta.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ServicioRestablecerContrasena {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final ServicioTokenRecuperacion servicioTokenRecuperacion;

    @Transactional
    public String actualizarContrasena(
            String nuevaContrasena, String token) {

        if (nuevaContrasena == null || nuevaContrasena.length() < 8) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La contraseña debe tener al menos 8 caracteres"
            );
        }

        String correo = servicioTokenRecuperacion
                .validarYConsumirToken(token);

        var usuario = usuarioRepository.findByCorreo(correo);

        if (usuario.isPresent()) {

            usuario.get().setPasswordHash(
                passwordEncoder.encode(nuevaContrasena)
            );

            usuarioRepository.save(usuario.get());

            return "Contraseña actualizada correctamente";

        } else {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Usuario no encontrado"
            );
        }
    }
}