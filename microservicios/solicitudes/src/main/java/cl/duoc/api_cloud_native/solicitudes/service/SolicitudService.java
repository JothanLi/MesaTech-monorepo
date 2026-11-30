package cl.duoc.api_cloud_native.solicitudes.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import cl.duoc.api_cloud_native.solicitudes.model.EstadoSolicitud;
import cl.duoc.api_cloud_native.solicitudes.model.Solicitud;
import cl.duoc.api_cloud_native.solicitudes.repository.SolicitudRepository;

@Service
public class SolicitudService {

    private static final Map<EstadoSolicitud, Set<EstadoSolicitud>> TRANSICIONES_VALIDAS = Map.of(
        EstadoSolicitud.CREADA, Set.of(EstadoSolicitud.ASIGNADA, EstadoSolicitud.CANCELADA),
        EstadoSolicitud.ASIGNADA, Set.of(EstadoSolicitud.EN_PROCESO, EstadoSolicitud.CANCELADA),
        EstadoSolicitud.EN_PROCESO, Set.of(EstadoSolicitud.RESUELTA, EstadoSolicitud.CANCELADA),
        EstadoSolicitud.RESUELTA, Set.of(EstadoSolicitud.CERRADA),
        EstadoSolicitud.CERRADA, Set.of(),
        EstadoSolicitud.CANCELADA, Set.of()
);

private final SolicitudRepository solicitudRepository;

private final cl.duoc.api_cloud_native.catalogo.CategoriaLocalRepository categorias;
private final cl.duoc.api_cloud_native.eventos.PublicadorEventos eventos;
public SolicitudService(SolicitudRepository solicitudRepository,
        cl.duoc.api_cloud_native.catalogo.CategoriaLocalRepository categorias,
        cl.duoc.api_cloud_native.eventos.PublicadorEventos eventos) {
    this.solicitudRepository = solicitudRepository;
    this.categorias = categorias;
    this.eventos = eventos;
}

@org.springframework.transaction.annotation.Transactional
public Solicitud crearSolicitud(Solicitud solicitud, String usuarioSolicitante) {
    var local = solicitud.getCategoriaId() != null
        ? categorias.findById(solicitud.getCategoriaId())
        : categorias.findByNombre(solicitud.getCategoria() == null ? "" : solicitud.getCategoria().trim());
    var categoria = local.orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
        "La categoria todavia no esta disponible en Solicitudes. Actualice las categorias locales."));
    solicitud.setCategoriaId(categoria.getCategoriaId());
    solicitud.setCategoria(categoria.getNombre());
    // El backend controla estos campos; no se confía en valores enviados por el cliente.
    solicitud.setId(null);
    solicitud.setUsuarioSolicitante(usuarioSolicitante);
    solicitud.setEstado(EstadoSolicitud.CREADA);
    solicitud.setFechaCreacion(null);
    Solicitud guardada = solicitudRepository.save(solicitud);
    eventos.registrar(cl.duoc.api_cloud_native.eventos.Topicos.CREADAS,
        cl.duoc.api_cloud_native.eventos.Evento.creada(guardada.getId(), guardada.getPrioridad()));
    return guardada;
}

public List<Solicitud> obtenerMias(String usuarioSolicitante) {
    return solicitudRepository.findByUsuarioSolicitante(usuarioSolicitante);
}

public List<Solicitud> obtenerTodas() {
    return solicitudRepository.findAll();
}

public Solicitud obtenerPorId(Long id) {
    return solicitudRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Solicitud no encontrada"
            ));
}

@org.springframework.transaction.annotation.Transactional
public Solicitud cambiarEstado(Long id, EstadoSolicitud nuevoEstado) {
    Solicitud solicitud = obtenerPorId(id);
    EstadoSolicitud estadoActual = solicitud.getEstado();

    if (!TRANSICIONES_VALIDAS.getOrDefault(estadoActual, Set.of()).contains(nuevoEstado)) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Transición de estado inválida: " + estadoActual + " -> " + nuevoEstado
        );
    }

    solicitud.setEstado(nuevoEstado);
    Solicitud guardada = solicitudRepository.save(solicitud);
    eventos.registrar(cl.duoc.api_cloud_native.eventos.Topicos.ESTADO,
        cl.duoc.api_cloud_native.eventos.Evento.estado(guardada.getId(), estadoActual.name(), nuevoEstado.name()));
    return guardada;
}
    
}
