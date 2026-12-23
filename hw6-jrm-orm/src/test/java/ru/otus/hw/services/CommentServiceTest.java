package ru.otus.hw.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.hw.models.Comment;
import ru.otus.hw.repositories.CommentRepository;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Интеграционный тест сервиса комментариев")
@DataJpaTest
@Import(CommentService.class)
@Transactional(propagation = Propagation.NEVER)
class CommentServiceTest {

    @Autowired
    private CommentService commentService;

    @Autowired
    private CommentRepository commentRepository;

    @DisplayName("Должен вернуть комментарий с книгой вне транзакции")
    @Test
    void findByIdShouldReturnCommentWithBook() {
        var expected = commentRepository.findById(2L).orElseThrow();
        var actual = commentService.findById(2L).orElseThrow();
        assertThat(actual).usingRecursiveComparison()
                .ignoringAllOverriddenEquals()
                .isEqualTo(expected);
    }

    @Test
    void findAllByBookIdShouldReturnTwo() {
        assertThat(commentService.findAllByBookId(1L)).hasSize(2);
    }
}
