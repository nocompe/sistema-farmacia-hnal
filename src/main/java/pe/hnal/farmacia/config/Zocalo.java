package pe.hnal.farmacia.config;

import org.springframework.stereotype.Component;
import pe.hnal.farmacia.model.Rol;

import java.util.List;
import java.util.Map;

/**
 * Mapa de los 23 casos de uso del sistema (CUS) que se muestra como zócalo en todas las pantallas.
 * Cada loseta guarda su trazabilidad (especificación, actividades, secuencia y componentes)
 * y la pantalla a la que lleva según el rol del usuario.
 */
@Component("zocalo")
public class Zocalo {

    /** Una loseta = un CUS. {@code urls} asocia el rol con la pantalla de entrada ("*" = cualquier rol con acceso). */
    public record Loseta(int numero, String nombre, String actividades, List<String> roles, Map<String, String> urls) {
        public String codigo() { return String.format("%02d", numero); }
        public String cus() { return "CUS-" + codigo(); }
        public String especificacion() { return "3.5." + numero; }
        public String secuencia() { return "4.5." + numero; }
        public String componentes() { return "4.6." + numero; }
    }

    public record Modulo(String nombre, List<Loseta> losetas) {}

    private static final List<String> TODOS = List.of(Rol.ADMIN, Rol.JEFE_COMPRAS, Rol.JEFE_FARMACIA, Rol.FARMACEUTICO, Rol.CAJA, Rol.PACIENTE);

    private static Loseta l(int n, String nombre, String act, List<String> roles, Map<String, String> urls) {
        return new Loseta(n, nombre, act, roles, urls);
    }

    private final List<Modulo> modulos = List.of(
            new Modulo("Compras", List.of(
                    l(1, "Consultar Informe de Compra", "4.2.1.1", List.of(Rol.JEFE_FARMACIA), Map.of("*", "/compras/informes")),
                    l(2, "Editar Informe de Compra", "4.2.1.2", List.of(Rol.JEFE_FARMACIA), Map.of()),
                    l(3, "Guardar Informe de Compra", "4.2.1.3", List.of(Rol.JEFE_FARMACIA), Map.of("*", "/compras/informes/nuevo")),
                    l(4, "Consultar Documento de Costo y Presupuesto", "4.2.1.4", List.of(Rol.JEFE_COMPRAS, Rol.JEFE_FARMACIA), Map.of("*", "/compras/documentos")),
                    l(5, "Guardar Documento", "4.2.1.5", List.of(Rol.JEFE_COMPRAS), Map.of("*", "/compras/documentos/nuevo")),
                    l(6, "Editar Documento", "4.2.1.6", List.of(Rol.JEFE_COMPRAS), Map.of()),
                    l(7, "Eliminar Documento", "4.2.1.7", List.of(Rol.JEFE_COMPRAS), Map.of()),
                    l(8, "Enviar Documento de Costo y Presupuesto", "4.2.1.8", List.of(Rol.JEFE_COMPRAS), Map.of()))),
            new Modulo("Dispensación", List.of(
                    l(9, "Generar Comprobante de Dispensación", "4.3.1.1", List.of(Rol.FARMACEUTICO), Map.of()),
                    l(10, "Registrar Comprobante de Dispensación", "4.3.1.3", List.of(Rol.FARMACEUTICO), Map.of()),
                    l(11, "Actualizar Comprobante de Dispensación", "4.3.1.5", List.of(Rol.FARMACEUTICO), Map.of()),
                    l(12, "Reporte Comprobante de Pago", "4.3.1.7", List.of(Rol.CAJA), Map.of("*", "/caja/reporte")),
                    l(13, "Consultar Comprobante de Dispensación", "4.3.1.2", List.of(Rol.FARMACEUTICO, Rol.PACIENTE),
                            Map.of(Rol.FARMACEUTICO, "/dispensacion/comprobantes", Rol.PACIENTE, "/paciente/comprobantes")),
                    l(14, "Consultar Receta Médica", "4.3.1.4", List.of(Rol.FARMACEUTICO), Map.of("*", "/dispensacion/recetas")),
                    l(15, "Consultar Comprobante de Pago", "4.3.1.6", List.of(Rol.CAJA, Rol.PACIENTE),
                            Map.of(Rol.CAJA, "/caja/comprobantes", Rol.PACIENTE, "/paciente/comprobantes")),
                    l(16, "Registrar Comprobante de Pago", "4.3.1.8", List.of(Rol.CAJA), Map.of("*", "/caja")),
                    l(17, "Consultar Estado de Medicamentos Faltantes", "4.3.1.9",
                            List.of(Rol.FARMACEUTICO, Rol.JEFE_FARMACIA, Rol.JEFE_COMPRAS), Map.of("*", "/dispensacion/faltantes")))),
            new Modulo("Seguridad", List.of(
                    l(18, "Iniciar Sesión", "4.4.1.1", TODOS, Map.of()),
                    l(19, "Registrar Usuario", "4.4.1.2", List.of(Rol.ADMIN), Map.of("*", "/admin/usuarios/nuevo")),
                    l(20, "Actualizar Usuario", "4.4.1.3", List.of(Rol.ADMIN), Map.of("*", "/admin/usuarios")),
                    l(21, "Recuperar Contraseña", "4.4.1.4", TODOS, Map.of()),
                    l(22, "Cambiar Contraseña", "4.4.1.5", TODOS, Map.of("*", "/cuenta/clave")),
                    l(23, "Cerrar Sesión", "4.4.1.6", TODOS, Map.of("*", "/salir"))))
    );

    public List<Modulo> modulos() {
        return modulos;
    }

    /** El CUS está entre las funcionalidades del rol (las demás losetas se muestran atenuadas). */
    public boolean delRol(Loseta l, String rol) {
        return rol != null && l.roles().contains(rol);
    }

    /** Pantalla de entrada del CUS para el rol, o {@code null} si el CUS se inicia desde otra pantalla. */
    public String enlace(Loseta l, String rol) {
        if (!delRol(l, rol)) return null;
        return l.urls().getOrDefault(rol, l.urls().get("*"));
    }
}
