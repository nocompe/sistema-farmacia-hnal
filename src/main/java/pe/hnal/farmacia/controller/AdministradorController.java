package pe.hnal.farmacia.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.hnal.farmacia.config.UsuarioPrincipal;
import pe.hnal.farmacia.dto.*;
import pe.hnal.farmacia.model.*;
import pe.hnal.farmacia.model.servicio.*;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Componente Controller "AdministradorController" de los diagramas de componentes 4.6.1 a 4.6.17.
 * Recibe las solicitudes de las vistas de los módulos de Compras (CUS-01 a CUS-08) y de Dispensación
 * (CUS-09 a CUS-17), verifica el rol del actor e invoca el servicio (Model) correspondiente a cada caso de uso.
 * Cada método lleva el nombre del mensaje 1.1 de su diagrama de secuencia (sección 4.5).
 */
@Controller
public class AdministradorController extends ControladorBase {

    private static final String INFORMES = "/compras/informes";
    private static final String DOCUMENTOS = "/compras/documentos";
    private static final String COMPROBANTES_D = "/dispensacion/comprobantes";

    private final ServicioConsultaInformeCompra servicioConsultaInforme;
    private final ServicioEditarInformeCompra servicioEditarInforme;
    private final ServicioGuardarInformeCompra servicioGuardarInforme;
    private final ServicioConsultaDocumentoCyP servicioConsultaDocumento;
    private final ServicioGuardarDocumentoCyP servicioGuardarDocumento;
    private final ServicioEditarDocumentoCyP servicioEditarDocumento;
    private final ServicioEliminarDocumentoCyP servicioEliminarDocumento;
    private final ServicioEnviarDocumentoCyP servicioEnviarDocumento;
    private final ServicioGenerarComprobante servicioGenerarComprobante;
    private final ServicioComprobanteDispensacion servicioComprobanteDispensacion;
    private final ServicioActualizarComprobanteD servicioActualizarComprobante;
    private final ServicioReporteComprobantePago servicioReportePago;
    private final ServicioConsultaComprobanteDispensacion servicioConsultaComprobanteD;
    private final ServicioConsultaReceta servicioConsultaReceta;
    private final ServicioConsultaComprobantePago servicioConsultaPago;
    private final ServicioRegistrarComprobantePago servicioRegistrarPago;
    private final ServicioConsultaMedicamentoFaltante servicioFaltantes;
    private final ServicioRecetaConsultorio servicioConsultorio;

    public AdministradorController(ServicioConsultaInformeCompra servicioConsultaInforme,
                                   ServicioEditarInformeCompra servicioEditarInforme,
                                   ServicioGuardarInformeCompra servicioGuardarInforme,
                                   ServicioConsultaDocumentoCyP servicioConsultaDocumento,
                                   ServicioGuardarDocumentoCyP servicioGuardarDocumento,
                                   ServicioEditarDocumentoCyP servicioEditarDocumento,
                                   ServicioEliminarDocumentoCyP servicioEliminarDocumento,
                                   ServicioEnviarDocumentoCyP servicioEnviarDocumento,
                                   ServicioGenerarComprobante servicioGenerarComprobante,
                                   ServicioComprobanteDispensacion servicioComprobanteDispensacion,
                                   ServicioActualizarComprobanteD servicioActualizarComprobante,
                                   ServicioReporteComprobantePago servicioReportePago,
                                   ServicioConsultaComprobanteDispensacion servicioConsultaComprobanteD,
                                   ServicioConsultaReceta servicioConsultaReceta,
                                   ServicioConsultaComprobantePago servicioConsultaPago,
                                   ServicioRegistrarComprobantePago servicioRegistrarPago,
                                   ServicioConsultaMedicamentoFaltante servicioFaltantes,
                                   ServicioRecetaConsultorio servicioConsultorio) {
        this.servicioConsultaInforme = servicioConsultaInforme;
        this.servicioEditarInforme = servicioEditarInforme;
        this.servicioGuardarInforme = servicioGuardarInforme;
        this.servicioConsultaDocumento = servicioConsultaDocumento;
        this.servicioGuardarDocumento = servicioGuardarDocumento;
        this.servicioEditarDocumento = servicioEditarDocumento;
        this.servicioEliminarDocumento = servicioEliminarDocumento;
        this.servicioEnviarDocumento = servicioEnviarDocumento;
        this.servicioGenerarComprobante = servicioGenerarComprobante;
        this.servicioComprobanteDispensacion = servicioComprobanteDispensacion;
        this.servicioActualizarComprobante = servicioActualizarComprobante;
        this.servicioReportePago = servicioReportePago;
        this.servicioConsultaComprobanteD = servicioConsultaComprobanteD;
        this.servicioConsultaReceta = servicioConsultaReceta;
        this.servicioConsultaPago = servicioConsultaPago;
        this.servicioRegistrarPago = servicioRegistrarPago;
        this.servicioFaltantes = servicioFaltantes;
        this.servicioConsultorio = servicioConsultorio;
    }

