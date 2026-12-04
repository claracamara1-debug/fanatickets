package projeto.fanatickets.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import projeto.fanatickets.model.Show;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {
}