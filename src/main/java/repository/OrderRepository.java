package repository;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrdenRepository extends JpaRepository<Orden, Long> {

    List<Orden> findByEstadoGlobal(EstadoGlobal estadoGlobal);

    List<Orden> findAllByOrderByCreadaEnDesc();

    @Query("SELECT o FROM Orden o LEFT JOIN FETCH o.asignaciones WHERE o.id = :id")
    Optional<Orden> findByIdWithAsignaciones(@Param("id") Long id);
}
