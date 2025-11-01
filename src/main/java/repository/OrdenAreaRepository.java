package repository;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrdenAreaRepository extends JpaRepository<OrdenArea, Long> {

    List<OrdenArea> findByOrdenId(Long ordenId);

    Optional<OrdenArea> findByOrdenIdAndAreaId(Long ordenId, Long areaId);

    @Query("SELECT oa FROM OrdenArea oa WHERE oa.estadoParcial IN :estados")
    List<OrdenArea> findByEstadoParcialIn(@Param("estados") List<EstadoParcial> estados);

    // Para el temporizador: obtener asignaciones activas
    @Query("SELECT oa FROM OrdenArea oa WHERE oa.estadoParcial IN ('EN_PROGRESO', 'PENDIENTE')")
    List<OrdenArea> findAsignacionesActivas();
}