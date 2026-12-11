package com.guidonunes.trending;

import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MainTest {
    private final StringWriter output = new StringWriter();
    private final CommandLine commandLine = Main.createCommandLine()
            .setOut(new PrintWriter(output, true));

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

}
