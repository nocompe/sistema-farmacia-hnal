package pe.hnal.farmacia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.hnal.farmacia.model.DocumentoCostoPresupuesto;

import java.time.LocalDate;
import java.util.List;

public interface DocumentoCostoPresupuestoRepository extends JpaRepository<DocumentoCostoPresupuesto, Long> {

    boolean existsByCodigoIgnoreCase(String codigo);

    @Query("select d from DocumentoCostoPresupuesto d where "
            + "(:q is null or lower(d.codigo) like lower(concat('%', :q, '%')) "
            + " or lower(d.areaSolicitante) like lower(concat('%', :q, '%'))) "
            + "and (:estado is null or d.estado = :estado) "
            + "and (cast(:desde as date) is null or d.fecha >= :desde) "
            + "and (cast(:hasta as date) is null or d.fecha <= :hasta) "
            + "order by d.fecha desc, d.id desc")
    List<DocumentoCostoPresupuesto> buscar(@Param("q") String q, @Param("estado") DocumentoCostoPresupuesto.Estado estado,
                                           @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("select d from DocumentoCostoPresupuesto d where d.estado = :estado "
            + "and not exists (select i from InformeCompra i where i.documento = d) order by d.fecha")
    List<DocumentoCostoPresupuesto> sinInforme(@Param("estado") DocumentoCostoPresupuesto.Estado estado);

    default List<DocumentoCostoPresupuesto> aprobadosSinInforme() {
        return sinInforme(DocumentoCostoPresupuesto.Estado.APROBADO);
    }

    long countByEstado(DocumentoCostoPresupuesto.Estado estado);
}
