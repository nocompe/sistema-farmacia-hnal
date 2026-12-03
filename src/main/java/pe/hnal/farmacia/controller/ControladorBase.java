package pe.hnal.farmacia.controller;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.hnal.farmacia.model.servicio.NegocioException;

/** Utilidades comunes: ejecuta una operación y muestra el resultado como mensaje. */
abstract class ControladorBase {

    protected String ejecutar(RedirectAttributes ra, String exito, String destinoOk, String destinoError, Runnable accion) {
        try {
            accion.run();
            ra.addFlashAttribute("ok", exito);
            return "redirect:" + destinoOk;
        } catch (NegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:" + destinoError;
        }
    }
}
