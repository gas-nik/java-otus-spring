package ru.otus.hw.commands;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.otus.hw.domain.Student;
import ru.otus.hw.domain.TestResult;
import ru.otus.hw.service.ResultService;
import ru.otus.hw.service.StudentService;
import ru.otus.hw.service.TestService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class TestRunnerCommandsTest {

    @Autowired
    private TestRunnerCommands commands;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private TestService testService;

    @MockitoBean
    private ResultService resultService;

    @Test
    void runShouldRunFullTestFlow() {
        var student = new Student("Ivan", "Ivanov");
        var testResult = new TestResult(student);
        when(studentService.determineCurrentStudent()).thenReturn(student);
        when(testService.executeTestFor(student)).thenReturn(testResult);

        commands.run();

        verify(studentService).determineCurrentStudent();
        verify(testService).executeTestFor(student);
        verify(resultService).showResult(testResult);
    }
}
