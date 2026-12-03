package pe.hnal.farmacia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.hnal.farmacia.model.ComprobanteDispensacion;
import pe.hnal.farmacia.model.Dispensacion;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ComprobanteDispensacionRepository extends JpaRepository<ComprobanteDispensacion, Long> {

    boolean existsByNumeroComprobante(String numero);

    Optional<ComprobanteDispensacion> findByDispensacion(Dispensacion dispensacion);

    @Query("select c from ComprobanteDispensacion c where "
            + "(:q is null or lower(c.numeroComprobante) like lower(concat('%', :q, '%')) "
            + " or lower(c.dispensacion.receta.codigoReceta) like lower(concat('%', :q, '%')) "
            + " or c.dispensacion.receta.paciente.dni like concat('%', :q, '%')) "
            + "and (:estado is null or c.estado = :estado) "
            + "and (:dni is null or c.dispensacion.receta.paciente.dni = :dni) "
            + "and (cast(:desde as timestamp) is null or c.fechaEmision >= :desde) "
            + "and (cast(:hasta as timestamp) is null or c.fechaEmision < :hasta) "
            + "order by c.fechaEmision desc")
    List<ComprobanteDispensacion> buscar(@Param("q") String q, @Param("estado") ComprobanteDispensacion.Estado estado,
                                         @Param("dni") String dni, @Param("desde") LocalDateTime desde,
                                         @Param("hasta") LocalDateTime hasta);
}
