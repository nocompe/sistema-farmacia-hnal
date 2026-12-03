package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** tblUsuario: cuentas de acceso al sistema. */
@Entity
@Table(name = "tblUsuario")
@Getter @Setter @NoArgsConstructor
public class Usuario {

    public enum Estado { ACTIVO, INACTIVO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "id_rol")
    private Rol rol;

    @Column(nullable = false, length = 80)
    private String nombres;

    @Column(nullable = false, length = 80)
    private String apellidos;

    @Column(nullable = false, unique = true, length = 8)
    private String dni;

    @Column(nullable = false, unique = true, length = 120)
    private String correo;

    @Column(name = "contrasena_hash", nullable = false)
    private String contrasenaHash;

    @Column(length = 15)
    private String telefono;

    private LocalDate fechaNac;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Estado estado = Estado.ACTIVO;

    private LocalDateTime ultimoAcceso;

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    public boolean isActivo() {
        return estado == Estado.ACTIVO;
    }
}
