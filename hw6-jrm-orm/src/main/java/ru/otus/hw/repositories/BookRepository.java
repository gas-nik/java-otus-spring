package ru.otus.hw.repositories;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.otus.hw.models.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    @EntityGraph({"author", "genres"})
    Optional<Book> findById(long id);

    @Override
    @EntityGraph({"author", "genres"})
    List<Book> findAll();
}
