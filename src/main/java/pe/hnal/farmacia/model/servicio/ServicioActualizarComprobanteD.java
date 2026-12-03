package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.*;
import pe.hnal.farmacia.repository.ComprobanteDispensacionRepository;
import pe.hnal.farmacia.repository.ComprobantePagoRepository;
import pe.hnal.farmacia.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * CUS-11 Actualizar Comprobante de Dispensación.
 * Componente Model del diagrama 4.6.11; mensaje 1.1.1 validarComprobanteYPermisos() del diagrama de secuencia 4.5.11
 * (en el diagrama: "validarComrprobanteYPermisos"). Accede a tblComprobanteDispensacion.
 */
@Service
public class ServicioActualizarComprobanteD {

    private final ComprobanteDispensacionRepository comprobantes;
    private final ComprobantePagoRepository pagos;
    private final UsuarioRepository usuarios;
    private final DetalleEntrega detalle;

    public ServicioActualizarComprobanteD(ComprobanteDispensacionRepository comprobantes, ComprobantePagoRepository pagos,
                                          UsuarioRepository usuarios, DetalleEntrega detalle) {
        this.comprobantes = comprobantes;
        this.pagos = pagos;
        this.usuarios = usuarios;
        this.detalle = detalle;
    }

    /**
     * 1.1.1 validarComprobanteYPermisos(): subflujo 1 identifica el comprobante y los campos que pueden corregirse
     * (no se modifica un comprobante cerrado, ni las cantidades si el pago ya fue registrado); subflujo 2 guarda el
     * motivo y el responsable para conservar el registro de la modificación.
     *
     * @param cantidades nuevas cantidades por id de DetalleReceta, o null si solo se corrigen observaciones.
     */
    @Transactional
    public ComprobanteDispensacion validarComprobanteYPermisos(Long comprobanteId, Map<Long, Integer> cantidades,
                                                               String observaciones, String motivo, Long responsableId) {
        ComprobanteDispensacion c = comprobante(comprobanteId);
        Dispensacion d = c.getDispensacion();
        if (!d.isModificable()) {
            throw new NegocioException("El comprobante está " + c.getEstado().name().toLowerCase()
                    + " y no admite correcciones");
        }
        if (Texto.vacio(motivo)) {
            throw new NegocioException("Indique el motivo de la corrección");
        }
        boolean pagado = pagos.findFirstByDispensacionAndEstado(d, ComprobantePago.Estado.PAGADO).isPresent();
        if (pagado && cantidades != null && cambiaCantidades(d, cantidades)) {
            throw new NegocioException("El pago ya fue registrado; para cambiar cantidades, Caja debe anular primero el comprobante de pago");
        }
        if (!pagado && cantidades != null) {
            detalle.aplicarCantidades(d, cantidades);
            detalle.asignarEstado(d, c);
        }
        d.setObservaciones(Texto.limpio(observaciones));
        c.setMotivoCorreccion(motivo.trim());
        c.setResponsableCorreccion(usuarios.getReferenceById(responsableId));
        c.setFechaCorreccion(LocalDateTime.now());
        return c;
    }

    /** Anulación del comprobante de dispensación (con motivo); la receta vuelve a quedar disponible. */
    @Transactional
    public void anularComprobante(Long comprobanteId, String motivo, Long responsableId) {
        ComprobanteDispensacion c = comprobante(comprobanteId);
        Dispensacion d = c.getDispensacion();
        if (!d.isModificable()) {
            throw new NegocioException("El comprobante no puede anularse en su estado actual");
        }
        if (pagos.findFirstByDispensacionAndEstado(d, ComprobantePago.Estado.PAGADO).isPresent()) {
            throw new NegocioException("Existe un pago registrado; Caja debe anularlo antes de anular la dispensación");
        }
        if (Texto.vacio(motivo)) {
            throw new NegocioException("Indique el motivo de anulación");
        }
        d.setEstado(Dispensacion.Estado.ANULADA);
        c.setEstado(ComprobanteDispensacion.Estado.ANULADO);
        c.setMotivoCorreccion(motivo.trim());
        c.setResponsableCorreccion(usuarios.getReferenceById(responsableId));
        c.setFechaCorreccion(LocalDateTime.now());
        d.getReceta().setEstado(RecetaMedica.Estado.VALIDADA);
    }

    /** Cantidades entregadas actualmente por id de DetalleReceta (para precargar el formulario). */
    @Transactional(readOnly = true)
    public Map<Long, Integer> cantidadesActuales(Dispensacion d) {
        Map<Long, Integer> actuales = new HashMap<>();
        for (DetalleReceta dr : d.getReceta().getDetalles()) {
            actuales.put(dr.getId(), d.getDetalles().stream()
                    .filter(x -> x.getProducto().getId().equals(dr.getProducto().getId()))
                    .mapToInt(DetalleDispensacion::getCantidad).sum());
        }
        return actuales;
    }

    @Transactional(readOnly = true)
    public boolean tienePagoRegistrado(Dispensacion d) {
        return pagos.findFirstByDispensacionAndEstado(d, ComprobantePago.Estado.PAGADO).isPresent();
    }

    private boolean cambiaCantidades(Dispensacion d, Map<Long, Integer> cantidades) {
        return cantidadesActuales(d).entrySet().stream()
                .anyMatch(e -> !Objects.equals(e.getValue(), Optional.ofNullable(cantidades.get(e.getKey())).orElse(0)));
    }

    private ComprobanteDispensacion comprobante(Long id) {
        return comprobantes.findById(id).orElseThrow(() -> new NegocioException("El comprobante no existe"));
    }
}
