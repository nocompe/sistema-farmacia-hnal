package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Component;
import pe.hnal.farmacia.dto.DocumentoForm;
import pe.hnal.farmacia.dto.LineaForm;
import pe.hnal.farmacia.model.DetalleDocumentoCostoPresupuesto;
import pe.hnal.farmacia.model.DocumentoCostoPresupuesto;
import pe.hnal.farmacia.model.RegistroProducto;
import pe.hnal.farmacia.repository.RegistroProductoRepository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Validación de partidas y cálculo del presupuesto, compartido por CUS-05 Guardar Documento
 * y CUS-06 Editar Documento (subflujos "verificar cantidades, costos y campos obligatorios" y "calcular el total").
 */
@Component
class PartidasDocumento {

    private final RegistroProductoRepository productos;

    PartidasDocumento(RegistroProductoRepository productos) {
        this.productos = productos;
    }

    void aplicar(DocumentoForm f, DocumentoCostoPresupuesto d) {
        List<LineaForm> lineas = f.getLineas().stream().filter(l -> l != null && !l.isVacia()).toList();
        if (lineas.isEmpty()) {
            throw new NegocioException("Agregue al menos una partida (producto, cantidad y costo unitario)");
        }
        for (LineaForm l : lineas) {
            if (l.getProductoId() == null) {
                throw new NegocioException("Seleccione el producto de cada partida");
            }
            if (l.getCantidad() == null || l.getCantidad() <= 0) {
                throw new NegocioException("Las cantidades deben ser mayores que cero");
            }
            if (l.getCostoUnitario() == null || l.getCostoUnitario().compareTo(BigDecimal.ZERO) <= 0) {
                throw new NegocioException("Los costos unitarios deben ser mayores que cero (no se admiten importes negativos)");
            }
        }
        d.setAreaSolicitante(f.getAreaSolicitante().trim());
        d.setFecha(f.getFecha());
        d.setObservaciones(Texto.limpio(f.getObservaciones()));
        d.getDetalles().clear();
        for (LineaForm l : lineas) {
            RegistroProducto p = productos.findById(l.getProductoId())
                    .orElseThrow(() -> new NegocioException("Producto no válido"));
            DetalleDocumentoCostoPresupuesto det = new DetalleDocumentoCostoPresupuesto();
            det.setDocumento(d);
            det.setProducto(p);
            det.setConcepto(Texto.vacio(l.getConcepto()) ? "Adquisición de " + p.getNombre() : l.getConcepto().trim());
            det.setCantidad(l.getCantidad());
            det.setCostoUnitario(l.getCostoUnitario());
            d.getDetalles().add(det);
        }
        d.recalcularTotal();
    }
}
