package ru.otus.hw.repositories;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.otus.hw.models.Book;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    @EntityGraph(Book.BOOK_AUTHOR_GENRES_GRAPH)
    Optional<Book> findById(long id);

    @Override
    @EntityGraph(Book.BOOK_AUTHOR_GRAPH)
    List<Book> findAll();

    @EntityGraph(Book.BOOK_GENRES_GRAPH)
    @Query("select distinct b from Book b where b.id in ?1")
    List<Book> findAllWithGenresByIds(Collection<Long> ids);
}
