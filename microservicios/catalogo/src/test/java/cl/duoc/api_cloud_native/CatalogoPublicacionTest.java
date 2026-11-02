package cl.duoc.api_cloud_native;
import cl.duoc.api_cloud_native.entity.Categoria;
import cl.duoc.api_cloud_native.repository.CategoriaRepository;
import cl.duoc.api_cloud_native.messaging.*;
import cl.duoc.api_cloud_native.service.CatalogoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpException;
import org.springframework.web.server.ResponseStatusException;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
@ExtendWith(MockitoExtension.class)
class CatalogoPublicacionTest {
    @Mock CategoriaRepository repository;
    @Mock CategoriaPublisher publisher;
    @InjectMocks CatalogoService service;
    @Test void guardaAntesDePublicarYConservaIdentificadorEnError() {
        Categoria categoria = new Categoria("Redes", "Prueba");
        when(repository.saveAndFlush(categoria)).thenAnswer(call -> { categoria.setId(12L); return categoria; });
        doThrow(new AmqpException("broker detenido")).when(publisher).publicar(any());
        var error = assertThrows(PublicacionFallidaException.class, () -> service.crearCategoria(categoria));
        assertEquals(12L, error.getEvento().categoriaId());
        assertNotNull(error.getEvento().eventId());
        InOrder order = inOrder(repository, publisher);
        order.verify(repository).saveAndFlush(categoria);
        order.verify(publisher).publicar(any());
        verify(repository, never()).delete(any());
    }
    @Test void noGuardaCategoriaInvalida() {
        assertThrows(ResponseStatusException.class, () -> service.crearCategoria(new Categoria(" ", "")));
        verifyNoInteractions(repository, publisher);
    }
}
