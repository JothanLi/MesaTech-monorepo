package cl.duoc.api_cloud_native.eventos;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import jakarta.validation.Validation;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConsumidorValidadoTest {
    private final KafkaTemplate<String,String> kafka=mock(KafkaTemplate.class);
    private final Acknowledgment ack=mock(Acknowledgment.class);
    private final Function<Evento,String> servicio=mock(Function.class);
    private final JsonMapper json=JsonMapper.builder().build();
    private final jakarta.validation.ValidatorFactory factory=Validation.buildDefaultValidatorFactory();
    private final ConsumidorValidado consumidor=new ConsumidorValidado(factory.getValidator(), kafka, 0, "");
    @AfterEach void cerrar() { factory.close(); }
    private ConsumerRecord<String,String> record(Evento e) {
        return new ConsumerRecord<>(Topicos.CREADAS, 1, 27, "81", json.writeValueAsString(e));
    }
    @Test void invalidoVaADlqYElSiguienteConMismaKeySeProcesa() throws Exception {
        when(kafka.send(any(ProducerRecord.class))).thenReturn(CompletableFuture.completedFuture(null));
        consumidor.recibir(record(Evento.creada(81L, "")), ack, "grupo", "solicitud.creada", servicio);
        verifyNoInteractions(servicio);
        verify(ack).acknowledge();
        when(servicio.apply(any())).thenReturn("ATENCION_PREFERENTE");
        consumidor.recibir(record(Evento.creada(81L, "ALTA")), ack, "grupo", "solicitud.creada", servicio);
        var order=inOrder(servicio,ack);
        order.verify(ack).acknowledge();
        order.verify(servicio).apply(any());
        order.verify(ack).acknowledge();
        verify(kafka, times(1)).send(any(ProducerRecord.class));
    }
    @Test void noConfirmaSiDlqFalla() {
        when(kafka.send(any(ProducerRecord.class))).thenReturn(CompletableFuture.failedFuture(new RuntimeException("offline")));
        assertThrows(Exception.class, () -> consumidor.recibir(record(Evento.creada(81L,"")), ack, "g", "solicitud.creada", servicio));
        verifyNoInteractions(ack,servicio);
    }
    @Test void noConfirmaSiRdsFalla() {
        when(servicio.apply(any())).thenThrow(new RuntimeException("RDS"));
        assertThrows(RuntimeException.class, () -> consumidor.recibir(record(Evento.creada(81L,"ALTA")), ack, "g", "solicitud.creada", servicio));
        verifyNoInteractions(ack,kafka);
    }
    @Test void rechazaJsonRotoSinInvocarServicio() throws Exception {
        when(kafka.send(any(ProducerRecord.class))).thenReturn(CompletableFuture.completedFuture(null));
        consumidor.recibir(new ConsumerRecord<>(Topicos.CREADAS,0,0,"81","{roto"), ack,"g","solicitud.creada",servicio);
        verifyNoInteractions(servicio); verify(ack).acknowledge();
    }
    @Test void validaKeyTipoCamposEstadosYNombres() {
        assertEquals("key_debe_coincidir_con_entidadId", consumidor.validar(Evento.creada(81L,"ALTA"),"82","solicitud.creada"));
        assertEquals("tipo_no_corresponde_al_topico", consumidor.validar(Evento.creada(81L,"ALTA"),"81","solicitud.estado"));
        assertNotNull(consumidor.validar(Evento.estado(81L,"ABIERTA","DESCONOCIDO"),"81","solicitud.estado"));
        assertNull(consumidor.validar(Evento.estado(81L,"ABIERTA","EN_PROCESO"),"81","solicitud.estado"));
        assertNotNull(consumidor.validar(Evento.prioridad(81L," ","ALTA"),"81","prioridad.nombre"));
        assertNotNull(consumidor.validar(Evento.creada(-1L,"ALTA"),"-1","solicitud.creada"));
        assertNotNull(consumidor.validar(Evento.creada(81L,"A".repeat(256)),"81","solicitud.creada"));
    }
}
