package com.mesaTech.mesaTech_bff.controller.v1;

import org.springframework.web.bind.annotation.*;

import com.mesaTech.mesaTech_bff.dto.ActualizarEstadoRequest;
import com.mesaTech.mesaTech_bff.dto.CrearSolicitudRequest;
import com.mesaTech.mesaTech_bff.service.SolicitudService;


@RestController
@RequestMapping("/v1/solicitudes")
public class SolicitudController {

    private final SolicitudService solicitudService;

    public SolicitudController(
            SolicitudService solicitudService) {

        this.solicitudService = solicitudService;
    }

    @GetMapping("/categorias")
    public Object obtenerCategoriasLocales(@RequestHeader("Authorization") String token) {
        return solicitudService.obtenerCategoriasLocales(token);
    }
    // GET /v1/solicitudes
    // Operador / Admin

    @GetMapping
    public Object obtenerSolicitudes(
            @RequestHeader("Authorization") String token) {

        return solicitudService.obtenerSolicitudes(token);
    }

    // GET /v1/solicitudes/mias
    // Cliente / Operador / Admin

    @GetMapping("/mias")
    public Object obtenerMisSolicitudes(
            @RequestHeader("Authorization") String token) {

        return solicitudService.obtenerMisSolicitudes(token);
    }

    // GET /v1/solicitudes/{id}
    // Operador / Admin

    @GetMapping("/{id}")
    public Object obtenerSolicitudPorId(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        return solicitudService.obtenerSolicitudPorId(
                id,
                token
        );
    }

    // POST /v1/solicitudes
    // Cliente / Operador / Admin

    @PostMapping
    public Object crearSolicitud(
            @RequestBody CrearSolicitudRequest solicitud,
            @RequestHeader("Authorization") String token) {

        return solicitudService.crearSolicitud(
                solicitud,
                token
        );
    }

    // PUT /v1/solicitudes/{id}/estado
    // Operador / Admin

    @PutMapping("/{id}/estado")
    public Object actualizarEstado(
            @PathVariable Long id,
            @RequestBody ActualizarEstadoRequest request,
            @RequestHeader("Authorization") String token) {

        return solicitudService.actualizarEstado(
                id,
                request,
                token
        );
    }
}