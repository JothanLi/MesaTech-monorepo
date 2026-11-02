package com.mesaTech.mesaTech_bff.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.mesaTech.mesaTech_bff.dto.ActualizarEstadoRequest;
import com.mesaTech.mesaTech_bff.dto.CrearSolicitudRequest;

@Component
public class SolicitudClient {

        private final RestClient restClient;

    public SolicitudClient(
            @Value("${microservicio.solicitudes.url}") String solicitudesUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(solicitudesUrl)
                .build();
    }

    public Object obtenerCategoriasLocales(String token) {
        return restClient.get().uri("/v1/solicitudes/categorias")
                .header("Authorization", token).retrieve().body(Object.class);
    }
    // V1

    public Object obtenerSolicitudes(String token) {

        return restClient
                .get()
                .uri("/v1/solicitudes")
                .header("Authorization", token)
                .retrieve()
                .body(Object.class);
    }

    public Object obtenerMisSolicitudes(String token) {

        return restClient
                .get()
                .uri("/v1/solicitudes/mias")
                .header("Authorization", token)
                .retrieve()
                .body(Object.class);
    }

    public Object obtenerSolicitudPorId(
            Long id,
            String token) {

        return restClient
                .get()
                .uri("/v1/solicitudes/{id}", id)
                .header("Authorization", token)
                .retrieve()
                .body(Object.class);
    }

    public Object crearSolicitud(
            CrearSolicitudRequest solicitud,
            String token) {

        return restClient
                .post()
                .uri("/v1/solicitudes")
                .header("Authorization", token)
                .body(solicitud)
                .retrieve()
                .body(Object.class);
    }

    public Object actualizarEstado(
            Long id,
            ActualizarEstadoRequest request,
            String token) {

        return restClient
                .put()
                .uri("/v1/solicitudes/{id}/estado", id)
                .header("Authorization", token)
                .body(request)
                .retrieve()
                .body(Object.class);
    }

    // V2

    public Object obtenerSolicitudV2(
            Long id,
            String token) {

        return restClient
                .get()
                .uri("/v2/solicitudes/{id}", id)
                .header("Authorization", token)
                .retrieve()
                .body(Object.class);
    }
}