package pe.hnal.farmacia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.hnal.farmacia.model.RecuperacionClave;
import pe.hnal.farmacia.model.Usuario;

import java.util.List;

public interface RecuperacionClaveRepository extends JpaRepository<RecuperacionClave, Long> {
    List<RecuperacionClave> findByUsuarioAndUsadoFalseOrderByIdDesc(Usuario usuario);
}
