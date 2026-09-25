package cl.duoc.api_cloud_native.dto;

import cl.duoc.api_cloud_native.entity.Categoria;
import cl.duoc.api_cloud_native.entity.Prioridad;
import java.util.List;

public class CatalogoResponseDTO {
    private List<Categoria> categorias;
    private List<Prioridad> prioridades;

    public CatalogoResponseDTO(List<Categoria> categorias, List<Prioridad> prioridades) {
        this.categorias = categorias;
        this.prioridades = prioridades;
    }

    public List<Categoria> getCategorias() { return categorias; }
    public void setCategorias(List<Categoria> categorias) { this.categorias = categorias; }

    public List<Prioridad> getPrioridades() { return prioridades; }
    public void setPrioridades(List<Prioridad> prioridades) { this.prioridades = prioridades; }
}