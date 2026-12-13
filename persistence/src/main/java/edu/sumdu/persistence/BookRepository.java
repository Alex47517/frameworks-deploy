package edu.sumdu.persistence;

import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface BookRepository extends JpaRepository<BookEntity, Long> {
}
