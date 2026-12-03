package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.ComprobanteDispensacion;
import pe.hnal.farmacia.model.Dispensacion;
import pe.hnal.farmacia.model.RecetaMedica;
import pe.hnal.farmacia.repository.ComprobanteDispensacionRepository;
import pe.hnal.farmacia.repository.DispensacionRepository;
import pe.hnal.farmacia.repository.RecetaMedicaRepository;
import pe.hnal.farmacia.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * CUS-09 Generar Comprobante de Dispensación.
 * Componente Model del diagrama 4.6.9; mensaje 1.1.1 validarRecetaYStock() del diagrama de secuencia 4.5.9.
 * Accede a tblRecetaMedica y tblComprobanteDispensacion.
 */
@Service
public class ServicioGenerarComprobante {

    private final RecetaMedicaRepository recetas;
    private final DispensacionRepository dispensaciones;
    private final ComprobanteDispensacionRepository comprobantes;
    private final UsuarioRepository usuarios;
    private final DetalleEntrega detalle;

    public ServicioGenerarComprobante(RecetaMedicaRepository recetas, DispensacionRepository dispensaciones,
                                      ComprobanteDispensacionRepository comprobantes, UsuarioRepository usuarios,
                                      DetalleEntrega detalle) {
        this.recetas = recetas;
        this.dispensaciones = dispensaciones;
        this.comprobantes = comprobantes;
        this.usuarios = usuarios;
        this.detalle = detalle;
    }

    /** Validación de la receta por el farmacéutico (CUN-02, paso 2): pasa de Emitida a Validada. */
    @Transactional
    public void validarReceta(Long recetaId) {
        RecetaMedica r = receta(recetaId);
        if (r.getEstado() != RecetaMedica.Estado.EMITIDA) {
            throw new NegocioException("Solo se validan recetas en estado emitida");
        }
        r.setEstado(RecetaMedica.Estado.VALIDADA);
        r.setObservacion(null);
    }

    /** CUN-02 FA-1: la receta presenta errores; se registra la observación y no se dispensa. */
    @Transactional
    public void observarReceta(Long recetaId, String motivo) {
        RecetaMedica r = receta(recetaId);
        if (r.getEstado() == RecetaMedica.Estado.ATENDIDA || r.getEstado() == RecetaMedica.Estado.ANULADA) {
            throw new NegocioException("La receta ya fue " + r.getEstado().name().toLowerCase());
        }
        if (dispensaciones.findFirstByRecetaAndEstadoNot(r, Dispensacion.Estado.ANULADA).isPresent()) {
            throw new NegocioException("La receta tiene una dispensación en curso; anúlela primero");
        }
        if (Texto.vacio(motivo)) {
            throw new NegocioException("Indique el error encontrado en la receta");
        }
        r.setEstado(RecetaMedica.Estado.ANULADA);
        r.setObservacion(motivo.trim());
    }

    /**
     * 1.1.1 validarRecetaYStock(): subflujo 1 valida la receta médica (RN-04) y las cantidades a entregar con su
     * disponibilidad (RN-05); subflujo 2 genera la constancia con el detalle de medicamentos.
     *
     * @param cantidades cantidad a entregar por id de DetalleReceta.
     */
    @Transactional
    public ComprobanteDispensacion validarRecetaYStock(Long recetaId, Map<Long, Integer> cantidades,
                                                       String observaciones, Long idFarmaceutico) {
        RecetaMedica r = receta(recetaId);
        if (r.getEstado() != RecetaMedica.Estado.VALIDADA) {
            throw new NegocioException("Toda dispensación requiere una receta médica validada (RN-04)");
        }
        if (dispensaciones.findFirstByRecetaAndEstadoNot(r, Dispensacion.Estado.ANULADA).isPresent()) {
            throw new NegocioException("La receta ya tiene un comprobante de dispensación generado");
        }
        Dispensacion d = new Dispensacion();
        d.setReceta(r);
        d.setFarmaceutico(usuarios.getReferenceById(idFarmaceutico));
        d.setFechaDispensacion(LocalDateTime.now());
        d.setObservaciones(Texto.limpio(observaciones));
        detalle.aplicarCantidades(d, cantidades);

        ComprobanteDispensacion c = new ComprobanteDispensacion();
        c.setNumeroComprobante(Correlativo.siguiente("CD", comprobantes.count(), comprobantes::existsByNumeroComprobante));
        c.setDispensacion(d);
        c.setFechaEmision(LocalDateTime.now());
        detalle.asignarEstado(d, c);
        dispensaciones.save(d);
        return comprobantes.save(c);
    }

    private RecetaMedica receta(Long id) {
        return recetas.findById(id).orElseThrow(() -> new NegocioException("La receta no existe"));
    }
}
