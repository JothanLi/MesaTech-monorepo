package cl.duoc.api_cloud_native.catalogo;
import java.util.List;
import org.springframework.web.bind.annotation.*;
@RestController
public class CategoriaLocalController {
    private final CategoriaLocalRepository repository;
    public CategoriaLocalController(CategoriaLocalRepository repository) { this.repository=repository; }
    @GetMapping("/v1/solicitudes/categorias")
    public List<CategoriaLocal> listar() { return repository.findAll(); }
}
