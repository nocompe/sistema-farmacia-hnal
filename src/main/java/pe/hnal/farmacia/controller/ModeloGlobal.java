package pe.hnal.farmacia.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import pe.hnal.farmacia.config.UsuarioPrincipal;
import pe.hnal.farmacia.model.servicio.NegocioException;

/** Datos disponibles en todas las vistas y manejo de errores de negocio en consultas. */
@ControllerAdvice
public class ModeloGlobal {

    @ModelAttribute("usuarioActual")
    public UsuarioPrincipal usuarioActual(@AuthenticationPrincipal UsuarioPrincipal u) {
        return u;
    }

    @ExceptionHandler(NegocioException.class)
    public String negocio(NegocioException e, Model model) {
        model.addAttribute("mensaje", e.getMessage());
        return "error/negocio";
    }
}
