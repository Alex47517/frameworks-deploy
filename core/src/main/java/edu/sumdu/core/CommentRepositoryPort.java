package edu.sumdu.core;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CommentRepositoryPort {
    List<Comment> findByUserId(long id);
    List<Comment> comments(long bookId);
    Optional<Comment> findComment(long id);
    Comment add(long bookId, String author, String text, Instant time);
    void updateText(long id, String text);
    boolean delete(long bookId, long id);
}
