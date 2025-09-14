package app;

import java.util.List;

public class LibraryTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        // --- Тесты Library ---
        testAddBook_ok_andCountIncreases();
        testAddBook_null_throws();
        testAddBook_duplicate_ignored();

        testRemoveBook_existing_true_andCountDecreases();
        testRemoveBook_nonExisting_false();
        testRemoveBook_null_false();

        testGetBooks_isUnmodifiable_snapshot();
        testGetBooks_orderPreserved();
        testGetBookCount_matchesStorage();

        // --- Тесты Book (валидация/equals/hashCode/toString) ---
        testBook_validation_disallowsBlank();
        testBook_equals_hashCode_byTitleAuthor();
        testBook_toString_containsFields();

        // Сводка
        System.out.println("====================================");
        System.out.println("Tests passed: " + passed);
        System.out.println("Tests failed: " + failed);
        if (failed > 0) {
            throw new AssertionError("Some tests failed");
        }
    }

    // -------------------- Library tests --------------------

    private static void testAddBook_ok_andCountIncreases() {
        Library lib = new Library();
        Book b = new Book("Clean Code", "Robert C. Martin");
        lib.addBook(b);
        assertEquals(1, lib.getBookCount(), "count after add");
        assertEquals(List.of(b), lib.getBooks(), "books content after add");
        pass("testAddBook_ok_andCountIncreases");
    }

    private static void testAddBook_null_throws() {
        Library lib = new Library();
        assertThrows(IllegalArgumentException.class, () -> lib.addBook(null), "add null must throw");
        assertEquals(0, lib.getBookCount(), "count unchanged after failed add");
        pass("testAddBook_null_throws");
    }

    private static void testAddBook_duplicate_ignored() {
        Library lib = new Library();
        Book b1 = new Book("DDD", "Evans");
        Book b2same = new Book("DDD", "Evans");
        lib.addBook(b1);
        lib.addBook(b2same); // дубликат
        assertEquals(1, lib.getBookCount(), "duplicate must not increase count");
        assertEquals(List.of(b1), lib.getBooks(), "content unchanged on duplicate");
        pass("testAddBook_duplicate_ignored");
    }

    private static void testRemoveBook_existing_true_andCountDecreases() {
        Library lib = new Library();
        Book b = new Book("Refactoring", "Martin Fowler");
        lib.addBook(b);
        boolean removed = lib.removeBook(b);
        assertTrue(removed, "remove returns true for existing");
        assertEquals(0, lib.getBookCount(), "count after remove");
        pass("testRemoveBook_existing_true_andCountDecreases");
    }

    private static void testRemoveBook_nonExisting_false() {
        Library lib = new Library();
        Book b = new Book("TDD", "Kent Beck");
        assertFalse(lib.removeBook(b), "remove returns false for non-existing");
        assertEquals(0, lib.getBookCount(), "count unchanged");
        pass("testRemoveBook_nonExisting_false");
    }

    private static void testRemoveBook_null_false() {
        Library lib = new Library();
        assertFalse(lib.removeBook(null), "remove null returns false");
        pass("testRemoveBook_null_false");
    }

    private static void testGetBooks_isUnmodifiable_snapshot() {
        Library lib = new Library();
        lib.addBook(new Book("A", "AA"));
        List<Book> snapshot = lib.getBooks();
        boolean threw = false;
        try {
            snapshot.add(new Book("B", "BB"));
        } catch (UnsupportedOperationException e) {
            threw = true;
        }
        assertTrue(threw, "getBooks returns unmodifiable list");
        assertEquals(1, lib.getBookCount(), "internal state intact");
        pass("testGetBooks_isUnmodifiable_snapshot");
    }

    private static void testGetBooks_orderPreserved() {
        Library lib = new Library();
        Book b1 = new Book("First", "Au1");
        Book b2 = new Book("Second", "Au2");
        Book b3 = new Book("Third", "Au3");
        lib.addBook(b1);
        lib.addBook(b2);
        lib.addBook(b3);
        assertEquals(List.of(b1, b2, b3), lib.getBooks(), "insertion order preserved");
        pass("testGetBooks_orderPreserved");
    }

    private static void testGetBookCount_matchesStorage() {
        Library lib = new Library();
        assertEquals(0, lib.getBookCount(), "initial count");
        lib.addBook(new Book("X", "Y"));
        assertEquals(1, lib.getBookCount(), "count after one add");
        lib.removeBook(new Book("X", "Y"));
        assertEquals(0, lib.getBookCount(), "count after remove");
        pass("testGetBookCount_matchesStorage");
    }

    // -------------------- Book tests --------------------

    private static void testBook_validation_disallowsBlank() {
        assertThrows(IllegalArgumentException.class, () -> new Book(null, "A"), "null title");
        assertThrows(IllegalArgumentException.class, () -> new Book("   ", "A"), "blank title");
        assertThrows(IllegalArgumentException.class, () -> new Book("A", null), "null author");
        assertThrows(IllegalArgumentException.class, () -> new Book("A", "   "), "blank author");

        Book b = new Book("T", "A");
        assertThrows(IllegalArgumentException.class, () -> b.setTitle(" "), "setter blank title");
        assertThrows(IllegalArgumentException.class, () -> b.setAuthor(" "), "setter blank author");
        pass("testBook_validation_disallowsBlank");
    }

    private static void testBook_equals_hashCode_byTitleAuthor() {
        Book a = new Book("Same", "Author");
        Book b = new Book("Same", "Author");
        Book c = new Book("Same", "Other");
        assertTrue(a.equals(b), "equals same title+author");
        assertTrue(a.hashCode() == b.hashCode(), "hashCode consistent");
        assertFalse(a.equals(c), "equals different author");
        pass("testBook_equals_hashCode_byTitleAuthor");
    }

    private static void testBook_toString_containsFields() {
        Book b = new Book("TitleZ", "AuthorZ");
        String s = b.toString();
        assertTrue(s.contains("TitleZ"), "toString contains title");
        assertTrue(s.contains("AuthorZ"), "toString contains author");
        pass("testBook_toString_containsFields");
    }

    // -------------------- Mini-asserts --------------------

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) fail("assertTrue failed: " + msg);
    }

    private static void assertFalse(boolean cond, String msg) {
        if (cond) fail("assertFalse failed: " + msg);
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            fail("assertEquals failed: " + msg + " | expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertThrows(Class<? extends Throwable> exType, Runnable r, String msg) {
        try {
            r.run();
        } catch (Throwable t) {
            if (exType.isInstance(t)) return; // ок
            fail("assertThrows wrong exception: " + msg + " | got=" + t.getClass().getName());
            return;
        }
        fail("assertThrows no exception: " + msg);
    }

    private static void pass(String name) {
        passed++;
        System.out.println("✔ " + name);
    }

    private static void fail(String details) {
        failed++;
        System.err.println("✘ " + details);
    }
}
