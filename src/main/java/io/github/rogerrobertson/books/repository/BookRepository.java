package io.github.rogerrobertson.books.repository;

import io.github.rogerrobertson.books.model.Book;

import java.util.List;

/**
 * Source of books. Kept as an interface so the service and CLI do not depend on
 * where the data comes from (a file today; an API, database or message stream tomorrow).
 */
public interface BookRepository {

    /**
     * Loads all books.
     *
     * @throws BookLoadException if the data cannot be read or is invalid
     */
    List<Book> findAll();
}
