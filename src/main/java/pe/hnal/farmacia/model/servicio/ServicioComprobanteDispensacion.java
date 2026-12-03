package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.*;
import pe.hnal.farmacia.repository.ComprobanteDispensacionRepository;

/**
 * CUS-10 Registrar Comprobante de Dispensación.
 * Componente Model del diagrama 4.6.10; mensaje 1.1.1 validarComprobante del diagrama de secuencia 4.5.10.
 * Accede a tblComprobanteDispensacion.
 */
@Service
public class ServicioComprobanteDispensacion {

    private final ComprobanteDispensacionRepository comprobantes;
    private final DetalleEntrega detalle;

    public ServicioComprobanteDispensacion(ComprobanteDispensacionRepository comprobantes, DetalleEntrega detalle) {
        this.comprobantes = comprobantes;
        this.detalle = detalle;
    }

    /**
     * 1.1.1 validarComprobante: subflujo 1 verifica el número del comprobante y su receta asociada; subflujo 2 valida
     * la entrega (pago registrado si corresponde, RN-06; stock disponible, RN-05) y registra la constancia (RN-07):
     * descuenta el stock y deja la receta como atendida.
     */
    @Transactional
    public ComprobanteDispensacion validarComprobante(Long comprobanteId) {
        ComprobanteDispensacion c = comprobantes.findById(comprobanteId)
                .orElseThrow(() -> new NegocioException("El número de comprobante no existe"));
        Dispensacion d = c.getDispensacion();
        if (d.getEstado() == Dispensacion.Estado.PENDIENTE_PAGO) {
            throw new NegocioException("La dispensación tiene un pago pendiente en Caja (RN-06)");
        }
        if (d.getEstado() != Dispensacion.Estado.POR_ENTREGAR) {
            throw new NegocioException("El comprobante ya fue " + c.getEstado().name().toLowerCase());
        }
        if (d.getReceta().getEstado() != RecetaMedica.Estado.VALIDADA) {
            throw new NegocioException("La receta asociada no está validada");
        }
        for (DetalleDispensacion det : d.getDetalles()) {
            detalle.verificarDisponibilidad(det.getProducto(), det.getCantidad());
        }
        for (DetalleDispensacion det : d.getDetalles()) {
            RegistroProducto p = det.getProducto();
            p.setStockActual(p.getStockActual() - det.getCantidad());
        }
        d.setEstado(Dispensacion.Estado.ATENDIDA);
        c.setEstado(ComprobanteDispensacion.Estado.ATENDIDO);
        d.getReceta().setEstado(RecetaMedica.Estado.ATENDIDA);
        return c;
    }
}
