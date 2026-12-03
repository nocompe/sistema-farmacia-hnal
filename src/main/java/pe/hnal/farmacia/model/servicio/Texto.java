package pe.hnal.farmacia.model.servicio;

/** Utilidades de texto compartidas por los servicios. */
final class Texto {

    private Texto() {
    }

    /** Devuelve null si el texto está vacío; en otro caso, el texto sin espacios extremos. */
    static String limpio(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    static boolean vacio(String s) {
        return s == null || s.isBlank();
    }
}
