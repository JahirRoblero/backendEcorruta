package com.backend.ecorruta.controller;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PutMapping;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.ecorruta.dto.AutenticacionDTO;
import com.backend.ecorruta.service.ServicioAutenticacion;
import com.backend.ecorruta.service.ServicioVerificacionCorreo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class ControladorAutenticacion {

        private final ServicioAutenticacion servicioAutenticacion;
        private final ServicioVerificacionCorreo servicioVerificacionCorreo;

        @PostMapping("/registro/enviar-codigo")
        public ResponseEntity<Map<String, String>> enviarCodigo(
                        @Valid @RequestBody AutenticacionDTO.SolicitudCorreo solicitud) {
                String mensaje = servicioVerificacionCorreo.enviarCodigo(solicitud.correo());
                return ResponseEntity.ok(Map.of("mensaje", mensaje));
        }

        @PostMapping("/recuperar/enviar-codigo")
        public ResponseEntity<Map<String, String>> enviarCodigoRecuperacion(
                        @Valid @RequestBody AutenticacionDTO.SolicitudCorreo solicitudCorreo) {
                String mensaje = servicioVerificacionCorreo.enviarCodigoRecuperacion(solicitudCorreo.correo());

                return ResponseEntity.ok(Map.of("mensaje", mensaje));
        }

        @PostMapping("/recuperar/verificar-codigo")
        public ResponseEntity<Map<String, String>> verificarCodigoRecuperacion(
                        @Valid @RequestBody AutenticacionDTO.SolicitudVerificacionCodigo solicitud) {

                String token = servicioVerificacionCorreo.verificarCodigoRecuperacion(
                                solicitud.correo(),
                                solicitud.codigoVerificacion());

                return ResponseEntity.ok()
                                .cacheControl(CacheControl.noStore())
                                .body(Map.of("token", token));
        }

        @PostMapping("/registro")
        public ResponseEntity<AutenticacionDTO.Respuesta> registrar(
                        @Valid @RequestBody AutenticacionDTO.SolicitudRegistro solicitud) {
                return ResponseEntity.status(HttpStatus.CREATED)
                                .body(servicioAutenticacion.registrar(solicitud));
        }

        @PostMapping("/login")
        public ResponseEntity<AutenticacionDTO.Respuesta> login(
                        @Valid @RequestBody AutenticacionDTO.SolicitudLogin solicitud) {
                return ResponseEntity.ok(servicioAutenticacion.iniciarSesion(solicitud));
        }

        @GetMapping("/privado")
        public ResponseEntity<Map<String, Object>> privado(Authentication autenticacion) {
                return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                                .body(servicioAutenticacion.obtenerPerfil(autenticacion.getName()));
        }

        @PutMapping("/privado")
        public ResponseEntity<Map<String, Object>> actualizarPerfil(
                        Authentication autenticacion,
                        @Valid @RequestBody AutenticacionDTO.SolicitudActualizarPerfil solicitud) {
                return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                                .body(servicioAutenticacion.actualizarPerfil(autenticacion.getName(), solicitud));
        }

        @GetMapping("/perfil/colonias")
        public List<AutenticacionDTO.ColoniaPerfil> coloniasPerfil() {
                return servicioAutenticacion.obtenerColoniasPerfil();
        }
}
