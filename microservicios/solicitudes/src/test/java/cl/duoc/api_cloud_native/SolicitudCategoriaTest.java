package cl.duoc.api_cloud_native;
import cl.duoc.api_cloud_native.catalogo.*;
import cl.duoc.api_cloud_native.solicitudes.model.*;
import cl.duoc.api_cloud_native.solicitudes.repository.SolicitudRepository;
import cl.duoc.api_cloud_native.solicitudes.service.SolicitudService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
class SolicitudCategoriaTest {
    private final SolicitudRepository repository = mock(SolicitudRepository.class);
    private final CategoriaLocalRepository categorias = mock(CategoriaLocalRepository.class);
    private final cl.duoc.api_cloud_native.eventos.PublicadorEventos eventos = mock(cl.duoc.api_cloud_native.eventos.PublicadorEventos.class);
    private final SolicitudService service = new SolicitudService(repository, categorias, eventos);
    @Test void rechazaCategoriaNoRecibida() {
        Solicitud solicitud = new Solicitud(); solicitud.setCategoriaId(1L);
        when(categorias.findById(1L)).thenReturn(Optional.empty());
        var error = assertThrows(ResponseStatusException.class, () -> service.crearSolicitud(solicitud, "usuario"));
        assertEquals(409, error.getStatusCode().value()); verifyNoInteractions(repository);
    }
    @Test void usaNombreLocalYNoNombreEnviadoPorCliente() {
        Solicitud solicitud = new Solicitud(); solicitud.setCategoriaId(1L); solicitud.setCategoria("Falso");
        when(categorias.findById(1L)).thenReturn(Optional.of(new CategoriaLocal(1L, "Redes", "evento", "fecha")));
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
        Solicitud result = service.crearSolicitud(solicitud, "usuario");
        assertEquals("Redes", result.getCategoria()); assertEquals("usuario", result.getUsuarioSolicitante());
        assertEquals(EstadoSolicitud.CREADA, result.getEstado());
    }
    @Test void mantieneCompatibilidadPorNombre() {
        Solicitud solicitud = new Solicitud(); solicitud.setCategoria("Redes");
        when(categorias.findByNombre("Redes")).thenReturn(Optional.of(new CategoriaLocal(1L, "Redes", "evento", "fecha")));
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
        assertEquals(1L, service.crearSolicitud(solicitud, "usuario").getCategoriaId());
    }
    @Test void impideResolverSinEstarEnProceso() {
        Solicitud solicitud = new Solicitud(); solicitud.setEstado(EstadoSolicitud.ASIGNADA);
        when(repository.findById(1L)).thenReturn(Optional.of(solicitud));
        assertThrows(ResponseStatusException.class, () -> service.cambiarEstado(1L, EstadoSolicitud.RESUELTA));
        verify(repository, never()).save(any());
    }
}
