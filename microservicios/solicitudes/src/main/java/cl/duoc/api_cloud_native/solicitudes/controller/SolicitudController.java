package cl.duoc.api_cloud_native.solicitudes.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import cl.duoc.api_cloud_native.solicitudes.dto.CambioEstadoRequest;
import cl.duoc.api_cloud_native.solicitudes.model.EstadoSolicitud;
import cl.duoc.api_cloud_native.solicitudes.model.Solicitud;
import cl.duoc.api_cloud_native.solicitudes.service.SolicitudService;
import jakarta.validation.Valid;

@RestController
public class SolicitudController {

    private final SolicitudService solicitudService;

    public SolicitudController(SolicitudService solicitudService) {
        this.solicitudService = solicitudService;
    }

    @PostMapping("/v1/solicitudes")
    public ResponseEntity<Solicitud> crear(
            @Valid @RequestBody Solicitud solicitud,
            @AuthenticationPrincipal Jwt jwt) {

        String usuario = obtenerIdentificadorUsuario(jwt);
        Solicitud creada = solicitudService.crearSolicitud(solicitud, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping("/v1/solicitudes/mias")
    public ResponseEntity<List<Solicitud>> listarMias(@AuthenticationPrincipal Jwt jwt) {
        String usuario = obtenerIdentificadorUsuario(jwt);
        return ResponseEntity.ok(solicitudService.obtenerMias(usuario));
    }

    @GetMapping("/v1/solicitudes")
    public ResponseEntity<List<Solicitud>> listarTodas() {
        return ResponseEntity.ok(solicitudService.obtenerTodas());
    }

    @GetMapping("/v1/solicitudes/{id}")
    public ResponseEntity<Solicitud> obtenerDetalleV1(@PathVariable Long id) {
        return ResponseEntity.ok(solicitudService.obtenerPorId(id));
    }

    @PutMapping("/v1/solicitudes/{id}/estado")
    public ResponseEntity<Solicitud> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody CambioEstadoRequest body) {

        final EstadoSolicitud nuevoEstado;
        try {
            nuevoEstado = EstadoSolicitud.valueOf(body.estado().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estado inválido. Valores permitidos: CREADA, ASIGNADA, EN_PROCESO, RESUELTA, CERRADA, CANCELADA"
            );
        }

        return ResponseEntity.ok(solicitudService.cambiarEstado(id, nuevoEstado));
    }

    @GetMapping("/v2/solicitudes/{id}")
    public ResponseEntity<Map<String, Object>> obtenerDetalleV2(@PathVariable Long id) {
        Solicitud solicitud = solicitudService.obtenerPorId(id);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("solicitud", solicitud);
        respuesta.put("versionApi", "v2");
        respuesta.put("esCerrada", solicitud.getEstado() == EstadoSolicitud.CERRADA);

        return ResponseEntity.ok(respuesta);
    }

    /**
     * Usa un claim emitido por Microsoft Entra ID para identificar al solicitante.
     * preferred_username es el claim esperado; se incluyen alternativas para
     * tolerar configuraciones distintas del tenant.
     */
    private String obtenerIdentificadorUsuario(Jwt jwt) {
        if (jwt == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "JWT requerido");
        }

        for (String claim : List.of("preferred_username", "email", "upn")) {
            String valor = jwt.getClaimAsString(claim);
            if (valor != null && !valor.isBlank()) {
                return valor;
            }
        }

        String subject = jwt.getSubject();
        if (subject != null && !subject.isBlank()) {
            return subject;
        }

        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "El token no contiene un identificador de usuario utilizable"
        );
    }
    
}
