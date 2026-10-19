package io.github.rogerrobertson.books.cli;

import io.github.rogerrobertson.books.model.Book;
import io.github.rogerrobertson.books.service.BookQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Formats results as plain-text tables for the terminal. Contains no business logic. */
public final class ConsoleRenderer {

    public String renderStatistics(Map<String, Long> stats, int totalBooks) {
        StringBuilder sb = new StringBuilder();
        sb.append("Author statistics (").append(totalBooks).append(" books, ")
          .append(stats.size()).append(" authors)").append(System.lineSeparator());

        int width = Math.max("Author".length(),
                stats.keySet().stream().mapToInt(String::length).max().orElse(0));
        sb.append(row(width, "Author", "Books"));
        sb.append(separator(width, 5));
        stats.forEach((author, count) -> sb.append(row(width, author, String.valueOf(count))));
        return sb.toString();
    }

    public String renderBooks(List<Book> books, BookQuery query) {
        StringBuilder sb = new StringBuilder();
        sb.append("Books (").append(books.size()).append(" matching")
          .append(describe(query)).append(")").append(System.lineSeparator());

        if (books.isEmpty()) {
            sb.append("  No books match the given criteria.").append(System.lineSeparator());
            return sb.toString();
        }

        int titleWidth = Math.max("Title".length(), books.stream().mapToInt(b -> b.title().length()).max().orElse(0));
        int authorWidth = Math.max("Author".length(), books.stream().mapToInt(b -> b.author().length()).max().orElse(0));
        String format = "  %-" + titleWidth + "s  %-" + authorWidth + "s  %s%n";

        sb.append(String.format(format, "Title", "Author", "Year"));
        sb.append("  ").append("-".repeat(titleWidth + authorWidth + 10)).append(System.lineSeparator());
        books.forEach(b -> sb.append(String.format(format, b.title(), b.author(), b.publishedYear())));
        return sb.toString();
    }

    static String describe(BookQuery query) {
        List<String> parts = new ArrayList<>();
        query.author().ifPresent(a -> parts.add("author contains \"" + a + "\""));
        if (query.fromYear().isPresent() || query.toYear().isPresent()) {
            parts.add("published " + query.fromYear().map(String::valueOf).orElse("any")
                    + " to " + query.toYear().map(String::valueOf).orElse("any"));
        }
        switch (query.sort()) {
            case TITLE_ASC -> parts.add("sorted by title A-Z");
            case TITLE_DESC -> parts.add("sorted by title Z-A");
            case NONE -> { }
        }
        return parts.isEmpty() ? "" : "; " + String.join(", ", parts);
    }

    private static String row(int width, String left, String right) {
        return String.format("  %-" + width + "s  %5s%n", left, right);
    }

    private static String separator(int width, int rightWidth) {
        return "  " + "-".repeat(width + rightWidth + 2) + System.lineSeparator();
    }
}
