package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** tblMedicoEspecialista: médico que emite la receta. */
@Entity
@Table(name = "tblMedicoEspecialista")
@Getter @Setter @NoArgsConstructor
public class MedicoEspecialista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_medico")
    private Long id;

    /** Cuenta de usuario del médico (opcional: los médicos registran recetas desde consultorio). */
    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(nullable = false, length = 80)
    private String nombres;

    @Column(nullable = false, length = 80)
    private String apellidos;

    @Column(nullable = false, unique = true, length = 10)
    private String cmp;

    @Column(length = 60)
    private String especialidad;

    private Integer consultorio;

    public String getNombreCompleto() {
        return "Dr(a). " + nombres + " " + apellidos;
    }
}
