package cl.duoc.api_cloud_native.kafka;
import cl.duoc.api_cloud_native.eventos.*;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
@Component
public class SolicitudKafkaListeners {
    private final ConsumidorValidado consumidor;
    private final SolicitudEventoService service;
    public SolicitudKafkaListeners(ConsumidorValidado consumidor, SolicitudEventoService service) {
        this.consumidor=consumidor; this.service=service;
    }
    @KafkaListener(topics=Topicos.CREADAS, groupId=Topicos.GRUPO_CREADAS,
        concurrency="${app.kafka.concurrency:1}", autoStartup="${app.kafka.consumer-enabled:true}")
    public void creada(ConsumerRecord<String,String> r, Acknowledgment ack) throws Exception {
        consumidor.recibir(r, ack, Topicos.GRUPO_CREADAS, "solicitud.creada", service::creada);
    }
    @KafkaListener(topics=Topicos.ESTADO, groupId=Topicos.GRUPO_ESTADO,
        concurrency="${app.kafka.concurrency:1}", autoStartup="${app.kafka.consumer-enabled:true}")
    public void estado(ConsumerRecord<String,String> r, Acknowledgment ack) throws Exception {
        consumidor.recibir(r, ack, Topicos.GRUPO_ESTADO, "solicitud.estado", service::estado);
    }
}
