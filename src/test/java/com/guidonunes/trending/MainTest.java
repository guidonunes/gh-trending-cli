package com.guidonunes.trending;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MainTest {
    @Test
    void printsStartupMessage() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try(PrintStream capturedOut = new PrintStream(output, true, UTF_8)) {
            System.setOut(capturedOut);
            Main.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }
        assertEquals("duration=week, limit=10" + System.lineSeparator(), output.toString(UTF_8));

    }
}
