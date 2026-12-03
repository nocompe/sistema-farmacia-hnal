package pe.hnal.farmacia.config;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import pe.hnal.farmacia.model.Usuario;

import java.util.Collection;
import java.util.List;

/** Usuario autenticado en la sesión. */
public class UsuarioPrincipal implements UserDetails {

    private final Long id;
    private final String correo;
    private final String contrasenaHash;
    private final String nombreCompleto;
    private final String rol;
    private final String dni;
    private final boolean activo;

    public UsuarioPrincipal(Usuario u) {
        this.id = u.getId();
        this.correo = u.getCorreo();
        this.contrasenaHash = u.getContrasenaHash();
        this.nombreCompleto = u.getNombreCompleto();
        this.rol = u.getRol().getNombre();
        this.dni = u.getDni();
        this.activo = u.isActivo();
    }

    public Long getId() { return id; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getRol() { return rol; }
    public String getDni() { return dni; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Override public String getPassword() { return contrasenaHash; }
    @Override public String getUsername() { return correo; }
    @Override public boolean isEnabled() { return activo; }
}
