package pe.hnal.farmacia.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import pe.hnal.farmacia.model.servicio.ServicioUsuario;

import java.io.IOException;

/** CUS-18: registra el último acceso y muestra el menú autorizado. */
@Component
public class LoginExitosoHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private final ServicioUsuario usuarioService;

    public LoginExitosoHandler(ServicioUsuario usuarioService) {
        this.usuarioService = usuarioService;
        setDefaultTargetUrl("/");
        setAlwaysUseDefaultTargetUrl(true);
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws ServletException, IOException {
        if (authentication.getPrincipal() instanceof UsuarioPrincipal u) {
            usuarioService.registrarAcceso(u.getId());
        }
        super.onAuthenticationSuccess(request, response, authentication);
    }
}
