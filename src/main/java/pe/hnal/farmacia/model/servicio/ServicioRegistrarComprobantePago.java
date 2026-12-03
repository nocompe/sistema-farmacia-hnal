package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.ComprobanteDispensacion;
import pe.hnal.farmacia.model.ComprobantePago;
import pe.hnal.farmacia.model.Dispensacion;
import pe.hnal.farmacia.repository.ComprobanteDispensacionRepository;
import pe.hnal.farmacia.repository.ComprobantePagoRepository;
import pe.hnal.farmacia.repository.DispensacionRepository;
import pe.hnal.farmacia.repository.UsuarioRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * CUS-16 Registrar Comprobante de Pago.
 * Componente Model del diagrama 4.6.16; mensaje 1.1.1 validarYRegistrarPago() del diagrama de secuencia 4.5.16.
 * Accede a tblComprobantePago.
 */
@Service
public class ServicioRegistrarComprobantePago {

    private final DispensacionRepository dispensaciones;
    private final ComprobantePagoRepository pagos;
    private final ComprobanteDispensacionRepository comprobantes;
    private final UsuarioRepository usuarios;

    public ServicioRegistrarComprobantePago(DispensacionRepository dispensaciones, ComprobantePagoRepository pagos,
                                            ComprobanteDispensacionRepository comprobantes, UsuarioRepository usuarios) {
        this.dispensaciones = dispensaciones;
        this.pagos = pagos;
        this.comprobantes = comprobantes;
        this.usuarios = usuarios;
    }

    /** Atenciones (dispensaciones) con importe pendiente de pago. */
    @Transactional(readOnly = true)
    public List<Dispensacion> atencionesPendientes() {
        return dispensaciones.findByEstadoOrderByFechaDispensacionAsc(Dispensacion.Estado.PENDIENTE_PAGO);
    }

    @Transactional(readOnly = true)
    public Dispensacion obtenerAtencion(Long dispensacionId) {
        return dispensaciones.findById(dispensacionId).orElseThrow(() -> new NegocioException("La atención no existe"));
    }

    @Transactional(readOnly = true)
    public ComprobanteDispensacion comprobanteDeAtencion(Dispensacion d) {
        return comprobantes.findByDispensacion(d).orElseThrow(() -> new NegocioException("Comprobante no encontrado"));
    }

    /**
     * 1.1.1 validarYRegistrarPago(): subflujo 1 comprueba importe, medio y referencia de pago; subflujo 2 evita
     * duplicados y asocia el comprobante a la atención (RN-06). La dispensación queda lista para su entrega.
     */
    @Transactional
    public ComprobantePago validarYRegistrarPago(Long dispensacionId, ComprobantePago.MetodoPago metodo, String referencia,
                                                 BigDecimal importeConfirmado, Long idCajero) {
        Dispensacion d = obtenerAtencion(dispensacionId);
        if (d.getEstado() != Dispensacion.Estado.PENDIENTE_PAGO) {
            throw new NegocioException("La atención no tiene un pago pendiente (posible pago duplicado)");
        }
        if (metodo == null) {
            throw new NegocioException("Seleccione el medio de pago");
        }
        if (metodo != ComprobantePago.MetodoPago.EFECTIVO && Texto.vacio(referencia)) {
            throw new NegocioException("Ingrese la referencia (n.º de operación) del pago");
        }
        BigDecimal importe = d.getMontoAPagar();
        if (importeConfirmado == null || importeConfirmado.compareTo(importe) != 0) {
            throw new NegocioException("El importe es incorrecto: el total a pagar es S/ " + importe);
        }
        ComprobantePago p = new ComprobantePago();
        p.setNumeroComprobante(Correlativo.siguiente("CP", pagos.count(), pagos::existsByNumeroComprobante));
        p.setDispensacion(d);
        p.setCajero(usuarios.getReferenceById(idCajero));
        p.setFechaEmision(LocalDateTime.now());
        p.setMontoTotal(importe);
        p.setMetodoPago(metodo);
        p.setReferenciaOperacion(Texto.limpio(referencia));
        p.setEstado(ComprobantePago.Estado.PAGADO);
        pagos.save(p);

        d.setEstado(Dispensacion.Estado.POR_ENTREGAR);
        comprobantes.findByDispensacion(d).ifPresent(c -> c.setEstado(ComprobanteDispensacion.Estado.GENERADO));
        return p;
    }

    /** Anulación de un pago cuyos medicamentos aún no se entregan; la atención vuelve a quedar pendiente de pago. */
    @Transactional
    public void anularPago(Long pagoId, String motivo) {
        ComprobantePago p = pagos.findById(pagoId).orElseThrow(() -> new NegocioException("El comprobante de pago no existe"));
        if (p.getEstado() != ComprobantePago.Estado.PAGADO) {
            throw new NegocioException("El comprobante ya está anulado");
        }
        Dispensacion d = p.getDispensacion();
        if (d.getEstado() == Dispensacion.Estado.ATENDIDA) {
            throw new NegocioException("Los medicamentos ya fueron entregados; el pago no puede anularse");
        }
        if (Texto.vacio(motivo)) {
            throw new NegocioException("Indique el motivo de anulación");
        }
        p.setEstado(ComprobantePago.Estado.ANULADO);
        p.setMotivoAnulacion(motivo.trim());
        if (d.getEstado() == Dispensacion.Estado.POR_ENTREGAR) {
            d.setEstado(Dispensacion.Estado.PENDIENTE_PAGO);
            comprobantes.findByDispensacion(d).ifPresent(c -> c.setEstado(ComprobanteDispensacion.Estado.PENDIENTE));
        }
    }
}
