package ru.otus.hw.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.otus.hw.models.Comment;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayName("Интеграционный тест сервиса комментариев")
@SpringBootTest
class CommentServiceTest {

    @Autowired
    private CommentService commentService;

    @DisplayName("Должен возвращать комментарий с доступной книгой вне транзакции сервиса")
    @Test
    void findByIdShouldReturnCommentWithAccessibleBook() {
        Comment comment = commentService.findById(2L).orElseThrow();

        assertThat(comment.getText()).isEqualTo("Comment_2");
        assertThat(comment.getBook().getId()).isEqualTo(1L);
        assertThat(comment.getBook().getTitle()).isEqualTo("BookTitle_1");

        assertThatCode(() -> comment.getBook().getTitle())
                .doesNotThrowAnyException();
    }

    @DisplayName("Должен возвращать список комментариев книги с доступной книгой вне транзакции сервиса")
    @Test
    void findAllByBookIdShouldReturnCommentsWithAccessibleBooks() {
        List<Comment> comments = commentService.findAllByBookId(1L);

        assertThat(comments).hasSize(2)
                .extracting(Comment::getText)
                .containsExactly("Comment_1", "Comment_2");
        assertThatCode(() -> comments.forEach(comment -> comment.getBook().getTitle()))
                .doesNotThrowAnyException();
    }
}
