package cl.duoc.api_cloud_native;
import cl.duoc.api_cloud_native.catalogo.*;
import cl.duoc.api_cloud_native.messaging.CategoriaCreadaEvent;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.amqp.ImmediateRequeueAmqpException;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
class CategoriaConsumerTest {
    private final CategoriaLocalRepository repository = mock(CategoriaLocalRepository.class);
    private final CategoriaConsumer consumer = new CategoriaConsumer(repository);
    private final CategoriaCreadaEvent event = new CategoriaCreadaEvent("f96b2c55-c0d2-4b3d-9782-09d225596e42",
        "categoria.creada", "2026-11-02T12:00:00Z", 10L, "Redes");
    @Test void conservaIdOrigenYEvento() {
        consumer.recibir(event);
        verify(repository).saveAndFlush(argThat(c -> c.getCategoriaId().equals(10L) && c.getEventId().equals(event.eventId())));
    }
    @Test void propagaFalloDePersistenciaParaNoConfirmar() {
        when(repository.saveAndFlush(any())).thenThrow(new DataAccessResourceFailureException("RDS detenido"));
        assertThrows(DataAccessResourceFailureException.class, () -> consumer.recibir(event));
    }
    @Test void rechazaEventoInvalidoSinEscribir() {
        assertThrows(ImmediateRequeueAmqpException.class, () -> consumer.recibir(new CategoriaCreadaEvent(null, "otro", null, null, "")));
        verifyNoInteractions(repository);
    }
}
