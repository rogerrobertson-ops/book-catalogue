package io.github.rogerrobertson.books.service;

import java.util.Optional;

/**
 * Criteria for selecting books. All criteria are optional; an empty query returns every book
 * in its original order.
 *
 * @param author   case-insensitive text that the author name must contain (e.g. "rowling")
 * @param fromYear first publication year to include (inclusive)
 * @param toYear   last publication year to include (inclusive)
 * @param sort     ordering of the result
 */
public record BookQuery(Optional<String> author,
                        Optional<Integer> fromYear,
                        Optional<Integer> toYear,
                        SortOrder sort) {

    public BookQuery {
        author = author == null ? Optional.empty() : author.map(String::trim).filter(a -> !a.isEmpty());
        fromYear = fromYear == null ? Optional.empty() : fromYear;
        toYear = toYear == null ? Optional.empty() : toYear;
        sort = sort == null ? SortOrder.NONE : sort;

        if (fromYear.isPresent() && toYear.isPresent() && fromYear.get() > toYear.get()) {
            throw new IllegalArgumentException(
                    "Start year (" + fromYear.get() + ") must not be after end year (" + toYear.get() + ")");
        }
    }

    public static BookQuery all() {
        return builder().build();
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder, so callers only set the criteria they need. */
    public static final class Builder {
        private String author;
        private Integer fromYear;
        private Integer toYear;
        private SortOrder sort = SortOrder.NONE;

        private Builder() { }

        public Builder author(String author) {
            this.author = author;
            return this;
        }

        public Builder fromYear(Integer fromYear) {
            this.fromYear = fromYear;
            return this;
        }

        public Builder toYear(Integer toYear) {
            this.toYear = toYear;
            return this;
        }

        public Builder sort(SortOrder sort) {
            this.sort = sort;
            return this;
        }

        public BookQuery build() {
            return new BookQuery(Optional.ofNullable(author), Optional.ofNullable(fromYear),
                    Optional.ofNullable(toYear), sort);
        }
    }
}
