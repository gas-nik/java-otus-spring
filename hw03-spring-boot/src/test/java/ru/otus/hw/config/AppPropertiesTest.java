package ru.otus.hw.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.otus.hw.exceptions.QuestionReadException;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class AppPropertiesTest {

    @Autowired
    private AppProperties properties;

    @Test
    void getTestFileNameShouldReturnFileForConfiguredLocale() {
        properties.setLocale("ru-RU");
        properties.setFileNameByLocaleTag(Map.of(
                "ru-RU", "questions_ru.csv",
                "en-US", "questions.csv"));

        assertThat(properties.getTestFileName()).isEqualTo("questions_ru.csv");
    }

    @Test
    void getTestFileNameShouldThrowWhenLocaleIsNotConfigured() {
        properties.setLocale("fr-FR");
        properties.setFileNameByLocaleTag(Map.of(
                "ru-RU", "questions_ru.csv",
                "en-US", "questions.csv"));

        assertThatThrownBy(properties::getTestFileName)
                .isInstanceOf(QuestionReadException.class)
                .hasMessageContaining("fr-FR");
    }
}
