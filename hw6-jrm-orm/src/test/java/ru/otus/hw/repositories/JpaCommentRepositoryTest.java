package ru.otus.hw.repositories;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Comment;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Репозиторий на основе Jpa для работы с комментариями")
@DataJpaTest
@Import(JpaCommentRepository.class)
class JpaCommentRepositoryTest {

    @Autowired
    private JpaCommentRepository repositoryJpa;

    @Autowired
    private TestEntityManager entityManager;

    @DisplayName("Должен загружать комментарий по id с доступной книгой")
    @Test
    void shouldReturnCorrectCommentById() {
        var actualComment = repositoryJpa.findById(2L).orElse(null);

        assertThat(actualComment).isNotNull();
        assertThat(actualComment.getId()).isEqualTo(2L);
        assertThat(actualComment.getText()).isEqualTo("Comment_2");
        assertThat(actualComment.getBook().getId()).isEqualTo(1L);
    }

    @DisplayName("Должен загружать список комментариев по id книги")
    @Test
    void shouldReturnCorrectCommentsByBookId() {
        var actualComments = repositoryJpa.findAllByBookId(1L);

        assertThat(actualComments).hasSize(2)
                .extracting(Comment::getText)
                .containsExactly("Comment_1", "Comment_2");
        assertThat(actualComments)
                .allSatisfy(comment -> assertThat(comment.getBook().getId()).isEqualTo(1L));
    }

    @DisplayName("Должен сохранять новый комментарий")
    @Test
    void shouldSaveNewComment() {
        var book = entityManager.find(Book.class, 1L);
        var expectedComment = new Comment(0, "Comment_5", book);

        var returnedComment = repositoryJpa.save(expectedComment);

        assertThat(returnedComment).isNotNull()
                .matches(comment -> comment.getId() > 0);
        var storedComment = entityManager.find(Comment.class, returnedComment.getId());
        assertThat(storedComment).isNotNull();
        assertThat(storedComment.getText()).isEqualTo("Comment_5");
        assertThat(storedComment.getBook().getId()).isEqualTo(1L);
    }

    @DisplayName("Должен сохранять измененный комментарий")
    @Test
    void shouldSaveUpdatedComment() {
        var storedBefore = entityManager.find(Comment.class, 1L);
        var expectedComment = new Comment(1L, "Comment_5", storedBefore.getBook());

        var returnedComment = repositoryJpa.save(expectedComment);

        assertThat(returnedComment).isNotNull()
                .matches(comment -> comment.getId() > 0);
        var storedAfter = entityManager.find(Comment.class, 1L);
        assertThat(storedAfter).isNotNull();
        assertThat(storedAfter.getText()).isEqualTo("Comment_5");
    }

    @DisplayName("Должен удалять комментарий по id")
    @Test
    void shouldDeleteComment() {
        assertThat(entityManager.find(Comment.class, 3L)).isNotNull();
        repositoryJpa.deleteById(3L);
        assertThat(entityManager.find(Comment.class, 3L)).isNull();
    }
}
