package pe.hnal.farmacia;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.dto.DocumentoForm;
import pe.hnal.farmacia.dto.EnvioForm;
import pe.hnal.farmacia.dto.InformeForm;
import pe.hnal.farmacia.dto.LineaForm;
import pe.hnal.farmacia.model.DocumentoCostoPresupuesto;
import pe.hnal.farmacia.model.InformeCompra;
import pe.hnal.farmacia.model.RegistroProducto;
import pe.hnal.farmacia.model.servicio.*;
import pe.hnal.farmacia.repository.DocumentoCostoPresupuestoRepository;
import pe.hnal.farmacia.repository.RegistroProductoRepository;
import pe.hnal.farmacia.repository.UsuarioRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Módulo de Compras: CUS-01 a CUS-08 y reglas RN-01, RN-02, RN-03. */
@SpringBootTest
@Transactional
class FlujoCompraTest {

    @Autowired ServicioConsultarDocumentoCyP consultaDocumento;
    @Autowired ServicioGuardarDocumentoCyP guardarDocumento;
    @Autowired ServicioEditarDocumentoCyP editarDocumento;
    @Autowired ServicioEliminarDocumentoCyP eliminarDocumento;
    @Autowired ServicioEnviarDocumentoCyP enviarDocumento;
    @Autowired ServicioGuardarInformeCompra guardarInforme;
    @Autowired ServicioEditarInformeCompra editarInforme;
    @Autowired ServicioConsultaInformeCompra consultaInforme;
    @Autowired DocumentoCostoPresupuestoRepository documentos;
    @Autowired RegistroProductoRepository productos;
    @Autowired UsuarioRepository usuarios;

    private Long idCompras() {
        return usuarios.findByCorreoIgnoreCase("compras@hnal.gob.pe").orElseThrow().getId();
    }

    private Long idJefeFarmacia() {
        return usuarios.findByCorreoIgnoreCase("jefe.farmacia@hnal.gob.pe").orElseThrow().getId();
    }

    private RegistroProducto producto(String codigo) {
        return productos.buscar(codigo).get(0);
    }

    private DocumentoForm documento(String producto, int cantidad, String costo) {
        DocumentoForm f = new DocumentoForm();
        f.setAreaSolicitante("Farmacia Central");
        f.setFecha(LocalDate.now());
        LineaForm l = new LineaForm();
        l.setProductoId(producto(producto).getId());
        l.setCantidad(cantidad);
        l.setCostoUnitario(new BigDecimal(costo));
        f.getLineas().add(l);
        return f;
    }

