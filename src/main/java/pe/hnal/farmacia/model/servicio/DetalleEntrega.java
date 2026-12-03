package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Component;
import pe.hnal.farmacia.model.*;

import java.util.Map;
import java.util.Optional;

/**
 * Cálculo del detalle de medicamentos a entregar y verificación de disponibilidad (RN-05), compartido por
 * CUS-09 Generar, CUS-10 Registrar y CUS-11 Actualizar Comprobante de Dispensación.
 */
@Component
class DetalleEntrega {

    /**
     * @param cantidades cantidad a entregar por id de DetalleReceta (0 = no se entrega ese medicamento).
     */
    void aplicarCantidades(Dispensacion d, Map<Long, Integer> cantidades) {
        RecetaMedica r = d.getReceta();
        boolean sis = r.getPaciente().isAseguradoSis();
        d.getDetalles().clear();
        for (DetalleReceta dr : r.getDetalles()) {
            int cant = Optional.ofNullable(cantidades.get(dr.getId())).orElse(0);
            if (cant < 0 || cant > dr.getCantidad()) {
                throw new NegocioException("La cantidad de " + dr.getProducto().getNombre()
                        + " debe estar entre 0 y " + dr.getCantidad() + " (cantidad prescrita)");
            }
            if (cant == 0) continue;
            RegistroProducto p = dr.getProducto();
            verificarDisponibilidad(p, cant);
            DetalleDispensacion det = new DetalleDispensacion();
            det.setDispensacion(d);
            det.setProducto(p);
            det.setCantidad(cant);
            det.setPrecioUnitario(p.getPrecioUnitario());
            det.setCubiertoSis(sis && p.isCubiertoSis());
            det.recalcular();
            d.getDetalles().add(det);
        }
        if (d.getDetalles().isEmpty()) {
            throw new NegocioException("Indique al menos un medicamento a entregar");
        }
    }

    /** RN-05: se comprueba la disponibilidad antes de la entrega (FA-2 de CUN-02). */
    void verificarDisponibilidad(RegistroProducto p, int cantidad) {
        if (p.isVencido()) {
            throw new NegocioException(p.getNombre() + " se encuentra vencido y no puede dispensarse");
        }
        if (p.getStockActual() < cantidad) {
            throw new NegocioException("Stock insuficiente de " + p.getNombre() + ": disponible "
                    + p.getStockActual() + ", solicitado " + cantidad + ". Informe al paciente.");
        }
    }

    /** Estado según RN-06: si hay importe no cubierto por el SIS, el comprobante queda pendiente de pago en Caja. */
    void asignarEstado(Dispensacion d, ComprobanteDispensacion c) {
        boolean requierePago = d.getMontoAPagar().signum() > 0;
        d.setEstado(requierePago ? Dispensacion.Estado.PENDIENTE_PAGO : Dispensacion.Estado.POR_ENTREGAR);
        c.setEstado(requierePago ? ComprobanteDispensacion.Estado.PENDIENTE : ComprobanteDispensacion.Estado.GENERADO);
    }
}
