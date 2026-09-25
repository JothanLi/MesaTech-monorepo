package com.mesaTech.mesaTech_bff.service;

import org.springframework.stereotype.Service;

import com.mesaTech.mesaTech_bff.client.CatalogoClient;
import com.mesaTech.mesaTech_bff.dto.CrearCategoriaRequest;
import com.mesaTech.mesaTech_bff.dto.CrearPrioridadRequest;

@Service
public class CatalogoService {

    private final CatalogoClient catalogoClient;

    public CatalogoService(CatalogoClient catalogoClient) {
        this.catalogoClient = catalogoClient;
    }

    public Object obtenerCatalogo(String token) {
        return catalogoClient.obtenerCatalogo(token);
    }

    public Object obtenerCategorias(String token) {
        return catalogoClient.obtenerCategorias(token);
    }

    public Object obtenerPrioridades(String token) {
        return catalogoClient.obtenerPrioridades(token);
    }

    public Object obtenerCategoriasPorId(Long id, String token) {
        return catalogoClient.obtenerCategoriasPorId(id, token);
    }

    public Object obtenerPrioridadesPorId(Long id, String token) {
        return catalogoClient.obtenerPrioridadesPorId(id, token);
    }

    public Object crearCategoria(
            CrearCategoriaRequest categoria,
            String token) {

        return catalogoClient.crearCategoria(categoria, token);
    }

    public Object actualizarCategoria(
            Long id,
            CrearCategoriaRequest categoria,
            String token) {

        return catalogoClient.actualizarCategoria(
                id,
                categoria,
                token
        );
    }

    public void eliminarCategoria(Long id, String token) {
        catalogoClient.eliminarCategoria(id, token);
    }

    public Object crearPrioridad(
            CrearPrioridadRequest prioridad,
            String token) {

        return catalogoClient.crearPrioridad(prioridad, token);
    }

    public Object actualizarPrioridad(
            Long id,
            CrearPrioridadRequest prioridad,
            String token) {

        return catalogoClient.actualizarPrioridad(
                id,
                prioridad,
                token
        );
    }

    public void eliminarPrioridad(Long id, String token) {
        catalogoClient.eliminarPrioridad(id, token);
    }
}