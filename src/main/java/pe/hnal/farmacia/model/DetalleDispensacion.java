package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** tblDetalleDispensacion: productos y cantidades entregados en cada dispensación. */
@Entity
@Table(name = "tblDetalleDispensacion")
@Getter @Setter @NoArgsConstructor
public class DetalleDispensacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_dispensacion")
    private Dispensacion dispensacion;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "id_producto")
    private RegistroProducto producto;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    /** El producto está cubierto por el SIS para este paciente (FA-3 de CUN-02). */
    private boolean cubiertoSis;

    public void recalcular() {
        this.subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
