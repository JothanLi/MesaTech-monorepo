package cl.duoc.api_cloud_native.catalogo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CategoriaLocalRepository extends JpaRepository<CategoriaLocal, Long> {
    Optional<CategoriaLocal> findByNombre(String nombre);
}
