package io.github.rogerrobertson.books.repository;

import io.github.rogerrobertson.books.model.Book;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonBookRepositoryTest {

    @Test
    @DisplayName("loads the bundled sample data")
    void loadsBundledData() {
        List<Book> books = JsonBookRepository.fromClasspath(JsonBookRepository.DEFAULT_RESOURCE).findAll();

        assertEquals(9, books.size());
        Book first = books.get(0);
        assertEquals("Jurassic Park", first.title());
        assertEquals("Michael Crichton", first.author());
        assertEquals(LocalDate.of(1990, 4, 1), first.published());
        assertEquals(1990, first.publishedYear());
    }

    @Test
    @DisplayName("loads a JSON file from disk, accepting plain dates and ignoring unknown fields")
    void loadsFile() throws IOException {
        Path file = writeTemp("""
                [ { "title": "Pippi Longstocking", "author": "Astrid Lindgren",
                    "published": "1945-11-26", "isbn": "ignored" } ]
                """);

        List<Book> books = JsonBookRepository.fromFile(file).findAll();

        assertEquals(1, books.size());
        assertEquals(1945, books.get(0).publishedYear());
    }

    @Test
    @DisplayName("an empty array loads as no books")
    void emptyArray() throws IOException {
        assertTrue(JsonBookRepository.fromFile(writeTemp("[]")).findAll().isEmpty());
    }

    @Test
    @DisplayName("a missing file gives a clear error")
    void missingFile() {
        BookLoadException e = assertThrows(BookLoadException.class,
                () -> JsonBookRepository.fromFile(Path.of("does-not-exist.json")).findAll());
        assertTrue(e.getMessage().contains("does-not-exist.json"));
    }

    @Test
    @DisplayName("malformed JSON gives a clear error")
    void malformedJson() throws IOException {
        Path file = writeTemp("[ { \"title\": ");
        BookLoadException e = assertThrows(BookLoadException.class, () -> JsonBookRepository.fromFile(file).findAll());
        assertTrue(e.getMessage().startsWith("Invalid JSON"));
    }

    @Test
    @DisplayName("a book without an author is reported with its position")
    void missingAuthor() throws IOException {
        Path file = writeTemp("""
                [ { "title": "A", "author": "B", "published": "2000-01-01" },
                  { "title": "No author", "published": "2001-01-01" } ]
                """);
        BookLoadException e = assertThrows(BookLoadException.class, () -> JsonBookRepository.fromFile(file).findAll());
        assertTrue(e.getMessage().contains("index 1"), e.getMessage());
        assertTrue(e.getMessage().contains("author"), e.getMessage());
    }

    @Test
    @DisplayName("an invalid date is reported")
    void invalidDate() throws IOException {
        Path file = writeTemp("[ { \"title\": \"A\", \"author\": \"B\", \"published\": \"last year\" } ]");
        assertThrows(BookLoadException.class, () -> JsonBookRepository.fromFile(file).findAll());
    }

    @Test
    @DisplayName("timestamps are read as UTC dates")
    void parsesTimestampAsUtc() {
        assertEquals(LocalDate.of(1990, 4, 1), JsonBookRepository.parseDate("1990-04-01T00:00:00.000Z"));
        assertEquals(LocalDate.of(1990, 3, 31), JsonBookRepository.parseDate("1990-03-31T23:59:59Z"));
    }

    private static Path writeTemp(String content) throws IOException {
        Path file = Files.createTempFile("books", ".json");
        file.toFile().deleteOnExit();
        return Files.writeString(file, content);
    }
}
