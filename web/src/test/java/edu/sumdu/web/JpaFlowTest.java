package edu.sumdu.web;

import edu.sumdu.core.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@org.springframework.test.context.ActiveProfiles("test")
@SpringBootTest(classes = edu.sumdu.BookApp.class)
@Transactional
@org.springframework.security.test.context.support.WithMockUser(roles = "ADMIN")
class JpaFlowTest {
    @Autowired CatalogService service;

    @Test void migrationAndComments() {
        assertEquals(2, service.getCommentsByUser(1).size());
        Comment c = service.add(2, "olena", "Відгук");
        assertTrue(service.getCommentsByUser(1).stream().anyMatch(row -> row.id() == c.id()));
        assertEquals("Кассандра", c.bookTitle());
        service.editComment(2, c.id(), "Оновлено");
        assertTrue(service.comments(2).stream().anyMatch(row -> row.text().equals("Оновлено")));
        service.delete(2, c.id());
        assertFalse(service.getCommentsByUser(1).stream().anyMatch(row -> row.id() == c.id()));
    }

    @Test void bookCrud() {
        Book b = service.save(new Book(0, "Книга", "Автор", 2000));
        service.save(new Book(b.id(), "Нова назва", "Автор", 2000));
        assertEquals("Нова назва", service.book(b.id()).title());
        service.remove(b.id());
        assertThrows(java.util.NoSuchElementException.class, () -> service.book(b.id()));
    }
}
