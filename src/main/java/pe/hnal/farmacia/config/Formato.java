package pe.hnal.farmacia.config;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

/** Formato de estados, importes y fechas en las vistas: ${@fmt.estado(x)}, ${@fmt.soles(x)}, ${@fmt.fecha(x)}. */
@Component("fmt")
public class Formato {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Map<String, String> ETIQUETAS = Map.ofEntries(
            Map.entry("PENDIENTE_PAGO", "Pendiente de pago"),
            Map.entry("POR_ENTREGAR", "Por entregar"),
            Map.entry("RECHAZADO", "Observado"),
            Map.entry("BILLETERA_DIGITAL", "Billetera digital"),
            Map.entry("SIS", "SIS"));

    /** Etiqueta legible de un valor de enumeración (EMITIDA → Emitida). */
    public String estado(Object valor) {
        if (valor == null) return "";
        String n = valor instanceof Enum<?> e ? e.name() : valor.toString();
        String etq = ETIQUETAS.get(n);
        if (etq != null) return etq;
        String t = n.toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }

    /** Clase CSS de la insignia del estado (b-emitida, b-stock-bajo...). */
    public String clase(Object valor) {
        if (valor == null) return "badge";
        String n = valor instanceof Enum<?> e ? e.name() : valor.toString();
        return "badge b-" + n.toLowerCase(Locale.ROOT).replace(' ', '-');
    }

    public String soles(BigDecimal monto) {
        DecimalFormat f = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        return "S/ " + f.format(monto == null ? BigDecimal.ZERO : monto);
    }

    public String fecha(Object valor) {
        if (valor instanceof LocalDateTime t) return t.format(FECHA_HORA);
        if (valor instanceof LocalDate d) return d.format(FECHA);
        return valor == null ? "" : valor.toString();
    }
}
