package pe.hnal.farmacia.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Línea de detalle de un documento de costo y presupuesto o de una receta. */
@Getter @Setter @NoArgsConstructor
public class LineaForm {
    private Long productoId;
    private String concepto;
    private Integer cantidad;
    private BigDecimal costoUnitario;
    private String dosis;

    public boolean isVacia() {
        return productoId == null;
    }
}
