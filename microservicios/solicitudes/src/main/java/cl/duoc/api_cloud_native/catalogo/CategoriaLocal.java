package cl.duoc.api_cloud_native.catalogo;
import jakarta.persistence.*;
@Entity
@Table(name="categorias_locales")
public class CategoriaLocal {
    @Id
    private Long categoriaId;
    @Column(nullable=false, length=255)
    private String nombre;
    @Column(nullable=false, length=36)
    private String eventId;
    @Column(nullable=false)
    private String fechaEvento;
    protected CategoriaLocal() { }
    public CategoriaLocal(Long categoriaId, String nombre, String eventId, String fechaEvento) {
        this.categoriaId=categoriaId; this.nombre=nombre; this.eventId=eventId; this.fechaEvento=fechaEvento;
    }
    public Long getCategoriaId() { return categoriaId; }
    public String getNombre() { return nombre; }
    public String getEventId() { return eventId; }
    public String getFechaEvento() { return fechaEvento; }
}
