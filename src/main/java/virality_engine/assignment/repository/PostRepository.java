package virality_engine.assignment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import virality_engine.assignment.entity.Post;

public interface PostRepository extends JpaRepository<Post, Long> {

}