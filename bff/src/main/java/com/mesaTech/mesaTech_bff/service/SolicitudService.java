package com.mesaTech.mesaTech_bff.service;

import org.springframework.stereotype.Service;

import com.mesaTech.mesaTech_bff.client.SolicitudClient;
import com.mesaTech.mesaTech_bff.dto.ActualizarEstadoRequest;
import com.mesaTech.mesaTech_bff.dto.CrearSolicitudRequest;

@Service
public class SolicitudService {

    private final SolicitudClient solicitudClient;

    public SolicitudService(SolicitudClient solicitudClient) {
        this.solicitudClient = solicitudClient;
    }

    public Object obtenerCategoriasLocales(String token) {
        return solicitudClient.obtenerCategoriasLocales(token);
    }
    public Object obtenerSolicitudes(String token) {

        return solicitudClient.obtenerSolicitudes(token);
    }

    public Object obtenerMisSolicitudes(String token) {

        return solicitudClient.obtenerMisSolicitudes(token);
    }

    public Object obtenerSolicitudPorId(
            Long id,
            String token) {

        return solicitudClient.obtenerSolicitudPorId(id, token);
    }

    public Object crearSolicitud(
            CrearSolicitudRequest solicitud,
            String token) {

        return solicitudClient.crearSolicitud(
                solicitud,
                token
        );
    }

    public Object actualizarEstado(
            Long id,
            ActualizarEstadoRequest request,
            String token) {

        return solicitudClient.actualizarEstado(
                id,
                request,
                token
        );
    }

    public Object obtenerSolicitudV2(
            Long id,
            String token) {

        return solicitudClient.obtenerSolicitudV2(
                id,
                token
        );
    }
}