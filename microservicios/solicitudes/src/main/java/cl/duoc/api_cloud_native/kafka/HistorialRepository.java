package cl.duoc.api_cloud_native.kafka;
import org.springframework.data.jpa.repository.JpaRepository;
public interface HistorialRepository extends JpaRepository<SolicitudHistorialEstado,String> {}
