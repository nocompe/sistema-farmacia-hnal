package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** tblPacientes: datos del paciente y su tipo de seguro. */
@Entity
@Table(name = "tblPacientes")
@Getter @Setter @NoArgsConstructor
public class Paciente {

    public enum TipoSeguro { SIS, PARTICULAR }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paciente")
    private Long id;

    @Column(nullable = false, unique = true, length = 15)
    private String historiaClinica;

    @Column(nullable = false, unique = true, length = 8)
    private String dni;

    @Column(nullable = false, length = 80)
    private String nombres;

    @Column(nullable = false, length = 80)
    private String apellidos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoSeguro tipoSeguro = TipoSeguro.PARTICULAR;

    @Column(length = 15)
    private String telefono;

    @Column(length = 150)
    private String direccion;

    @Column(length = 5)
    private String tipoSangre;

    @Column(length = 500)
    private String alergiasConocidas;

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    public boolean isAseguradoSis() {
        return tipoSeguro == TipoSeguro.SIS;
    }
}
