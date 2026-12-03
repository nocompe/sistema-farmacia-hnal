package pe.hnal.farmacia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.hnal.farmacia.model.RecetaMedica;

import java.util.List;
import java.util.Optional;

public interface RecetaMedicaRepository extends JpaRepository<RecetaMedica, Long> {

    Optional<RecetaMedica> findByCodigoRecetaIgnoreCase(String codigo);

    boolean existsByCodigoRecetaIgnoreCase(String codigo);

    @Query("select r from RecetaMedica r where (:q is null or lower(r.codigoReceta) like lower(concat('%', :q, '%')) "
            + "or r.paciente.dni like concat('%', :q, '%') "
            + "or lower(concat(r.paciente.nombres, ' ', r.paciente.apellidos)) like lower(concat('%', :q, '%'))) "
            + "and (:estado is null or r.estado = :estado) order by r.fechaEmision desc, r.id desc")
    List<RecetaMedica> buscar(@Param("q") String q, @Param("estado") RecetaMedica.Estado estado);

    long countByEstado(RecetaMedica.Estado estado);

    List<RecetaMedica> findByEstadoInOrderByFechaEmisionAsc(List<RecetaMedica.Estado> estados);
}
