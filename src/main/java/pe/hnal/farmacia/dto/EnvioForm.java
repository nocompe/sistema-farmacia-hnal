package pe.hnal.farmacia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Formulario de CUS-08 (Enviar Documento de Costo y Presupuesto). */
@Getter @Setter @NoArgsConstructor
public class EnvioForm {
    @NotBlank(message = "Seleccione el destinatario")
    @Size(max = 100)
    private String destinatario;

    @NotBlank(message = "Ingrese el asunto")
    @Size(max = 150)
    private String asunto;

    @Size(max = 500)
    private String observaciones;
}
