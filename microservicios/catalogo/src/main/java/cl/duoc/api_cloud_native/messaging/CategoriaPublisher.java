package cl.duoc.api_cloud_native.messaging;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Component
public class CategoriaPublisher {
    private static final Logger log = LoggerFactory.getLogger(CategoriaPublisher.class);
    private final RabbitTemplate rabbit;
    private final String exchange;
    private final String routingKey;
    private final long timeout;
    public CategoriaPublisher(RabbitTemplate rabbit,
            @Value("${app.rabbitmq.exchange}") String exchange,
            @Value("${app.rabbitmq.routing-key}") String routingKey,
            @Value("${app.rabbitmq.confirm-timeout-seconds:10}") long timeout) {
        this.rabbit = rabbit; this.exchange = exchange; this.routingKey = routingKey; this.timeout = timeout;
    }
    public void publicar(CategoriaCreadaEvent evento) {
        var correlation = new CorrelationData(evento.eventId());
        rabbit.convertAndSend(exchange, routingKey, evento, message -> {
            message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            message.getMessageProperties().setMessageId(evento.eventId());
            return message;
        }, correlation);
        try {
            var confirm = correlation.getFuture().get(timeout, TimeUnit.SECONDS);
            if (!confirm.ack() || correlation.getReturned() != null) {
                throw new AmqpException("Publicacion rechazada o sin ruta a la cola");
            }
            log.info("categoria_publicada categoriaId={} eventId={}", evento.categoriaId(), evento.eventId());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new AmqpException("Confirmacion interrumpida", ex);
        } catch (ExecutionException | TimeoutException ex) {
            throw new AmqpException("Publicacion no confirmada", ex);
        }
    }
}
