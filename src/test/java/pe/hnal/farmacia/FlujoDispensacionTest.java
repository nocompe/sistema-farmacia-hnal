package pe.hnal.farmacia;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.*;
import pe.hnal.farmacia.model.servicio.*;
import pe.hnal.farmacia.repository.RecetaMedicaRepository;
import pe.hnal.farmacia.repository.RegistroProductoRepository;
import pe.hnal.farmacia.repository.UsuarioRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Módulo de Dispensación: CUS-09 a CUS-17 y reglas RN-04 a RN-07. */
@SpringBootTest
@Transactional
class FlujoDispensacionTest {

    @Autowired ServicioGenerarComprobante generar;
    @Autowired ServicioComprobanteDispensacion registrar;
    @Autowired ServicioActualizarComprobanteD actualizar;
    @Autowired ServicioRegistrarComprobantePago registrarPago;
    @Autowired ServicioConsultaComprobantePago consultaPago;
    @Autowired ServicioConsultaComprobanteDispensacion consultaComprobante;
    @Autowired ServicioReporteComprobantePago reporte;
    @Autowired ServicioConsultaMedicamentoFaltante faltantes;
    @Autowired RecetaMedicaRepository recetas;
    @Autowired RegistroProductoRepository productos;
    @Autowired UsuarioRepository usuarios;

    private Long id(String correo) {
        return usuarios.findByCorreoIgnoreCase(correo).orElseThrow().getId();
    }

    private RecetaMedica receta(String codigo) {
        return recetas.findByCodigoRecetaIgnoreCase(codigo).orElseThrow();
    }

    private Map<Long, Integer> todo(RecetaMedica r) {
        Map<Long, Integer> m = new HashMap<>();
        r.getDetalles().forEach(d -> m.put(d.getId(), d.getCantidad()));
        return m;
    }

    @Test
    void pacienteSisSinPagoYEntregaDescuentaStock() {
        RecetaMedica r = receta("R2026-00001");
        Long farm = id("farmaceutico@hnal.gob.pe");

        // RN-04: no se dispensa sin receta validada
        assertThatThrownBy(() -> generar.validarRecetaYStock(r.getId(), todo(r), null, farm)).isInstanceOf(NegocioException.class);
        generar.validarReceta(r.getId());

        int amoAntes = productos.buscar("MED-0002").get(0).getStockActual();
        ComprobanteDispensacion c = generar.validarRecetaYStock(r.getId(), todo(r), null, farm);
        assertThat(c.getEstado()).isEqualTo(ComprobanteDispensacion.Estado.GENERADO);
        assertThat(c.getDispensacion().getMontoAPagar()).isEqualByComparingTo(BigDecimal.ZERO);

        // CUS-11: corrección con motivo y responsable
        Map<Long, Integer> menos = todo(r);
        menos.replaceAll((k, v) -> v - 1);
        actualizar.validarComprobanteYPermisos(c.getId(), menos, "Entrega parcial", "Paciente lo solicitó", farm);
        assertThat(c.getResponsableCorreccion()).isNotNull();

        // CUS-10: registrar la entrega (RN-07)
        registrar.validarComprobante(c.getId());
        assertThat(c.getEstado()).isEqualTo(ComprobanteDispensacion.Estado.ATENDIDO);
        assertThat(productos.buscar("MED-0002").get(0).getStockActual()).isEqualTo(amoAntes - 20);
        assertThat(r.getEstado()).isEqualTo(RecetaMedica.Estado.ATENDIDA);

        // Un comprobante atendido ya no admite correcciones ni un segundo registro
        assertThatThrownBy(() -> registrar.validarComprobante(c.getId())).isInstanceOf(NegocioException.class);
        assertThatThrownBy(() -> actualizar.validarComprobanteYPermisos(c.getId(), null, null, "x", farm))
                .isInstanceOf(NegocioException.class);

        // CUS-13: el paciente solo ve sus comprobantes
        assertThat(consultaComprobante.validarExistenciaYPermisos(c.getId(), "70000001")).isNotNull();
        assertThatThrownBy(() -> consultaComprobante.validarExistenciaYPermisos(c.getId(), "70000002"))
                .isInstanceOf(NegocioException.class);
    }

