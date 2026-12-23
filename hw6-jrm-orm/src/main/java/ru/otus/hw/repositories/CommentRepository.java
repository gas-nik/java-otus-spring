package ru.otus.hw.repositories;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.otus.hw.models.Comment;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByBookId(long bookId);

    @EntityGraph(attributePaths = {"book", "book.author", "book.genres"})
    Optional<Comment> findById(long id);

    @EntityGraph(attributePaths = {"book", "book.author", "book.genres"})
    List<Comment> findAllByBookId(long bookId);
}
