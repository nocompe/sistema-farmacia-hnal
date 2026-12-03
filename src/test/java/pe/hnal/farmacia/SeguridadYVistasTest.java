package pe.hnal.farmacia;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.config.DatosIniciales;
import pe.hnal.farmacia.config.UsuarioPrincipal;
import pe.hnal.farmacia.dto.CambioClaveForm;
import pe.hnal.farmacia.model.servicio.NegocioException;
import pe.hnal.farmacia.model.servicio.ServicioUsuario;
import pe.hnal.farmacia.repository.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Módulo de Seguridad (CUS-18 a CUS-23), control de acceso por rol y renderizado de todas las vistas. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SeguridadYVistasTest {

    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired ServicioUsuario servicioUsuario;
    @Autowired RecetaMedicaRepository recetas;
    @Autowired DocumentoCostoPresupuestoRepository documentos;
    @Autowired InformeCompraRepository informes;

    private RequestPostProcessor como(String correo) {
        return user(new UsuarioPrincipal(usuarios.findByCorreoIgnoreCase(correo).orElseThrow()));
    }

    @Test
    void iniciarSesion() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("CUS-18")));
        mvc.perform(formLogin("/login").userParameter("correo").passwordParam("contrasena")
                        .user("farmaceutico@hnal.gob.pe").password(DatosIniciales.CLAVE_DEMO))
                .andExpect(redirectedUrl("/"));
        mvc.perform(formLogin("/login").userParameter("correo").passwordParam("contrasena")
                        .user("farmaceutico@hnal.gob.pe").password("incorrecta1"))
                .andExpect(redirectedUrl("/login?error"));
        mvc.perform(get("/compras/informes")).andExpect(status().is3xxRedirection());
    }

    @Test
    void cerrarSesion() throws Exception {
        mvc.perform(get("/salir").with(como("caja@hnal.gob.pe"))).andExpect(status().isOk());
        mvc.perform(post("/salir").with(como("caja@hnal.gob.pe")).with(csrf())).andExpect(redirectedUrl("/login?salida"));
    }

    @ParameterizedTest
    @CsvSource({
            "farmaceutico@hnal.gob.pe, /compras/informes",
            "caja@hnal.gob.pe, /dispensacion/recetas",
            "paciente@hnal.gob.pe, /caja",
            "compras@hnal.gob.pe, /admin/usuarios",
            "jefe.farmacia@hnal.gob.pe, /compras/documentos/nuevo"
    })
    void accesoDenegadoSegunRol(String correo, String url) throws Exception {
        mvc.perform(get(url).with(como(correo))).andExpect(status().isForbidden());
    }

    @Test
    void todasLasVistasSeRenderizan() throws Exception {
        Long receta = recetas.findByCodigoRecetaIgnoreCase("R2026-00004").orElseThrow().getId();
        Long doc = documentos.buscar("DCP-2026-00002", null, null, null).get(0).getId();
        Long docEnviado = documentos.buscar("DCP-2026-00003", null, null, null).get(0).getId();
        Long informe = informes.buscar("IC-2026-001", null, null, null).get(0).getId();

        String[][] paginas = {
                {"admin@hnal.gob.pe", "/"}, {"admin@hnal.gob.pe", "/admin/usuarios"}, {"admin@hnal.gob.pe", "/admin/usuarios/nuevo"},
                {"admin@hnal.gob.pe", "/admin/usuarios/1/editar"}, {"admin@hnal.gob.pe", "/admin/recetas/nueva"},
                {"compras@hnal.gob.pe", "/"}, {"compras@hnal.gob.pe", "/compras/documentos"},
                {"compras@hnal.gob.pe", "/compras/documentos/nuevo"}, {"compras@hnal.gob.pe", "/compras/documentos/" + doc},
                {"compras@hnal.gob.pe", "/compras/documentos/" + doc + "/editar"}, {"compras@hnal.gob.pe", "/compras/documentos/" + doc + "/eliminar"},
                {"compras@hnal.gob.pe", "/compras/documentos/" + doc + "/enviar"}, {"compras@hnal.gob.pe", "/dispensacion/faltantes"},
                {"jefe.farmacia@hnal.gob.pe", "/"}, {"jefe.farmacia@hnal.gob.pe", "/compras/informes"},
                {"jefe.farmacia@hnal.gob.pe", "/compras/informes/nuevo"}, {"jefe.farmacia@hnal.gob.pe", "/compras/informes/" + informe},
                {"jefe.farmacia@hnal.gob.pe", "/compras/documentos/" + docEnviado},
                {"farmaceutico@hnal.gob.pe", "/"}, {"farmaceutico@hnal.gob.pe", "/dispensacion/recetas"},
                {"farmaceutico@hnal.gob.pe", "/dispensacion/recetas/" + receta}, {"farmaceutico@hnal.gob.pe", "/dispensacion/comprobantes"},
                {"farmaceutico@hnal.gob.pe", "/dispensacion/faltantes?estado=todos"},
                {"caja@hnal.gob.pe", "/"}, {"caja@hnal.gob.pe", "/caja"}, {"caja@hnal.gob.pe", "/caja/comprobantes"},
                {"caja@hnal.gob.pe", "/caja/reporte"}, {"caja@hnal.gob.pe", "/cuenta/clave"},
                {"paciente@hnal.gob.pe", "/paciente/comprobantes"}
        };
        for (String[] p : paginas) {
            mvc.perform(get(p[1]).with(como(p[0]))).andExpect(status().isOk());
        }

        // Flujo web de dispensación con pago: validar → generar → pagar → registrar
        var farm = como("farmaceutico@hnal.gob.pe");
        mvc.perform(post("/dispensacion/recetas/" + receta + "/validar").with(farm).with(csrf())).andExpect(status().is3xxRedirection());
        mvc.perform(get("/dispensacion/recetas/" + receta + "/generar").with(farm)).andExpect(status().isOk());
        var r = recetas.findById(receta).orElseThrow();
        var req = post("/dispensacion/recetas/" + receta + "/generar").with(farm).with(csrf());
        for (var d : r.getDetalles()) req = req.param("cant_" + d.getId(), String.valueOf(d.getCantidad()));
        String destino = mvc.perform(req).andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
        assertThat(destino).startsWith("/dispensacion/comprobantes/");
        mvc.perform(get(destino).with(farm)).andExpect(status().isOk());
        mvc.perform(get(destino + "/actualizar").with(farm)).andExpect(status().isOk());
        mvc.perform(get(destino + "/registrar").with(farm)).andExpect(status().isOk());

        var caja = como("caja@hnal.gob.pe");
        mvc.perform(get("/caja/reporte.csv?desde=2026-01-01&hasta=2026-12-31").with(caja)).andExpect(status().isOk());
    }

    @Test
    void cambiarYRecuperarContrasena() {
        Long id = usuarios.findByCorreoIgnoreCase("caja@hnal.gob.pe").orElseThrow().getId();
        CambioClaveForm f = new CambioClaveForm();
        f.setActual("otra-clave1");
        f.setNueva("NuevaClave2026");
        f.setConfirmacion("NuevaClave2026");
        assertThatThrownBy(() -> servicioUsuario.validarRequisitosPass(id, f)).isInstanceOf(NegocioException.class);
        f.setActual(DatosIniciales.CLAVE_DEMO);
        f.setConfirmacion("distinta2026");
        assertThatThrownBy(() -> servicioUsuario.validarRequisitosPass(id, f)).isInstanceOf(NegocioException.class);
        f.setConfirmacion("NuevaClave2026");
        servicioUsuario.validarRequisitosPass(id, f);

        // CUS-21: sin SMTP configurado, el código se devuelve (modo demostración)
        String codigo = servicioUsuario.validarCorreoYProcesar("caja@hnal.gob.pe");
        assertThat(codigo).matches("\\d{6}");
        assertThatThrownBy(() -> servicioUsuario.validarCodigoRestablecer("caja@hnal.gob.pe", "000000".equals(codigo) ? "111111" : "000000",
                "Recuperada2026", "Recuperada2026")).isInstanceOf(NegocioException.class);
        servicioUsuario.validarCodigoRestablecer("caja@hnal.gob.pe", codigo, "Recuperada2026", "Recuperada2026");
        // El código no puede reutilizarse
        assertThatThrownBy(() -> servicioUsuario.validarCodigoRestablecer("caja@hnal.gob.pe", codigo, "Otra2026x", "Otra2026x"))
                .isInstanceOf(NegocioException.class);
        // Correo inexistente: no se revela si existe
        assertThat(servicioUsuario.validarCorreoYProcesar("noexiste@hnal.gob.pe")).isNull();
    }
}
