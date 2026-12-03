package pe.hnal.farmacia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.hnal.farmacia.model.InformeCompra;

import java.time.LocalDate;
import java.util.List;

public interface InformeCompraRepository extends JpaRepository<InformeCompra, Long> {

    boolean existsByNumeroInformeIgnoreCase(String numero);

    boolean existsByDocumento(pe.hnal.farmacia.model.DocumentoCostoPresupuesto documento);

    @Query("select i from InformeCompra i where "
            + "(:q is null or lower(i.numeroInforme) like lower(concat('%', :q, '%')) "
            + " or lower(i.proveedor) like lower(concat('%', :q, '%'))) "
            + "and (:estado is null or i.estado = :estado) "
            + "and (cast(:desde as date) is null or i.fechaCompra >= :desde) "
            + "and (cast(:hasta as date) is null or i.fechaCompra <= :hasta) "
            + "order by i.fechaCompra desc, i.id desc")
    List<InformeCompra> buscar(@Param("q") String q, @Param("estado") InformeCompra.Estado estado,
                               @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    long countByEstado(InformeCompra.Estado estado);
}
