package sumdu.edu.ua.core.service;

import edu.sumdu.core.CommentRepositoryPort;
import java.time.*;
import org.springframework.transaction.annotation.Transactional;

public class CommentService {
    private final CommentRepositoryPort repo;
    private final Clock clock;

    public CommentService(CommentRepositoryPort repo, Clock clock) {
        this.repo = repo;
        this.clock = clock;
    }

    public String validateText(String text) {
        if (text == null || text.isBlank() || text.strip().length() > 2000)
            throw new InvalidCommentTextException("Відгук має містити від 1 до 2000 символів");
        return text.strip();
    }

    private void checkAge(Instant time) {
        Instant now = clock.instant();
        if (time.isAfter(now))
            throw new InvalidCommentDeleteException("Дата створення в майбутньому");
        if (time.isBefore(now.minus(Duration.ofHours(24))))
            throw new CommentTooOldException("Коментар створено більше ніж 24 години тому і не може бути видалений");
    }

    @Transactional
    public void delete(long bookId, long commentId, Instant createdAt) {
        if (bookId <= 0 || commentId <= 0 || createdAt == null)
            throw new InvalidCommentDeleteException("Некоректний ідентифікатор або дата створення");
        checkAge(createdAt);
        // Час із форми не може замінити дату з бази.
        var stored = repo.findComment(commentId).filter(c -> c.bookId() == bookId)
                .orElseThrow(() -> new BookNotFoundException("Книгу або коментар не знайдено"));
        checkAge(stored.createdAt());
        if (!repo.delete(bookId, commentId))
            throw new BookNotFoundException("Коментар не знайдено");
    }
}
