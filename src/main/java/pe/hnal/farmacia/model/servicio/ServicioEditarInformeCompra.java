package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.dto.InformeForm;
import pe.hnal.farmacia.model.DetalleDocumentoCostoPresupuesto;
import pe.hnal.farmacia.model.InformeCompra;
import pe.hnal.farmacia.model.RegistroProducto;
import pe.hnal.farmacia.repository.InformeCompraRepository;

import java.time.LocalDateTime;

/**
 * CUS-02 Editar Informe de Compra.
 * Componente Model del diagrama 4.6.2; mensaje 1.1.1 validarYActualizarInforme() del diagrama de secuencia 4.5.2.
 * Accede a tblInformeCompra.
 */
@Service
public class ServicioEditarInformeCompra {

    private final InformeCompraRepository informes;

    public ServicioEditarInformeCompra(InformeCompraRepository informes) {
        this.informes = informes;
    }

    /**
     * 1.1.1 validarYActualizarInforme(): subflujo 1 localiza el informe y comprueba que admite edición;
     * subflujo 2 valida los campos modificados y registra la actualización (motivo del cambio).
     */
    @Transactional
    public InformeCompra validarYActualizarInforme(InformeForm f) {
        InformeCompra i = informes.findById(f.getId())
                .orElseThrow(() -> new NegocioException("El informe no existe"));
        if (!i.isEditable()) {
            throw new NegocioException("El informe " + i.getNumeroInforme() + " está aprobado y cerrado");
        }
        if (Texto.vacio(f.getMotivoCambio())) {
            throw new NegocioException("Indique el motivo del cambio");
        }
        i.setOrdenReferencia(Texto.limpio(f.getOrdenReferencia()));
        i.setProveedor(f.getProveedor().trim());
        i.setFechaCompra(f.getFechaCompra());
        i.setObservaciones(Texto.limpio(f.getObservaciones()));
        i.setMotivoCambio(f.getMotivoCambio().trim());
        i.setFechaModificacion(LocalDateTime.now());
        return i;
    }

    /**
     * RN-02: el informe de compra debe ser aprobado por el Jefe de Farmacia. Al aprobarse se cierra para edición
     * y se registra el ingreso de los productos comprados al stock (tblRegistroProducto).
     */
    @Transactional
    public void aprobarInforme(Long id) {
        InformeCompra i = informes.findById(id).orElseThrow(() -> new NegocioException("El informe no existe"));
        if (!i.isEditable()) {
            throw new NegocioException("El informe ya fue aprobado");
        }
        for (DetalleDocumentoCostoPresupuesto det : i.getDocumento().getDetalles()) {
            RegistroProducto p = det.getProducto();
            p.setStockActual(p.getStockActual() + det.getCantidad());
        }
        i.setEstado(InformeCompra.Estado.APROBADO);
        i.setFechaAprobacion(LocalDateTime.now());
    }
}
