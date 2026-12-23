package ru.otus.hw.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayName("Интеграционный тест сервиса книг")
@SpringBootTest
class BookServiceTest {

    @Autowired
    private BookService bookService;

    @DisplayName("Должен возвращать книгу с доступными связями вне транзакции сервиса")
    @Test
    void findByIdShouldReturnBookWithAccessibleRelations() {
        Book book = bookService.findById(1L).orElseThrow();

        assertThat(book.getTitle()).isEqualTo("BookTitle_1");
        assertThat(book.getAuthor().getFullName()).isEqualTo("Author_1");
        assertThat(book.getGenres()).extracting(Genre::getId)
                .containsExactly(1L, 2L);

        assertThatCode(() -> {
            book.getAuthor().getFullName();
            book.getGenres().size();
        }).doesNotThrowAnyException();
    }

    @DisplayName("Должен возвращать список книг с доступными связями вне транзакции сервиса")
    @Test
    void findAllShouldReturnBooksWithAccessibleRelations() {
        List<Book> books = bookService.findAll();

        assertThat(books).hasSize(3);
        assertThatCode(() -> books.forEach(book -> {
            book.getAuthor().getFullName();
            book.getGenres().size();
        })).doesNotThrowAnyException();
    }
}
