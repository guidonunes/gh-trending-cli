package com.guidonunes.trending;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.shadow.com.univocity.parsers.annotations.Validate;
import picocli.CommandLine;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MainTest {
    private final StringWriter output = new StringWriter();
    private final StringWriter errors = new StringWriter();
    private final CommandLine commandLine = Main.createCommandLine()
            .setOut(new PrintWriter(output, true))
            .setErr(new PrintWriter(errors, true));

    @Test
    void useDefaultOptions() {
        assertEquals(0, commandLine.execute());
        assertEquals("duration=week, limit=10" + System.lineSeparator(), output.toString());
    }

    @Test
    void acceptExplicitOptions() {
        assertEquals(0, commandLine.execute("--duration", "MoNtH", "--limit", "20"));
        assertEquals("duration=month, limit=20" + System.lineSeparator(), output.toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"--unknown", "--duration", "--limit"})
    void rejectsUnknownFlagsAndMissingValues(String option) {
        assertUsageError(commandLine.execute(option), option);
    }

    @ParameterizedTest
    @CsvSource({
            "--duration, yesterday",
            "--limit, 0",
            "--limit, 1001",
            "--limit, one"
    })
    void rejectsInvalidValues(String option, String value) {
        assertUsageError(commandLine.execute(option, value), option);
    }

    @Test
    void printsHelp() {
        assertEquals(0, commandLine.execute("--help"));
        assertTrue(output.toString().contains("Usage: trending-repos"));
        assertTrue(output.toString().contains("trending-repos --duration month --limit 20"));
        assertEquals("", errors.toString());
    }

    @Test
    void printsVersion() {
        assertEquals(0, commandLine.execute("--version"));
        assertEquals("0.1.0-SNAPSHOT" + System.lineSeparator(), output.toString());
        assertEquals("", errors.toString());
    }

    private void assertUsageError(int exitCode, String option) {
        assertEquals(2, exitCode);
        assertEquals("", output.toString());

        String errorText = errors.toString();
        String firstLine = errorText.lines().findFirst().orElse("");
        assertTrue(firstLine.contains(option), errorText);
        assertTrue(errorText.contains("trending-repos --duration month --limit 20"), errorText);
    }
}
