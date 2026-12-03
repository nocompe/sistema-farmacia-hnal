package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** tblRol: roles del sistema (actores AS-02 a AS-07). */
@Entity
@Table(name = "tblRol")
@Getter @Setter @NoArgsConstructor
public class Rol {

    public static final String ADMIN = "ADMIN";
    public static final String JEFE_COMPRAS = "JEFE_COMPRAS";
    public static final String JEFE_FARMACIA = "JEFE_FARMACIA";
    public static final String FARMACEUTICO = "FARMACEUTICO";
    public static final String CAJA = "CAJA";
    public static final String PACIENTE = "PACIENTE";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String nombre;

    @Column(length = 150)
    private String descripcion;

    public Rol(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }
}
