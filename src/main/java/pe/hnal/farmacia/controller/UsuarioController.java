package pe.hnal.farmacia.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.hnal.farmacia.config.DatosIniciales;
import pe.hnal.farmacia.config.UsuarioPrincipal;
import pe.hnal.farmacia.dto.CambioClaveForm;
import pe.hnal.farmacia.dto.UsuarioForm;
import pe.hnal.farmacia.model.*;
import pe.hnal.farmacia.model.servicio.*;
import pe.hnal.farmacia.repository.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Componente Controller "UsuarioController" de los diagramas de componentes 4.6.18 a 4.6.23 (Módulo de Seguridad)
 * y de las consultas que realiza el Paciente (CUS-13 y CUS-15, diagramas 4.6.13 y 4.6.15).
 * Cada método lleva el nombre del mensaje 1.1 de su diagrama de secuencia (sección 4.5).
 */
@Controller
public class UsuarioController extends ControladorBase {

    private final ServicioUsuario servicioUsuario;
    private final ServicioCorreo servicioCorreo;
    private final ServicioConsultaComprobanteDispensacion servicioConsultaComprobanteD;
    private final ServicioConsultaComprobantePago servicioConsultaPago;
    private final RegistroProductoRepository productos;
    private final RecetaMedicaRepository recetas;
    private final DispensacionRepository dispensaciones;
    private final DocumentoCostoPresupuestoRepository documentos;
    private final InformeCompraRepository informes;
    private final UsuarioRepository usuarios;
    private final boolean demo;

    public UsuarioController(ServicioUsuario servicioUsuario, ServicioCorreo servicioCorreo,
                             ServicioConsultaComprobanteDispensacion servicioConsultaComprobanteD,
                             ServicioConsultaComprobantePago servicioConsultaPago,
                             RegistroProductoRepository productos, RecetaMedicaRepository recetas,
                             DispensacionRepository dispensaciones, DocumentoCostoPresupuestoRepository documentos,
                             InformeCompraRepository informes, UsuarioRepository usuarios,
                             @Value("${app.demo-data:true}") boolean demo) {
        this.servicioUsuario = servicioUsuario;
        this.servicioCorreo = servicioCorreo;
        this.servicioConsultaComprobanteD = servicioConsultaComprobanteD;
        this.servicioConsultaPago = servicioConsultaPago;
        this.productos = productos;
        this.recetas = recetas;
        this.dispensaciones = dispensaciones;
        this.documentos = documentos;
        this.informes = informes;
        this.usuarios = usuarios;
        this.demo = demo;
    }

    // =========================================================== CUS-18 Iniciar Sesión

    /**
     * CUS-18 — 1.1 iniciarSesion(): presenta la interfaz de acceso. Las credenciales se validan en el filtro de
     * Spring Security con ServicioUsuario.validarCredencialesYRol() (1.1.1).
     */
    @GetMapping("/login")
    public String iniciarSesion(@AuthenticationPrincipal UsuarioPrincipal u, Model model) {
        if (u != null) {
            return "redirect:/";
        }
        if (demo) {
            model.addAttribute("demo", true);
            model.addAttribute("claveDemo", DatosIniciales.CLAVE_DEMO);
            model.addAttribute("usuariosDemo", List.of(
                    new String[]{"admin@hnal.gob.pe", "Administrador de Sistema"},
                    new String[]{"compras@hnal.gob.pe", "Jefe de Dpto. de Compras"},
                    new String[]{"jefe.farmacia@hnal.gob.pe", "Jefe de Dpto. de Farmacia"},
                    new String[]{"farmaceutico@hnal.gob.pe", "Farmacéutico"},
                    new String[]{"caja@hnal.gob.pe", "Caja"},
                    new String[]{"paciente@hnal.gob.pe", "Paciente"}));
        }
        return "login";
    }

