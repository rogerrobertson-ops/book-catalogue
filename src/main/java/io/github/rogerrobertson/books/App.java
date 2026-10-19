package io.github.rogerrobertson.books;

import io.github.rogerrobertson.books.cli.CliOptions;
import io.github.rogerrobertson.books.cli.CliParser;
import io.github.rogerrobertson.books.cli.ConsoleRenderer;
import io.github.rogerrobertson.books.model.Book;
import io.github.rogerrobertson.books.repository.BookLoadException;
import io.github.rogerrobertson.books.repository.BookRepository;
import io.github.rogerrobertson.books.repository.JsonBookRepository;
import io.github.rogerrobertson.books.service.BookService;

import java.io.PrintStream;
import java.util.List;

/**
 * Entry point. Wires the parser, repository, service and renderer together.
 * {@link #run} takes its output streams as parameters so the whole flow can be tested end to end.
 */
public final class App {

    public static final int EXIT_OK = 0;
    public static final int EXIT_DATA_ERROR = 1;
    public static final int EXIT_USAGE_ERROR = 2;

    private final CliParser parser = new CliParser();
    private final BookService service = new BookService();
    private final ConsoleRenderer renderer = new ConsoleRenderer();

    public static void main(String[] args) {
        System.exit(new App().run(args, System.out, System.err));
    }

    public int run(String[] args, PrintStream out, PrintStream err) {
        CliOptions options;
        try {
            options = parser.parse(args);
        } catch (IllegalArgumentException e) {
            err.println("Error: " + e.getMessage());
            err.println();
            err.print(CliParser.USAGE);
            return EXIT_USAGE_ERROR;
        }

        if (options.help()) {
            out.print(CliParser.USAGE);
            return EXIT_OK;
        }

        BookRepository repository = options.file()
                .<BookRepository>map(JsonBookRepository::fromFile)
                .orElseGet(() -> JsonBookRepository.fromClasspath(JsonBookRepository.DEFAULT_RESOURCE));

        List<Book> books;
        try {
            books = repository.findAll();
        } catch (BookLoadException e) {
            err.println("Error: " + e.getMessage());
            return EXIT_DATA_ERROR;
        }

        out.print(renderer.renderStatistics(service.authorStatistics(books), books.size()));
        out.println();
        out.print(renderer.renderBooks(service.query(books, options.query()), options.query()));
        return EXIT_OK;
    }
}