    // =====================================================================================================
    // MÓDULO DE GESTIÓN DE PRODUCTOS FARMACÉUTICOS — Informe de Compra (actor: Jefe de Departamento de Farmacia)
    // =====================================================================================================

    /** CUS-01 Consultar Informe de Compra — 1.1 consultarInformeCompra(criterios). */
    @PreAuthorize("hasRole('JEFE_FARMACIA')")
    @GetMapping(INFORMES)
    public String consultarInformeCompra(@RequestParam(required = false) String criterio,
                                         @RequestParam(required = false) InformeCompra.Estado estado,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                         Model model) {
        model.addAttribute("criterio", criterio);
        model.addAttribute("estado", estado);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("estados", InformeCompra.Estado.values());
        model.addAttribute("pendientes", servicioConsultaInforme.documentosAprobadosSinInforme());
        try {
            model.addAttribute("informes", servicioConsultaInforme.buscarInformeCompra(criterio, estado, desde, hasta));
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "compras/consultar-informe";
    }

    /** CUS-01 paso 4: el sistema recupera el informe, sus datos y estado para revisión. */
    @PreAuthorize("hasRole('JEFE_FARMACIA')")
    @GetMapping(INFORMES + "/{id}")
    public String verInformeCompra(@PathVariable Long id, Model model) {
        model.addAttribute("informe", servicioConsultaInforme.obtenerInforme(id));
        return "compras/informe";
    }

    /** CUS-03 Guardar Informe de Compra — presenta la interfaz. */
    @PreAuthorize("hasRole('JEFE_FARMACIA')")
    @GetMapping(INFORMES + "/nuevo")
    public String nuevoInformeCompra(@RequestParam(required = false) Long documento, Model model) {
        InformeForm f = new InformeForm();
        f.setDocumentoId(documento);
        f.setFechaCompra(LocalDate.now());
        model.addAttribute("form", f);
        return vistaGuardarInforme(model);
    }

    /** CUS-03 Guardar Informe de Compra — 1.1 guardarInformeCompra(datos). */
    @PreAuthorize("hasRole('JEFE_FARMACIA')")
    @PostMapping(INFORMES + "/nuevo")
    public String guardarInformeCompra(@Valid @ModelAttribute("form") InformeForm datos, BindingResult br,
                                       @AuthenticationPrincipal UsuarioPrincipal u, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) return vistaGuardarInforme(model);
        try {
            InformeCompra i = servicioGuardarInforme.verificarYAlmacenar(datos, u.getId());
            ra.addFlashAttribute("ok", "Informe " + i.getNumeroInforme() + " almacenado correctamente");
            return "redirect:" + INFORMES + "/" + i.getId();
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return vistaGuardarInforme(model);
        }
    }

    private String vistaGuardarInforme(Model model) {
        model.addAttribute("documentos", servicioConsultaInforme.documentosAprobadosSinInforme());
        return "compras/guardar-informe";
    }

