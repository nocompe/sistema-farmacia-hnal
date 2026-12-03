package pe.hnal.farmacia.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.hnal.farmacia.model.RegistroProducto;

import java.util.List;

public interface RegistroProductoRepository extends JpaRepository<RegistroProducto, Long> {

    List<RegistroProducto> findAllByOrderByNombreAsc();

    @Query("select p from RegistroProducto p where (:q is null or lower(p.nombre) like lower(concat('%', :q, '%')) "
            + "or lower(p.codigo) like lower(concat('%', :q, '%'))) order by p.nombre")
    List<RegistroProducto> buscar(@Param("q") String q);

    @Query("select count(p) from RegistroProducto p where p.stockActual <= p.stockMinimo")
    long contarStockBajo();
}
