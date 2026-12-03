package pe.hnal.farmacia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/** Registro de recetas desde consultorio (apoyo para la demostración del módulo de dispensación). */
@Getter @Setter @NoArgsConstructor
public class RecetaForm {
    @NotNull(message = "Seleccione el paciente")
    private Long pacienteId;
    @NotNull(message = "Seleccione el médico")
    private Long medicoId;
    @NotBlank(message = "Ingrese el diagnóstico")
    @Size(max = 200)
    private String diagnostico;
    @Size(max = 1000)
    private String indicaciones;
    private List<LineaForm> lineas = new ArrayList<>();
}
