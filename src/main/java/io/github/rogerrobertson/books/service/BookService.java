package io.github.rogerrobertson.books.service;

import io.github.rogerrobertson.books.model.Book;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Business logic: author statistics, sorting and filtering.
 * Stateless and free of I/O, so every rule can be unit tested directly.
 */
public final class BookService {

    /**
     * Counts how many books each author has.
     *
     * @return author to count, ordered by count (highest first), then author name (A to Z)
     */
    public Map<String, Long> authorStatistics(List<Book> books) {
        Objects.requireNonNull(books, "books");
        Map<String, Long> counts = books.stream()
                .collect(Collectors.groupingBy(Book::author, Collectors.counting()));

        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey(String.CASE_INSENSITIVE_ORDER)))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    /** Applies the query's filters, then its sort order. */
    public List<Book> query(List<Book> books, BookQuery query) {
        Objects.requireNonNull(books, "books");
        Objects.requireNonNull(query, "query");

        Stream<Book> result = books.stream().filter(matches(query));
        Comparator<Book> comparator = query.sort().comparator().orElse(null);
        if (comparator != null) {
            result = result.sorted(comparator);
        }
        return result.toList();
    }

    private static Predicate<Book> matches(BookQuery query) {
        Predicate<Book> predicate = book -> true;

        if (query.author().isPresent()) {
            String needle = query.author().get().toLowerCase(Locale.ROOT);
            predicate = predicate.and(book -> book.author().toLowerCase(Locale.ROOT).contains(needle));
        }
        if (query.fromYear().isPresent()) {
            int from = query.fromYear().get();
            predicate = predicate.and(book -> book.publishedYear() >= from);
        }
        if (query.toYear().isPresent()) {
            int to = query.toYear().get();
            predicate = predicate.and(book -> book.publishedYear() <= to);
        }
        return predicate;
    }
}
