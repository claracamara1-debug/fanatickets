package projeto.fanatickets.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import projeto.fanatickets.model.Ingresso;
import java.util.List;

@Repository
public interface IngressoRepository extends JpaRepository<Ingresso, Long> {
    List<Ingresso> findByShowId(Long showId);
}