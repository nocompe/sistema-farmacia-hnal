package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.dto.DocumentoForm;
import pe.hnal.farmacia.model.DocumentoCostoPresupuesto;
import pe.hnal.farmacia.repository.DocumentoCostoPresupuestoRepository;
import pe.hnal.farmacia.repository.UsuarioRepository;

/**
 * CUS-05 Guardar Documento.
 * Componente Model del diagrama 4.6.5 (en el diagrama: "ServicioGuardarDocuemtoCyP");
 * mensaje 1.1.1 validarYCalcularTotal() del diagrama de secuencia 4.5.5. Accede a tblDocumentoCyP.
 */
@Service
public class ServicioGuardarDocumentoCyP {

    private final DocumentoCostoPresupuestoRepository documentos;
    private final UsuarioRepository usuarios;
    private final PartidasDocumento partidas;

    public ServicioGuardarDocumentoCyP(DocumentoCostoPresupuestoRepository documentos, UsuarioRepository usuarios,
                                       PartidasDocumento partidas) {
        this.documentos = documentos;
        this.usuarios = usuarios;
        this.partidas = partidas;
    }

    /** 1.1.1 validarYCalcularTotal(): valida importes, calcula el total y almacena el documento en estado Elaborado. */
    @Transactional
    public DocumentoCostoPresupuesto validarYCalcularTotal(DocumentoForm f, Long idUsuario) {
        DocumentoCostoPresupuesto d = new DocumentoCostoPresupuesto();
        d.setCodigo(Correlativo.siguiente("DCP", documentos.count(), documentos::existsByCodigoIgnoreCase));
        d.setUsuario(usuarios.getReferenceById(idUsuario));
        d.setEstado(DocumentoCostoPresupuesto.Estado.ELABORADO);
        partidas.aplicar(f, d);
        return documentos.save(d);
    }
}
