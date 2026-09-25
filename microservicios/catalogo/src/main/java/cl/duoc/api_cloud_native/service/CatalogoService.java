package cl.duoc.api_cloud_native.service;

import cl.duoc.api_cloud_native.dto.CatalogoResponseDTO;
import cl.duoc.api_cloud_native.entity.Categoria;
import cl.duoc.api_cloud_native.entity.Prioridad;
import cl.duoc.api_cloud_native.repository.CategoriaRepository;
import cl.duoc.api_cloud_native.repository.PrioridadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogoService {

        @Autowired
        private CategoriaRepository categoriaRepository;

        @Autowired
        private PrioridadRepository prioridadRepository;

        public CatalogoResponseDTO obtenerCatalogoCompleto() {
                List<Categoria> categorias = categoriaRepository.findAll();
                List<Prioridad> prioridades = prioridadRepository.findAll();
                return new CatalogoResponseDTO(categorias, prioridades);
        }

        public List<Categoria> obtenerCategorias() {
                return categoriaRepository.findAll();
        }

        public Categoria obtenerCategoriaPorId(Long id) {
                return categoriaRepository
                                .findById(id)
                                .orElseThrow(() -> new RuntimeException(
                                                "Categoria no encontrada con id: " + id));
        }

        public List<Prioridad> obtenerPrioridades() {
                return prioridadRepository.findAll();
        }

        public Prioridad obtenerPrioridadPorId(Long id) {
                return prioridadRepository
                                .findById(id)
                                .orElseThrow(() -> new RuntimeException(
                                                "Prioridad no encontrada con id: " + id));
        }

        public Categoria crearCategoria(Categoria categoria) {
                return categoriaRepository.save(categoria);
        }

        public void eliminarCategoria(Long id) {
                categoriaRepository.deleteById(id);
        }

        public Prioridad crearPrioridad(Prioridad prioridad) {
                return prioridadRepository.save(prioridad);
        }

        public void eliminarPrioridad(Long id) {
                prioridadRepository.deleteById(id);
        }

        public Categoria actualizarCategoria(Long id, Categoria datosActualizados) {
                Categoria categoria = categoriaRepository
                                .findById(id)
                                .orElseThrow(() -> new RuntimeException(
                                                "Categoria no encontrada con id: " + id));
                categoria.setNombre(
                                datosActualizados.getNombre());
                categoria.setDescripcion(
                                datosActualizados.getDescripcion());

                return categoriaRepository.save(categoria);
        }

        public Prioridad actualizarPrioridad(Long id, Prioridad datosActualizados) {
                Prioridad prioridad = prioridadRepository
                                .findById(id)
                                .orElseThrow(() -> new RuntimeException(
                                                "Prioridad no encontrada con id: " + id));
                prioridad.setNivel(
                                datosActualizados.getNivel());
                prioridad.setDescripcion(
                                datosActualizados.getDescripcion());
                return prioridadRepository.save(prioridad);
        }
}