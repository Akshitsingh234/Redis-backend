package virality_engine.assignment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import virality_engine.assignment.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

}