    @Test
    void pacienteParticularPagaEnCajaAntesDeLaEntrega() {
        RecetaMedica r = receta("R2026-00002");
        Long farm = id("farmaceutico@hnal.gob.pe");
        Long caja = id("caja@hnal.gob.pe");
        generar.validarReceta(r.getId());
        ComprobanteDispensacion c = generar.validarRecetaYStock(r.getId(), todo(r), null, farm);
        Dispensacion d = c.getDispensacion();
        assertThat(c.getEstado()).isEqualTo(ComprobanteDispensacion.Estado.PENDIENTE);
        BigDecimal total = d.getMontoAPagar();
        assertThat(total).isEqualByComparingTo("36.00"); // 30 × 0.30 + 30 × 0.90

        // RN-06: no se entrega sin pago
        assertThatThrownBy(() -> registrar.validarComprobante(c.getId())).isInstanceOf(NegocioException.class);
        assertThat(registrarPago.atencionesPendientes()).extracting(Dispensacion::getId).contains(d.getId());

        // CUS-16: importe incorrecto o sin referencia → no se registra
        assertThatThrownBy(() -> registrarPago.validarYRegistrarPago(d.getId(), ComprobantePago.MetodoPago.EFECTIVO, null,
                new BigDecimal("10"), caja)).isInstanceOf(NegocioException.class);
        assertThatThrownBy(() -> registrarPago.validarYRegistrarPago(d.getId(), ComprobantePago.MetodoPago.TARJETA, " ",
                total, caja)).isInstanceOf(NegocioException.class);
        ComprobantePago p = registrarPago.validarYRegistrarPago(d.getId(), ComprobantePago.MetodoPago.TARJETA, "OP-123", total, caja);
        assertThat(p.getEstado()).isEqualTo(ComprobantePago.Estado.PAGADO);
        assertThat(d.getEstado()).isEqualTo(Dispensacion.Estado.POR_ENTREGAR);

        // Sin pagos duplicados
        assertThatThrownBy(() -> registrarPago.validarYRegistrarPago(d.getId(), ComprobantePago.MetodoPago.EFECTIVO, null, total, caja))
                .isInstanceOf(NegocioException.class);

        // CUS-15: el paciente 70000002 no tiene cuenta, pero la consulta se restringe por DNI
        assertThatThrownBy(() -> consultaPago.verificarReferenciaYPermiso(p.getId(), "70000001")).isInstanceOf(NegocioException.class);

        // CUS-12: el reporte consolida el pago
        var rep = reporte.validarYConsolidarReporte(LocalDate.now(), LocalDate.now(), null, null);
        assertThat(rep.totalRecaudado()).isGreaterThanOrEqualTo(total);
        assertThat(rep.totalPorMetodo()).containsKey(ComprobantePago.MetodoPago.TARJETA);
        assertThatThrownBy(() -> reporte.validarYConsolidarReporte(LocalDate.now(), LocalDate.now().minusDays(1), null, null))
                .isInstanceOf(NegocioException.class);

        registrar.validarComprobante(c.getId());
        assertThat(d.getEstado()).isEqualTo(Dispensacion.Estado.ATENDIDA);
        // Un pago con medicamentos entregados no se anula
        assertThatThrownBy(() -> registrarPago.anularPago(p.getId(), "error")).isInstanceOf(NegocioException.class);
    }

    @Test
    void stockInsuficienteYFaltantes() {
        RecetaMedica r = receta("R2026-00003"); // incluye insulina con stock 0
        generar.validarReceta(r.getId());
        // RN-05: no se emite el comprobante si el medicamento no está disponible
        assertThatThrownBy(() -> generar.validarRecetaYStock(r.getId(), todo(r), null, id("farmaceutico@hnal.gob.pe")))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("Stock insuficiente");

        // CUS-17: la insulina aparece como agotada y con cantidad faltante
        RegistroProducto insulina = productos.buscar("MED-0009").get(0);
        assertThat(faltantes.validarYRecuperarExistencias(null, "agotados")).extracting(RegistroProducto::getCodigo).contains("MED-0009");
        assertThat(faltantes.cantidadFaltante()).containsEntry(insulina.getId(), 2);
    }
}
