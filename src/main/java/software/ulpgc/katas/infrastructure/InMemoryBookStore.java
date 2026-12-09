package software.ulpgc.katas.infrastructure;

import software.ulpgc.katas.architecture.Book;
import software.ulpgc.katas.architecture.BookStore;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class InMemoryBookStore implements BookStore {
    private final Map<Integer, Book> books = new TreeMap<>();

    public InMemoryBookStore() {
        add(List.of(
                new Book(1, "Don Quijote de la Mancha", 1605),
                new Book(2, "El Principito", 1943),
                new Book(3, "1984", 1949),
                new Book(4, "Orgullo y prejuicio", 1813),
                new Book(5, "Fahrenheit 451", 1953)
        ));
    }

    @Override
    public Optional<Book> load(int id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public List<Book> loadAll() {
        return List.copyOf(books.values());
    }

    @Override
    public void add(Book book) {
        books.put(book.id(), book);
    }

    @Override
    public void add(List<Book> books) {
        List.copyOf(books).forEach(this::add);
    }

    @Override
    public void close() {
    }
}
