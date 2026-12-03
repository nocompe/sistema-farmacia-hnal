package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.dto.DocumentoForm;
import pe.hnal.farmacia.model.DocumentoCostoPresupuesto;
import pe.hnal.farmacia.repository.DocumentoCostoPresupuestoRepository;

import java.time.LocalDateTime;

/**
 * CUS-06 Editar Documento.
 * Componente Model del diagrama 4.6.6; mensaje 1.1.1 validarYActualizarDocumento del diagrama de secuencia 4.5.6.
 * Accede a tblDocumentoCyP.
 */
@Service
public class ServicioEditarDocumentoCyP {

    private final DocumentoCostoPresupuestoRepository documentos;
    private final PartidasDocumento partidas;

    public ServicioEditarDocumentoCyP(DocumentoCostoPresupuestoRepository documentos, PartidasDocumento partidas) {
        this.documentos = documentos;
        this.partidas = partidas;
    }

    /**
     * 1.1.1 validarYActualizarDocumento: subflujo 1 recupera el documento y revisa su estado (solo Elaborado u
     * Observado/Rechazado, RN-03); subflujo 2 valida las partidas editadas y recalcula el presupuesto.
     */
    @Transactional
    public DocumentoCostoPresupuesto validarYActualizarDocumento(DocumentoForm f) {
        DocumentoCostoPresupuesto d = documentos.findById(f.getId())
                .orElseThrow(() -> new NegocioException("El documento no existe"));
        if (!d.isEditable()) {
            throw new NegocioException("El documento " + d.getCodigo() + " está " + d.getEstado().name().toLowerCase()
                    + " y no admite modificaciones");
        }
        if (Texto.vacio(f.getJustificacion())) {
            throw new NegocioException("Indique la justificación de la modificación");
        }
        partidas.aplicar(f, d);
        d.setJustificacionCambio(f.getJustificacion().trim());
        d.setFechaModificacion(LocalDateTime.now());
        return d;
    }
}
