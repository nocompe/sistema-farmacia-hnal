package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.dto.EnvioForm;
import pe.hnal.farmacia.model.DocumentoCostoPresupuesto;
import pe.hnal.farmacia.repository.DocumentoCostoPresupuestoRepository;

import java.time.LocalDateTime;

/**
 * CUS-08 Enviar Documento de Costo y Presupuesto.
 * Componente Model del diagrama 4.6.8 (en el diagrama: "ServicioEnciarDocumentoCyP");
 * mensaje 1.1.1 verificarYRegistrarEnvio() del diagrama de secuencia 4.5.8. Accede a tblDocumentoCyP.
 */
@Service
public class ServicioEnviarDocumentoCyP {

    private final DocumentoCostoPresupuestoRepository documentos;

    public ServicioEnviarDocumentoCyP(DocumentoCostoPresupuestoRepository documentos) {
        this.documentos = documentos;
    }

    /** 1.1.1 verificarYRegistrarEnvio(): verifica el documento y su destinatario y registra el envío para revisión. */
    @Transactional
    public void verificarYRegistrarEnvio(Long id, EnvioForm f) {
        DocumentoCostoPresupuesto d = documento(id);
        if (!d.isEditable()) {
            throw new NegocioException("El documento no está listo para enviarse (estado: " + d.getEstado().name().toLowerCase() + ")");
        }
        if (d.getDetalles().isEmpty()) {
            throw new NegocioException("El documento no tiene partidas");
        }
        if (Texto.vacio(f.getDestinatario())) {
            throw new NegocioException("Indique el destinatario");
        }
        d.setDestinatario(f.getDestinatario().trim());
        d.setAsunto(f.getAsunto().trim());
        if (!Texto.vacio(f.getObservaciones())) {
            d.setObservaciones(f.getObservaciones().trim());
        }
        d.setObservacionRevision(null);
        d.setFechaEnvio(LocalDateTime.now());
        d.setEstado(DocumentoCostoPresupuesto.Estado.ENVIADO);
    }

    /**
     * Revisión del documento enviado por el Jefe de Departamento de Farmacia (CUN-01 pasos 2-3 y FA-1):
     * se aprueba, o se observa con una indicación para su corrección (RN-03).
     */
    @Transactional
    public void registrarRevision(Long id, boolean aprobar, String observacion) {
        DocumentoCostoPresupuesto d = documento(id);
        if (d.getEstado() != DocumentoCostoPresupuesto.Estado.ENVIADO) {
            throw new NegocioException("Solo se revisan documentos enviados");
        }
        if (aprobar) {
            d.setEstado(DocumentoCostoPresupuesto.Estado.APROBADO);
            d.setObservacionRevision(Texto.limpio(observacion));
        } else {
            if (Texto.vacio(observacion)) {
                throw new NegocioException("Indique la observación para que el documento sea corregido");
            }
            d.setEstado(DocumentoCostoPresupuesto.Estado.RECHAZADO);
            d.setObservacionRevision(observacion.trim());
        }
    }

    private DocumentoCostoPresupuesto documento(Long id) {
        return documentos.findById(id).orElseThrow(() -> new NegocioException("El documento no existe"));
    }
}
