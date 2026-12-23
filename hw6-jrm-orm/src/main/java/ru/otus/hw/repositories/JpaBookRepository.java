package ru.otus.hw.repositories;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class JpaBookRepository implements BookRepository {

    private final EntityManager entityManager;

    @Override
    public Optional<Book> findById(long id) {
        var genres = entityManager.createQuery(
                        "select g from Book b join b.genres g where b.id = :id order by g.id", Genre.class)
                .setParameter("id", id)
                .getResultList();
        return entityManager.createQuery(
                        "select b from Book b join fetch b.author where b.id = :id", Book.class)
                .setParameter("id", id)
                .getResultList().stream()
                .findFirst()
                .map(book -> {
                    book.setGenres(genres);
                    return book;
                });
    }

    @Override
    public List<Book> findAll() {
        var books = entityManager.createQuery(
                        "select b from Book b join fetch b.author order by b.id", Book.class)
                .getResultList();
        mergeGenres(books);
        return books;
    }

    @Override
    public Book save(Book book) {
        if (book.getId() == 0) {
            entityManager.persist(book);
            return book;
        }
        return entityManager.merge(book);
    }

    @Override
    public void deleteById(long id) {
        var book = entityManager.find(Book.class, id);
        if (book == null) {
            throw new EntityNotFoundException("Book with id %d not found".formatted(id));
        }
        entityManager.remove(book);
    }

    private void mergeGenres(List<Book> books) {
        Map<Long, List<Genre>> genresByBookId = entityManager.createQuery(
                        "select b.id, g from Book b join b.genres g order by b.id, g.id", Object[].class)
                .getResultList().stream()
                .collect(Collectors.groupingBy(
                        row -> (Long) row[0],
                        Collectors.mapping(row -> (Genre) row[1], Collectors.toCollection(ArrayList::new))));
        books.forEach(book -> book.setGenres(genresByBookId.getOrDefault(book.getId(), new ArrayList<>())));
    }
}