    /** CUS-02 Editar Informe de Compra — presenta la interfaz con los datos del informe. */
    @PreAuthorize("hasRole('JEFE_FARMACIA')")
    @GetMapping(INFORMES + "/{id}/editar")
    public String editarInformeCompraForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        InformeCompra i = servicioConsultaInforme.obtenerInforme(id);
        if (!i.isEditable()) {
            ra.addFlashAttribute("error", "El informe " + i.getNumeroInforme() + " está aprobado y cerrado: no admite edición");
            return "redirect:" + INFORMES + "/" + id;
        }
        InformeForm f = new InformeForm();
        f.setId(i.getId());
        f.setNumeroInforme(i.getNumeroInforme());
        f.setDocumentoId(i.getDocumento().getId());
        f.setOrdenReferencia(i.getOrdenReferencia());
        f.setProveedor(i.getProveedor());
        f.setFechaCompra(i.getFechaCompra());
        f.setObservaciones(i.getObservaciones());
        model.addAttribute("form", f);
        model.addAttribute("informe", i);
        return "compras/editar-informe";
    }

    /** CUS-02 Editar Informe de Compra — 1.1 editarInformeCompra(datos). */
    @PreAuthorize("hasRole('JEFE_FARMACIA')")
    @PostMapping(INFORMES + "/{id}/editar")
    public String editarInformeCompra(@PathVariable Long id, @Valid @ModelAttribute("form") InformeForm datos,
                                      BindingResult br, Model model, RedirectAttributes ra) {
        datos.setId(id);
        model.addAttribute("informe", servicioConsultaInforme.obtenerInforme(id));
        if (br.hasErrors()) return "compras/editar-informe";
        try {
            servicioEditarInforme.validarYActualizarInforme(datos);
            ra.addFlashAttribute("ok", "Informe actualizado; se registró la edición");
            return "redirect:" + INFORMES + "/" + id;
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return "compras/editar-informe";
        }
    }

    /** RN-02: aprobación del informe de compra por el Jefe de Farmacia (ingreso de productos al stock). */
    @PreAuthorize("hasRole('JEFE_FARMACIA')")
    @PostMapping(INFORMES + "/{id}/aprobar")
    public String aprobarInformeCompra(@PathVariable Long id, RedirectAttributes ra) {
        String url = INFORMES + "/" + id;
        return ejecutar(ra, "Informe aprobado. Los productos comprados se ingresaron al stock de farmacia.", url, url,
                () -> servicioEditarInforme.aprobarInforme(id));
    }

    // =====================================================================================================
    // Documento de Costo y Presupuesto (actor: Jefe de Departamento de Compras)
    // =====================================================================================================

    /** CUS-04 Consultar Documento de Costo y Presupuesto — 1.1 consultarDocumento(criterios). */
    @PreAuthorize("hasAnyRole('JEFE_COMPRAS','JEFE_FARMACIA')")
    @GetMapping(DOCUMENTOS)
    public String consultarDocumento(@RequestParam(required = false) String criterio,
                                     @RequestParam(required = false) DocumentoCostoPresupuesto.Estado estado,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                     Model model) {
        model.addAttribute("criterio", criterio);
        model.addAttribute("estado", estado);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("estados", DocumentoCostoPresupuesto.Estado.values());
        try {
            model.addAttribute("documentos", servicioConsultaDocumento.validarYBuscarDocumento(criterio, estado, desde, hasta));
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "compras/consultar-documento";
    }

    /** CUS-04 paso 4: el sistema muestra el detalle de costos, presupuesto y su estado. */
    @PreAuthorize("hasAnyRole('JEFE_COMPRAS','JEFE_FARMACIA')")
    @GetMapping(DOCUMENTOS + "/{id}")
    public String verDocumento(@PathVariable Long id, Model model) {
        model.addAttribute("doc", servicioConsultaDocumento.obtenerDocumento(id));
        return "compras/documento";
    }

    /** CUS-05 Guardar Documento — presenta la interfaz. */
    @PreAuthorize("hasRole('JEFE_COMPRAS')")
    @GetMapping(DOCUMENTOS + "/nuevo")
    public String nuevoDocumento(Model model) {
        DocumentoForm f = new DocumentoForm();
        f.setFecha(LocalDate.now());
        f.getLineas().add(new LineaForm());
        model.addAttribute("form", f);
        return vistaDocumento(model, "compras/guardar-documento");
    }

    /** CUS-05 Guardar Documento — 1.1 guardarDocumento(datos). */
    @PreAuthorize("hasRole('JEFE_COMPRAS')")
    @PostMapping(DOCUMENTOS + "/nuevo")
    public String guardarDocumento(@Valid @ModelAttribute("form") DocumentoForm datos, BindingResult br,
                                   @AuthenticationPrincipal UsuarioPrincipal u, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) return vistaDocumento(model, "compras/guardar-documento");
        try {
            DocumentoCostoPresupuesto d = servicioGuardarDocumento.validarYCalcularTotal(datos, u.getId());
            ra.addFlashAttribute("ok", "Documento " + d.getCodigo() + " registrado con un total presupuestado de S/ " + d.getImporteTotal());
            return "redirect:" + DOCUMENTOS + "/" + d.getId();
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return vistaDocumento(model, "compras/guardar-documento");
        }
    }

    /** CUS-06 Editar Documento — presenta la interfaz con las partidas del documento. */
    @PreAuthorize("hasRole('JEFE_COMPRAS')")
    @GetMapping(DOCUMENTOS + "/{id}/editar")
    public String editarDocumentoForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        DocumentoCostoPresupuesto d = servicioConsultaDocumento.obtenerDocumento(id);
        if (!d.isEditable()) {
            ra.addFlashAttribute("error", "El documento " + d.getCodigo() + " está " + d.getEstado().name().toLowerCase()
                    + " y no admite modificaciones");
            return "redirect:" + DOCUMENTOS + "/" + id;
        }
        DocumentoForm f = new DocumentoForm();
        f.setId(d.getId());
        f.setAreaSolicitante(d.getAreaSolicitante());
        f.setFecha(d.getFecha());
        f.setObservaciones(d.getObservaciones());
        d.getDetalles().forEach(det -> {
            LineaForm l = new LineaForm();
            l.setProductoId(det.getProducto().getId());
            l.setConcepto(det.getConcepto());
            l.setCantidad(det.getCantidad());
            l.setCostoUnitario(det.getCostoUnitario());
            f.getLineas().add(l);
        });
        model.addAttribute("form", f);
        model.addAttribute("doc", d);
        return vistaDocumento(model, "compras/editar-documento");
    }

    /** CUS-06 Editar Documento — 1.1 editarDocumento(datos). */
    @PreAuthorize("hasRole('JEFE_COMPRAS')")
    @PostMapping(DOCUMENTOS + "/{id}/editar")
    public String editarDocumento(@PathVariable Long id, @Valid @ModelAttribute("form") DocumentoForm datos,
                                  BindingResult br, Model model, RedirectAttributes ra) {
        datos.setId(id);
        model.addAttribute("doc", servicioConsultaDocumento.obtenerDocumento(id));
        if (br.hasErrors()) return vistaDocumento(model, "compras/editar-documento");
        try {
            DocumentoCostoPresupuesto d = servicioEditarDocumento.validarYActualizarDocumento(datos);
            ra.addFlashAttribute("ok", "Documento actualizado. Presupuesto recalculado: S/ " + d.getImporteTotal());
            return "redirect:" + DOCUMENTOS + "/" + id;
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return vistaDocumento(model, "compras/editar-documento");
        }
    }

    private String vistaDocumento(Model model, String vista) {
        model.addAttribute("productos", servicioConsultaDocumento.productos());
        return vista;
    }

    /** CUS-07 Eliminar Documento — presenta la interfaz (documento, estado actual y motivo). */
    @PreAuthorize("hasRole('JEFE_COMPRAS')")
    @GetMapping(DOCUMENTOS + "/{id}/eliminar")
    public String eliminarDocumentoForm(@PathVariable Long id, Model model) {
        model.addAttribute("doc", servicioConsultaDocumento.obtenerDocumento(id));
        return "compras/eliminar-documento";
    }

    /** CUS-07 Eliminar Documento — 1.1 eliminarDocumento(datosElim). */
    @PreAuthorize("hasRole('JEFE_COMPRAS')")
    @PostMapping(DOCUMENTOS + "/{id}/eliminar")
    public String eliminarDocumento(@PathVariable Long id, @RequestParam(required = false) String motivo, RedirectAttributes ra) {
        return ejecutar(ra, "Documento anulado. Se conserva su registro para trazabilidad.",
                DOCUMENTOS + "/" + id, DOCUMENTOS + "/" + id + "/eliminar",
                () -> servicioEliminarDocumento.verificarYAnularDocumento(id, motivo));
    }

    /** CUS-08 Enviar Documento de Costo y Presupuesto — presenta la interfaz. */
    @PreAuthorize("hasRole('JEFE_COMPRAS')")
    @GetMapping(DOCUMENTOS + "/{id}/enviar")
    public String enviarDocumentoForm(@PathVariable Long id, Model model) {
        DocumentoCostoPresupuesto d = servicioConsultaDocumento.obtenerDocumento(id);
        EnvioForm envio = new EnvioForm();
        envio.setDestinatario(d.getDestinatario() != null ? d.getDestinatario() : "Jefe de Departamento de Farmacia");
        envio.setAsunto("Revisión del documento de costo y presupuesto " + d.getCodigo());
        model.addAttribute("doc", d);
        model.addAttribute("envio", envio);
        return "compras/enviar-documento";
    }

    /** CUS-08 Enviar Documento de Costo y Presupuesto — 1.1 enviarDocumento(datosEnvio). */
    @PreAuthorize("hasRole('JEFE_COMPRAS')")
    @PostMapping(DOCUMENTOS + "/{id}/enviar")
    public String enviarDocumento(@PathVariable Long id, @Valid @ModelAttribute("envio") EnvioForm datosEnvio,
                                  BindingResult br, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("doc", servicioConsultaDocumento.obtenerDocumento(id));
            return "compras/enviar-documento";
        }
        return ejecutar(ra, "Envío registrado. El documento quedó disponible para revisión.",
                DOCUMENTOS + "/" + id, DOCUMENTOS + "/" + id + "/enviar",
                () -> servicioEnviarDocumento.verificarYRegistrarEnvio(id, datosEnvio));
    }

    /** Revisión del documento enviado por el Jefe de Farmacia (CUN-01): aprobar u observar. */
    @PreAuthorize("hasRole('JEFE_FARMACIA')")
    @PostMapping(DOCUMENTOS + "/{id}/revisar")
    public String revisarDocumento(@PathVariable Long id, @RequestParam boolean aprobar,
                                   @RequestParam(required = false) String observacion, RedirectAttributes ra) {
        String url = DOCUMENTOS + "/" + id;
        return ejecutar(ra, aprobar ? "Documento aprobado. Ya puede registrarse el informe de compra."
                        : "Documento observado y devuelto al Departamento de Compras para su corrección.", url, url,
                () -> servicioEnviarDocumento.registrarRevision(id, aprobar, observacion));
    }

    // =====================================================================================================
    // MÓDULO DE DISPENSACIÓN — Farmacéutico
    // =====================================================================================================

    /** CUS-14 Consultar Receta Médica — 1.1 consultarReceta(codigo). */
    @PreAuthorize("hasRole('FARMACEUTICO')")
    @GetMapping("/dispensacion/recetas")
    public String consultarReceta(@RequestParam(required = false) String codigo,
                                  @RequestParam(required = false) RecetaMedica.Estado estado, Model model) {
        model.addAttribute("codigo", codigo);
        model.addAttribute("estado", estado);
        model.addAttribute("estados", RecetaMedica.Estado.values());
        model.addAttribute("recetas", servicioConsultaReceta.validarYBuscarReceta(codigo, estado));
        return "dispensacion/consultar-receta";
    }

    /** CUS-14 paso 4: paciente, medicamentos, dosis y vigencia de la receta. */
    @PreAuthorize("hasRole('FARMACEUTICO')")
    @GetMapping("/dispensacion/recetas/{id}")
    public String verReceta(@PathVariable Long id, Model model) {
        RecetaMedica r = servicioConsultaReceta.obtenerReceta(id);
        model.addAttribute("receta", r);
        servicioConsultaReceta.comprobanteVigente(r).ifPresent(c -> model.addAttribute("comprobante", c));
        return "dispensacion/receta";
    }

    /** Validación de la receta por el farmacéutico (precondición de CUS-09). */
    @PreAuthorize("hasRole('FARMACEUTICO')")
    @PostMapping("/dispensacion/recetas/{id}/validar")
    public String validarReceta(@PathVariable Long id, RedirectAttributes ra) {
        String url = "/dispensacion/recetas/" + id;
        return ejecutar(ra, "Receta validada. Puede generar el comprobante de dispensación.", url, url,
                () -> servicioGenerarComprobante.validarReceta(id));
    }

    @PreAuthorize("hasRole('FARMACEUTICO')")
    @PostMapping("/dispensacion/recetas/{id}/observar")
    public String observarReceta(@PathVariable Long id, @RequestParam(required = false) String motivo, RedirectAttributes ra) {
        String url = "/dispensacion/recetas/" + id;
        return ejecutar(ra, "Receta observada: debe corregirse en el consultorio.", url, url,
                () -> servicioGenerarComprobante.observarReceta(id, motivo));
    }

    /** CUS-09 Generar Comprobante de Dispensación — presenta la interfaz para la receta seleccionada. */
    @PreAuthorize("hasRole('FARMACEUTICO')")
    @GetMapping("/dispensacion/recetas/{id}/generar")
    public String generarComprobanteForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        RecetaMedica r = servicioConsultaReceta.obtenerReceta(id);
        if (r.getEstado() != RecetaMedica.Estado.VALIDADA || servicioConsultaReceta.comprobanteVigente(r).isPresent()) {
            ra.addFlashAttribute("error", r.getEstado() != RecetaMedica.Estado.VALIDADA
                    ? "Receta no válida: primero debe validarse (RN-04)"
                    : "La receta ya tiene un comprobante de dispensación");
            return "redirect:/dispensacion/recetas/" + id;
        }
        model.addAttribute("receta", r);
        model.addAttribute("hoy", LocalDate.now());
        return "dispensacion/generar-comprobante";
    }

    /** CUS-09 Generar Comprobante de Dispensación — 1.1 generarComprobante(datosEntrega). */
    @PreAuthorize("hasRole('FARMACEUTICO')")
    @PostMapping("/dispensacion/recetas/{id}/generar")
    public String generarComprobante(@PathVariable Long id, @RequestParam Map<String, String> datosEntrega,
                                     @AuthenticationPrincipal UsuarioPrincipal u, RedirectAttributes ra) {
        try {
            ComprobanteDispensacion c = servicioGenerarComprobante.validarRecetaYStock(id, cantidades(datosEntrega),
                    datosEntrega.get("observaciones"), u.getId());
            ra.addFlashAttribute("ok", c.getEstado() == ComprobanteDispensacion.Estado.PENDIENTE
                    ? "Comprobante " + c.getNumeroComprobante() + " generado. El paciente debe pagar S/ "
                      + c.getDispensacion().getMontoAPagar() + " en Caja antes de la entrega."
                    : "Comprobante " + c.getNumeroComprobante() + " generado. Medicamentos cubiertos por el SIS: puede registrar la entrega.");
            return "redirect:" + COMPROBANTES_D + "/" + c.getId();
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/dispensacion/recetas/" + id + "/generar";
        }
    }

    /** CUS-13 Consultar Comprobante de Dispensación (búsqueda del personal de farmacia) — 1.1 consultarComprobante(criterios). */
    @PreAuthorize("hasRole('FARMACEUTICO')")
    @GetMapping(COMPROBANTES_D)
    public String consultarComprobante(@RequestParam(required = false) String criterio,
                                       @RequestParam(required = false) ComprobanteDispensacion.Estado estado,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                       Model model) {
        model.addAttribute("criterio", criterio);
        model.addAttribute("estado", estado);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("estados", ComprobanteDispensacion.Estado.values());
        try {
            model.addAttribute("comprobantes", servicioConsultaComprobanteD.buscarComprobantes(criterio, estado, null, desde, hasta));
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "dispensacion/consultar-comprobante";
    }

    @PreAuthorize("hasRole('FARMACEUTICO')")
    @GetMapping(COMPROBANTES_D + "/{id}")
    public String verComprobanteDispensacion(@PathVariable Long id, Model model) {
        ComprobanteDispensacion c = servicioConsultaComprobanteD.validarExistenciaYPermisos(id, null);
        model.addAttribute("c", c);
        model.addAttribute("pagos", servicioConsultaComprobanteD.pagosDe(c));
        return "dispensacion/comprobante";
    }

    /** CUS-10 Registrar Comprobante de Dispensación — presenta la interfaz para verificar la entrega. */
    @PreAuthorize("hasRole('FARMACEUTICO')")
    @GetMapping(COMPROBANTES_D + "/{id}/registrar")
    public String registrarComprobanteForm(@PathVariable Long id, Model model) {
        model.addAttribute("c", servicioConsultaComprobanteD.validarExistenciaYPermisos(id, null));
        return "dispensacion/registrar-comprobante";
    }

    /** CUS-10 Registrar Comprobante de Dispensación — 1.1 registrarComprobante(datosEntrega). */
    @PreAuthorize("hasRole('FARMACEUTICO')")
    @PostMapping(COMPROBANTES_D + "/{id}/registrar")
    public String registrarComprobante(@PathVariable Long id, RedirectAttributes ra) {
        String url = COMPROBANTES_D + "/" + id;
        return ejecutar(ra, "Comprobante registrado: medicamentos entregados y stock actualizado.", url, url + "/registrar",
                () -> servicioComprobanteDispensacion.validarComprobante(id));
    }

    /** CUS-11 Actualizar Comprobante de Dispensación — presenta la interfaz. */
    @PreAuthorize("hasRole('FARMACEUTICO')")
    @GetMapping(COMPROBANTES_D + "/{id}/actualizar")
    public String actualizarComprobanteForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        ComprobanteDispensacion c = servicioConsultaComprobanteD.validarExistenciaYPermisos(id, null);
        if (!c.getDispensacion().isModificable()) {
            ra.addFlashAttribute("error", "El comprobante está " + c.getEstado().name().toLowerCase() + ": cambio no permitido");
            return "redirect:" + COMPROBANTES_D + "/" + id;
        }
        model.addAttribute("c", c);
        model.addAttribute("actuales", servicioActualizarComprobante.cantidadesActuales(c.getDispensacion()));
        model.addAttribute("pagado", servicioActualizarComprobante.tienePagoRegistrado(c.getDispensacion()));
        return "dispensacion/actualizar-comprobante";
    }

    /** CUS-11 Actualizar Comprobante de Dispensación — 1.1 actualizarComprobante(datos, motivo). */
    @PreAuthorize("hasRole('FARMACEUTICO')")
    @PostMapping(COMPROBANTES_D + "/{id}/actualizar")
    public String actualizarComprobante(@PathVariable Long id, @RequestParam Map<String, String> datos,
                                        @RequestParam(required = false) String motivo,
                                        @AuthenticationPrincipal UsuarioPrincipal u, RedirectAttributes ra) {
        Map<Long, Integer> cant = cantidades(datos);
        String url = COMPROBANTES_D + "/" + id;
        return ejecutar(ra, "Corrección registrada en el comprobante", url, url + "/actualizar",
                () -> servicioActualizarComprobante.validarComprobanteYPermisos(id, cant.isEmpty() ? null : cant,
                        datos.get("observaciones"), motivo, u.getId()));
    }

    @PreAuthorize("hasRole('FARMACEUTICO')")
    @PostMapping(COMPROBANTES_D + "/{id}/anular")
    public String anularComprobante(@PathVariable Long id, @RequestParam(required = false) String motivo,
                                    @AuthenticationPrincipal UsuarioPrincipal u, RedirectAttributes ra) {
        String url = COMPROBANTES_D + "/" + id;
        return ejecutar(ra, "Comprobante anulado. La receta vuelve a estar disponible para su atención.", url, url,
                () -> servicioActualizarComprobante.anularComprobante(id, motivo, u.getId()));
    }

    /** CUS-17 Consultar Estado de Medicamentos Faltantes — 1.1 consultarEstadoMedicamento(criterios). */
    @PreAuthorize("hasAnyRole('FARMACEUTICO','JEFE_FARMACIA','JEFE_COMPRAS')")
    @GetMapping("/dispensacion/faltantes")
    public String consultarEstadoMedicamento(@RequestParam(required = false) String medicamento,
                                             @RequestParam(required = false, defaultValue = "alertas") String estado,
                                             Model model) {
        model.addAttribute("medicamento", medicamento);
        model.addAttribute("estado", estado);
        model.addAttribute("productos", servicioFaltantes.validarYRecuperarExistencias(medicamento, estado));
        model.addAttribute("faltante", servicioFaltantes.cantidadFaltante());
        return "dispensacion/consultar-faltantes";
    }

    // =====================================================================================================
    // MÓDULO DE DISPENSACIÓN — Caja
    // =====================================================================================================

    /** CUS-16 paso 3: Caja revisa las atenciones pendientes de pago. */
    @PreAuthorize("hasRole('CAJA')")
    @GetMapping("/caja")
    public String atencionesPendientes(Model model) {
        model.addAttribute("pendientes", servicioRegistrarPago.atencionesPendientes());
        return "caja/pendientes";
    }

    /** CUS-16 Registrar Comprobante de Pago — presenta la interfaz para la atención seleccionada. */
    @PreAuthorize("hasRole('CAJA')")
    @GetMapping("/caja/pagar/{atencion}")
    public String registrarComprobantePagoForm(@PathVariable Long atencion, Model model, RedirectAttributes ra) {
        Dispensacion d = servicioRegistrarPago.obtenerAtencion(atencion);
        if (d.getEstado() != Dispensacion.Estado.PENDIENTE_PAGO) {
            ra.addFlashAttribute("error", "La atención no tiene un pago pendiente");
            return "redirect:/caja";
        }
        model.addAttribute("d", d);
        model.addAttribute("comprobante", servicioRegistrarPago.comprobanteDeAtencion(d));
        model.addAttribute("metodos", ComprobantePago.MetodoPago.values());
        return "caja/registrar-pago";
    }

    /** CUS-16 Registrar Comprobante de Pago — 1.1 registrarComprobantePago(datos). */
    @PreAuthorize("hasRole('CAJA')")
    @PostMapping("/caja/pagar/{atencion}")
    public String registrarComprobantePago(@PathVariable Long atencion,
                                           @RequestParam(required = false) ComprobantePago.MetodoPago metodo,
                                           @RequestParam(required = false) String referencia,
                                           @RequestParam(required = false) BigDecimal importe,
                                           @AuthenticationPrincipal UsuarioPrincipal u, RedirectAttributes ra) {
        try {
            ComprobantePago p = servicioRegistrarPago.validarYRegistrarPago(atencion, metodo, referencia, importe, u.getId());
            ra.addFlashAttribute("ok", "Pago registrado. Comprobante " + p.getNumeroComprobante()
                    + ". El paciente puede recoger sus medicamentos en farmacia.");
            return "redirect:/caja/comprobantes/" + p.getId();
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/caja/pagar/" + atencion;
        }
    }

    /** CUS-15 Consultar Comprobante de Pago (búsqueda de Caja) — 1.1 consultarComprobante(). */
    @PreAuthorize("hasRole('CAJA')")
    @GetMapping("/caja/comprobantes")
    public String consultarComprobantePago(@RequestParam(required = false) String criterio,
                                           @RequestParam(required = false) ComprobantePago.MetodoPago metodo,
                                           @RequestParam(required = false) ComprobantePago.Estado estado,
                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                           Model model) {
        model.addAttribute("criterio", criterio);
        model.addAttribute("metodo", metodo);
        model.addAttribute("estado", estado);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("metodos", ComprobantePago.MetodoPago.values());
        model.addAttribute("estados", ComprobantePago.Estado.values());
        try {
            model.addAttribute("pagos", servicioConsultaPago.buscarComprobantes(criterio, estado, metodo, null, desde, hasta));
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "caja/consultar-pago";
    }

    @PreAuthorize("hasRole('CAJA')")
    @GetMapping("/caja/comprobantes/{id}")
    public String verComprobantePago(@PathVariable Long id, Model model) {
        model.addAttribute("p", servicioConsultaPago.verificarReferenciaYPermiso(id, null));
        return "caja/comprobante";
    }

    @PreAuthorize("hasRole('CAJA')")
    @PostMapping("/caja/comprobantes/{id}/anular")
    public String anularComprobantePago(@PathVariable Long id, @RequestParam(required = false) String motivo, RedirectAttributes ra) {
        String url = "/caja/comprobantes/" + id;
        return ejecutar(ra, "Comprobante de pago anulado. La atención vuelve a quedar pendiente de pago.", url, url,
                () -> servicioRegistrarPago.anularPago(id, motivo));
    }

    /** CUS-12 Reporte Comprobante de Pago — 1.1 generarReporte(filtros). */
    @PreAuthorize("hasRole('CAJA')")
    @GetMapping("/caja/reporte")
    public String generarReporte(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                 @RequestParam(required = false) ComprobantePago.MetodoPago metodo,
                                 @RequestParam(required = false) ComprobantePago.Estado estado, Model model) {
        if (desde == null && hasta == null) {
            desde = LocalDate.now().withDayOfMonth(1);
            hasta = LocalDate.now();
        }
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("metodo", metodo);
        model.addAttribute("estado", estado);
        model.addAttribute("metodos", ComprobantePago.MetodoPago.values());
        model.addAttribute("estados", ComprobantePago.Estado.values());
        try {
            model.addAttribute("reporte", servicioReportePago.validarYConsolidarReporte(desde, hasta, metodo, estado));
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "caja/reporte";
    }

    /** CUS-12 poscondición: reporte disponible para exportación (CSV compatible con Excel). */
    @PreAuthorize("hasRole('CAJA')")
    @GetMapping("/caja/reporte.csv")
    public void exportarReporte(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                @RequestParam(required = false) ComprobantePago.MetodoPago metodo,
                                @RequestParam(required = false) ComprobantePago.Estado estado,
                                HttpServletResponse response) throws IOException {
        ServicioReporteComprobantePago.Reporte r = servicioReportePago.validarYConsolidarReporte(desde, hasta, metodo, estado);
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=reporte-comprobantes-pago.csv");
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        PrintWriter w = new PrintWriter(new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8));
        w.write('﻿');
        w.println("Numero;Fecha;Paciente;DNI;Receta;Medio de pago;Referencia;Importe;Estado;Cajero");
        for (ComprobantePago p : r.comprobantes()) {
            Paciente pac = p.getDispensacion().getReceta().getPaciente();
            w.println(String.join(";", p.getNumeroComprobante(), p.getFechaEmision().format(f), pac.getNombreCompleto(),
                    pac.getDni(), p.getDispensacion().getReceta().getCodigoReceta(), p.getMetodoPago().name(),
                    p.getReferenciaOperacion() == null ? "" : p.getReferenciaOperacion(), p.getMontoTotal().toPlainString(),
                    p.getEstado().name(), p.getCajero().getNombreCompleto()));
        }
        w.println(";;;;;;Total recaudado;" + r.totalRecaudado().toPlainString() + ";;");
        w.flush();
    }

    // =====================================================================================================
    // Apoyo (no es un CUS): registro de recetas emitidas en consultorio, para alimentar la dispensación
    // =====================================================================================================

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/recetas/nueva")
    public String nuevaReceta(Model model) {
        RecetaForm f = new RecetaForm();
        f.getLineas().add(new LineaForm());
        model.addAttribute("form", f);
        return vistaReceta(model);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/recetas/nueva")
    public String emitirReceta(@Valid @ModelAttribute("form") RecetaForm form, BindingResult br, Model model,
                               RedirectAttributes ra) {
        if (br.hasErrors()) return vistaReceta(model);
        try {
            RecetaMedica r = servicioConsultorio.emitir(form);
            ra.addFlashAttribute("ok", "Receta " + r.getCodigoReceta() + " registrada. Ya puede atenderse en farmacia.");
            return "redirect:/admin/recetas/nueva";
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return vistaReceta(model);
        }
    }

    private String vistaReceta(Model model) {
        model.addAttribute("pacientes", servicioConsultorio.pacientes());
        model.addAttribute("medicos", servicioConsultorio.medicos());
        model.addAttribute("productos", servicioConsultaDocumento.productos());
        return "admin/receta-form";
    }

    /** Lee los campos cant_{idDetalleReceta} del formulario de entrega. */
    static Map<Long, Integer> cantidades(Map<String, String> params) {
        Map<Long, Integer> m = new HashMap<>();
        params.forEach((k, v) -> {
            if (k.startsWith("cant_")) {
                try {
                    m.put(Long.parseLong(k.substring(5)), v == null || v.isBlank() ? 0 : Integer.parseInt(v.trim()));
                } catch (NumberFormatException e) {
                    throw new NegocioException("Las cantidades deben ser números enteros");
                }
            }
        });
        return m;
    }
}
