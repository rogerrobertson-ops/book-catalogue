package io.github.rogerrobertson.books;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** End-to-end tests: arguments in, terminal text and exit code out. */
class AppTest {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();

    private int run(String... args) {
        return new App().run(args,
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
    }

    private String stdout() {
        return out.toString(StandardCharsets.UTF_8);
    }

    private String stderr() {
        return err.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("prints author statistics and all books by default")
    void defaultRun() {
        assertEquals(App.EXIT_OK, run());

        String output = stdout();
        assertTrue(output.contains("Author statistics (9 books, 6 authors)"), output);
        assertTrue(output.matches("(?s).*J\\.K\\. Rowling\\s+3.*"), output);
        assertTrue(output.matches("(?s).*J\\. R\\. R\\. Tolkien\\s+2.*"), output);
        assertTrue(output.contains("Books (9 matching)"), output);
        assertEquals("", stderr());
    }

    @Test
    @DisplayName("filters and sorts from the command line")
    void filteredAndSorted() {
        assertEquals(App.EXIT_OK, run("--author", "rowling", "--sort", "title"));

        String output = stdout();
        assertTrue(output.contains("Books (3 matching; author contains \"rowling\", sorted by title A-Z)"), output);
        int chamber = output.indexOf("Chamber of Secrets");
        int goblet = output.indexOf("Goblet of Fire");
        int prisoner = output.indexOf("Prisoner of Azkaban");
        assertTrue(chamber > 0 && chamber < goblet && goblet < prisoner, output);
        assertFalse(output.substring(output.indexOf("Books (")).contains("The Hobbit"), output);
    }

    @Test
    @DisplayName("tells the user when nothing matches")
    void noMatches() {
        assertEquals(App.EXIT_OK, run("--from", "1700", "--to", "1800"));
        assertTrue(stdout().contains("No books match the given criteria."));
    }

    @Test
    @DisplayName("prints usage for --help")
    void help() {
        assertEquals(App.EXIT_OK, run("--help"));
        assertTrue(stdout().startsWith("Usage:"));
    }

    @Test
    @DisplayName("invalid arguments exit with code 2 and show usage on stderr")
    void usageError() {
        assertEquals(App.EXIT_USAGE_ERROR, run("--from", "2000", "--to", "1990"));
        assertTrue(stderr().contains("must not be after"), stderr());
        assertTrue(stderr().contains("Usage:"));
        assertEquals("", stdout());
    }

    @Test
    @DisplayName("a missing data file exits with code 1")
    void dataError() {
        assertEquals(App.EXIT_DATA_ERROR, run("--file", "missing.json"));
        assertTrue(stderr().contains("missing.json"), stderr());
    }
}
