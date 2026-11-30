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
        private cl.duoc.api_cloud_native.eventos.PublicadorEventos eventos;
        @Autowired
        private cl.duoc.api_cloud_native.messaging.CategoriaPublisher categoriaPublisher;
        private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CatalogoService.class);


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
                if (categoria.getNombre() == null || categoria.getNombre().isBlank()
                        || categoria.getNombre().trim().length() > 255) {
                    throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, "Nombre obligatorio, maximo 255 caracteres");
                }
                categoria.setId(null);
                categoria.setNombre(categoria.getNombre().trim());
                // La transaccion del repositorio termina ANTES de publicar: no hay atomicidad DB/broker.
                Categoria guardada = categoriaRepository.saveAndFlush(categoria);
                var evento = new cl.duoc.api_cloud_native.messaging.CategoriaCreadaEvent(
                    java.util.UUID.randomUUID().toString(), "categoria.creada", java.time.Instant.now().toString(),
                    guardada.getId(), guardada.getNombre());
                log.info("categoria_guardada categoriaId={} eventId={}", guardada.getId(), evento.eventId());
                try {
                    categoriaPublisher.publicar(evento);
                } catch (org.springframework.amqp.AmqpException ex) {
                    log.warn("publicacion_no_confirmada categoriaId={} eventId={}", guardada.getId(), evento.eventId());
                    throw new cl.duoc.api_cloud_native.messaging.PublicacionFallidaException(evento, ex);
                }
                return guardada;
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

        @org.springframework.transaction.annotation.Transactional
        public Prioridad actualizarPrioridad(Long id, Prioridad datosActualizados) {
                if (datosActualizados.getNivel() == null || datosActualizados.getNivel().isBlank()
                        || datosActualizados.getNivel().length() > 255) {
                    throw new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, "Nivel obligatorio, maximo 255 caracteres");
                }
                Prioridad prioridad = prioridadRepository
                                .findById(id)
                                .orElseThrow(() -> new RuntimeException(
                                                "Prioridad no encontrada con id: " + id));
                String anterior = prioridad.getNivel();
                prioridad.setNivel(
                                datosActualizados.getNivel());
                prioridad.setDescripcion(
                                datosActualizados.getDescripcion());
                Prioridad guardada = prioridadRepository.save(prioridad);
                eventos.registrar(cl.duoc.api_cloud_native.eventos.Topicos.PRIORIDAD,
                    cl.duoc.api_cloud_native.eventos.Evento.prioridad(id, anterior, guardada.getNivel()));
                return guardada;
        }
}
