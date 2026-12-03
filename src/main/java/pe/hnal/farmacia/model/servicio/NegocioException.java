package pe.hnal.farmacia.model.servicio;

/** Error de validación o de regla de negocio que se muestra al usuario sin alterar los registros. */
public class NegocioException extends RuntimeException {
    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
