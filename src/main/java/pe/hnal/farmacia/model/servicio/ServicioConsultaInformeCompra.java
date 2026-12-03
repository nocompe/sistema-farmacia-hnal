package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.DocumentoCostoPresupuesto;
import pe.hnal.farmacia.model.InformeCompra;
import pe.hnal.farmacia.repository.DocumentoCostoPresupuestoRepository;
import pe.hnal.farmacia.repository.InformeCompraRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * CUS-01 Consultar Informe de Compra.
 * Componente Model del diagrama 4.6.1; mensaje 1.1.1 buscarInformeCompra() del diagrama de secuencia 4.5.1.
 * Accede a tblInformeCompra.
 */
@Service
public class ServicioConsultaInformeCompra {

    private final InformeCompraRepository informes;
    private final DocumentoCostoPresupuestoRepository documentos;

    public ServicioConsultaInformeCompra(InformeCompraRepository informes, DocumentoCostoPresupuestoRepository documentos) {
        this.informes = informes;
        this.documentos = documentos;
    }

    /** 1.1.1 buscarInformeCompra(): aplica los criterios (n.º, proveedor, estado, rango de fechas) sin modificar registros. */
    @Transactional(readOnly = true)
    public List<InformeCompra> buscarInformeCompra(String criterio, InformeCompra.Estado estado, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw new NegocioException("La fecha final no puede ser anterior a la inicial");
        }
        return informes.buscar(Texto.limpio(criterio), estado, desde, hasta);
    }

    @Transactional(readOnly = true)
    public InformeCompra obtenerInforme(Long id) {
        return informes.findById(id).orElseThrow(() -> new NegocioException("No se encontró el informe de compra"));
    }

    /** Documentos de costo y presupuesto aprobados que aún no tienen informe (RN-01). */
    @Transactional(readOnly = true)
    public List<DocumentoCostoPresupuesto> documentosAprobadosSinInforme() {
        return documentos.aprobadosSinInforme();
    }
}
