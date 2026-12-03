package pe.hnal.farmacia.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pe.hnal.farmacia.model.Usuario;

/** Formulario de CUS-19 (Registrar Usuario) y CUS-20 (Actualizar Usuario). */
@Getter @Setter @NoArgsConstructor
public class UsuarioForm {
    private Long id;

    @NotBlank(message = "Ingrese los nombres")
    @Size(max = 80)
    private String nombres;

    @NotBlank(message = "Ingrese los apellidos")
    @Size(max = 80)
    private String apellidos;

    @NotBlank(message = "Ingrese el DNI")
    @Pattern(regexp = "\\d{8}", message = "El DNI debe tener 8 dígitos")
    private String dni;

    @NotBlank(message = "Ingrese el correo")
    @Email(message = "Correo electrónico no válido")
    @Size(max = 120)
    private String correo;

    @Pattern(regexp = "^$|\\d{6,15}", message = "Teléfono no válido")
    private String telefono;

    @NotBlank(message = "Seleccione el rol")
    private String rol;

    private Usuario.Estado estado = Usuario.Estado.ACTIVO;

    /** Solo al registrar (CUS-19). */
    private String contrasenaInicial;
}
