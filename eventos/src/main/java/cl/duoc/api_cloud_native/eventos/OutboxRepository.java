package cl.duoc.api_cloud_native.eventos;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OutboxRepository extends JpaRepository<EventoPendiente,String> {
    List<EventoPendiente> findTop100ByOrderByCreadoAscEventIdAsc();
}
