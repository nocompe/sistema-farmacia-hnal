package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.DocumentoCostoPresupuesto;
import pe.hnal.farmacia.repository.DocumentoCostoPresupuestoRepository;
import pe.hnal.farmacia.repository.InformeCompraRepository;

/**
 * CUS-07 Eliminar Documento.
 * Componente Model del diagrama 4.6.7; mensaje 1.1.1 verificarYAnularDocumento() del diagrama de secuencia 4.5.7.
 * Accede a tblDocumentoCyP.
 */
@Service
public class ServicioEliminarDocumentoCyP {

    private final DocumentoCostoPresupuestoRepository documentos;
    private final InformeCompraRepository informes;

    public ServicioEliminarDocumentoCyP(DocumentoCostoPresupuestoRepository documentos, InformeCompraRepository informes) {
        this.documentos = documentos;
        this.informes = informes;
    }

    /**
     * 1.1.1 verificarYAnularDocumento(): comprueba que el documento existe y puede anularse (no aprobado ni vinculado
     * a un informe) y registra el motivo; la eliminación es lógica para conservar la trazabilidad.
     */
    @Transactional
    public void verificarYAnularDocumento(Long id, String motivo) {
        DocumentoCostoPresupuesto d = documentos.findById(id)
                .orElseThrow(() -> new NegocioException("El documento no existe"));
        if (informes.existsByDocumento(d)) {
            throw new NegocioException("El documento está vinculado a un informe de compra y no puede eliminarse");
        }
        if (!d.isEditable()) {
            throw new NegocioException("No se puede eliminar un documento " + d.getEstado().name().toLowerCase());
        }
        if (Texto.vacio(motivo)) {
            throw new NegocioException("Indique el motivo de eliminación");
        }
        d.setEstado(DocumentoCostoPresupuesto.Estado.ANULADO);
        d.setMotivoAnulacion(motivo.trim());
    }
}
