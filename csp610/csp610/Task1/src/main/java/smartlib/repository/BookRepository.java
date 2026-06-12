package smartlib.repository;

import smartlib.domain.Book;
import java.util.List;
import java.util.Optional;

public interface BookRepository {
    void save(Book book);
    Optional<Book> findById(String isbn);
    List<Book> findAll();
    void update(Book book);
}