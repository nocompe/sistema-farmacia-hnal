package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** tblRecetaMedica (EN-03). Estados: Emitida, Validada, Atendida, Anulada. */
@Entity
@Table(name = "tblRecetaMedica", indexes = {@Index(name = "ix_receta_estado_fecha", columnList = "estado, fechaEmision")})
@Getter @Setter @NoArgsConstructor
public class RecetaMedica {

    public enum Estado { EMITIDA, VALIDADA, ATENDIDA, ANULADA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_receta")
    private Long id;

    @Column(nullable = false, unique = true, length = 15)
    private String codigoReceta;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_paciente")
    private Paciente paciente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_medico")
    private MedicoEspecialista medico;

    @Column(nullable = false)
    private LocalDate fechaEmision;

    @Column(length = 200)
    private String diagnostico;

    @Column(length = 1000)
    private String indicaciones;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Estado estado = Estado.EMITIDA;

    @Column(length = 300)
    private String observacion;

    @OneToMany(mappedBy = "receta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id")
    private List<DetalleReceta> detalles = new ArrayList<>();

    public void agregarDetalle(RegistroProducto producto, int cantidad, String dosis) {
        DetalleReceta d = new DetalleReceta();
        d.setReceta(this);
        d.setProducto(producto);
        d.setCantidad(cantidad);
        d.setDosis(dosis);
        detalles.add(d);
    }
}
