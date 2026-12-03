package pe.hnal.farmacia.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Formulario de CUS-22 (Cambiar Contraseña). */
@Getter @Setter @NoArgsConstructor
public class CambioClaveForm {
    @NotBlank(message = "Ingrese su contraseña actual")
    private String actual;
    @NotBlank(message = "Ingrese la nueva contraseña")
    private String nueva;
    @NotBlank(message = "Confirme la nueva contraseña")
    private String confirmacion;
}
