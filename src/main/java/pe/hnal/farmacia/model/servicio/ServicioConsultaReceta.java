package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.ComprobanteDispensacion;
import pe.hnal.farmacia.model.Dispensacion;
import pe.hnal.farmacia.model.RecetaMedica;
import pe.hnal.farmacia.repository.ComprobanteDispensacionRepository;
import pe.hnal.farmacia.repository.DispensacionRepository;
import pe.hnal.farmacia.repository.RecetaMedicaRepository;

import java.util.List;
import java.util.Optional;

/**
 * CUS-14 Consultar Receta Médica.
 * Componente Model del diagrama 4.6.14; mensaje 1.1.1 validarYBuscarReceta() del diagrama de secuencia 4.5.14.
 * Accede a tblRecetaMedica, tblPacientes y tblRegistroProducto.
 */
@Service
public class ServicioConsultaReceta {

    private final RecetaMedicaRepository recetas;
    private final DispensacionRepository dispensaciones;
    private final ComprobanteDispensacionRepository comprobantes;

    public ServicioConsultaReceta(RecetaMedicaRepository recetas, DispensacionRepository dispensaciones,
                                  ComprobanteDispensacionRepository comprobantes) {
        this.recetas = recetas;
        this.dispensaciones = dispensaciones;
        this.comprobantes = comprobantes;
    }

    /** 1.1.1 validarYBuscarReceta(): valida el identificador (código, paciente o DNI) y recupera las recetas sin alterarlas. */
    @Transactional(readOnly = true)
    public List<RecetaMedica> validarYBuscarReceta(String codigo, RecetaMedica.Estado estado) {
        return recetas.buscar(Texto.limpio(codigo), estado);
    }

    @Transactional(readOnly = true)
    public RecetaMedica obtenerReceta(Long id) {
        return recetas.findById(id).orElseThrow(() -> new NegocioException("La receta no existe o no puede consultarse"));
    }

    /** Comprobante de dispensación vigente (no anulado) de la receta, si existe. */
    @Transactional(readOnly = true)
    public Optional<ComprobanteDispensacion> comprobanteVigente(RecetaMedica r) {
        return dispensaciones.findFirstByRecetaAndEstadoNot(r, Dispensacion.Estado.ANULADA)
                .flatMap(comprobantes::findByDispensacion);
    }
}
