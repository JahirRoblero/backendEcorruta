package com.backend.ecorruta.service;

import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.backend.ecorruta.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ServicioRestablecerContrasena {

        private final UsuarioRepository usuarioRepository;
        private final PasswordEncoder passwordEncoder;
        private final ServicioVerificacionCorreo servicioVerificacionCorreo;

        @Transactional
        public String actualizarContrasena(String nuevaContrasena, String token) {
                if (nuevaContrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                        "La contraseña no puede superar 72 bytes");
                }

                String correo = servicioVerificacionCorreo.validarYConsumirToken(token);

                var usuario = usuarioRepository.findByCorreoIgnoreCase(correo)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED, "Token inválido o expirado"));

                usuario.setPasswordHash(passwordEncoder.encode(nuevaContrasena));
                usuarioRepository.save(usuario);

                return "Contraseña actualizada correctamente";
        }
}
