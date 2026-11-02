package cl.duoc.api_cloud_native;
import cl.duoc.api_cloud_native.catalogo.*;
import cl.duoc.api_cloud_native.messaging.CategoriaCreadaEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.core.MessageProperties;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class CategoriaPersistenceTest {
    @Autowired CategoriaConsumer consumer;
    @Autowired CategoriaLocalRepository repository;
    @Autowired org.springframework.amqp.support.converter.MessageConverter converter;
    @Test void jsonSeConvierteYPersisteYReentregaNoDuplicaOrigen() {
        var event = new CategoriaCreadaEvent("f96b2c55-c0d2-4b3d-9782-09d225596e42",
            "categoria.creada", "2026-11-02T12:00:00Z", 918273L, "Categoria integracion");
        var message = converter.toMessage(event, new MessageProperties());
        var received = (CategoriaCreadaEvent) converter.fromMessage(message);
        consumer.recibir(received);
        consumer.recibir(received);
        CategoriaLocal saved = repository.findById(918273L).orElseThrow();
        assertEquals(event.nombre(), saved.getNombre());
        assertEquals(event.eventId(), saved.getEventId());
        assertEquals(1, repository.findAll().stream().filter(c -> c.getCategoriaId().equals(918273L)).count());
    }
}
