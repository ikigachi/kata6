package software.ulpgc.katas;

import software.ulpgc.katas.architecture.BookStore;
import software.ulpgc.katas.infrastructure.InMemoryBookStore;
import software.ulpgc.katas.infrastructure.SqliteBookStore;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        boolean useMemory = args.length > 0 && args[0].equals("--memory");
        int idIndex = useMemory ? 1 : 0;
        if (args.length > idIndex + 1) {
            System.err.println("Usage: Main [--memory] [id]");
            System.exit(2);
            return;
        }

        try {
            int id = args.length == idIndex ? 3 : Integer.parseInt(args[idIndex]);
            try (BookStore store = useMemory
                    ? new InMemoryBookStore()
                    : SqliteBookStore.createWith(new File("db/sqlite/books.db"))) {
                store.load(id).ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("No book found with ID " + id)
                );
            }
        } catch (NumberFormatException e) {
            System.err.println("The book ID must be an integer.");
            System.exit(2);
        } catch (IOException | SQLException | IllegalStateException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
