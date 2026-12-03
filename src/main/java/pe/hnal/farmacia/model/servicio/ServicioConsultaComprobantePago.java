package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.ComprobantePago;
import pe.hnal.farmacia.repository.ComprobantePagoRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * CUS-15 Consultar Comprobante de Pago.
 * Componente Model del diagrama 4.6.15; mensaje 1.1.1 verificarReferenciaYPermiso() del diagrama de secuencia 4.5.15.
 * Accede a tblComprobantePago y tblPacientes.
 */
@Service
public class ServicioConsultaComprobantePago {

    private final ComprobantePagoRepository pagos;

    public ServicioConsultaComprobantePago(ComprobantePagoRepository pagos) {
        this.pagos = pagos;
    }

    /**
     * 1.1.1 verificarReferenciaYPermiso(): verifica la referencia del pago y la autorización de consulta.
     *
     * @param dniPaciente DNI del paciente que consulta, o null si consulta Caja.
     */
    @Transactional(readOnly = true)
    public ComprobantePago verificarReferenciaYPermiso(Long id, String dniPaciente) {
        ComprobantePago p = pagos.findById(id)
                .orElseThrow(() -> new NegocioException("El comprobante de pago no existe"));
        if (dniPaciente != null && !dniPaciente.equals(p.getDispensacion().getReceta().getPaciente().getDni())) {
            throw new NegocioException("No está autorizado para consultar este comprobante");
        }
        return p;
    }

    /** Búsqueda por n.º de comprobante o referencia, paciente, estado, medio de pago y fechas. */
    @Transactional(readOnly = true)
    public List<ComprobantePago> buscarComprobantes(String criterio, ComprobantePago.Estado estado,
                                                   ComprobantePago.MetodoPago metodo, String dniPaciente,
                                                   LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw new NegocioException("La fecha final no puede ser anterior a la inicial");
        }
        return pagos.buscar(Texto.limpio(criterio), estado, metodo, dniPaciente,
                desde == null ? null : desde.atStartOfDay(), hasta == null ? null : hasta.plusDays(1).atStartOfDay());
    }
}
