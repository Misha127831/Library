package app;

import java.util.*;

public class Library {

    // LinkedHashSet: зберігає порядок додавання і гарантує унікальність
    private final Set<Book> storage = new LinkedHashSet<>();

    /**
     * Додає книгу, якщо вона валідна й ще не існує.
     * @throws IllegalArgumentException якщо book == null
     */
    public void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("book must not be null");
        }
        // Book сам валідовує свої поля в конструкторі/сеттерах.
        storage.add(book); // якщо дублікат — просто нічого не зміниться
    }

    /**
     * Видаляє книгу, якщо така є у бібліотеці.
     * @return true, якщо книгу видалено; false, якщо null або відсутня
     */
    public boolean removeBook(Book book) {
        if (book == null) return false;
        return storage.remove(book);
    }

    /**
     * Повертає немодифікований список книжок у порядку додавання.
     * Це знімок: зовнішні спроби змінити його кинуть UnsupportedOperationException.
     */
    public List<Book> getBooks() {
        return Collections.unmodifiableList(new ArrayList<>(storage));
    }

    /**
     * Кількість книжок у бібліотеці.
     */
    public int getBookCount() {
        return storage.size();
    }
}
