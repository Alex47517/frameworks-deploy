package edu.sumdu.core;

import java.util.Optional;

public interface CatalogRepositoryPort {
    Page<Book> search(String query, PageRequest request);
    Optional<Book> findBook(long id);
    Book save(Book book);
    boolean remove(long id);
}
