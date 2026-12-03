package pe.hnal.farmacia.config;

import org.springframework.stereotype.Component;
import pe.hnal.farmacia.model.Rol;

import java.util.Map;

/** Nombres de los actores del sistema (3.1 Actores de Sistema) para mostrarlos en las vistas: ${@roles.etiqueta(rol)}. */
@Component("roles")
public class EtiquetasRol {

    private static final Map<String, String> ETIQUETAS = Map.of(
            Rol.ADMIN, "Administrador de Sistema",
            Rol.JEFE_COMPRAS, "Jefe de Departamento de Compras",
            Rol.JEFE_FARMACIA, "Jefe de Departamento de Farmacia",
            Rol.FARMACEUTICO, "Farmacéutico",
            Rol.CAJA, "Caja",
            Rol.PACIENTE, "Paciente");

    public String etiqueta(String rol) {
        return rol == null ? "" : ETIQUETAS.getOrDefault(rol, rol);
    }
}
