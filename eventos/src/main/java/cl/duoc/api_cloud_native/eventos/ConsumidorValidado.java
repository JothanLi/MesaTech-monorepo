package cl.duoc.api_cloud_native.eventos;

import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import jakarta.validation.Validator;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ConsumidorValidado {
    private final Validator validator;
    private final KafkaTemplate<String,String> kafka;
    private final JsonMapper json = JsonMapper.builder().build();
    private final long retardo;
    private final String topicoRetardado;
    private static final Set<String> ESTADOS = Set.of("CREADA", "ASIGNADA", "CANCELADA", "ABIERTA", "EN_PROCESO", "RESUELTA", "CERRADA");

    public ConsumidorValidado(Validator validator, KafkaTemplate<String,String> kafka,
        @Value("${app.kafka.delay-ms:0}") long retardo,
        @Value("${app.kafka.delay-topic:mesatech.solicitudes.creadas}") String topicoRetardado) {
        this.validator=validator; this.kafka=kafka; this.retardo=retardo; this.topicoRetardado=topicoRetardado;
    }
    public void recibir(ConsumerRecord<String,String> record, Acknowledgment ack, String grupo,
        String tipo, Function<Evento,String> servicio) throws Exception {
        Evento evento = null;
        String motivo;
        try {
            evento = json.readValue(record.value(), Evento.class);
            motivo = validar(evento, record.key(), tipo);
        } catch (tools.jackson.core.JacksonException | IllegalArgumentException ex) {
            motivo = "JSON_o_tipo_de_campo_invalido";
        }
        if (motivo != null) {
            var headers = new RecordHeaders(record.headers().toArray());
            headers.add("mesatech-motivo", motivo.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            headers.add("mesatech-origen", record.topic().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            // Si falla DLQ no se confirma el original: el error handler reintenta.
            kafka.send(new ProducerRecord<>(Topicos.DLQ, record.partition(), record.key(), record.value(), headers))
                .get(15, java.util.concurrent.TimeUnit.SECONDS);
            OperacionLog.registrar(record, grupo, evento == null ? null : evento.eventId(), "RECHAZADO_DLQ", motivo);
            ack.acknowledge();
            return;
        }
        if (retardo > 0 && record.topic().equals(topicoRetardado)) Thread.sleep(Math.min(retardo, 10000));
        final String decision;
        try {
            decision = servicio.apply(evento); // El proxy @Transactional confirma antes de retornar.
        } catch (RuntimeException ex) {
            OperacionLog.registrar(record, grupo, evento.eventId(), "REINTENTO", ex.getClass().getSimpleName());
            throw ex;
        }
        OperacionLog.registrar(record, grupo, evento.eventId(), "GUARDADO", decision);
        ack.acknowledge();
    }
    String validar(Evento e, String key, String tipo) {
        if (e == null) return "evento_obligatorio";
        var errores = validator.validate(e);
        if (!errores.isEmpty()) return errores.stream()
            .map(v -> v.getPropertyPath()+":"+v.getMessage()).sorted().collect(Collectors.joining(","));
        if (!tipo.equals(e.tipo())) return "tipo_no_corresponde_al_topico";
        if (!e.entidadId().toString().equals(key)) return "key_debe_coincidir_con_entidadId";
        return switch (tipo) {
            case "solicitud.creada" -> vacio(e.prioridad()) ? "prioridad_obligatoria" : null;
            case "solicitud.estado" -> !ESTADOS.contains(e.estadoNuevo() == null ? "" : e.estadoNuevo())
                || !ESTADOS.contains(e.estadoAnterior() == null ? "" : e.estadoAnterior()) ? "estadoAnterior_o_estadoNuevo_invalido" : null;
            case "prioridad.nombre" -> vacio(e.nombreAnterior()) || vacio(e.nombreNuevo()) ? "nombres_obligatorios" : null;
            default -> "tipo_invalido";
        };
    }
    private static boolean vacio(String s) { return s == null || s.isBlank(); }
}
