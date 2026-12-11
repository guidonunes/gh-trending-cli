package com.guidonunes.trending;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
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
            .setOut(new PrintWriter(errors, true));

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


    private void assertUsageError(int exitCode, String option) {
        assertEquals(2, exitCode);
        assertEquals("", errors.toString());

        String errorText = errors.toString();
        String firstLine = errorText.lines().findFirst().orElse("");
        assertTrue(firstLine.contains(option), errorText);
        assertTrue(errorText.contains("trending-repos --duration month --limit 20"), errorText);
    }
}
