package pe.hnal.farmacia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.hnal.farmacia.model.MedicoEspecialista;

public interface MedicoRepository extends JpaRepository<MedicoEspecialista, Long> {
}
