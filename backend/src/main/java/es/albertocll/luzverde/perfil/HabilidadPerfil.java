package es.albertocll.luzverde.perfil;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Una habilidad del usuario con su nivel. Vale para cualquier oficio: "Java", "Atención al cliente",
 * "Carretilla elevadora", "Manipulador de alimentos" o "Excel".
 */
@Embeddable
public class HabilidadPerfil {

    @NotBlank(message = "El nombre de la habilidad es obligatorio")
    @Size(max = 100)
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "El nivel es obligatorio")
    @Column(name = "nivel", nullable = false, length = 20)
    private NivelHabilidad nivel;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public NivelHabilidad getNivel() {
        return nivel;
    }

    public void setNivel(NivelHabilidad nivel) {
        this.nivel = nivel;
    }
}
