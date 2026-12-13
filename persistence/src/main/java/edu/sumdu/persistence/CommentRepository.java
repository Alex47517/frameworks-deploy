package edu.sumdu.persistence;

import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface CommentRepository extends JpaRepository<CommentEntity, Long> {
    @EntityGraph(attributePaths = {"book","user"})
    List<CommentEntity> findByUserId(Long userId);
    @EntityGraph(attributePaths = {"book","user"})
    List<CommentEntity> findByBookIdOrderByCreatedAtDesc(Long bookId);
    @Override
    @EntityGraph(attributePaths = {"book","user"})
    java.util.Optional<CommentEntity> findById(Long id);
}
