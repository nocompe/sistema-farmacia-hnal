package pe.hnal.farmacia.model.servicio;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.hnal.farmacia.config.UsuarioPrincipal;
import pe.hnal.farmacia.dto.CambioClaveForm;
import pe.hnal.farmacia.dto.UsuarioForm;
import pe.hnal.farmacia.model.RecuperacionClave;
import pe.hnal.farmacia.model.Rol;
import pe.hnal.farmacia.model.Usuario;
import pe.hnal.farmacia.repository.PacienteRepository;
import pe.hnal.farmacia.repository.RecuperacionClaveRepository;
import pe.hnal.farmacia.repository.RolRepository;
import pe.hnal.farmacia.repository.UsuarioRepository;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Módulo de Seguridad (MS-03): CUS-18 al CUS-23.
 * Componente Model "ServicioUsuario.java" de los diagramas 4.6.18 a 4.6.23, que usa la entidad Usuario.java
 * y la tabla tblUsuario (y tblRecuperacionClave para CUS-21).
 */
@Service
public class ServicioUsuario implements UserDetailsService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PacienteRepository pacientes;
    private final RecuperacionClaveRepository recuperaciones;
    private final PasswordEncoder encoder;
    private final ServicioCorreo correo;
    private final int minutosRecuperacion;

    public ServicioUsuario(UsuarioRepository usuarios, RolRepository roles, PacienteRepository pacientes,
                           RecuperacionClaveRepository recuperaciones, PasswordEncoder encoder, ServicioCorreo correo,
                           @Value("${app.recuperacion.minutos:15}") int minutosRecuperacion) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.pacientes = pacientes;
        this.recuperaciones = recuperaciones;
        this.encoder = encoder;
        this.correo = correo;
        this.minutosRecuperacion = minutosRecuperacion;
    }

    // =========================================================== CUS-18 Iniciar Sesión

    /**
     * 1.1.1 validarCredencialesYRol(): recupera el usuario y su rol. Spring Security compara la contraseña con el
     * hash BCrypt y rechaza cuentas inactivas; el rol determina el menú que se muestra.
     */
    @Transactional(readOnly = true)
    public UsuarioPrincipal validarCredencialesYRol(String correoIngresado) {
        Usuario u = usuarios.findByCorreoIgnoreCase(correoIngresado == null ? "" : correoIngresado.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales incorrectas"));
        return new UsuarioPrincipal(u);
    }

    @Override
    public UserDetails loadUserByUsername(String correoIngresado) throws UsernameNotFoundException {
        return validarCredencialesYRol(correoIngresado);
    }

    /** Registra la fecha del último acceso tras un inicio de sesión correcto. */
    @Transactional
    public void registrarAcceso(Long idUsuario) {
        usuarios.findById(idUsuario).ifPresent(u -> u.setUltimoAcceso(LocalDateTime.now()));
    }

    // =========================================================== CUS-19 Registrar Usuario

    /** 1.1.1 validarRegistro(): valida datos obligatorios, correo y DNI únicos, rol y contraseña inicial. */
    @Transactional
    public Usuario validarRegistro(UsuarioForm f) {
        if (usuarios.existsByCorreoIgnoreCase(f.getCorreo().trim())) {
            throw new NegocioException("El correo ya está registrado");
        }
        if (usuarios.existsByDni(f.getDni())) {
            throw new NegocioException("Ya existe un usuario con el DNI " + f.getDni());
        }
        Rol rol = rol(f.getRol());
        validarPaciente(rol, f.getDni());
        validarPolitica(f.getContrasenaInicial());
        Usuario u = new Usuario();
        copiar(f, u, rol);
        u.setDni(f.getDni());
        u.setEstado(Usuario.Estado.ACTIVO);
        u.setContrasenaHash(encoder.encode(f.getContrasenaInicial()));
        return usuarios.save(u);
    }

    // =========================================================== CUS-20 Actualizar Usuario

    /** 1.1.1 validarDatosYDuplicidad(): valida los datos, que el correo no se duplique y que el cambio esté autorizado. */
    @Transactional
    public Usuario validarDatosYDuplicidad(UsuarioForm f, Long idAdministrador) {
        Usuario u = obtenerUsuario(f.getId());
        usuarios.findByCorreoIgnoreCase(f.getCorreo().trim())
                .filter(otro -> !otro.getId().equals(u.getId()))
                .ifPresent(otro -> { throw new NegocioException("El correo ya está registrado por otro usuario"); });
        if (u.getId().equals(idAdministrador)) {
            if (f.getEstado() == Usuario.Estado.INACTIVO) {
                throw new NegocioException("No puede desactivar su propia cuenta");
            }
            if (!Rol.ADMIN.equals(f.getRol())) {
                throw new NegocioException("Cambio de rol no autorizado: no puede quitarse el rol de Administrador");
            }
        }
        Rol rol = rol(f.getRol());
        validarPaciente(rol, u.getDni());
        copiar(f, u, rol);
        u.setEstado(f.getEstado());
        return u;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarUsuarios() {
        return usuarios.findAllByOrderByApellidosAsc();
    }

    @Transactional(readOnly = true)
    public Usuario obtenerUsuario(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new NegocioException("El usuario no existe"));
    }

    @Transactional(readOnly = true)
    public List<Rol> roles() {
        return roles.findAll();
    }

    private void copiar(UsuarioForm f, Usuario u, Rol rol) {
        u.setNombres(f.getNombres().trim());
        u.setApellidos(f.getApellidos().trim());
        u.setCorreo(f.getCorreo().trim().toLowerCase());
        u.setTelefono(Texto.limpio(f.getTelefono()));
        u.setRol(rol);
    }

    private Rol rol(String nombre) {
        return roles.findByNombre(nombre).orElseThrow(() -> new NegocioException("Rol no válido"));
    }

    private void validarPaciente(Rol rol, String dni) {
        if (Rol.PACIENTE.equals(rol.getNombre()) && pacientes.findByDni(dni).isEmpty()) {
            throw new NegocioException("No existe un paciente registrado con DNI " + dni
                    + ". Las cuentas de paciente se vinculan a su historia clínica.");
        }
    }

    // =========================================================== CUS-21 Recuperar Contraseña

    /**
     * 1.1.1 validarCorreoYProcesar(): genera un código de verificación de 6 dígitos y lo envía al correo.
     *
     * @return el código si el sistema está en modo demostración (sin SMTP); null si se envió por correo o si el
     * correo no existe (no se revela qué correos están registrados).
     */
    @Transactional
    public String validarCorreoYProcesar(String correoIngresado) {
        var usuario = usuarios.findByCorreoIgnoreCase(correoIngresado.trim()).filter(Usuario::isActivo);
        if (usuario.isEmpty()) {
            return null;
        }
        Usuario u = usuario.get();
        recuperaciones.findByUsuarioAndUsadoFalseOrderByIdDesc(u).forEach(r -> r.setUsado(true));
        RecuperacionClave r = new RecuperacionClave();
        r.setUsuario(u);
        r.setCodigo(String.format("%06d", RANDOM.nextInt(1_000_000)));
        r.setFechaExpiracion(LocalDateTime.now().plusMinutes(minutosRecuperacion));
        recuperaciones.save(r);
        boolean enviado = correo.enviar(u.getCorreo(), "Código de verificación - Farmacia HNAL",
                "Su código para restablecer la contraseña es " + r.getCodigo()
                        + ". Vence en " + minutosRecuperacion + " minutos.");
        return enviado ? null : r.getCodigo();
    }

    /** 3.1.1 validarCodigoRestablecer(): valida el código (vigente y no usado) y actualiza la contraseña de forma segura. */
    @Transactional
    public void validarCodigoRestablecer(String correoIngresado, String codigo, String nuevaPass, String confirmacion) {
        Usuario u = usuarios.findByCorreoIgnoreCase(correoIngresado.trim())
                .orElseThrow(() -> new NegocioException("El código de verificación no es válido o ha vencido"));
        RecuperacionClave r = recuperaciones.findByUsuarioAndUsadoFalseOrderByIdDesc(u).stream()
                .filter(x -> x.getCodigo().equals(codigo == null ? "" : codigo.trim()) && x.isVigente())
                .findFirst()
                .orElseThrow(() -> new NegocioException("El código de verificación no es válido o ha vencido; solicite otro"));
        if (!nuevaPass.equals(confirmacion)) {
            throw new NegocioException("La nueva contraseña y su confirmación no coinciden");
        }
        validarPolitica(nuevaPass);
        r.setUsado(true);
        u.setContrasenaHash(encoder.encode(nuevaPass));
    }

    // =========================================================== CUS-22 Cambiar Contraseña

    /** 1.1.1 validarRequisitosPass(): contraseña actual correcta, confirmación coincidente y política de seguridad. */
    @Transactional
    public void validarRequisitosPass(Long idUsuario, CambioClaveForm f) {
        Usuario u = obtenerUsuario(idUsuario);
        if (!encoder.matches(f.getActual(), u.getContrasenaHash())) {
            throw new NegocioException("La contraseña actual es incorrecta");
        }
        if (!f.getNueva().equals(f.getConfirmacion())) {
            throw new NegocioException("La nueva contraseña y su confirmación no coinciden");
        }
        if (encoder.matches(f.getNueva(), u.getContrasenaHash())) {
            throw new NegocioException("La nueva contraseña debe ser distinta de la actual");
        }
        validarPolitica(f.getNueva());
        u.setContrasenaHash(encoder.encode(f.getNueva()));
    }

    public static void validarPolitica(String clave) {
        if (clave == null || clave.length() < 8 || !clave.matches(".*[A-Za-z].*") || !clave.matches(".*\\d.*")) {
            throw new NegocioException("La contraseña debe tener al menos 8 caracteres e incluir letras y números");
        }
    }

    // =========================================================== CUS-23 Cerrar Sesión

    /**
     * 1.1.1 validarYTerminarSesion: invalida la sesión HTTP y limpia el contexto de seguridad.
     *
     * @return false si la sesión ya había expirado (flujo alterno 1).
     */
    public boolean validarYTerminarSesion(HttpServletRequest request, HttpServletResponse response, Authentication auth) {
        boolean activa = auth != null && auth.isAuthenticated() && request.getSession(false) != null;
        new SecurityContextLogoutHandler().logout(request, response, auth);
        return activa;
    }
}
