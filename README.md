# Book Catalogue CLI

A Java console application for querying a book catalogue, the kind of collection data that libraries, archives and museums keep.
It loads a JSON list of books and:

- prints **statistics** for how many books each author has
- **sorts** on title
- **filters** on author
- **filters** on a publication **year interval** (start and end year)

## Requirements

- Java 21 or later
- Maven 3.9 or later

Check with `java -version` and `mvn -version`.

## Build

```bash
mvn clean package
```

This compiles the code, runs all tests and creates a single runnable jar at `target/book-catalogue.jar`.

## Run

```bash
java -jar target/book-catalogue.jar [options]
```

With no options it uses the sample catalogue `data.json` (bundled in the jar) and lists every book in source order.

| Option            | Description                                                      |
|-------------------|------------------------------------------------------------------|
| `--file <path>`   | JSON file to load instead of the bundled data                    |
| `--author <text>` | Only books whose author contains `<text>`, ignoring case         |
| `--from <year>`   | Only books published in or after `<year>` (inclusive)            |
| `--to <year>`     | Only books published in or before `<year>` (inclusive)           |
| `--sort <order>`  | `title` (A-Z), `title-desc` (Z-A) or `none` (source order, default) |
| `-h`, `--help`    | Show usage                                                       |

Options can be combined, and both `--author Tolkien` and `--author=Tolkien` work.
Author statistics always cover the whole loaded file; the book list shows the books that match the options.

### Examples

Sort on title:

```bash
java -jar target/book-catalogue.jar --sort title
```

```
Author statistics (9 books, 6 authors)
  Author               Books
  --------------------------
  J.K. Rowling             3
  J. R. R. Tolkien         2
  F. Scott Fitzgerald      1
  J. D. Salinger           1
  Michael Crichton         1
  Miguel Cervantes         1

Books (9 matching; sorted by title A-Z)
  Title                                     Author               Year
  ---------------------------------------------------------------------
  Don Quixote                               Miguel Cervantes     1605
  Harry Potter and the Chamber of Secrets   J.K. Rowling         1998
  Harry Potter and the Goblet of Fire       J.K. Rowling         2000
  Harry Potter and the Prisoner of Azkaban  J.K. Rowling         1999
  Jurassic Park                             Michael Crichton     1990
  The Catcher in the Rye                    J. D. Salinger       1951
  The Great Gatsby                          F. Scott Fitzgerald  1925
  The Hobbit                                J. R. R. Tolkien     1937
  The Lord of the Rings                     J. R. R. Tolkien     1954
```

Filter on author:

```bash
java -jar target/book-catalogue.jar --author rowling --sort title
```

```
Books (3 matching; author contains "rowling", sorted by title A-Z)
  Title                                     Author        Year
  --------------------------------------------------------------
  Harry Potter and the Chamber of Secrets   J.K. Rowling  1998
  Harry Potter and the Goblet of Fire       J.K. Rowling  2000
  Harry Potter and the Prisoner of Azkaban  J.K. Rowling  1999
```

Filter on a publication year interval:

```bash
java -jar target/book-catalogue.jar --from 1900 --to 1960 --sort title
```

```
Books (4 matching; published 1900 to 1960, sorted by title A-Z)
  Title                   Author               Year
  ---------------------------------------------------
  The Catcher in the Rye  J. D. Salinger       1951
  The Great Gatsby        F. Scott Fitzgerald  1925
  The Hobbit              J. R. R. Tolkien     1937
  The Lord of the Rings   J. R. R. Tolkien     1954
```

Use another file:

```bash
java -jar target/book-catalogue.jar --file path/to/books.json --author tolkien
```

The file must be a JSON array of objects with `title`, `author` and `published`.
`published` may be an ISO-8601 timestamp (`1990-04-01T00:00:00.000Z`, read as UTC) or a date (`1990-04-01`).
Other fields are ignored.

### Exit codes

| Code | Meaning                                                   |
|------|-----------------------------------------------------------|
| 0    | Success                                                   |
| 1    | Data error (file missing, invalid JSON, invalid book)     |
| 2    | Usage error (unknown option, bad year, start after end)   |

## Tests

```bash
mvn test
```

43 JUnit 5 tests cover:

| Test class               | What it covers                                                                  |
|--------------------------|---------------------------------------------------------------------------------|
| `BookServiceTest`        | Author statistics, title sort (both directions, case-insensitive), author filter, year interval (inclusive bounds, open-ended, empty, reversed), combined criteria |
| `JsonBookRepositoryTest` | Loading the bundled data and files, date formats, and clear errors for missing files, bad JSON and invalid books |
| `CliParserTest`          | Every option in both `--x v` and `--x=v` form, help, and rejection of invalid input |
| `SortOrderTest`          | Parsing sort names                                                              |
| `AppTest`                | End to end: arguments in, terminal output and exit code out                     |

Tests also run on every push and pull request through GitHub Actions (`.github/workflows/ci.yml`).

## Design

```
src/main/java/io/github/rogerrobertson/books
├── App.java                     wiring: parse → load → query → render
├── model/Book.java              immutable domain record with validation
├── repository/
│   ├── BookRepository.java      data-source abstraction
│   ├── JsonBookRepository.java  JSON implementation (file or classpath)
│   └── BookLoadException.java
├── service/
│   ├── BookService.java         statistics, filtering, sorting — pure, no I/O
│   ├── BookQuery.java           immutable query criteria + builder, validates the year interval
│   └── SortOrder.java
└── cli/
    ├── CliParser.java           arguments → CliOptions
    ├── CliOptions.java
    └── ConsoleRenderer.java     formatting only
```

Choices:

- **Layers are separated** so each can be tested on its own. `BookService` has no I/O, `ConsoleRenderer` has no logic,
  and `App.run` takes its output streams as parameters, so the full flow is tested without starting a process.
- **`BookRepository` is an interface.** Swapping the JSON file for a REST API, a database or an event stream would not
  touch the service or the CLI.
- **The JSON wire format is separate from the domain model.** `JsonBookRepository` maps a private DTO to `Book`, so a
  change in the source format stays in one class.
- **Invalid input fails early with a clear message**, including the position of a bad book in the file.
- **One runtime dependency** (Jackson for JSON). Argument parsing is hand-written to keep the jar small and the rules visible.

Assumptions:

- The author filter matches part of the name, ignoring case (`rowling` finds `J.K. Rowling`). This is friendlier for
  names like `J. R. R. Tolkien` than requiring an exact match.
- The year interval includes both the start and the end year; either can be left out.
- Author statistics are for the whole data set; the filters apply to the book list.

## Possible next steps

- Expose the same service as a small versioned REST API (for example `GET /v1/books?author=&from=&to=&sort=title`
  and `GET /v1/authors/stats`) with an OpenAPI contract, reusing `BookService` unchanged.
- Add more sort keys (author, year) through `SortOrder`.
- Stream very large files instead of loading them into memory.
