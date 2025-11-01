package repository;

import org.springframework.stereotype.Repository;

@Repository
public interface HistorialRepository extends JpaRepository<Historial, Long> {

    List<Historial> findByOrdenIdOrderByTimestampDesc(Long ordenId);

    List<Historial> findByOrdenIdOrderByTimestampAsc(Long ordenId);
}
