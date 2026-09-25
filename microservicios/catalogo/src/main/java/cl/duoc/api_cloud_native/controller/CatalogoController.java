package cl.duoc.api_cloud_native.controller;

import cl.duoc.api_cloud_native.dto.CatalogoResponseDTO;
import cl.duoc.api_cloud_native.entity.Categoria;
import cl.duoc.api_cloud_native.entity.Prioridad;
import cl.duoc.api_cloud_native.service.CatalogoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/catalogo")
public class CatalogoController {

    @Autowired
    private CatalogoService catalogoService;

    @GetMapping
    public ResponseEntity<CatalogoResponseDTO> obtenerCatalogo() {
        return ResponseEntity.ok(catalogoService.obtenerCatalogoCompleto());
    }

    // Todas las categorías
    @GetMapping("/categorias")
    public ResponseEntity<?> obtenerCategorias() {
        return ResponseEntity.ok(
                catalogoService.obtenerCategorias());
    }

    // Categoría id
    @GetMapping("/categorias/{id}")
    public ResponseEntity<?> obtenerCategoriaPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                catalogoService.obtenerCategoriaPorId(id));
    }

    // Todas las prioridades
    @GetMapping("/prioridades")
    public ResponseEntity<?> obtenerPrioridades() {
        return ResponseEntity.ok(
                catalogoService.obtenerPrioridades());
    }

    // Prioridades id
    @GetMapping("/prioridades/{id}")
    public ResponseEntity<?> obtenerPrioridadPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                catalogoService.obtenerPrioridadPorId(id)
        );
    }

    @PostMapping("/categorias")
    public ResponseEntity<Categoria> crearCategoria(@RequestBody Categoria categoria) {
        return new ResponseEntity<>(catalogoService.crearCategoria(categoria), HttpStatus.CREATED);
    }

    @PutMapping("/categorias/{id}")
    public ResponseEntity<Categoria> actualizarCategoria(@PathVariable Long id, @RequestBody Categoria categoria) {
        return ResponseEntity.ok(catalogoService.actualizarCategoria(id, categoria));
    }

    @DeleteMapping("/categorias/{id}")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id) {
        catalogoService.eliminarCategoria(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/prioridades")
    public ResponseEntity<Prioridad> crearPrioridad(@RequestBody Prioridad prioridad) {
        return new ResponseEntity<>(catalogoService.crearPrioridad(prioridad), HttpStatus.CREATED);
    }

    @PutMapping("/prioridades/{id}")
    public ResponseEntity<Prioridad> actualizarPrioridad(@PathVariable Long id, @RequestBody Prioridad prioridad) {
        return ResponseEntity.ok(catalogoService.actualizarPrioridad(id, prioridad));
    }

    @DeleteMapping("/prioridades/{id}")
    public ResponseEntity<Void> eliminarPrioridad(@PathVariable Long id) {
        catalogoService.eliminarPrioridad(id);
        return ResponseEntity.noContent().build();
    }
}