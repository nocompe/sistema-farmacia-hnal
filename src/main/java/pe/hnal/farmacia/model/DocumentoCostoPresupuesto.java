package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * tblDocumentoCyP (EN-01): documento de costo y presupuesto.
 * Estados: Elaborado -> Enviado (en revisión) -> Aprobado | Rechazado (observado). Anulado = eliminación lógica (CUS-07).
 */
@Entity
@Table(name = "tblDocumentoCyP", indexes = {@Index(name = "ix_documento_estado_fecha", columnList = "estado, fecha")})
@Getter @Setter @NoArgsConstructor
public class DocumentoCostoPresupuesto {

    public enum Estado { ELABORADO, ENVIADO, APROBADO, RECHAZADO, ANULADO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_documento")
    private Long id;

    @Column(name = "codigo_documento", nullable = false, unique = true, length = 15)
    private String codigo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(nullable = false, length = 60)
    private String areaSolicitante;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal importeTotal = BigDecimal.ZERO;

    @Column(length = 100)
    private String destinatario;

    @Column(length = 150)
    private String asunto;

    @Column(length = 500)
    private String observaciones;

    /** Observación del Jefe de Farmacia al rechazar el documento (FA-1 de CUN-01). */
    @Column(length = 500)
    private String observacionRevision;

    @Column(length = 300)
    private String motivoAnulacion;

    private LocalDateTime fechaEnvio;

    /** CUS-06: justificación registrada en la última edición del documento. */
    @Column(length = 300)
    private String justificacionCambio;

    private LocalDateTime fechaModificacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Estado estado = Estado.ELABORADO;

    @OneToMany(mappedBy = "documento", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id")
    private List<DetalleDocumentoCostoPresupuesto> detalles = new ArrayList<>();

    /** Solo se editan, envían o anulan documentos que aún no han sido aprobados ni anulados. */
    public boolean isEditable() {
        return estado == Estado.ELABORADO || estado == Estado.RECHAZADO;
    }

    public void recalcularTotal() {
        detalles.forEach(DetalleDocumentoCostoPresupuesto::recalcular);
        importeTotal = detalles.stream().map(DetalleDocumentoCostoPresupuesto::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
