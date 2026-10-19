package io.github.rogerrobertson.books.cli;

import io.github.rogerrobertson.books.service.SortOrder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CliParserTest {

    private final CliParser parser = new CliParser();

    @Test
    @DisplayName("no arguments means no filters, source order, bundled data")
    void defaults() {
        CliOptions options = parser.parse(new String[0]);

        assertTrue(options.file().isEmpty());
        assertTrue(options.query().author().isEmpty());
        assertTrue(options.query().fromYear().isEmpty());
        assertTrue(options.query().toYear().isEmpty());
        assertEquals(SortOrder.NONE, options.query().sort());
        assertFalse(options.help());
    }

    @Test
    @DisplayName("parses every option with separate values")
    void allOptions() {
        CliOptions options = parser.parse(new String[] {
                "--file", "books.json", "--author", "J.K. Rowling", "--from", "1990", "--to", "2000", "--sort", "title"});

        assertEquals(Optional.of(Path.of("books.json")), options.file());
        assertEquals(Optional.of("J.K. Rowling"), options.query().author());
        assertEquals(Optional.of(1990), options.query().fromYear());
        assertEquals(Optional.of(2000), options.query().toYear());
        assertEquals(SortOrder.TITLE_ASC, options.query().sort());
    }

    @Test
    @DisplayName("parses --option=value form")
    void inlineValues() {
        CliOptions options = parser.parse(new String[] {"--author=Tolkien", "--from=1930", "--sort=title-desc"});

        assertEquals(Optional.of("Tolkien"), options.query().author());
        assertEquals(Optional.of(1930), options.query().fromYear());
        assertEquals(SortOrder.TITLE_DESC, options.query().sort());
    }

    @Test
    @DisplayName("recognises help")
    void help() {
        assertTrue(parser.parse(new String[] {"--help"}).help());
        assertTrue(parser.parse(new String[] {"-h"}).help());
    }

    @Test
    @DisplayName("rejects unknown options")
    void unknownOption() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> parser.parse(new String[] {"--colour", "red"}));
        assertTrue(e.getMessage().contains("--colour"));
    }

    @Test
    @DisplayName("rejects an option without its value")
    void missingValue() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(new String[] {"--author"}));
        assertThrows(IllegalArgumentException.class, () -> parser.parse(new String[] {"--author", "--sort", "title"}));
        assertThrows(IllegalArgumentException.class, () -> parser.parse(new String[] {"--author="}));
    }

    @Test
    @DisplayName("rejects a year that is not a number")
    void invalidYear() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> parser.parse(new String[] {"--from", "nineteen-ninety"}));
        assertTrue(e.getMessage().contains("expects a year"));
    }

    @Test
    @DisplayName("rejects a start year after the end year")
    void reversedInterval() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(new String[] {"--from", "2000", "--to", "1990"}));
    }

    @Test
    @DisplayName("rejects an unknown sort order")
    void invalidSort() {
        assertThrows(IllegalArgumentException.class, () -> parser.parse(new String[] {"--sort", "year"}));
    }
}
