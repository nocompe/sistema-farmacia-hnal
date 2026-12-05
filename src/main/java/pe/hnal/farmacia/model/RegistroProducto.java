package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** tblRegistroProducto: catálogo de productos farmacéuticos con su stock. */
@Entity
@Table(name = "tblRegistroProducto", indexes = {@Index(name = "ix_producto_nombre", columnList = "nombre_producto")})
@Getter @Setter @NoArgsConstructor
public class RegistroProducto {

    public static final int DIAS_ALERTA_VENCIMIENTO = 60;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long id;

    @Column(name = "codigo_producto", nullable = false, unique = true, length = 15)
    private String codigo;

    @Column(name = "nombre_producto", nullable = false, length = 120)
    private String nombre;

    @Column(length = 60)
    private String presentacion;

    @Column(nullable = false)
    private int stockActual;

    @Column(nullable = false)
    private int stockMinimo;

    private LocalDate fechaVencimiento;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario = BigDecimal.ZERO;

    private boolean cubiertoSis;

    public String getDescripcion() {
        return nombre + (presentacion != null ? " - " + presentacion : "");
    }

    public boolean isAgotado() {
        return stockActual <= 0;
    }

    public boolean isStockBajo() {
        return stockActual <= stockMinimo;
    }

    public boolean isVencido() {
        return fechaVencimiento != null && fechaVencimiento.isBefore(LocalDate.now());
    }

    public boolean isPorVencer() {
        return fechaVencimiento != null && !isVencido()
                && ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento) <= DIAS_ALERTA_VENCIMIENTO;
    }

    public String getEstadoStock() {
        if (isVencido()) return "Vencido";
        if (isAgotado()) return "Agotado";
        if (isStockBajo()) return "Stock bajo";
        if (isPorVencer()) return "Por vencer";
        return "Disponible";
    }
}
