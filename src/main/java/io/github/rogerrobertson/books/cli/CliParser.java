package io.github.rogerrobertson.books.cli;

import io.github.rogerrobertson.books.service.BookQuery;
import io.github.rogerrobertson.books.service.SortOrder;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Optional;

/**
 * Turns command-line arguments into {@link CliOptions}.
 * Accepts both {@code --author Tolkien} and {@code --author=Tolkien}.
 */
public final class CliParser {

    public static final String USAGE = """
            Usage: java -jar book-catalogue.jar [options]

            Prints author statistics for the loaded books, then the books matching the options.

            Options:
              --file <path>        JSON file to load (default: bundled sample data.json)
              --author <text>      Only books whose author contains <text> (case-insensitive)
              --from <year>        Only books published in or after <year> (inclusive)
              --to <year>          Only books published in or before <year> (inclusive)
              --sort <order>       title | title-desc | none (default: none = source order)
              -h, --help           Show this help

            Examples:
              java -jar book-catalogue.jar --sort title
              java -jar book-catalogue.jar --author rowling --sort title
              java -jar book-catalogue.jar --from 1900 --to 1960 --sort title
            """;

    public CliOptions parse(String[] args) {
        Deque<String> remaining = new ArrayDeque<>(Arrays.asList(args));
        Path file = null;
        boolean help = false;
        BookQuery.Builder query = BookQuery.builder();

        while (!remaining.isEmpty()) {
            String arg = remaining.pop();
            String name = arg;
            String inlineValue = null;

            int eq = arg.indexOf('=');
            if (arg.startsWith("--") && eq > 0) {
                name = arg.substring(0, eq);
                inlineValue = arg.substring(eq + 1);
            }

            switch (name) {
                case "-h", "--help" -> {
                    if (inlineValue != null) {
                        throw new IllegalArgumentException(name + " does not take a value");
                    }
                    help = true;
                }
                case "--file" -> file = Path.of(value(name, inlineValue, remaining));
                case "--author" -> query.author(value(name, inlineValue, remaining));
                case "--from" -> query.fromYear(parseYear(name, value(name, inlineValue, remaining)));
                case "--to" -> query.toYear(parseYear(name, value(name, inlineValue, remaining)));
                case "--sort" -> query.sort(SortOrder.fromCliName(value(name, inlineValue, remaining)));
                default -> throw new IllegalArgumentException("Unknown option: " + arg);
            }
        }

        // BookQuery validates combinations such as --from after --to.
        return new CliOptions(Optional.ofNullable(file), query.build(), help);
    }

    /** Returns the option's value, taken inline ({@code --x=v}) or from the next argument. */
    private static String value(String name, String inlineValue, Deque<String> remaining) {
        String value = inlineValue != null ? inlineValue
                : (remaining.isEmpty() || remaining.peek().startsWith("--")) ? null
                : remaining.pop();
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing value for " + name);
        }
        return value;
    }

    private static int parseYear(String name, String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " expects a year, for example 1990 (got '" + value + "')");
        }
    }
}
