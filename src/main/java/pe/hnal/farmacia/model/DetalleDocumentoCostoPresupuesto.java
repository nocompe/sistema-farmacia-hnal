package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** tblDetalleDocumentoCyP: partidas del documento de costo y presupuesto. */
@Entity
@Table(name = "tblDetalleDocumentoCyP")
@Getter @Setter @NoArgsConstructor
public class DetalleDocumentoCostoPresupuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_doc")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_documento")
    private DocumentoCostoPresupuesto documento;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "id_producto")
    private RegistroProducto producto;

    @Column(length = 120)
    private String concepto;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal costoUnitario;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    public void recalcular() {
        subtotal = costoUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
