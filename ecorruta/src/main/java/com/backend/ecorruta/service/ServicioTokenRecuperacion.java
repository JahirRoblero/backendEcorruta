package com.backend.ecorruta.service;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ServicioTokenRecuperacion {

    private final JdbcTemplate jdbcTemplate;

    private final SecureRandom random = new SecureRandom();

    public String generarToken(String correo) {

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        jdbcTemplate.update("""
            INSERT INTO token_recuperacion
                (token_hash, correo, expiracion)
            VALUES (?, ?, CURRENT_TIMESTAMP + INTERVAL '5 minutes')
            ON CONFLICT (correo) DO UPDATE SET
                token_hash = EXCLUDED.token_hash,
                expiracion = EXCLUDED.expiracion
            """, generarHash(token), correo);

        return token;
    }

    public String validarYConsumirToken(String token) {

        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Token requerido"
            );
        }

        var resultados = jdbcTemplate.query("""
            DELETE FROM token_recuperacion
            WHERE token_hash = ?
            AND expiracion > CURRENT_TIMESTAMP
            RETURNING correo
            """,
            (rs, fila) -> rs.getString("correo"),
            generarHash(token)
        );

        if (resultados.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Token inválido o expirado"
            );
        }

        return resultados.get(0);
    }

    private String generarHash(String token) {

        try {
            return HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8))
            );

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}