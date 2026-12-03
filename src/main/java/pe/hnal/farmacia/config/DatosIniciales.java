package pe.hnal.farmacia.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.model.*;
import pe.hnal.farmacia.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Carga roles y datos de demostración cuando la base de datos está vacía.
 * Todos los nombres de personas son ficticios.
 */
@Component
public class DatosIniciales implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);
    public static final String CLAVE_DEMO = "Farmacia2026";

    private final RolRepository roles;
    private final UsuarioRepository usuarios;
    private final PacienteRepository pacientes;
    private final MedicoRepository medicos;
    private final RegistroProductoRepository productos;
    private final RecetaMedicaRepository recetas;
    private final DocumentoCostoPresupuestoRepository documentos;
    private final InformeCompraRepository informes;
    private final PasswordEncoder encoder;
    private final boolean demo;

    public DatosIniciales(RolRepository roles, UsuarioRepository usuarios, PacienteRepository pacientes,
                          MedicoRepository medicos, RegistroProductoRepository productos, RecetaMedicaRepository recetas,
                          DocumentoCostoPresupuestoRepository documentos, InformeCompraRepository informes,
                          PasswordEncoder encoder, @Value("${app.demo-data:true}") boolean demo) {
        this.roles = roles;
        this.usuarios = usuarios;
        this.pacientes = pacientes;
        this.medicos = medicos;
        this.productos = productos;
        this.recetas = recetas;
        this.documentos = documentos;
        this.informes = informes;
        this.encoder = encoder;
        this.demo = demo;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (roles.count() == 0) {
            roles.save(new Rol(Rol.ADMIN, "Administrador de Sistema"));
            roles.save(new Rol(Rol.JEFE_COMPRAS, "Jefe de Departamento de Compras"));
            roles.save(new Rol(Rol.JEFE_FARMACIA, "Jefe de Departamento de Farmacia"));
            roles.save(new Rol(Rol.FARMACEUTICO, "Farmacéutico"));
            roles.save(new Rol(Rol.CAJA, "Caja"));
            roles.save(new Rol(Rol.PACIENTE, "Paciente"));
        }
        if (usuarios.count() == 0) {
            usuario("Administrador", "del Sistema", "40000001", "admin@hnal.gob.pe", Rol.ADMIN);
            if (!demo) {
                log.info("Usuario administrador creado: admin@hnal.gob.pe / {} (cámbiela al ingresar)", CLAVE_DEMO);
            }
        }
        if (!demo || productos.count() > 0) {
            return;
        }
        cargarDemo();
        log.info("Datos de demostración cargados. Contraseña de todos los usuarios: {}", CLAVE_DEMO);
    }

    private Usuario usuario(String nombres, String apellidos, String dni, String correo, String rol) {
        Usuario u = new Usuario();
        u.setNombres(nombres);
        u.setApellidos(apellidos);
        u.setDni(dni);
        u.setCorreo(correo);
        u.setRol(roles.findByNombre(rol).orElseThrow());
        u.setContrasenaHash(encoder.encode(CLAVE_DEMO));
        u.setEstado(Usuario.Estado.ACTIVO);
        return usuarios.save(u);
    }

    private void cargarDemo() {
        Usuario compras = usuario("Rosa", "Quispe Huamán", "40000002", "compras@hnal.gob.pe", Rol.JEFE_COMPRAS);
        Usuario jefeFarmacia = usuario("Carlos", "Mendoza Ríos", "40000003", "jefe.farmacia@hnal.gob.pe", Rol.JEFE_FARMACIA);
        usuario("Lucía", "Paredes Soto", "40000004", "farmaceutico@hnal.gob.pe", Rol.FARMACEUTICO);
        usuario("Jorge", "Salas Vega", "40000005", "caja@hnal.gob.pe", Rol.CAJA);

        // ---------------- Productos (tblRegistroProducto)
        LocalDate hoy = LocalDate.now();
        Map<String, RegistroProducto> p = new HashMap<>();
        p.put("PAR", producto("MED-0001", "Paracetamol 500 mg", "Tableta", 850, 200, hoy.plusMonths(18), "0.15", true));
        p.put("AMO", producto("MED-0002", "Amoxicilina 500 mg", "Cápsula", 420, 150, hoy.plusMonths(14), "0.35", true));
        p.put("IBU", producto("MED-0003", "Ibuprofeno 400 mg", "Tableta", 300, 120, hoy.plusMonths(20), "0.20", true));
        p.put("OME", producto("MED-0004", "Omeprazol 20 mg", "Cápsula", 95, 100, hoy.plusMonths(10), "0.25", true));
        p.put("MET", producto("MED-0005", "Metformina 850 mg", "Tableta", 600, 200, hoy.plusMonths(24), "0.18", true));
        p.put("LOS", producto("MED-0006", "Losartán 50 mg", "Tableta", 380, 150, hoy.plusMonths(16), "0.30", true));
        p.put("ENA", producto("MED-0007", "Enalapril 10 mg", "Tableta", 40, 120, hoy.plusMonths(12), "0.12", true));
        p.put("SAL", producto("MED-0008", "Salbutamol 100 mcg/dosis", "Inhalador 200 dosis", 25, 20, hoy.plusDays(45), "12.50", true));
        p.put("INS", producto("MED-0009", "Insulina humana NPH 100 UI/mL", "Frasco 10 mL", 0, 15, hoy.plusMonths(8), "28.00", true));
        p.put("CLN", producto("MED-0010", "Cloruro de sodio 0.9 %", "Bolsa 1 L", 140, 60, hoy.plusMonths(30), "3.80", true));
        p.put("CEF", producto("MED-0011", "Ceftriaxona 1 g", "Ampolla", 75, 40, hoy.plusMonths(11), "4.50", true));
        p.put("DIC", producto("MED-0012", "Diclofenaco 75 mg/3 mL", "Ampolla", 160, 50, hoy.plusDays(30), "1.20", true));
        p.put("ATO", producto("MED-0013", "Atorvastatina 20 mg", "Tableta", 260, 100, hoy.plusMonths(15), "0.90", false));
        p.put("LOR", producto("MED-0014", "Loratadina 10 mg", "Tableta", 210, 80, hoy.plusMonths(22), "0.25", true));
        p.put("AZI", producto("MED-0015", "Azitromicina 500 mg", "Tableta", 90, 60, hoy.plusMonths(9), "1.80", true));
        p.put("ESO", producto("MED-0016", "Esomeprazol 40 mg", "Tableta", 120, 40, hoy.plusMonths(13), "2.40", false));

        // ---------------- Pacientes y médicos (ficticios)
        Paciente pac1 = paciente("HC-000123", "70000001", "María Elena", "Torres Gutiérrez", Paciente.TipoSeguro.SIS, "O+", "Penicilina");
        Paciente pac2 = paciente("HC-000456", "70000002", "Juan Carlos", "Ramírez Flores", Paciente.TipoSeguro.PARTICULAR, "A+", null);
        Paciente pac3 = paciente("HC-000789", "70000003", "Ana Sofía", "Huamaní Cruz", Paciente.TipoSeguro.SIS, "B+", null);
        Paciente pac4 = paciente("HC-001012", "70000004", "Pedro Luis", "Castillo Rojas", Paciente.TipoSeguro.PARTICULAR, "O-", "AINES");
        Paciente pac5 = paciente("HC-001345", "70000005", "Rosa Angélica", "Chávez Medina", Paciente.TipoSeguro.SIS, "AB+", null);

        usuario("María Elena", "Torres Gutiérrez", "70000001", "paciente@hnal.gob.pe", Rol.PACIENTE);

        MedicoEspecialista med1 = medico("Andrés", "Villanueva Lozano", "CMP-045812", "Medicina Interna", 12);
        MedicoEspecialista med2 = medico("Claudia", "Herrera Núñez", "CMP-052347", "Endocrinología", 21);
        MedicoEspecialista med3 = medico("Miguel", "Espinoza Tello", "CMP-039901", "Neumología", 7);

        // ---------------- Recetas
        receta("R2026-00001", pac1, med1, "Faringoamigdalitis aguda", "Tomar con alimentos. Completar tratamiento.",
                new Object[][]{{p.get("AMO"), 21, "1 cápsula cada 8 horas por 7 días"}, {p.get("PAR"), 10, "1 tableta cada 8 horas si hay fiebre"}});
        receta("R2026-00002", pac2, med1, "Hipertensión arterial esencial", "Control de presión arterial en 30 días.",
                new Object[][]{{p.get("LOS"), 30, "1 tableta diaria"}, {p.get("ATO"), 30, "1 tableta en la noche"}});
        receta("R2026-00003", pac3, med2, "Diabetes mellitus tipo 2", "Dieta hipoglucida. Control de glucosa.",
                new Object[][]{{p.get("MET"), 60, "1 tableta cada 12 horas"}, {p.get("INS"), 2, "10 UI subcutánea en ayunas"}});
        receta("R2026-00004", pac4, med3, "Asma bronquial leve", "Evitar exposición a alérgenos.",
                new Object[][]{{p.get("SAL"), 1, "2 inhalaciones cada 6 horas si hay disnea"}, {p.get("LOR"), 10, "1 tableta diaria"}});
        receta("R2026-00005", pac5, med1, "Gastritis crónica", "Evitar irritantes gástricos.",
                new Object[][]{{p.get("OME"), 28, "1 cápsula en ayunas"}, {p.get("ESO"), 14, "1 tableta antes del almuerzo"}});
        receta("R2026-00006", pac1, med2, "Hipertensión arterial", "Dieta hiposódica.",
                new Object[][]{{p.get("ENA"), 60, "1 tableta cada 12 horas"}});

        // ---------------- Compras: un documento aprobado con informe y uno en elaboración
        DocumentoCostoPresupuesto d1 = documento("DCP-2026-00001", compras, "Farmacia Central", hoy.minusDays(20),
                DocumentoCostoPresupuesto.Estado.APROBADO,
                new Object[][]{{p.get("PAR"), 1000, "0.09"}, {p.get("AMO"), 500, "0.22"}});
        d1.setDestinatario("Jefe de Departamento de Farmacia");
        d1.setAsunto("Reposición trimestral de analgésicos y antibióticos");
        d1.setFechaEnvio(hoy.minusDays(19).atTime(10, 0));
        documento("DCP-2026-00002", compras, "Farmacia de Emergencia", hoy.minusDays(2),
                DocumentoCostoPresupuesto.Estado.ELABORADO,
                new Object[][]{{p.get("INS"), 40, "21.50"}, {p.get("ENA"), 600, "0.08"}, {p.get("OME"), 400, "0.16"}});
        DocumentoCostoPresupuesto d3 = documento("DCP-2026-00003", compras, "Farmacia Central", hoy.minusDays(5),
                DocumentoCostoPresupuesto.Estado.ENVIADO,
                new Object[][]{{p.get("SAL"), 60, "9.80"}, {p.get("DIC"), 200, "0.85"}});
        d3.setDestinatario("Jefe de Departamento de Farmacia");
        d3.setAsunto("Requerimiento para servicio de Emergencia");
        d3.setFechaEnvio(LocalDateTime.now().minusDays(4));

        InformeCompra i = new InformeCompra();
        i.setNumeroInforme("IC-2026-001");
        i.setDocumento(d1);
        i.setUsuario(jefeFarmacia);
        i.setOrdenReferencia("OC-2026-0147");
        i.setProveedor("Droguería Distribuidora Andina S.A.C.");
        i.setFechaCompra(hoy.minusDays(10));
        i.setObservaciones("Entrega completa, lotes verificados.");
        i.setEstado(InformeCompra.Estado.APROBADO);
        i.setFechaAprobacion(LocalDateTime.now().minusDays(9));
        informes.save(i);
    }

    private RegistroProducto producto(String codigo, String nombre, String presentacion, int stock, int minimo,
                              LocalDate vence, String precio, boolean sis) {
        RegistroProducto p = new RegistroProducto();
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setPresentacion(presentacion);
        p.setStockActual(stock);
        p.setStockMinimo(minimo);
        p.setFechaVencimiento(vence);
        p.setPrecioUnitario(new BigDecimal(precio));
        p.setCubiertoSis(sis);
        return productos.save(p);
    }

    private Paciente paciente(String hc, String dni, String nombres, String apellidos, Paciente.TipoSeguro seguro,
                              String sangre, String alergias) {
        Paciente p = new Paciente();
        p.setHistoriaClinica(hc);
        p.setDni(dni);
        p.setNombres(nombres);
        p.setApellidos(apellidos);
        p.setTipoSeguro(seguro);
        p.setTipoSangre(sangre);
        p.setAlergiasConocidas(alergias);
        p.setDireccion("Lima, Lima");
        return pacientes.save(p);
    }

    private MedicoEspecialista medico(String nombres, String apellidos, String cmp, String especialidad, int consultorio) {
        MedicoEspecialista m = new MedicoEspecialista();
        m.setNombres(nombres);
        m.setApellidos(apellidos);
        m.setCmp(cmp);
        m.setEspecialidad(especialidad);
        m.setConsultorio(consultorio);
        return medicos.save(m);
    }

    private void receta(String codigo, Paciente pac, MedicoEspecialista med, String diag, String ind, Object[][] lineas) {
        RecetaMedica r = new RecetaMedica();
        r.setCodigoReceta(codigo);
        r.setPaciente(pac);
        r.setMedico(med);
        r.setFechaEmision(LocalDate.now().minusDays(1));
        r.setDiagnostico(diag);
        r.setIndicaciones(ind);
        for (Object[] l : lineas) {
            r.agregarDetalle((RegistroProducto) l[0], (Integer) l[1], (String) l[2]);
        }
        recetas.save(r);
    }

    private DocumentoCostoPresupuesto documento(String codigo, Usuario u, String area, LocalDate fecha,
                                                DocumentoCostoPresupuesto.Estado estado, Object[][] lineas) {
        DocumentoCostoPresupuesto d = new DocumentoCostoPresupuesto();
        d.setCodigo(codigo);
        d.setUsuario(u);
        d.setAreaSolicitante(area);
        d.setFecha(fecha);
        d.setEstado(estado);
        for (Object[] l : lineas) {
            DetalleDocumentoCostoPresupuesto det = new DetalleDocumentoCostoPresupuesto();
            det.setDocumento(d);
            det.setProducto((RegistroProducto) l[0]);
            det.setConcepto("Adquisición de " + ((RegistroProducto) l[0]).getNombre());
            det.setCantidad((Integer) l[1]);
            det.setCostoUnitario(new BigDecimal((String) l[2]));
            d.getDetalles().add(det);
        }
        d.recalcularTotal();
        return documentos.save(d);
    }
}
