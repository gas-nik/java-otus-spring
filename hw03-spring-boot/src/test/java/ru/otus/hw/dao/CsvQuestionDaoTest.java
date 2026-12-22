package ru.otus.hw.dao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.otus.hw.config.AppProperties;
import ru.otus.hw.domain.Answer;
import ru.otus.hw.domain.Question;
import ru.otus.hw.exceptions.QuestionReadException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@SpringBootTest
class CsvQuestionDaoTest {

    private static final String QUESTION_FILE = "questions.csv";

    @Autowired
    private QuestionDao questionDao;

    @MockitoBean
    private AppProperties appProperties;

    @Test
    void findAllShouldReadQuestionsFromCsvResource() {
        when(appProperties.getTestFileName()).thenReturn(QUESTION_FILE);

        List<Question> questions = questionDao.findAll();

        assertThat(questions).isNotEmpty();
        assertThat(questions).allSatisfy(question -> {
            assertThat(question.text()).isNotBlank();
            assertThat(question.answers()).isNotEmpty();
            assertThat(question.answers()).extracting(Answer::isCorrect).contains(true);
        });
    }

    @Test
    void findAllShouldThrowQuestionReadExceptionWhenResourceNotFound() {
        when(appProperties.getTestFileName()).thenReturn("missing.csv");

        assertThatThrownBy(() -> questionDao.findAll())
                .isInstanceOf(QuestionReadException.class)
                .hasMessageContaining("missing.csv");
    }

    @Test
    void findAllShouldUseFileNameFromProvider() {
        when(appProperties.getTestFileName()).thenReturn("questions_ru.csv");

        List<Question> questions = questionDao.findAll();

        assertThat(questions).isNotEmpty();
        assertThat(questions).allSatisfy(question -> assertThat(question.answers()).isNotEmpty());
    }
}
