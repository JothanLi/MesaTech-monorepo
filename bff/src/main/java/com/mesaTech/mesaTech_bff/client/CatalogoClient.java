package com.mesaTech.mesaTech_bff.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.mesaTech.mesaTech_bff.dto.CrearCategoriaRequest;
import com.mesaTech.mesaTech_bff.dto.CrearPrioridadRequest;

// No accede a la bd y coordina los MS
@Component
public class CatalogoClient {

    private final RestClient restClient;

    public CatalogoClient(
            @Value("${microservicio.catalogo.url}") String catalogoUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(catalogoUrl)
                .build();
    }

    public Object obtenerCatalogo(String token) {
        return restClient.get()
                .uri("/v1/catalogo")
                .header("Authorization", token)
                .retrieve()
                .body(Object.class);
    }

    public Object obtenerCategorias(String token) {
        return restClient.get()
                .uri("/v1/catalogo/categorias")
                .header("Authorization", token)
                .retrieve()
                .body(Object.class);
    }

    public Object obtenerPrioridades(String token) {
        return restClient.get()
                .uri("/v1/catalogo/prioridades")
                .header("Authorization", token)
                .retrieve()
                .body(Object.class);
    }

    public Object obtenerCategoriasPorId(Long id, String token) {
        return restClient.get()
                .uri("/v1/catalogo/categorias/{id}", id)
                .header("Authorization", token)
                .retrieve()
                .body(Object.class);
    }

    public Object obtenerPrioridadesPorId(Long id, String token) {
        return restClient.get()
                .uri("/v1/catalogo/prioridades/{id}", id)
                .header("Authorization", token)
                .retrieve()
                .body(Object.class);
    }

    public Object crearCategoria(
            CrearCategoriaRequest categoria,
            String token) {

        return restClient.post()
                .uri("/v1/catalogo/categorias")
                .header("Authorization", token)
                .body(categoria)
                .retrieve()
                .body(Object.class);
    }

    public Object actualizarCategoria(
            Long id,
            CrearCategoriaRequest categoria,
            String token) {

        return restClient.put()
                .uri("/v1/catalogo/categorias/{id}", id)
                .header("Authorization", token)
                .body(categoria)
                .retrieve()
                .body(Object.class);
    }

    public void eliminarCategoria(Long id, String token) {
        restClient.delete()
                .uri("/v1/catalogo/categorias/{id}", id)
                .header("Authorization", token)
                .retrieve()
                .toBodilessEntity();
    }

    public Object crearPrioridad(
            CrearPrioridadRequest prioridad,
            String token) {

        return restClient.post()
                .uri("/v1/catalogo/prioridades")
                .header("Authorization", token)
                .body(prioridad)
                .retrieve()
                .body(Object.class);
    }

    public Object actualizarPrioridad(
            Long id,
            CrearPrioridadRequest prioridad,
            String token) {

        return restClient.put()
                .uri("/v1/catalogo/prioridades/{id}", id)
                .header("Authorization", token)
                .body(prioridad)
                .retrieve()
                .body(Object.class);
    }

    public void eliminarPrioridad(Long id, String token) {
        restClient.delete()
                .uri("/v1/catalogo/prioridades/{id}", id)
                .header("Authorization", token)
                .retrieve()
                .toBodilessEntity();
    }
}