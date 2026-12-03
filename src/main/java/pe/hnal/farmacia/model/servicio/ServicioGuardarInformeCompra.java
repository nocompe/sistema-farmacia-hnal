package pe.hnal.farmacia.model.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.dto.InformeForm;
import pe.hnal.farmacia.model.DocumentoCostoPresupuesto;
import pe.hnal.farmacia.model.InformeCompra;
import pe.hnal.farmacia.repository.DocumentoCostoPresupuestoRepository;
import pe.hnal.farmacia.repository.InformeCompraRepository;
import pe.hnal.farmacia.repository.UsuarioRepository;

/**
 * CUS-03 Guardar Informe de Compra.
 * Componente Model del diagrama 4.6.3; mensaje 1.1.1 verificarYAlmacenar del diagrama de secuencia 4.5.3.
 * Accede a tblInformeCompra.
 */
@Service
public class ServicioGuardarInformeCompra {

    private final InformeCompraRepository informes;
    private final DocumentoCostoPresupuestoRepository documentos;
    private final UsuarioRepository usuarios;

    public ServicioGuardarInformeCompra(InformeCompraRepository informes, DocumentoCostoPresupuestoRepository documentos,
                                        UsuarioRepository usuarios) {
        this.informes = informes;
        this.documentos = documentos;
        this.usuarios = usuarios;
    }

    /**
     * 1.1.1 verificarYAlmacenar: subflujo 1 (campos obligatorios y n.º de informe) y subflujo 2 (sin duplicidad);
     * RN-01: toda compra requiere un documento de costo y presupuesto aprobado.
     */
    @Transactional
    public InformeCompra verificarYAlmacenar(InformeForm f, Long idUsuario) {
        String numero = f.getNumeroInforme().trim().toUpperCase();
        if (informes.existsByNumeroInformeIgnoreCase(numero)) {
            throw new NegocioException("Ya existe un informe con el número " + numero);
        }
        DocumentoCostoPresupuesto d = documentos.findById(f.getDocumentoId())
                .orElseThrow(() -> new NegocioException("El documento de costo y presupuesto no existe"));
        if (d.getEstado() != DocumentoCostoPresupuesto.Estado.APROBADO) {
            throw new NegocioException("Toda compra debe contar con un documento de costo y presupuesto aprobado (RN-01)");
        }
        if (informes.existsByDocumento(d)) {
            throw new NegocioException("El documento " + d.getCodigo() + " ya tiene un informe de compra");
        }
        InformeCompra i = new InformeCompra();
        i.setNumeroInforme(numero);
        i.setDocumento(d);
        i.setUsuario(usuarios.getReferenceById(idUsuario));
        i.setOrdenReferencia(Texto.limpio(f.getOrdenReferencia()));
        i.setProveedor(f.getProveedor().trim());
        i.setFechaCompra(f.getFechaCompra());
        i.setObservaciones(Texto.limpio(f.getObservaciones()));
        i.setEstado(InformeCompra.Estado.ELABORADO);
        return informes.save(i);
    }
}
