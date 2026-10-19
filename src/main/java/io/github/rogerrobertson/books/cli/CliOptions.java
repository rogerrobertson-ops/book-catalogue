package io.github.rogerrobertson.books.cli;

import io.github.rogerrobertson.books.service.BookQuery;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Parsed command-line options.
 *
 * @param file  JSON file to load; empty means the bundled sample data
 * @param query the sort and filter criteria
 * @param help  whether usage help was requested
 */
public record CliOptions(Optional<Path> file, BookQuery query, boolean help) {
}
