package ru.otus.hw.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;
import ru.otus.hw.repositories.CommentRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Интеграционный тест сервиса книг")
@DataJpaTest
@Import(BookServiceImpl.class)
@Transactional(propagation = Propagation.NEVER)
@TestMethodOrder(MethodOrderer.MethodName.class)
class BookServiceTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private CommentRepository commentRepository;

    private static Book expectedBook(long id, String title, Author author, Genre... genres) {
        return new Book(id, title, author, List.of(genres));
    }

    @DisplayName("Должен вернуть книгу со всеми связями вне транзакции теста")
    @Test
    void A001_findByIdShouldReturnBookWithAllRelations() {
        var expected = expectedBook(1L, "BookTitle_1", new Author(1L, "Author_1"),
                new Genre(1L, "Genre_1"), new Genre(2L, "Genre_2"));
        var actual = bookService.findById(1L).orElseThrow();
        assertThat(actual).usingRecursiveComparison()
                .ignoringAllOverriddenEquals()
                .isEqualTo(expected);
    }

    @DisplayName("Должен вернуть все книги со всеми связями вне транзакции")
    @Test
    void A002_findAllShouldReturnBooksWithAllRelations() {
        var expected = List.of(
                expectedBook(1L, "BookTitle_1", new Author(1L, "Author_1"),
                        new Genre(1L, "Genre_1"), new Genre(2L, "Genre_2")),
                expectedBook(2L, "BookTitle_2", new Author(2L, "Author_2"),
                        new Genre(3L, "Genre_3"), new Genre(4L, "Genre_4")),
                expectedBook(3L, "BookTitle_3", new Author(3L, "Author_3"),
                        new Genre(5L, "Genre_5"), new Genre(6L, "Genre_6")));
        var actual = bookService.findAll();
        assertThat(actual).usingRecursiveComparison()
                .ignoringAllOverriddenEquals()
                .isEqualTo(expected);
    }

    @DisplayName("Должен удалить книгу с её комментариями")
    @Test
    void A999_deleteByIdShouldAlsoRemoveComments() {
        assertThat(commentRepository.findAllByBookId(1L)).hasSize(2);

        bookService.deleteById(1L);

        assertThat(bookService.findById(1L)).isEmpty();
        assertThat(commentRepository.findAllByBookId(1L)).isEmpty();
        assertThat(commentRepository.count()).isEqualTo(2L);
    }
}
