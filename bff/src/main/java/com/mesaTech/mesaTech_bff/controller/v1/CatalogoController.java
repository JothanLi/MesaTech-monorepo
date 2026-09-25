package com.mesaTech.mesaTech_bff.controller.v1;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mesaTech.mesaTech_bff.dto.CrearCategoriaRequest;
import com.mesaTech.mesaTech_bff.dto.CrearPrioridadRequest;
import com.mesaTech.mesaTech_bff.service.CatalogoService;

@RestController
@RequestMapping("/v1/catalogo")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    // GET -> Catálogo completo
    @GetMapping
    public Object obtenerCatalogo(
            @RequestHeader("Authorization") String token) {

        return catalogoService.obtenerCatalogo(token);
    }

    // GET -> Categorías
    @GetMapping("/categorias")
    public Object obtenerCategorias(
            @RequestHeader("Authorization") String token) {

        return catalogoService.obtenerCategorias(token);
    }

    // GET -> Prioridades
    @GetMapping("/prioridades")
    public Object obtenerPrioridades(
            @RequestHeader("Authorization") String token) {

        return catalogoService.obtenerPrioridades(token);
    }

    // GET -> Categoría por ID
    @GetMapping("/categorias/{id}")
    public Object obtenerCategoriasPorId(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        return catalogoService.obtenerCategoriasPorId(id, token);
    }

    // GET -> Prioridad por ID
    @GetMapping("/prioridades/{id}")
    public Object obtenerPrioridadesPorId(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        return catalogoService.obtenerPrioridadesPorId(id, token);
    }

    // POST -> Admin puede crear categoría
    @PostMapping("/categorias")
    public ResponseEntity<Object> crearCategoria(
            @RequestBody CrearCategoriaRequest categoria,
            @RequestHeader("Authorization") String token) {

        Object categoriaCreada =
                catalogoService.crearCategoria(categoria, token);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(categoriaCreada);
    }

    // PUT -> Admin puede editar categoría
    @PutMapping("/categorias/{id}")
    public Object actualizarCategoria(
            @PathVariable Long id,
            @RequestBody CrearCategoriaRequest categoria,
            @RequestHeader("Authorization") String token) {

        return catalogoService.actualizarCategoria(
                id,
                categoria,
                token
        );
    }

    // DELETE -> Admin puede eliminar categoría
    @DeleteMapping("/categorias/{id}")
    public ResponseEntity<Void> eliminarCategoria(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        catalogoService.eliminarCategoria(id, token);

        return ResponseEntity.noContent().build();
    }

    // POST -> Admin puede crear prioridad
    @PostMapping("/prioridades")
    public ResponseEntity<Object> crearPrioridad(
            @RequestBody CrearPrioridadRequest prioridad,
            @RequestHeader("Authorization") String token) {

        Object prioridadCreada =
                catalogoService.crearPrioridad(prioridad, token);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(prioridadCreada);
    }

    // PUT -> Admin puede editar prioridad
    @PutMapping("/prioridades/{id}")
    public Object actualizarPrioridad(
            @PathVariable Long id,
            @RequestBody CrearPrioridadRequest prioridad,
            @RequestHeader("Authorization") String token) {

        return catalogoService.actualizarPrioridad(
                id,
                prioridad,
                token
        );
    }

    // DELETE -> Admin puede eliminar prioridad
    @DeleteMapping("/prioridades/{id}")
    public ResponseEntity<Void> eliminarPrioridad(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {

        catalogoService.eliminarPrioridad(id, token);

        return ResponseEntity.noContent().build();
    }
}