    /** CUS-18 paso 4 — 1.2 resultadoAccesoSegunRol: menú e indicadores según el rol del usuario. */
    @GetMapping("/")
    public String resultadoAccesoSegunRol(@AuthenticationPrincipal UsuarioPrincipal u, Model model) {
        if (Rol.PACIENTE.equals(u.getRol())) {
            return "redirect:/paciente/comprobantes";
        }
        model.addAttribute("stockBajo", productos.contarStockBajo());
        model.addAttribute("recetasEmitidas", recetas.countByEstado(RecetaMedica.Estado.EMITIDA));
        model.addAttribute("recetasValidadas", recetas.countByEstado(RecetaMedica.Estado.VALIDADA));
        model.addAttribute("pendientesPago", dispensaciones.countByEstado(Dispensacion.Estado.PENDIENTE_PAGO));
        model.addAttribute("porEntregar", dispensaciones.countByEstado(Dispensacion.Estado.POR_ENTREGAR));
        model.addAttribute("atendidas", dispensaciones.countByEstado(Dispensacion.Estado.ATENDIDA));
        model.addAttribute("docsElaborados", documentos.countByEstado(DocumentoCostoPresupuesto.Estado.ELABORADO)
                + documentos.countByEstado(DocumentoCostoPresupuesto.Estado.RECHAZADO));
        model.addAttribute("docsEnviados", documentos.countByEstado(DocumentoCostoPresupuesto.Estado.ENVIADO));
        model.addAttribute("docsSinInforme", documentos.aprobadosSinInforme().size());
        model.addAttribute("informesPorAprobar", informes.countByEstado(InformeCompra.Estado.ELABORADO));
        model.addAttribute("totalUsuarios", usuarios.count());
        return "inicio";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "error/acceso-denegado";
    }

    // =========================================================== CUS-19 Registrar Usuario / CUS-20 Actualizar Usuario

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/usuarios")
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", servicioUsuario.listarUsuarios());
        return "admin/usuarios";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/usuarios/nuevo")
    public String registrarUsuarioForm(Model model) {
        model.addAttribute("form", new UsuarioForm());
        return vistaUsuario(model, "admin/registrar-usuario");
    }

