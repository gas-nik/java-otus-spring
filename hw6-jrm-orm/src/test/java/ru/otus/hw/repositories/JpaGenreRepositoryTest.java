package ru.otus.hw.repositories;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import ru.otus.hw.models.Genre;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Репозиторий на основе Jpa для работы с жанрами")
@DataJpaTest
@Import(JpaGenreRepository.class)
class JpaGenreRepositoryTest {

    @Autowired
    private JpaGenreRepository repositoryJpa;

    @Autowired
    private TestEntityManager entityManager;

    @DisplayName("Должен загружать список всех жанров")
    @Test
    void shouldReturnCorrectGenresList() {
        var expectedGenres = List.of(
                entityManager.find(Genre.class, 1L),
                entityManager.find(Genre.class, 2L),
                entityManager.find(Genre.class, 3L),
                entityManager.find(Genre.class, 4L),
                entityManager.find(Genre.class, 5L),
                entityManager.find(Genre.class, 6L));

        var actualGenres = repositoryJpa.findAll();

        assertThat(actualGenres).containsExactlyElementsOf(expectedGenres);
    }

    @DisplayName("Должен загружать жанры по набору id")
    @Test
    void shouldReturnCorrectGenresByIds() {
        var expectedGenres = List.of(
                entityManager.find(Genre.class, 1L),
                entityManager.find(Genre.class, 3L),
                entityManager.find(Genre.class, 5L));

        var actualGenres = repositoryJpa.findAllByIds(Set.of(1L, 3L, 5L));

        assertThat(actualGenres).containsExactlyElementsOf(expectedGenres);
    }

    @DisplayName("Должен возвращать пустой список, если ни один жанр не найден")
    @Test
    void shouldReturnEmptyListWhenNoGenresFoundByIds() {
        var actualGenres = repositoryJpa.findAllByIds(Set.of(100L, 200L));

        assertThat(actualGenres).isEmpty();
    }
}
