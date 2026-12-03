package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.DetalleReceta;
import pe.hnal.farmacia.model.RecetaMedica;
import pe.hnal.farmacia.model.RegistroProducto;
import pe.hnal.farmacia.repository.RecetaMedicaRepository;
import pe.hnal.farmacia.repository.RegistroProductoRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * CUS-17 Consultar Estado de Medicamentos Faltantes.
 * Componente Model del diagrama 4.6.17; mensaje 1.1.1 validarYRecuperarExistencias() del diagrama de secuencia 4.5.17.
 * Accede a tblRegistroProducto, tblRecetaMedica y tblPacientes.
 */
@Service
public class ServicioConsultaMedicamentoFaltante {

    private final RegistroProductoRepository productos;
    private final RecetaMedicaRepository recetas;

    public ServicioConsultaMedicamentoFaltante(RegistroProductoRepository productos, RecetaMedicaRepository recetas) {
        this.productos = productos;
        this.recetas = recetas;
    }

    /**
     * 1.1.1 validarYRecuperarExistencias(): identifica el medicamento y presenta existencias y estado.
     *
     * @param filtro alertas | agotados | stock-bajo | por-vencer | todos
     */
    @Transactional(readOnly = true)
    public List<RegistroProducto> validarYRecuperarExistencias(String medicamento, String filtro) {
        return productos.buscar(Texto.limpio(medicamento)).stream().filter(p -> switch (filtro == null ? "alertas" : filtro) {
            case "agotados" -> p.isAgotado();
            case "stock-bajo" -> p.isStockBajo();
            case "por-vencer" -> p.isPorVencer() || p.isVencido();
            case "todos" -> true;
            default -> p.isStockBajo() || p.isPorVencer() || p.isVencido();
        }).toList();
    }

    /** Cantidad faltante por id de producto: lo prescrito en recetas pendientes de entrega que el stock no cubre. */
    @Transactional(readOnly = true)
    public Map<Long, Integer> cantidadFaltante() {
        Map<RegistroProducto, Integer> requerido = new LinkedHashMap<>();
        for (RecetaMedica r : recetas.findByEstadoInOrderByFechaEmisionAsc(
                List.of(RecetaMedica.Estado.EMITIDA, RecetaMedica.Estado.VALIDADA))) {
            for (DetalleReceta dr : r.getDetalles()) {
                requerido.merge(dr.getProducto(), dr.getCantidad(), Integer::sum);
            }
        }
        Map<Long, Integer> faltante = new LinkedHashMap<>();
        requerido.forEach((p, cant) -> {
            if (cant > p.getStockActual()) faltante.put(p.getId(), cant - p.getStockActual());
        });
        return faltante;
    }
}
