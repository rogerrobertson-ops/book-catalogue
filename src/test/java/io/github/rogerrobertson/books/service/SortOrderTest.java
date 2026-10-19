package io.github.rogerrobertson.books.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SortOrderTest {

    @Test
    @DisplayName("parses CLI sort names, ignoring case")
    void parsesNames() {
        assertEquals(SortOrder.TITLE_ASC, SortOrder.fromCliName("title"));
        assertEquals(SortOrder.TITLE_ASC, SortOrder.fromCliName("TITLE"));
        assertEquals(SortOrder.TITLE_DESC, SortOrder.fromCliName("title-desc"));
        assertEquals(SortOrder.NONE, SortOrder.fromCliName("none"));
    }

    @Test
    @DisplayName("rejects unknown sort names")
    void rejectsUnknown() {
        assertThrows(IllegalArgumentException.class, () -> SortOrder.fromCliName("author"));
    }
}