    @Test
    void cicloCompletoDocumentoInformeYStock() {
        // CUS-05: guardar y calcular el total
        DocumentoCostoPresupuesto d = guardarDocumento.validarYCalcularTotal(documento("MED-0009", 30, "21.00"), idCompras());
        assertThat(d.getEstado()).isEqualTo(DocumentoCostoPresupuesto.Estado.ELABORADO);
        assertThat(d.getImporteTotal()).isEqualByComparingTo("630.00");
        assertThat(d.getCodigo()).startsWith("DCP-");

        // CUS-06: editar con justificación recalcula el presupuesto
        DocumentoForm edicion = documento("MED-0009", 40, "21.00");
        edicion.setId(d.getId());
        edicion.setJustificacion("Se amplía la cantidad por mayor demanda");
        assertThat(editarDocumento.validarYActualizarDocumento(edicion).getImporteTotal()).isEqualByComparingTo("840.00");

        // CUS-08: enviar; revisión: observar (RN-03) y volver a enviar; aprobar
        EnvioForm envio = new EnvioForm();
        envio.setDestinatario("Jefe de Departamento de Farmacia");
        envio.setAsunto("Compra de insulina");
        enviarDocumento.verificarYRegistrarEnvio(d.getId(), envio);
        assertThatThrownBy(() -> enviarDocumento.registrarRevision(d.getId(), false, " "))
                .isInstanceOf(NegocioException.class);
        enviarDocumento.registrarRevision(d.getId(), false, "Adjuntar cotización");
        assertThat(consultaDocumento.obtenerDocumento(d.getId()).getEstado()).isEqualTo(DocumentoCostoPresupuesto.Estado.RECHAZADO);
        enviarDocumento.verificarYRegistrarEnvio(d.getId(), envio);
        enviarDocumento.registrarRevision(d.getId(), true, null);

        // Un documento aprobado ya no admite edición ni eliminación
        assertThatThrownBy(() -> editarDocumento.validarYActualizarDocumento(edicion)).isInstanceOf(NegocioException.class);
        assertThatThrownBy(() -> eliminarDocumento.verificarYAnularDocumento(d.getId(), "x")).isInstanceOf(NegocioException.class);

        // CUS-03 (RN-01) y RN-02: informe y aprobación que ingresa los productos al stock
        int stockAntes = producto("MED-0009").getStockActual();
        InformeForm f = new InformeForm();
        f.setNumeroInforme("IC-TEST-01");
        f.setDocumentoId(d.getId());
        f.setProveedor("Droguería de prueba");
        f.setFechaCompra(LocalDate.now());
        InformeCompra informe = guardarInforme.verificarYAlmacenar(f, idJefeFarmacia());
        assertThat(informe.getEstado()).isEqualTo(InformeCompra.Estado.ELABORADO);

        // No se duplica el número ni el documento
        assertThatThrownBy(() -> guardarInforme.verificarYAlmacenar(f, idJefeFarmacia())).isInstanceOf(NegocioException.class);

        // CUS-02: editar exige motivo de cambio
        InformeForm cambio = new InformeForm();
        cambio.setId(informe.getId());
        cambio.setProveedor("Droguería de prueba S.A.C.");
        cambio.setFechaCompra(LocalDate.now());
        assertThatThrownBy(() -> editarInforme.validarYActualizarInforme(cambio)).isInstanceOf(NegocioException.class);
        cambio.setMotivoCambio("Razón social completa");
        assertThat(editarInforme.validarYActualizarInforme(cambio).getProveedor()).isEqualTo("Droguería de prueba S.A.C.");

        editarInforme.aprobarInforme(informe.getId());
        assertThat(producto("MED-0009").getStockActual()).isEqualTo(stockAntes + 40);
        assertThatThrownBy(() -> editarInforme.validarYActualizarInforme(cambio)).isInstanceOf(NegocioException.class);

        // CUS-01: consulta por número
        assertThat(consultaInforme.buscarInformeCompra("IC-TEST", null, null, null)).hasSize(1);
    }

    @Test
    void reglasDeValidacionDelDocumento() {
        // Importes no positivos o sin partidas: no se guarda
        assertThatThrownBy(() -> guardarDocumento.validarYCalcularTotal(documento("MED-0001", 10, "-1"), idCompras()))
                .isInstanceOf(NegocioException.class);
        DocumentoForm vacio = documento("MED-0001", 10, "1");
        vacio.getLineas().clear();
        assertThatThrownBy(() -> guardarDocumento.validarYCalcularTotal(vacio, idCompras())).isInstanceOf(NegocioException.class);

        // RN-01: no hay informe sin documento aprobado
        DocumentoCostoPresupuesto elaborado = guardarDocumento.validarYCalcularTotal(documento("MED-0001", 10, "0.10"), idCompras());
        InformeForm f = new InformeForm();
        f.setNumeroInforme("IC-TEST-02");
        f.setDocumentoId(elaborado.getId());
        f.setProveedor("X");
        f.setFechaCompra(LocalDate.now());
        assertThatThrownBy(() -> guardarInforme.verificarYAlmacenar(f, idJefeFarmacia())).isInstanceOf(NegocioException.class);

        // CUS-07: eliminación lógica con motivo
        assertThatThrownBy(() -> eliminarDocumento.verificarYAnularDocumento(elaborado.getId(), "")).isInstanceOf(NegocioException.class);
        eliminarDocumento.verificarYAnularDocumento(elaborado.getId(), "Duplicado");
        DocumentoCostoPresupuesto anulado = documentos.findById(elaborado.getId()).orElseThrow();
        assertThat(anulado.getEstado()).isEqualTo(DocumentoCostoPresupuesto.Estado.ANULADO);
        assertThat(anulado.getMotivoAnulacion()).isEqualTo("Duplicado");
    }
}
