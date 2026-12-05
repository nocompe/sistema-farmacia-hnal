package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * tblDispensacion: atención de una receta por el farmacéutico.
 * PENDIENTE_PAGO -> (Caja registra pago) -> POR_ENTREGAR -> (entrega) -> ATENDIDA. ANULADA en cualquier momento previo.
 */
@Entity
@Table(name = "tblDispensacion", indexes = {@Index(name = "ix_dispensacion_estado_fecha", columnList = "estado, fechaDispensacion")})
@Getter @Setter @NoArgsConstructor
public class Dispensacion {

    public enum Estado { PENDIENTE_PAGO, POR_ENTREGAR, ATENDIDA, ANULADA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dispensacion")
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "id_receta")
    private RecetaMedica receta;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_farmaceutico")
    private Usuario farmaceutico;

    @Column(nullable = false)
    private LocalDateTime fechaDispensacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Estado estado;

    @Column(length = 300)
    private String observaciones;

    @OneToMany(mappedBy = "dispensacion", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id")
    private List<DetalleDispensacion> detalles = new ArrayList<>();

    /** Importe que el paciente debe pagar en Caja (excluye lo cubierto por el SIS). */
    public BigDecimal getMontoAPagar() {
        return detalles.stream().filter(d -> !d.isCubiertoSis())
                .map(DetalleDispensacion::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getMontoCubiertoSis() {
        return detalles.stream().filter(DetalleDispensacion::isCubiertoSis)
                .map(DetalleDispensacion::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getMontoTotal() {
        return getMontoAPagar().add(getMontoCubiertoSis());
    }

    public boolean isModificable() {
        return estado == Estado.PENDIENTE_PAGO || estado == Estado.POR_ENTREGAR;
    }
}
