package pe.hnal.farmacia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Formulario de CUS-03 (Guardar Informe de Compra) y CUS-02 (Editar Informe de Compra). */
@Getter @Setter @NoArgsConstructor
public class InformeForm {
    private Long id;

    @NotBlank(message = "Ingrese el número de informe")
    @Size(max = 15)
    private String numeroInforme;

    @NotNull(message = "Seleccione el documento de costo y presupuesto aprobado")
    private Long documentoId;

    @Size(max = 40)
    private String ordenReferencia;

    @NotBlank(message = "Ingrese el proveedor")
    @Size(max = 120)
    private String proveedor;

    @NotNull(message = "Ingrese la fecha de compra")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaCompra;

    @Size(max = 500)
    private String observaciones;

    /** CUS-02 Editar Informe de Compra: motivo del cambio. */
    @Size(max = 300)
    private String motivoCambio;
}
