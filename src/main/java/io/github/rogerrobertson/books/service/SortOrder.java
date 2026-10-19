package io.github.rogerrobertson.books.service;

import io.github.rogerrobertson.books.model.Book;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;

/** Supported result orderings. */
public enum SortOrder {

    /** Keep the order of the source data. */
    NONE("none", null),
    /** Title A to Z (case-insensitive). */
    TITLE_ASC("title", Comparator.comparing(Book::title, titleCollator())),
    /** Title Z to A (case-insensitive). */
    TITLE_DESC("title-desc", Comparator.comparing(Book::title, titleCollator()).reversed());

    private final String cliName;
    private final Comparator<Book> comparator;

    SortOrder(String cliName, Comparator<Book> comparator) {
        this.cliName = cliName;
        this.comparator = comparator;
    }

    public String cliName() {
        return cliName;
    }

    /** Comparator for this order, or empty when the source order is kept. */
    public Optional<Comparator<Book>> comparator() {
        return Optional.ofNullable(comparator);
    }

    /** Parses the value given to {@code --sort}. */
    public static SortOrder fromCliName(String value) {
        for (SortOrder order : values()) {
            if (order.cliName.equalsIgnoreCase(value.trim())) {
                return order;
            }
        }
        throw new IllegalArgumentException("Unknown sort '" + value + "'. Use one of: title, title-desc, none");
    }

    private static Collator titleCollator() {
        Collator collator = Collator.getInstance(Locale.ENGLISH);
        collator.setStrength(Collator.SECONDARY); // ignore case, respect accents
        return collator;
    }
}
