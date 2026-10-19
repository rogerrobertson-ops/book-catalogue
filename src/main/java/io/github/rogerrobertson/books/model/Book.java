package io.github.rogerrobertson.books.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * A single book in the catalogue.
 *
 * @param title     the book title (never blank)
 * @param author    the author's name (never blank)
 * @param published the publication date (never null)
 */
public record Book(String title, String author, LocalDate published) {

    public Book {
        title = requireText(title, "title");
        author = requireText(author, "author");
        Objects.requireNonNull(published, "published must not be null");
    }

    /** The publication year, used for year-interval filtering. */
    public int publishedYear() {
        return published.getYear();
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
