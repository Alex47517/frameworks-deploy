package sumdu.edu.ua.core.service;

import edu.sumdu.core.*;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommentServiceTest {
    private final CommentRepositoryPort repo = mock(CommentRepositoryPort.class);
    private final Instant now = Instant.parse("2026-06-10T10:00:00Z");
    private final CommentService service = new CommentService(repo, Clock.fixed(now, ZoneOffset.UTC));

    @Test void invalidIds() {
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(0, 2, now));
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(1, -2, now));
        verifyNoInteractions(repo);
    }

    @Test void missingDate() {
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(1, 2, null));
        verifyNoInteractions(repo);
    }

    @Test void old() {
        assertThrows(CommentTooOldException.class, () -> service.delete(1, 2, now.minusSeconds(86401)));
        verifyNoInteractions(repo);
    }

    private void stored(Instant time) {
        when(repo.findComment(2)).thenReturn(Optional.of(new Comment(2, 1, "olena", "OK", time, 1, "Test")));
    }

    @Test void validBoundary() {
        Instant boundary = now.minusSeconds(86400);
        stored(boundary);
        when(repo.delete(1, 2)).thenReturn(true);
        service.delete(1, 2, boundary);
        verify(repo).delete(1, 2);
    }

    @Test void cannotOverrideStoredDate() {
        stored(now.minusSeconds(86401));
        assertThrows(CommentTooOldException.class, () -> service.delete(1, 2, now));
        verify(repo, never()).delete(anyLong(), anyLong());
    }

    @Test void invalidText() {
        assertThrows(InvalidCommentTextException.class, () -> service.validateText("  "));
        assertThrows(InvalidCommentTextException.class, () -> service.validateText("x".repeat(2001)));
        assertEquals("OK", service.validateText(" OK "));
    }
}
