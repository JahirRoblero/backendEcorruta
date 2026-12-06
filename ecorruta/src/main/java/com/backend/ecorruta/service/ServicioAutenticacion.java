package com.backend.ecorruta.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.backend.ecorruta.dto.AutenticacionDTO;
import com.backend.ecorruta.model.Colonia;
import com.backend.ecorruta.model.Rol;
import com.backend.ecorruta.model.Usuario;
import com.backend.ecorruta.repository.ColoniaRepository;
import com.backend.ecorruta.repository.RolRepository;
import com.backend.ecorruta.repository.UsuarioRepository;
import com.backend.ecorruta.security.UtilidadJwt;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ServicioAutenticacion {

        private final UsuarioRepository usuarioRepository;
        private final RolRepository rolRepository;
        private final ColoniaRepository coloniaRepository;
        private final ServicioVerificacionCorreo servicioVerificacionCorreo;

        private final PasswordEncoder passwordEncoder;
        private final AuthenticationManager authenticationManager;
        private final UtilidadJwt utilidadJwt;

        

        @Transactional(noRollbackFor = ResponseStatusException.class)
        public AutenticacionDTO.Respuesta registrar(
                        AutenticacionDTO.SolicitudRegistro solicitud) {

                if (!solicitud.contrasena().equals(solicitud.confirmarContrasena())) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                        "Las contraseñas no coinciden");
                }
                if (solicitud.contrasena().getBytes(StandardCharsets.UTF_8).length > 72) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                        "La contraseña es demasiado larga");
                }

                String correo = solicitud.correo().trim().toLowerCase(Locale.ROOT);
                if (usuarioRepository.findByCorreoIgnoreCase(correo).isPresent()) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                        "El correo ya está registrado");
                }

                Rol rol = rolRepository.findById("CIUDADANO")
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.INTERNAL_SERVER_ERROR, "No existe el rol CIUDADANO"));

                Colonia colonia = coloniaRepository
                                .findByNombreColoniaAndCodigoPostal(
                                                solicitud.coloniaNombre().trim(), solicitud.codigoPostal().trim())
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.UNPROCESSABLE_ENTITY,
                                                "La colonia no está registrada en EcoRuta"));

                if (!colonia.isActivo()) {
                        throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                                        "Esta colonia no está disponible en EcoRuta");
                }

                servicioVerificacionCorreo.validarYConsumir(
                                correo, solicitud.codigoVerificacion());

                Usuario usuario = Usuario.builder()
                                .correo(correo)
                                .nombre(solicitud.nombre().trim())
                                .apellidoPaterno(solicitud.apellidoPaterno().trim())
                                .apellidoMaterno(
                                                solicitud.apellidoMaterno() == null ||
                                                                solicitud.apellidoMaterno().isBlank()
                                                                                ? null
                                                                                : solicitud.apellidoMaterno().trim())
                                .passwordHash(passwordEncoder.encode(solicitud.contrasena()))
                                .rol(rol)
                                .colonia(colonia)
                                .activo(true)
                                .build();

                usuarioRepository.saveAndFlush(usuario);

                String token = utilidadJwt.generarToken(usuario);
                return new AutenticacionDTO.Respuesta(
                                token, usuario.getCorreo(), usuario.getRol().getNombre());
        }

        public AutenticacionDTO.Respuesta iniciarSesion(
                        AutenticacionDTO.SolicitudLogin solicitud) {

                Authentication autenticacion = authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                solicitud.correo().trim(), solicitud.contrasena()));

                Usuario usuario = (Usuario) autenticacion.getPrincipal();
                String token = utilidadJwt.generarToken(usuario);
                return new AutenticacionDTO.Respuesta(
                                token, usuario.getCorreo(), usuario.getRol().getNombre());
        }

        @Transactional(readOnly = true)
        public Map<String, Object> obtenerPerfil(String correo) {
                return datosPerfil(buscarUsuario(correo));
        }

        @Transactional(readOnly = true)
        public List<AutenticacionDTO.ColoniaPerfil> obtenerColoniasPerfil() {
                return coloniaRepository.findByActivoTrueOrderByNombreColoniaAscCodigoPostalAsc()
                                .stream()
                                .map(c -> new AutenticacionDTO.ColoniaPerfil(c.getNombreColonia(), c.getCodigoPostal()))
                                .toList();
        }

        @Transactional
        public Map<String, Object> actualizarPerfil(String correo,
                        AutenticacionDTO.SolicitudActualizarPerfil solicitud) {
                Usuario usuario = buscarUsuario(correo);
                Colonia actual = usuario.getColonia();
                String nombreColonia = solicitud.coloniaNombre();
                String cp = solicitud.codigoPostal();

                if (nombreColonia == null && cp == null) {
                        if (actual != null || "CIUDADANO".equalsIgnoreCase(usuario.getRol().getNombre())) {
                                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                                                "Selecciona una colonia y su código postal");
                        }
                } else {
                        if (nombreColonia == null || nombreColonia.isBlank() || cp == null) {
                                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                                                "Selecciona una colonia y su código postal");
                        }
                        // Permitir conservar un domicilio existente aunque su colonia se haya desactivado.
                        if (actual == null || !actual.getNombreColonia().equals(nombreColonia.trim())
                                        || !actual.getCodigoPostal().equals(cp)) {
                                Colonia nueva = coloniaRepository
                                                .findByNombreColoniaAndCodigoPostal(nombreColonia.trim(), cp)
                                                .filter(Colonia::isActivo)
                                                .orElseThrow(() -> new ResponseStatusException(
                                                                HttpStatus.UNPROCESSABLE_ENTITY,
                                                                "La colonia no está disponible en EcoRuta"));
                                usuario.setColonia(nueva);
                        }
                }

                usuario.setNombre(solicitud.nombre().trim());
                usuario.setApellidoPaterno(solicitud.apellidoPaterno().trim());
                usuario.setApellidoMaterno(solicitud.apellidoMaterno() == null || solicitud.apellidoMaterno().isBlank()
                                ? null : solicitud.apellidoMaterno().trim());
                return datosPerfil(usuarioRepository.saveAndFlush(usuario));
        }

        private Usuario buscarUsuario(String correo) {
                return usuarioRepository.findByCorreoIgnoreCase(correo)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                "Usuario no encontrado"));
        }

        private Map<String, Object> datosPerfil(Usuario usuario) {
                Colonia colonia = usuario.getColonia();
                Map<String, Object> datos = new LinkedHashMap<>();
                datos.put("mensaje", "JWT funcionando correctamente");
                datos.put("usuario", usuario.getCorreo());
                datos.put("nombre", usuario.getNombre());
                datos.put("apellidoPaterno", usuario.getApellidoPaterno());
                datos.put("apellidoMaterno", usuario.getApellidoMaterno());
                datos.put("colonia", colonia != null ? colonia.getNombreColonia() : null);
                datos.put("codigoPostal", colonia != null ? colonia.getCodigoPostal() : null);
                datos.put("fechaRegistro", usuario.getFechaRegistro());
                return datos;
        }
}
