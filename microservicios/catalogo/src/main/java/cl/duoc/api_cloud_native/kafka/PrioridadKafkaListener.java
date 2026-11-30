package cl.duoc.api_cloud_native.kafka;
import cl.duoc.api_cloud_native.eventos.*;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
@Component
public class PrioridadKafkaListener {
    private final ConsumidorValidado consumidor;
    private final PrioridadEventoService service;
    public PrioridadKafkaListener(ConsumidorValidado consumidor, PrioridadEventoService service) {
        this.consumidor=consumidor; this.service=service;
    }
    @KafkaListener(topics=Topicos.PRIORIDAD, groupId=Topicos.GRUPO_PRIORIDAD,
        concurrency="${app.kafka.concurrency:1}", autoStartup="${app.kafka.consumer-enabled:true}")
    public void prioridad(ConsumerRecord<String,String> r, Acknowledgment ack) throws Exception {
        consumidor.recibir(r, ack, Topicos.GRUPO_PRIORIDAD, "prioridad.nombre", service::procesar);
    }
}
