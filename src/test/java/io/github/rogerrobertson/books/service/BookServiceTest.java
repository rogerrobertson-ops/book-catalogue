package io.github.rogerrobertson.books.service;

import io.github.rogerrobertson.books.model.Book;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static io.github.rogerrobertson.books.TestBooks.book;
import static io.github.rogerrobertson.books.TestBooks.sample;
import static io.github.rogerrobertson.books.TestBooks.titles;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookServiceTest {

    private final BookService service = new BookService();

    // --- Author statistics -------------------------------------------------------------

    @Test
    @DisplayName("statistics count books per author, most books first, ties A to Z")
    void authorStatistics() {
        Map<String, Long> stats = service.authorStatistics(sample());

        assertEquals(List.of("J.K. Rowling", "J. R. R. Tolkien", "F. Scott Fitzgerald", "J. D. Salinger",
                        "Michael Crichton", "Miguel Cervantes"),
                List.copyOf(stats.keySet()));
        assertEquals(3L, stats.get("J.K. Rowling"));
        assertEquals(2L, stats.get("J. R. R. Tolkien"));
        assertEquals(1L, stats.get("Michael Crichton"));
        assertEquals(9L, stats.values().stream().mapToLong(Long::longValue).sum());
    }

    @Test
    @DisplayName("statistics for an empty list are empty")
    void authorStatisticsEmpty() {
        assertTrue(service.authorStatistics(List.of()).isEmpty());
    }

    // --- Sorting -----------------------------------------------------------------------

    @Test
    @DisplayName("without criteria, books keep their source order")
    void noCriteriaKeepsOrder() {
        assertEquals(titles(sample()), titles(service.query(sample(), BookQuery.all())));
    }

    @Test
    @DisplayName("sort on title A to Z")
    void sortByTitleAscending() {
        List<Book> result = service.query(sample(), BookQuery.builder().sort(SortOrder.TITLE_ASC).build());

        assertEquals(List.of(
                "Don Quixote",
                "Harry Potter and the Chamber of Secrets",
                "Harry Potter and the Goblet of Fire",
                "Harry Potter and the Prisoner of Azkaban",
                "Jurassic Park",
                "The Catcher in the Rye",
                "The Great Gatsby",
                "The Hobbit",
                "The Lord of the Rings"), titles(result));
    }

    @Test
    @DisplayName("sort on title Z to A")
    void sortByTitleDescending() {
        List<Book> result = service.query(sample(), BookQuery.builder().sort(SortOrder.TITLE_DESC).build());

        assertEquals("The Lord of the Rings", result.get(0).title());
        assertEquals("Don Quixote", result.get(result.size() - 1).title());
    }

    @Test
    @DisplayName("title sort ignores letter case")
    void sortIsCaseInsensitive() {
        List<Book> books = List.of(book("banana", "A", 2000), book("Apple", "A", 2000), book("cherry", "A", 2000));

        List<Book> result = service.query(books, BookQuery.builder().sort(SortOrder.TITLE_ASC).build());

        assertEquals(List.of("Apple", "banana", "cherry"), titles(result));
    }

    @Test
    @DisplayName("sorting does not modify the input list")
    void sortDoesNotMutateInput() {
        List<Book> input = new java.util.ArrayList<>(sample());
        List<String> before = titles(input);

        service.query(input, BookQuery.builder().sort(SortOrder.TITLE_ASC).build());

        assertEquals(before, titles(input));
    }

    // --- Author filter -----------------------------------------------------------------

    @Test
    @DisplayName("filter on full author name")
    void filterByAuthor() {
        List<Book> result = service.query(sample(), BookQuery.builder().author("J. R. R. Tolkien").build());

        assertEquals(List.of("The Lord of the Rings", "The Hobbit"), titles(result));
    }

    @Test
    @DisplayName("author filter is case-insensitive and matches part of the name")
    void filterByPartialAuthorIgnoringCase() {
        List<Book> result = service.query(sample(), BookQuery.builder().author("  ROWLING ").build());

        assertEquals(3, result.size());
        assertTrue(result.stream().allMatch(b -> b.author().equals("J.K. Rowling")));
    }

    @Test
    @DisplayName("unknown author gives no results")
    void filterByUnknownAuthor() {
        assertTrue(service.query(sample(), BookQuery.builder().author("Astrid Lindgren").build()).isEmpty());
    }

    @Test
    @DisplayName("blank author filter is ignored")
    void blankAuthorIsIgnored() {
        assertEquals(9, service.query(sample(), BookQuery.builder().author("   ").build()).size());
    }

    // --- Publication year interval -----------------------------------------------------

    @Test
    @DisplayName("year interval includes both the start and the end year")
    void yearIntervalIsInclusive() {
        List<Book> result = service.query(sample(), BookQuery.builder().fromYear(1937).toYear(1954).build());

        assertEquals(List.of("The Lord of the Rings", "The Hobbit", "The Catcher in the Rye"), titles(result));
    }

    @Test
    @DisplayName("only a start year returns books from that year onwards")
    void onlyFromYear() {
        List<Book> result = service.query(sample(), BookQuery.builder().fromYear(1998).build());

        assertEquals(List.of("Harry Potter and the Goblet of Fire", "Harry Potter and the Prisoner of Azkaban",
                "Harry Potter and the Chamber of Secrets"), titles(result));
    }

    @Test
    @DisplayName("only an end year returns books up to that year")
    void onlyToYear() {
        List<Book> result = service.query(sample(), BookQuery.builder().toYear(1925).build());

        assertEquals(List.of("The Great Gatsby", "Don Quixote"), titles(result));
    }

    @Test
    @DisplayName("same start and end year returns that single year")
    void singleYear() {
        assertEquals(List.of("Jurassic Park"),
                titles(service.query(sample(), BookQuery.builder().fromYear(1990).toYear(1990).build())));
    }

    @Test
    @DisplayName("interval with no books gives no results")
    void emptyInterval() {
        assertTrue(service.query(sample(), BookQuery.builder().fromYear(1700).toYear(1800).build()).isEmpty());
    }

    @Test
    @DisplayName("start year after end year is rejected")
    void startAfterEndIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> BookQuery.builder().fromYear(2000).toYear(1990).build());
        assertTrue(e.getMessage().contains("must not be after"));
    }

    // --- Combined ----------------------------------------------------------------------

    @Test
    @DisplayName("author filter, year interval and title sort combine")
    void combinedCriteria() {
        BookQuery query = BookQuery.builder()
                .author("rowling").fromYear(1999).toYear(2000).sort(SortOrder.TITLE_ASC).build();

        assertEquals(List.of("Harry Potter and the Goblet of Fire", "Harry Potter and the Prisoner of Azkaban"),
                titles(service.query(sample(), query)));
    }
}
