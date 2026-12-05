package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.ComprobanteDispensacion;
import pe.hnal.farmacia.model.ComprobantePago;
import pe.hnal.farmacia.repository.ComprobanteDispensacionRepository;
import pe.hnal.farmacia.repository.ComprobantePagoRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * CUS-13 Consultar Comprobante de Dispensación.
 * Componente Model del diagrama 4.6.13; mensaje 1.1.1 validarExistenciaYPermisos() del diagrama de secuencia 4.5.13.
 * Accede a tblComprobanteDispensacion (y a tblRecetaMedica / tblPacientes por sus asociaciones).
 */
@Service
public class ServicioConsultaComprobante {

    private final ComprobanteDispensacionRepository comprobantes;
    private final ComprobantePagoRepository pagos;

    public ServicioConsultaComprobante(ComprobanteDispensacionRepository comprobantes,
                                                   ComprobantePagoRepository pagos) {
        this.comprobantes = comprobantes;
        this.pagos = pagos;
    }

    /**
     * 1.1.1 validarExistenciaYPermisos(): verifica que el comprobante exista y, si consulta un paciente,
     * que le corresponda (flujo alterno 1: se restringe el acceso).
     *
     * @param dniPaciente DNI del paciente que consulta, o null si consulta personal de farmacia.
     */
    @Transactional(readOnly = true)
    public ComprobanteDispensacion validarExistenciaYPermisos(Long id, String dniPaciente) {
        ComprobanteDispensacion c = comprobantes.findById(id)
                .orElseThrow(() -> new NegocioException("El comprobante no existe"));
        if (dniPaciente != null && !dniPaciente.equals(c.getDispensacion().getReceta().getPaciente().getDni())) {
            throw new NegocioException("El comprobante no corresponde al usuario");
        }
        return c;
    }

    /** Búsqueda por n.º de comprobante, receta o paciente, estado y fecha de entrega. */
    @Transactional(readOnly = true)
    public List<ComprobanteDispensacion> buscarComprobantes(String criterio, ComprobanteDispensacion.Estado estado,
                                                           String dniPaciente, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw new NegocioException("La fecha final no puede ser anterior a la inicial");
        }
        return comprobantes.buscar(Texto.limpio(criterio), estado, dniPaciente,
                desde == null ? null : desde.atStartOfDay(), hasta == null ? null : hasta.plusDays(1).atStartOfDay());
    }

    /** Pagos asociados a la dispensación del comprobante. */
    @Transactional(readOnly = true)
    public List<ComprobantePago> pagosDe(ComprobanteDispensacion c) {
        return pagos.findByDispensacionOrderByFechaEmisionDesc(c.getDispensacion());
    }
}
