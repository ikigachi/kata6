package software.ulpgc.katas.architecture;

import java.io.Closeable;
import java.util.List;
import java.util.Optional;

public interface BookStore extends Closeable {
    Optional<Book> load(int id);
    List<Book> loadAll();
    void add(Book book);
    void add(List<Book> books);
}
