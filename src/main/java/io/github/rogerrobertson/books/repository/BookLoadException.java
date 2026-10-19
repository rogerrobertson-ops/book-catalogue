package io.github.rogerrobertson.books.repository;

/** Thrown when book data cannot be read or parsed. */
public class BookLoadException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BookLoadException(String message) {
        super(message);
    }

    public BookLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
