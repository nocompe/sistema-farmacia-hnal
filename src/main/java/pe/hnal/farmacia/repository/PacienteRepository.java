package pe.hnal.farmacia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.hnal.farmacia.model.Paciente;

import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    Optional<Paciente> findByDni(String dni);
}
