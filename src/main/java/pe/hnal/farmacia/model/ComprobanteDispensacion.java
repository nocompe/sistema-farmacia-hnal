package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** tblComprobanteDispensacion (EN-05). Estados: Generado, Pendiente, Atendido, Anulado. */
@Entity
@Table(name = "tblComprobanteDispensacion", indexes = {@Index(name = "ix_comp_disp_estado_fecha", columnList = "estado, fechaEmision")})
@Getter @Setter @NoArgsConstructor
public class ComprobanteDispensacion {

    /** GENERADO: listo para entregar · PENDIENTE: espera pago en Caja · ATENDIDO: medicamentos entregados. */
    public enum Estado { GENERADO, PENDIENTE, ATENDIDO, ANULADO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_comprobante_d")
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numeroComprobante;

    @OneToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "id_dispensacion", unique = true)
    private Dispensacion dispensacion;

    @Column(nullable = false)
    private LocalDateTime fechaEmision;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Estado estado;

    @Column(length = 300)
    private String motivoCorreccion;

    /** CUS-11: farmacéutico responsable de la última corrección. */
    @ManyToOne
    @JoinColumn(name = "id_responsable")
    private Usuario responsableCorreccion;

    private LocalDateTime fechaCorreccion;
}
