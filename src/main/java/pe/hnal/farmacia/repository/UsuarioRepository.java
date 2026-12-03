package pe.hnal.farmacia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.hnal.farmacia.model.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    boolean existsByCorreoIgnoreCase(String correo);
    boolean existsByDni(String dni);
    List<Usuario> findAllByOrderByApellidosAsc();
}
