package pe.hnal.farmacia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.hnal.farmacia.model.Dispensacion;
import pe.hnal.farmacia.model.RecetaMedica;

import java.util.List;
import java.util.Optional;

public interface DispensacionRepository extends JpaRepository<Dispensacion, Long> {
    List<Dispensacion> findByEstadoOrderByFechaDispensacionAsc(Dispensacion.Estado estado);
    Optional<Dispensacion> findFirstByRecetaAndEstadoNot(RecetaMedica receta, Dispensacion.Estado estado);
    long countByEstado(Dispensacion.Estado estado);
}
