package ru.otus.hw.commands;

import lombok.RequiredArgsConstructor;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import ru.otus.hw.service.ResultService;
import ru.otus.hw.service.StudentService;
import ru.otus.hw.service.TestService;

@RequiredArgsConstructor
@ShellComponent
public class TestRunnerCommands {

    private final StudentService studentService;

    private final TestService testService;

    private final ResultService resultService;

    @ShellMethod(value = "Run the student test", key = "run")
    public void run() {
        var student = studentService.determineCurrentStudent();
        var testResult = testService.executeTestFor(student);
        resultService.showResult(testResult);
    }
}
