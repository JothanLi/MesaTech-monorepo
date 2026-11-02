package com.mesaTech.mesaTech_bff.dto;

public record CrearSolicitudRequest(
        String titulo,
        String descripcion,
        String categoria,
        Long categoriaId,
        String prioridad
) {
}