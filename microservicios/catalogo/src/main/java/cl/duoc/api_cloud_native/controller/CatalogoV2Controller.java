package cl.duoc.api_cloud_native.controller;

import cl.duoc.api_cloud_native.dto.CatalogoResponseDTO;
import cl.duoc.api_cloud_native.service.CatalogoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v2/catalogo")
public class CatalogoV2Controller {

    @Autowired
    private CatalogoService catalogoService;


    @GetMapping
    public ResponseEntity<Map<String, Object>>
    obtenerCatalogoV2() {

        CatalogoResponseDTO catalogo =
                catalogoService.obtenerCatalogoCompleto();

        Map<String, Object> respuesta =
                new HashMap<>();

        respuesta.put(
                "categorias",
                catalogo.getCategorias()
        );

        respuesta.put(
                "prioridades",
                catalogo.getPrioridades()
        );

        respuesta.put(
                "version",
                "v2"
        );

        respuesta.put(
                "totalCategorias",
                catalogo.getCategorias().size()
        );

        respuesta.put(
                "totalPrioridades",
                catalogo.getPrioridades().size()
        );

        return ResponseEntity.ok(respuesta);
    }
}