package pe.hnal.farmacia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.hnal.farmacia.model.ComprobantePago;
import pe.hnal.farmacia.model.Dispensacion;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ComprobantePagoRepository extends JpaRepository<ComprobantePago, Long> {

    boolean existsByNumeroComprobante(String numero);

    List<ComprobantePago> findByDispensacionOrderByFechaEmisionDesc(Dispensacion dispensacion);

    Optional<ComprobantePago> findFirstByDispensacionAndEstado(Dispensacion dispensacion, ComprobantePago.Estado estado);

    @Query("select c from ComprobantePago c where "
            + "(:q is null or lower(c.numeroComprobante) like lower(concat('%', :q, '%')) "
            + " or c.dispensacion.receta.paciente.dni like concat('%', :q, '%') "
            + " or lower(c.dispensacion.receta.codigoReceta) like lower(concat('%', :q, '%'))) "
            + "and (:estado is null or c.estado = :estado) "
            + "and (:metodo is null or c.metodoPago = :metodo) "
            + "and (:dni is null or c.dispensacion.receta.paciente.dni = :dni) "
            + "and (cast(:desde as timestamp) is null or c.fechaEmision >= :desde) "
            + "and (cast(:hasta as timestamp) is null or c.fechaEmision < :hasta) "
            + "order by c.fechaEmision desc")
    List<ComprobantePago> buscar(@Param("q") String q, @Param("estado") ComprobantePago.Estado estado,
                                 @Param("metodo") ComprobantePago.MetodoPago metodo, @Param("dni") String dni,
                                 @Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
