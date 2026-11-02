package cl.duoc.api_cloud_native;

import cl.duoc.api_cloud_native.messaging.*;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class CategoriaPublisherTest {
    private final RabbitTemplate rabbit = mock(RabbitTemplate.class);
    private final CategoriaPublisher publisher = new CategoriaPublisher(rabbit, "catalogo.exchange", "categoria.creada", 0);
    private final CategoriaCreadaEvent event = new CategoriaCreadaEvent("f96b2c55-c0d2-4b3d-9782-09d225596e42",
        "categoria.creada", "2026-11-02T12:00:00Z", 10L, "Redes");

    private void reply(boolean ack, boolean returned) {
        doAnswer(call -> {
            MessagePostProcessor processor = call.getArgument(3);
            Message message = processor.postProcessMessage(new Message(new byte[0], new MessageProperties()));
            assertEquals(MessageDeliveryMode.PERSISTENT, message.getMessageProperties().getDeliveryMode());
            assertEquals(event.eventId(), message.getMessageProperties().getMessageId());
            CorrelationData correlation = call.getArgument(4);
            if (returned) correlation.setReturned(new ReturnedMessage(message, 312, "NO_ROUTE", "catalogo.exchange", "categoria.creada"));
            correlation.getFuture().complete(new CorrelationData.Confirm(ack, ack ? null : "nack"));
            return null;
        }).when(rabbit).convertAndSend(eq("catalogo.exchange"), eq("categoria.creada"), eq(event),
            any(MessagePostProcessor.class), any(CorrelationData.class));
    }
    @Test void confirmaMensajePersistente() { reply(true, false); assertDoesNotThrow(() -> publisher.publicar(event)); }
    @Test void rechazaNack() { reply(false, false); assertThrows(AmqpException.class, () -> publisher.publicar(event)); }
    @Test void rechazaMensajeSinRutaAunqueRecibaAck() { reply(true, true); assertThrows(AmqpException.class, () -> publisher.publicar(event)); }
    @Test void rechazaTimeout() { assertThrows(AmqpException.class, () -> publisher.publicar(event)); }
}
