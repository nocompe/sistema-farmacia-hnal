package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * tblInformeCompra (EN-02). Estados: Pendiente, Elaborado, Aprobado.
 * Al aprobarse se registra la recepción de los productos y se actualiza el stock.
 */
@Entity
@Table(name = "tblInformeCompra", indexes = {@Index(name = "ix_informe_estado_fecha", columnList = "estado, fechaCompra")})
@Getter @Setter @NoArgsConstructor
public class InformeCompra {

    public enum Estado { PENDIENTE, ELABORADO, APROBADO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_informe")
    private Long id;

    @Column(nullable = false, unique = true, length = 15)
    private String numeroInforme;

    @OneToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "id_documento", unique = true)
    private DocumentoCostoPresupuesto documento;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(length = 40)
    private String ordenReferencia;

    @Column(nullable = false, length = 120)
    private String proveedor;

    @Column(nullable = false)
    private LocalDate fechaCompra;

    @Column(length = 500)
    private String observaciones;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Estado estado = Estado.ELABORADO;

    private LocalDateTime fechaModificacion;

    /** CUS-02: motivo registrado en la última edición del informe. */
    @Column(length = 300)
    private String motivoCambio;

    private LocalDateTime fechaAprobacion;

    public boolean isEditable() {
        return estado != Estado.APROBADO;
    }
}
