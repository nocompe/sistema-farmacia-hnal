package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.ComprobantePago;
import pe.hnal.farmacia.repository.ComprobantePagoRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * CUS-12 Reporte Comprobante de Pago.
 * Componente Model del diagrama 4.6.12; mensaje 1.1.1 validarYConsolidarReporte() del diagrama de secuencia 4.5.12.
 * Accede a tblComprobantePago.
 */
@Service
public class ServicioReporteComprobantePago {

    private final ComprobantePagoRepository pagos;

    public ServicioReporteComprobantePago(ComprobantePagoRepository pagos) {
        this.pagos = pagos;
    }

    public record Reporte(List<ComprobantePago> comprobantes, Map<ComprobantePago.MetodoPago, BigDecimal> totalPorMetodo,
                          BigDecimal totalRecaudado, long pagados, long anulados) {
    }

    /**
     * 1.1.1 validarYConsolidarReporte(): subflujo 1 valida el rango de fechas y los filtros; subflujo 2 consolida los
     * comprobantes que cumplen los criterios (totales por medio de pago, pagados y anulados).
     */
    @Transactional(readOnly = true)
    public Reporte validarYConsolidarReporte(LocalDate desde, LocalDate hasta, ComprobantePago.MetodoPago metodo,
                                             ComprobantePago.Estado estado) {
        if (desde == null || hasta == null) {
            throw new NegocioException("Indique la fecha inicial y la fecha final");
        }
        if (hasta.isBefore(desde)) {
            throw new NegocioException("Periodo inválido: la fecha final no puede ser anterior a la inicial");
        }
        List<ComprobantePago> lista = pagos.buscar(null, estado, metodo, null, desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
        Map<ComprobantePago.MetodoPago, BigDecimal> porMetodo = new EnumMap<>(ComprobantePago.MetodoPago.class);
        BigDecimal total = BigDecimal.ZERO;
        long pagados = 0, anulados = 0;
        for (ComprobantePago p : lista) {
            if (p.getEstado() == ComprobantePago.Estado.PAGADO) {
                pagados++;
                total = total.add(p.getMontoTotal());
                porMetodo.merge(p.getMetodoPago(), p.getMontoTotal(), BigDecimal::add);
            } else if (p.getEstado() == ComprobantePago.Estado.ANULADO) {
                anulados++;
            }
        }
        return new Reporte(lista, porMetodo, total, pagados, anulados);
    }
}
