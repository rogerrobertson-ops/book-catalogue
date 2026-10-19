package io.github.rogerrobertson.books.repository;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.rogerrobertson.books.model.Book;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Reads books from a JSON array such as:
 * <pre>
 * [ { "title": "...", "author": "...", "published": "1990-04-01T00:00:00.000Z" } ]
 * </pre>
 * The {@code published} value may be an ISO-8601 instant or a plain date ({@code 1990-04-01}).
 */
public class JsonBookRepository implements BookRepository {

    /** Bundled sample catalogue, loaded from the classpath when no file is given. */
    public static final String DEFAULT_RESOURCE = "/data.json";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final Supplier<InputStream> source;
    private final String sourceName;

    private JsonBookRepository(Supplier<InputStream> source, String sourceName) {
        this.source = source;
        this.sourceName = sourceName;
    }

    /** Repository backed by a JSON file on disk. */
    public static JsonBookRepository fromFile(Path path) {
        Objects.requireNonNull(path, "path");
        return new JsonBookRepository(() -> {
            try {
                return Files.newInputStream(path);
            } catch (IOException e) {
                throw new BookLoadException("Cannot read file: " + path, e);
            }
        }, path.toString());
    }

    /** Repository backed by a JSON resource on the classpath (e.g. the bundled sample data). */
    public static JsonBookRepository fromClasspath(String resource) {
        Objects.requireNonNull(resource, "resource");
        return new JsonBookRepository(() -> {
            InputStream in = JsonBookRepository.class.getResourceAsStream(resource);
            if (in == null) {
                throw new BookLoadException("Classpath resource not found: " + resource);
            }
            return in;
        }, "classpath:" + resource);
    }

    @Override
    public List<Book> findAll() {
        List<BookJson> rows;
        try (InputStream in = source.get()) {
            rows = MAPPER.readValue(in, new TypeReference<>() { });
        } catch (JacksonException e) {
            throw new BookLoadException("Invalid JSON in " + sourceName + ": " + e.getOriginalMessage(), e);
        } catch (IOException e) {
            throw new BookLoadException("Cannot read " + sourceName, e);
        }
        if (rows == null) {
            throw new BookLoadException("Expected a JSON array of books in " + sourceName);
        }

        List<Book> books = new ArrayList<>(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            books.add(toBook(rows.get(i), i));
        }
        return List.copyOf(books);
    }

    private Book toBook(BookJson row, int index) {
        if (row == null) {
            throw new BookLoadException("Entry " + index + " in " + sourceName + " is null");
        }
        try {
            return new Book(row.title(), row.author(), parseDate(row.published()));
        } catch (IllegalArgumentException | NullPointerException | DateTimeParseException e) {
            throw new BookLoadException("Invalid book at index " + index + " in " + sourceName + ": " + e.getMessage(), e);
        }
    }

    static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("published must not be blank");
        }
        String v = value.trim();
        // Full timestamps ("1990-04-01T00:00:00.000Z") are interpreted in UTC, as written in the source data.
        return v.contains("T")
                ? Instant.parse(v).atZone(ZoneOffset.UTC).toLocalDate()
                : LocalDate.parse(v);
    }

    /** Wire format of one JSON entry, kept separate from the domain model. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record BookJson(String title, String author, String published) { }
}
