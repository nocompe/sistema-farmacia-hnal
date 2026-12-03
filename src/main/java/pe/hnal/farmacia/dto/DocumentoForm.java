package pe.hnal.farmacia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Formulario de CUS-05 (Guardar Documento) y CUS-06 (Editar Documento). */
@Getter @Setter @NoArgsConstructor
public class DocumentoForm {
    private Long id;

    @NotBlank(message = "Ingrese el área solicitante")
    @Size(max = 60)
    private String areaSolicitante;

    @NotNull(message = "Ingrese la fecha")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;

    @Size(max = 500)
    private String observaciones;

    /** CUS-06 Editar Documento: justificación de la modificación. */
    @Size(max = 300)
    private String justificacion;

    private List<LineaForm> lineas = new ArrayList<>();
}
