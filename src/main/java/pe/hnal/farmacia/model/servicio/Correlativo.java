package pe.hnal.farmacia.model.servicio;

import java.time.Year;
import java.util.function.Predicate;

/** Genera números correlativos del tipo PREFIJO-AAAA-00001 que no existan aún. */
public final class Correlativo {

    private Correlativo() {
    }

    public static String siguiente(String prefijo, long base, Predicate<String> existe) {
        long n = base + 1;
        String numero;
        do {
            numero = String.format("%s-%d-%05d", prefijo, Year.now().getValue(), n++);
        } while (existe.test(numero));
        return numero;
    }
}
