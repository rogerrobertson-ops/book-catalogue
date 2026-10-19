package io.github.rogerrobertson.books;

import io.github.rogerrobertson.books.model.Book;

import java.time.LocalDate;
import java.util.List;

/** Shared test fixture mirroring the bundled sample data.json. */
public final class TestBooks {

    private TestBooks() { }

    public static Book book(String title, String author, int year) {
        return new Book(title, author, LocalDate.of(year, 4, 1));
    }

    public static List<Book> sample() {
        return List.of(
                book("Jurassic Park", "Michael Crichton", 1990),
                book("The Great Gatsby", "F. Scott Fitzgerald", 1925),
                book("The Lord of the Rings", "J. R. R. Tolkien", 1954),
                book("Harry Potter and the Goblet of Fire", "J.K. Rowling", 2000),
                book("Don Quixote", "Miguel Cervantes", 1605),
                book("The Hobbit", "J. R. R. Tolkien", 1937),
                book("The Catcher in the Rye", "J. D. Salinger", 1951),
                book("Harry Potter and the Prisoner of Azkaban", "J.K. Rowling", 1999),
                book("Harry Potter and the Chamber of Secrets", "J.K. Rowling", 1998));
    }

    public static List<String> titles(List<Book> books) {
        return books.stream().map(Book::title).toList();
    }
}