    /** CUS-19 Registrar Usuario — 1.1 registrarUsuario(Usuario usu). */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/usuarios/nuevo")
    public String registrarUsuario(@Valid @ModelAttribute("form") UsuarioForm usu, BindingResult br, Model model,
                                   RedirectAttributes ra) {
        if (br.hasErrors() || usu.getContrasenaInicial() == null || usu.getContrasenaInicial().isBlank()) {
            if (!br.hasErrors()) model.addAttribute("error", "Ingrese la contraseña inicial");
            return vistaUsuario(model, "admin/registrar-usuario");
        }
        try {
            Usuario u = servicioUsuario.validarRegistro(usu);
            ra.addFlashAttribute("ok", "Usuario " + u.getCorreo() + " registrado con el rol asignado");
            return "redirect:/admin/usuarios";
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return vistaUsuario(model, "admin/registrar-usuario");
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/usuarios/{id}/editar")
    public String actualizarUsuarioForm(@PathVariable Long id, Model model) {
        Usuario u = servicioUsuario.obtenerUsuario(id);
        UsuarioForm f = new UsuarioForm();
        f.setId(u.getId());
        f.setNombres(u.getNombres());
        f.setApellidos(u.getApellidos());
        f.setDni(u.getDni());
        f.setCorreo(u.getCorreo());
        f.setTelefono(u.getTelefono());
        f.setRol(u.getRol().getNombre());
        f.setEstado(u.getEstado());
        model.addAttribute("form", f);
        return vistaUsuario(model, "admin/actualizar-usuario");
    }

    /** CUS-20 Actualizar Usuario — 1.1 actualizarUsuario(Usuario usu). */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/usuarios/{id}/editar")
    public String actualizarUsuario(@PathVariable Long id, @Valid @ModelAttribute("form") UsuarioForm usu, BindingResult br,
                                    @AuthenticationPrincipal UsuarioPrincipal admin, Model model, RedirectAttributes ra) {
        usu.setId(id);
        if (br.hasErrors()) return vistaUsuario(model, "admin/actualizar-usuario");
        try {
            servicioUsuario.validarDatosYDuplicidad(usu, admin.getId());
            ra.addFlashAttribute("ok", "La cuenta quedó actualizada con los permisos correspondientes");
            return "redirect:/admin/usuarios";
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return vistaUsuario(model, "admin/actualizar-usuario");
        }
    }

    private String vistaUsuario(Model model, String vista) {
        model.addAttribute("roles", servicioUsuario.roles());
        model.addAttribute("estados", Usuario.Estado.values());
        return vista;
    }

    // =========================================================== CUS-21 Recuperar Contraseña

    @GetMapping("/recuperar")
    public String recuperarContrasena() {
        return "cuenta/recuperar";
    }

    /** CUS-21 — 1.1 SolicitarCodigo(correo). */
    @PostMapping("/recuperar")
    public String solicitarCodigo(@RequestParam String correo, Model model) {
        if (correo == null || !correo.contains("@")) {
            model.addAttribute("error", "Ingrese un correo electrónico válido");
            return "cuenta/recuperar";
        }
        model.addAttribute("correo", correo.trim());
        model.addAttribute("codigoDemo", servicioUsuario.validarCorreoYProcesar(correo));
        model.addAttribute("modoDemo", !servicioCorreo.isConfigurado());
        return "cuenta/restablecer";
    }

    /** CUS-21 — 3.1 validarYRestablecer(codigo, NuevoPass). */
    @PostMapping("/recuperar/restablecer")
    public String validarYRestablecer(@RequestParam String correo, @RequestParam String codigo,
                                      @RequestParam("nueva") String nuevoPass, @RequestParam String confirmacion,
                                      Model model, RedirectAttributes ra) {
        try {
            servicioUsuario.validarCodigoRestablecer(correo, codigo, nuevoPass, confirmacion);
            ra.addFlashAttribute("ok", "Contraseña restablecida. Inicie sesión con su nueva contraseña.");
            return "redirect:/login";
        } catch (NegocioException e) {
            model.addAttribute("correo", correo);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("modoDemo", !servicioCorreo.isConfigurado());
            return "cuenta/restablecer";
        }
    }

    // =========================================================== CUS-22 Cambiar Contraseña

    @GetMapping("/cuenta/clave")
    public String cambiarContrasena(Model model) {
        model.addAttribute("form", new CambioClaveForm());
        return "cuenta/clave";
    }

    /** CUS-22 — 1.1 solicitarCambioPass(actual, nueva). */
    @PostMapping("/cuenta/clave")
    public String solicitarCambioPass(@AuthenticationPrincipal UsuarioPrincipal u, @Valid @ModelAttribute("form") CambioClaveForm form,
                                      BindingResult br, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) return "cuenta/clave";
        try {
            servicioUsuario.validarRequisitosPass(u.getId(), form);
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return "cuenta/clave";
        }
        ra.addFlashAttribute("ok", "La nueva contraseña quedó activa");
        return "redirect:/";
    }

    // =========================================================== CUS-23 Cerrar Sesión

    /** CUS-23 paso 2: mensaje de confirmación con los botones «Cerrar sesión» y «Cancelar». */
    @GetMapping("/salir")
    public String confirmarCierre() {
        return "salir";
    }

    /** CUS-23 — 1.1 cerrarSesion(): invalida la sesión y muestra la pantalla de acceso. */
    @PostMapping("/salir")
    public String cerrarSesion(HttpServletRequest request, HttpServletResponse response, Authentication auth) {
        boolean estabaActiva = servicioUsuario.validarYTerminarSesion(request, response, auth);
        return estabaActiva ? "redirect:/login?salida" : "redirect:/login?expirada";
    }

    // =========================================================== Consultas del Paciente (CUS-13 y CUS-15)

    /** CUS-13 / CUS-15: el paciente busca sus comprobantes de dispensación y de pago. */
    @PreAuthorize("hasRole('PACIENTE')")
    @GetMapping("/paciente/comprobantes")
    public String comprobantesPaciente(@AuthenticationPrincipal UsuarioPrincipal u,
                                       @RequestParam(required = false) String criterio,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                       Model model) {
        model.addAttribute("criterio", criterio);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        try {
            model.addAttribute("dispensaciones", servicioConsultaComprobanteD.buscarComprobantes(criterio, null, u.getDni(), desde, hasta));
            model.addAttribute("pagos", servicioConsultaPago.buscarComprobantes(criterio, null, null, u.getDni(), desde, hasta));
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "paciente/comprobantes";
    }

    /** CUS-13 Consultar Comprobante de Dispensación — 1.1 consultarComprobante(criterios). */
    @PreAuthorize("hasRole('PACIENTE')")
    @GetMapping("/paciente/dispensacion/{id}")
    public String consultarComprobante(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal u, Model model) {
        ComprobanteDispensacion c = servicioConsultaComprobanteD.validarExistenciaYPermisos(id, u.getDni());
        model.addAttribute("c", c);
        model.addAttribute("pagos", servicioConsultaComprobanteD.pagosDe(c));
        model.addAttribute("soloLectura", true);
        return "dispensacion/comprobante";
    }

    /** CUS-15 Consultar Comprobante de Pago — 1.1 consultarComprobante(). */
    @PreAuthorize("hasRole('PACIENTE')")
    @GetMapping("/paciente/pago/{id}")
    public String consultarComprobantePago(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal u, Model model) {
        model.addAttribute("p", servicioConsultaPago.verificarReferenciaYPermiso(id, u.getDni()));
        model.addAttribute("soloLectura", true);
        return "caja/comprobante";
    }
}
