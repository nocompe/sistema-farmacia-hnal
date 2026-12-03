package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** tblDetalleReceta: medicamentos prescritos en cada receta. */
@Entity
@Table(name = "tblDetalleReceta")
@Getter @Setter @NoArgsConstructor
public class DetalleReceta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_receta")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_receta")
    private RecetaMedica receta;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "id_producto")
    private RegistroProducto producto;

    @Column(nullable = false)
    private int cantidad;

    @Column(length = 100)
    private String dosis;
}
