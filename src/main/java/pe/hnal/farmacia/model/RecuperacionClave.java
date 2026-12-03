package pe.hnal.farmacia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** tblRecuperacionClave: códigos temporales para recuperar la contraseña (CUS-21). */
@Entity
@Table(name = "tblRecuperacionClave")
@Getter @Setter @NoArgsConstructor
public class RecuperacionClave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_recuperacion")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(nullable = false, length = 10)
    private String codigo;

    @Column(nullable = false)
    private LocalDateTime fechaExpiracion;

    private boolean usado;

    public boolean isVigente() {
        return !usado && LocalDateTime.now().isBefore(fechaExpiracion);
    }
}
