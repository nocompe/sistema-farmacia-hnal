package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.DocumentoCostoPresupuesto;
import pe.hnal.farmacia.model.RegistroProducto;
import pe.hnal.farmacia.repository.DocumentoCostoPresupuestoRepository;
import pe.hnal.farmacia.repository.RegistroProductoRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * CUS-04 Consultar Documento de Costo y Presupuesto.
 * Componente Model del diagrama 4.6.4; mensaje 1.1.1 validarYBuscarDocumento() del diagrama de secuencia 4.5.4. Accede a tblDocumentoCyP.
 */
@Service
public class ServicioConsultarDocumentoCyP {

    private final DocumentoCostoPresupuestoRepository documentos;
    private final RegistroProductoRepository productos;

    public ServicioConsultarDocumentoCyP(DocumentoCostoPresupuestoRepository documentos, RegistroProductoRepository productos) {
        this.documentos = documentos;
        this.productos = productos;
    }

    /** 1.1.1 validarYBuscarDocumento(): valida el criterio y recupera los documentos con sus costos y estado. */
    @Transactional(readOnly = true)
    public List<DocumentoCostoPresupuesto> validarYBuscarDocumento(String criterio, DocumentoCostoPresupuesto.Estado estado,
                                                                  LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw new NegocioException("La fecha final no puede ser anterior a la inicial");
        }
        return documentos.buscar(Texto.limpio(criterio), estado, desde, hasta);
    }

    @Transactional(readOnly = true)
    public DocumentoCostoPresupuesto obtenerDocumento(Long id) {
        return documentos.findById(id).orElseThrow(() -> new NegocioException("No se encontró el documento"));
    }

    /** Catálogo de productos (tblRegistroProducto) para las partidas del documento. */
    @Transactional(readOnly = true)
    public List<RegistroProducto> productos() {
        return productos.findAllByOrderByNombreAsc();
    }
}
