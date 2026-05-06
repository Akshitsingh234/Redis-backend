package virality_engine.assignment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import virality_engine.assignment.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

}