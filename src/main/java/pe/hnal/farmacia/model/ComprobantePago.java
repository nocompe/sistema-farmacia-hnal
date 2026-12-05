package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** tblComprobantePago (EN-04). Estados: Generado, Pagado, Anulado. */
@Entity
@Table(name = "tblComprobantePago", indexes = {@Index(name = "ix_comp_pago_estado_fecha", columnList = "estado, fechaEmision")})
@Getter @Setter @NoArgsConstructor
public class ComprobantePago {

    public enum Estado { GENERADO, PAGADO, ANULADO }

    public enum MetodoPago { EFECTIVO, TARJETA, TRANSFERENCIA, BILLETERA_DIGITAL }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_comprobante_p")
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numeroComprobante;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "id_dispensacion")
    private Dispensacion dispensacion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_cajero")
    private Usuario cajero;

    @Column(nullable = false)
    private LocalDateTime fechaEmision;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montoTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MetodoPago metodoPago;

    @Column(length = 30)
    private String referenciaOperacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Estado estado;

    @Column(length = 300)
    private String motivoAnulacion;
}
