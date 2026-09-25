package com.mesaTech.mesaTech_bff.controller.v2;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mesaTech.mesaTech_bff.service.SolicitudService;

@RestController
@RequestMapping("/v2/solicitudes")
public class SolicitudV2Controller {

    private final SolicitudService solicitudService;

    public SolicitudV2Controller(
            SolicitudService solicitudService) {

        this.solicitudService = solicitudService;
    }

    @GetMapping("/{id}")
    public Object obtenerSolicitudV2(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        return solicitudService.obtenerSolicitudV2(
                id,
                token
        );
    }
}