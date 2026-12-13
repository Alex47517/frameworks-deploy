package edu.sumdu.web;

import edu.sumdu.BookApp;
import sumdu.edu.ua.core.service.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@org.springframework.test.context.ActiveProfiles("test")
@SpringBootTest(classes = BookApp.class, properties = "spring.datasource.url=jdbc:h2:mem:api_test")
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class CommentDeleteExceptionTest {
    @Autowired MockMvc mvc;
    @MockBean CommentService service;

    @Test void oldComment() throws Exception {
        String message = "Коментар створено більше ніж 24 години тому і не може бути видалений";
        doThrow(new CommentTooOldException(message)).when(service).delete(eq(1L), eq(2L), any(Instant.class));
        mvc.perform(post("/comments/delete").with(csrf()).param("bookId", "1")
                .param("commentId", "2").param("createdAt", "2024-01-01T00:00:00Z"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value(message));
    }

    @Test void invalidDate() throws Exception {
        doThrow(new InvalidCommentDeleteException("Немає дати")).when(service).delete(1L, 2L, null);
        mvc.perform(post("/comments/delete").with(csrf()).param("bookId", "1").param("commentId", "2"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("Немає дати"));
    }

    @Test void missingBook() throws Exception {
        doThrow(new BookNotFoundException("Немає книги")).when(service).delete(eq(9L), eq(2L), any());
        mvc.perform(post("/comments/delete").with(csrf()).param("bookId", "9")
                .param("commentId", "2").param("createdAt", "2024-01-01T00:00:00Z"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.error").value("Немає книги"));
    }
}
